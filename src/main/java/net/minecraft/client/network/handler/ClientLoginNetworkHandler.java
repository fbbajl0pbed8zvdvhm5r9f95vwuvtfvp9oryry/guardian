package net.minecraft.client.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.math.BigInteger;
import java.security.PublicKey;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.c2s.login.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.RealmsScreenProxy;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.HttpUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientLoginNetworkHandler implements ClientLoginPacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    @Nullable
    private final Screen screen;
    private final Consumer<Text> statusListener;
    private final Connection connection;
    private GameProfile profile;

    public ClientLoginNetworkHandler(Connection connection, Minecraft minecraft, @Nullable Screen screen, Consumer<Text> consumer) {
        this.connection = connection;
        this.minecraft = minecraft;
        this.screen = screen;
        this.statusListener = consumer;
    }

    @Override
    public void handleHello(HelloS2CPacket helloS2CPacket) {
        SecretKey secretKey = EncryptionUtils.generateSecretKey();
        PublicKey publicKey = helloS2CPacket.getPublicKey();
        String string = new BigInteger(EncryptionUtils.digest(helloS2CPacket.getServerKey(), publicKey, secretKey)).toString(16);
        KeyC2SPacket keyC2SPacket = new KeyC2SPacket(secretKey, publicKey, helloS2CPacket.getNonce());
        this.statusListener.accept(new TranslatableText("connect.authorizing"));
        HttpUtil.DOWNLOAD_THREAD_FACTORY.submit(() -> {
            Text text = this.authenticateServer(string);
            if (text != null) {
                if (this.minecraft.getCurrentServerEntry() == null || !this.minecraft.getCurrentServerEntry().isLocal()) {
                    this.connection.disconnect(text);
                    return;
                }

                LOGGER.warn(text.getString());
            }

            this.statusListener.accept(new TranslatableText("connect.encrypting"));
            this.connection.send(keyC2SPacket, future -> this.connection.setupEncryption(secretKey));
        });
    }

    @Nullable
    private Text authenticateServer(String string) {
        try {
            this.getSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), string);
            return null;
        } catch (AuthenticationUnavailableException authenticationUnavailableException) {
            return new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.serversUnavailable"));
        } catch (InvalidCredentialsException invalidCredentialsException) {
            return new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.invalidSession"));
        } catch (AuthenticationException authenticationException) {
            return new TranslatableText("disconnect.loginFailedInfo", authenticationException.getMessage());
        }
    }

    private MinecraftSessionService getSessionService() {
        return this.minecraft.getSessionService();
    }

    @Override
    public void handleLoginSuccess(LoginSuccessS2CPacket loginSuccessS2CPacket) {
        this.statusListener.accept(new TranslatableText("connect.joining"));
        this.profile = loginSuccessS2CPacket.getProfile();
        this.connection.setProtocol(NetworkProtocol.PLAY);
        this.connection.setListener(new ClientPlayNetworkHandler(this.minecraft, this.screen, this.connection, this.profile));
    }

    @Override
    public void onDisconnect(Text text) {
        if (this.screen != null && this.screen instanceof RealmsScreenProxy) {
            this.minecraft.openScreen(new DisconnectedRealmsScreen(((RealmsScreenProxy)this.screen).m_23473308(), "connect.failed", text).getWrapped());
        } else {
            this.minecraft.openScreen(new DisconnectedScreen(this.screen, "connect.failed", text));
        }
    }

    @Override
    public Connection getConnection() {
        return this.connection;
    }

    @Override
    public void handleLoginFail(LoginFailS2CPacket loginFailS2CPacket) {
        this.connection.disconnect(loginFailS2CPacket.getReason());
    }

    @Override
    public void handleCompressionThreshold(CompressionThresholdS2CPacket compressionThresholdS2CPacket) {
        if (!this.connection.isLocal()) {
            this.connection.setCompressionThreshold(compressionThresholdS2CPacket.getCompressionThreshold());
        }
    }

    @Override
    public void handleCustomPayload(CustomPayloadS2CPacket customPayloadS2CPacket) {
        this.statusListener.accept(new TranslatableText("connect.negotiating"));
        this.connection.send(new CustomPayloadC2SPacket(customPayloadS2CPacket.getId(), null));
    }
}

