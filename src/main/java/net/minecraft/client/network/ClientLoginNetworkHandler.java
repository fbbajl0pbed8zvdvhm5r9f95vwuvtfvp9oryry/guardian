package net.minecraft.client.network;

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
import net.minecraft.class_4754;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginCompressionS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientLoginNetworkHandler implements ClientLoginPacketListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftClient client;
    private final Screen parent;
    private final ClientConnection connection;
    private GameProfile profile;

    public ClientLoginNetworkHandler(ClientConnection var1, MinecraftClient var2, Screen var3) {
        this.connection = var1;
        this.client = var2;
        this.parent = var3;
    }

    @Override
    public void onHello(LoginHelloS2CPacket var1) {
        SecretKey var2 = NetworkEncryptionUtils.generateKey();
        String var3 = var1.getServerId();
        PublicKey var4 = var1.getPublicKey();
        String var5 = new BigInteger(NetworkEncryptionUtils.generateServerId(var3, var4, var2)).toString(16);
        if (this.client.getCurrentServerEntry() != null && this.client.getCurrentServerEntry().isLocal()) {
            try {
                this.getSessionService().joinServer(this.client.getSession().getProfile(), this.client.getSession().getAccessToken(), var5);
            } catch (AuthenticationException var10) {
                LOGGER.warn("Couldn't connect to auth servers but will continue to join LAN");
            }
        } else {
            try {
                this.getSessionService().joinServer(this.client.getSession().getProfile(), this.client.getSession().getAccessToken(), var5);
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

        this.connection.send(new LoginKeyC2SPacket(var2, var4, var1.getNonce()), new class_4754(this, var2));
    }

    private MinecraftSessionService getSessionService() {
        return this.client.getSessionService();
    }

    @Override
    public void onLoginSuccess(LoginSuccessS2CPacket var1) {
        this.profile = var1.getProfile();
        this.connection.setState(NetworkState.PLAY);
        this.connection.setPacketListener(new ClientPlayNetworkHandler(this.client, this.parent, this.connection, this.profile));
    }

    @Override
    public void onDisconnected(Text var1) {
        this.client.setScreen(new DisconnectedScreen(this.parent, "connect.failed", var1));
    }

    @Override
    public void onDisconnect(LoginDisconnectS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }

    @Override
    public void onCompression(LoginCompressionS2CPacket var1) {
        if (!this.connection.isLocal()) {
            this.connection.setCompressionThreshold(var1.getCompressionThreshold());
        }
    }
}

