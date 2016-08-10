package net.minecraft.client.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.math.BigInteger;
import java.security.PublicKey;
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
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.realms.RealmsScreenProxy;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientLoginNetworkHandler implements ClientLoginPacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    @Nullable
    private final Screen screen;
    private final Connection connection;
    private GameProfile profile;

    public ClientLoginNetworkHandler(Connection connection, Minecraft minecraft, @Nullable Screen screen) {
        this.connection = connection;
        this.minecraft = minecraft;
        this.screen = screen;
    }

    @Override
    public void handleHello(HelloS2CPacket helloS2CPacket) {
        final SecretKey secretKey = EncryptionUtils.generateSecretKey();
        String string = helloS2CPacket.getServerKey();
        PublicKey publicKey = helloS2CPacket.getPublicKey();
        String string2 = new BigInteger(EncryptionUtils.digest(string, publicKey, secretKey)).toString(16);
        if (this.minecraft.getCurrentServerEntry() != null && this.minecraft.getCurrentServerEntry().isLocal()) {
            try {
                this.getSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), string2);
            } catch (AuthenticationException authenticationException) {
                LOGGER.warn("Couldn't connect to auth servers but will continue to join LAN");
            }
        } else {
            try {
                this.getSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), string2);
            } catch (AuthenticationUnavailableException authenticationUnavailableException) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.serversUnavailable")));
                return;
            } catch (InvalidCredentialsException invalidCredentialsException) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.invalidSession")));
                return;
            } catch (AuthenticationException authenticationException2) {
                this.connection.disconnect(new TranslatableText("disconnect.loginFailedInfo", authenticationException2.getMessage()));
                return;
            }
        }

        this.connection.send(new KeyC2SPacket(secretKey, publicKey, helloS2CPacket.getNonce()), new GenericFutureListener<Future<? super Void>>() {
            @Override
            public void operationComplete(Future<? super Void> future) throws Exception {
                ClientLoginNetworkHandler.this.connection.setupEncryption(secretKey);
            }
        });
    }

    private MinecraftSessionService getSessionService() {
        return this.minecraft.getSessionService();
    }

    @Override
    public void handleLoginSuccess(LoginSuccessS2CPacket loginSuccessS2CPacket) {
        this.profile = loginSuccessS2CPacket.getProfile();
        this.connection.setProtocol(NetworkProtocol.PLAY);
        this.connection.setListener(new ClientPlayNetworkHandler(this.minecraft, this.screen, this.connection, this.profile));
    }

    @Override
    public void onDisconnect(Text text) {
        if (this.screen != null && this.screen instanceof RealmsScreenProxy) {
            this.minecraft.openScreen(new DisconnectedRealmsScreen(((RealmsScreenProxy)this.screen).getDelegate(), "connect.failed", text).getWrapped());
        } else {
            this.minecraft.openScreen(new DisconnectedScreen(this.screen, "connect.failed", text));
        }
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
}

