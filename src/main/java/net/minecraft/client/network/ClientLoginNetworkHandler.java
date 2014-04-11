package net.minecraft.client.network;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.math.BigInteger;
import java.security.PublicKey;
import java.util.UUID;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1844;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.network.NetworkState;
import net.minecraft.network.listener.ClientLoginPacketListener;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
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
        boolean var6 = this.client.getCurrentServerEntry() == null || !this.client.getCurrentServerEntry().isLocal();

        try {
            this.getSessionService().joinServer(this.client.getSession().getProfile(), this.client.getSession().getAccessToken(), var5);
        } catch (AuthenticationUnavailableException var8) {
            if (var6) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.serversUnavailable")));
                return;
            }
        } catch (InvalidCredentialsException var9) {
            if (var6) {
                this.connection
                    .disconnect(new TranslatableText("disconnect.loginFailedInfo", new TranslatableText("disconnect.loginFailedInfo.invalidSession")));
                return;
            }
        } catch (AuthenticationException var10) {
            if (var6) {
                this.connection.disconnect(new TranslatableText("disconnect.loginFailedInfo", var10.getMessage()));
                return;
            }
        }

        this.connection.send(new LoginKeyC2SPacket(var2, var4, var1.getNonce()), new class_1844(this, var2));
    }

    private MinecraftSessionService getSessionService() {
        return new YggdrasilAuthenticationService(this.client.getNetworkProxy(), UUID.randomUUID().toString()).createMinecraftSessionService();
    }

    @Override
    public void onLoginSuccess(LoginSuccessS2CPacket var1) {
        this.connection.setState(NetworkState.PLAY);
    }

    @Override
    public void onDisconnected(Text var1) {
        this.client.setScreen(new DisconnectedScreen(this.parent, "connect.failed", var1));
    }

    @Override
    public void switchNetworkState(NetworkState var1, NetworkState var2) {
        LOGGER.debug("Switching protocol from " + var1 + " to " + var2);
        if (var2 == NetworkState.PLAY) {
            this.connection.setPacketListener(new ClientPlayNetworkHandler(this.client, this.parent, this.connection));
        }
    }

    @Override
    public void tick() {
    }

    @Override
    public void onDisconnect(LoginDisconnectS2CPacket var1) {
        this.connection.disconnect(var1.getReason());
    }
}

