package net.minecraft.server.network.handler;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkConnection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerLoginNetworkHandler implements ServerLoginPacketHandler {
    private static final AtomicInteger authenticatorThreadId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private final byte[] nonce = new byte[4];
    private final MinecraftServer server;
    public final NetworkConnection connection;
    private ServerLoginNetworkHandler__Stage stage = ServerLoginNetworkHandler__Stage.HELLO;
    private int ticks;
    private GameProfile profile;
    private String key = "";
    private SecretKey secretKey;

    public ServerLoginNetworkHandler(MinecraftServer var1, Connection var2) {
        this.server = var1;
        this.connection = var2;
        RANDOM.nextBytes(this.nonce);
    }

    @Override
    public void tick() {
        if (this.stage == ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT) {
            this.acceptLogin();
        }

        if (this.ticks++ == 600) {
            this.disconnect("Took too long to log in");
        }
    }

    public void disconnect(String var1) {
        try {
            LOGGER.info("Disconnecting " + this.getConnectionInfo() + ": " + var1);
            LiteralText var2 = new LiteralText(var1);
            this.connection.send(new DisconnectS2CPacket(var2));
            this.connection.disconnect(var2);
        } catch (Exception var3) {
            LOGGER.error("Error whilst disconnecting player", var3);
        }
    }

    public void acceptLogin() {
        if (!this.profile.isComplete()) {
            UUID var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.profile.getName()).getBytes(Charsets.UTF_8));
            this.profile = new GameProfile(var1.toString().replaceAll("-", ""), this.profile.getName());
        }

        String var2 = this.server.getPlayerManager().canLogin(this.connection.getAddress(), this.profile);
        if (var2 != null) {
            this.disconnect(var2);
        } else {
            this.stage = ServerLoginNetworkHandler__Stage.ACCEPTED;
            this.connection.send(new LoginSuccessS2CPacket(this.profile));
            this.server.getPlayerManager().onLogin(this.connection, this.server.getPlayerManager().createForLogin(this.profile));
        }
    }

    @Override
    public void onDisconnect(Text var1) {
        LOGGER.info(this.getConnectionInfo() + " lost connection: " + var1.getString());
    }

    public String getConnectionInfo() {
        return this.profile.getName() != null
            ? this.profile.getName() + " [" + this.connection.getAddress().toString() + "]"
            : String.valueOf(this.connection.getAddress());
    }

    @Override
    public void changeProtocol(NetworkProtocol var1, NetworkProtocol var2) {
        Validate.validState(
            this.stage == ServerLoginNetworkHandler__Stage.ACCEPTED || this.stage == ServerLoginNetworkHandler__Stage.HELLO, "Unexpected change in protocol"
        );
        Validate.validState(var2 == NetworkProtocol.PLAY || var2 == NetworkProtocol.LOGIN, "Unexpected protocol " + var2);
    }

    @Override
    public void handleHello(HelloC2SPacket var1) {
        Validate.validState(this.stage == ServerLoginNetworkHandler__Stage.HELLO, "Unexpected hello packet");
        this.profile = var1.getProfile();
        if (this.server.isOnlineMode() && !this.connection.isLocal()) {
            this.stage = ServerLoginNetworkHandler__Stage.KEY;
            this.connection.send(new HelloS2CPacket(this.key, this.server.getKeyPair().getPublic(), this.nonce));
        } else {
            this.stage = ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT;
        }
    }

    @Override
    public void handleKey(KeyC2SPacket var1) {
        Validate.validState(this.stage == ServerLoginNetworkHandler__Stage.KEY, "Unexpected key packet");
        PrivateKey var2 = this.server.getKeyPair().getPrivate();
        if (!Arrays.equals(this.nonce, var1.getNonce(var2))) {
            throw new IllegalStateException("Invalid nonce!");
        }

        this.secretKey = var1.getSecretKey(var2);
        this.stage = ServerLoginNetworkHandler__Stage.AUTHENTICATING;
        this.connection.setupEncryption(this.secretKey);
        new ServerLoginNetworkHandler__15575233(this, "User Authenticator #" + authenticatorThreadId.incrementAndGet()).start();
    }
}

