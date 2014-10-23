package net.minecraft.client.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.math.BigInteger;
import java.security.PublicKey;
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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientLoginNetworkHandler implements ClientLoginPacketHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final Screen screen;
    private final Connection connection;
    private GameProfile profile;

    public ClientLoginNetworkHandler(Connection var1, Minecraft var2, Screen var3) {
        this.connection = var1;
        this.minecraft = var2;
        this.screen = var3;
    }

    @Override
    public void handleHello(HelloS2CPacket var1) {
        SecretKey var2 = EncryptionUtils.generateSecretKey();
        String var3 = var1.getServerKey();
        PublicKey var4 = var1.getPublicKey();
        String var5 = new BigInteger(EncryptionUtils.digest(var3, var4, var2)).toString(16);
        if (this.minecraft.getCurrentServerEntry() != null && this.minecraft.getCurrentServerEntry().isLocal()) {
            try {
                this.getSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), var5);
            } catch (AuthenticationException var10) {
                LOGGER.warn("Couldn't connect to auth servers but will continue to join LAN");
            }
        } else {
            try {
                this.getSessionService().joinServer(this.minecraft.getSession().getProfile(), this.minecraft.getSession().getAccessToken(), var5);
            } catch (AuthenticationUnavailableException var7) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.serversUnavailable")));
                return;
            } catch (InvalidCredentialsException var8) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.invalidSession")));
                return;
            } catch (AuthenticationException var9) {
                this.connection.disconnect(new TranslatableText("disconnect.loginFailedInfo", var9.getMessage()));
                return;
            }
        }

        this.connection.send(new KeyC2SPacket(var2, var4, var1.getNonce()), new ClientLoginNetworkHandler__39404518(this, var2));
    }

    private MinecraftSessionService getSessionService() {
        return this.minecraft.getSessionService();
    }

    @Override
    public void handleLoginSuccess(LoginSuccessS2CPacket var1) {
        this.profile = var1.getProfile();
        this.connection.setProtocol(NetworkProtocol.PLAY);
        this.connection.setListener(new ClientPlayNetworkHandler(this.minecraft, this.screen, this.connection, this.profile));
    }

    @Override
    public void onDisconnect(Text var1) {
        this.minecraft.openScreen(new DisconnectedScreen(this.screen, "connect.failed", var1));
    }

    @Override
    public void handleLoginFail(LoginFailS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }

    @Override
    public void handleCompressionThreshold(CompressionThresholdS2CPacket var1) {
        if (!this.connection.isLocal()) {
            this.connection.setCompressionThreshold(var1.getCompressionThreshold());
        }
    }
}

