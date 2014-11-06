package net.minecraft.server.network;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.class_2114;
import net.minecraft.class_4956;
import net.minecraft.class_4957;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.ServerLoginPacketListener;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.s2c.login.LoginCompressionS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginDisconnectS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Tickable;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerLoginNetworkHandler implements ServerLoginPacketListener, Tickable {
    private static final AtomicInteger authenticatorThreadId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private final byte[] nonce = new byte[4];
    private final MinecraftServer server;
    public final ClientConnection connection;
    private class_2114 field_8957 = class_2114.HELLO;
    private int loginTicks;
    private GameProfile profile;
    private String field_8960 = "";
    private SecretKey secretKey;
    private ServerPlayerEntity clientEntity;

    public ServerLoginNetworkHandler(MinecraftServer var1, ClientConnection var2) {
        this.server = var1;
        this.connection = var2;
        RANDOM.nextBytes(this.nonce);
    }

    @Override
    public void tick() {
        if (this.field_8957 == class_2114.READY_TO_ACCEPT) {
            this.acceptPlayer();
        } else if (this.field_8957 == class_2114.DELAY_ACCEPT) {
            ServerPlayerEntity var1 = this.server.getPlayerManager().getPlayer(this.profile.getId());
            if (var1 == null) {
                this.field_8957 = class_2114.READY_TO_ACCEPT;
                this.server.getPlayerManager().onPlayerConnect(this.connection, this.clientEntity);
                this.clientEntity = null;
            }
        }

        if (this.loginTicks++ == 600) {
            this.disconnect("Took too long to log in");
        }
    }

    public void disconnect(String var1) {
        try {
            LOGGER.info("Disconnecting " + this.getConnectionInfo() + ": " + var1);
            LiteralText var2 = new LiteralText(var1);
            this.connection.send(new LoginDisconnectS2CPacket(var2));
            this.connection.disconnect(var2);
        } catch (Exception var3) {
            LOGGER.error("Error whilst disconnecting player", var3);
        }
    }

    public void acceptPlayer() {
        if (!this.profile.isComplete()) {
            this.profile = this.toOfflineProfile(this.profile);
        }

        String var1 = this.server.getPlayerManager().checkCanJoin(this.connection.getAddress(), this.profile);
        if (var1 != null) {
            this.disconnect(var1);
        } else {
            this.field_8957 = class_2114.ACCEPTED;
            if (this.server.getNetworkCompressionThreshold() >= 0 && !this.connection.isLocal()) {
                this.connection.send(new LoginCompressionS2CPacket(this.server.getNetworkCompressionThreshold()), new class_4956(this));
            }

            this.connection.send(new LoginSuccessS2CPacket(this.profile));
            ServerPlayerEntity var2 = this.server.getPlayerManager().getPlayer(this.profile.getId());
            if (var2 != null) {
                this.field_8957 = class_2114.DELAY_ACCEPT;
                this.clientEntity = this.server.getPlayerManager().createPlayer(this.profile);
            } else {
                this.server.getPlayerManager().onPlayerConnect(this.connection, this.server.getPlayerManager().createPlayer(this.profile));
            }
        }
    }

    @Override
    public void onDisconnected(Text var1) {
        LOGGER.info(this.getConnectionInfo() + " lost connection: " + var1.asUnformattedString());
    }

    public String getConnectionInfo() {
        return this.profile != null
            ? this.profile.toString() + " (" + this.connection.getAddress().toString() + ")"
            : String.valueOf(this.connection.getAddress());
    }

    @Override
    public void onHello(LoginHelloC2SPacket var1) {
        Validate.validState(this.field_8957 == class_2114.HELLO, "Unexpected hello packet");
        this.profile = var1.getProfile();
        if (this.server.isOnlineMode() && !this.connection.isLocal()) {
            this.field_8957 = class_2114.KEY;
            this.connection.send(new LoginHelloS2CPacket(this.field_8960, this.server.getKeyPair().getPublic(), this.nonce));
        } else {
            this.field_8957 = class_2114.READY_TO_ACCEPT;
        }
    }

    @Override
    public void onKey(LoginKeyC2SPacket var1) {
        Validate.validState(this.field_8957 == class_2114.KEY, "Unexpected key packet");
        PrivateKey var2 = this.server.getKeyPair().getPrivate();
        if (!Arrays.equals(this.nonce, var1.decryptNonce(var2))) {
            throw new IllegalStateException("Invalid nonce!");
        }

        this.secretKey = var1.decryptSecretKey(var2);
        this.field_8957 = class_2114.AUTHENTICATING;
        this.connection.setupEncryption(this.secretKey);
        new class_4957(this, "User Authenticator #" + authenticatorThreadId.incrementAndGet()).start();
    }

    protected GameProfile toOfflineProfile(GameProfile var1) {
        UUID var2 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var1.getName()).getBytes(Charsets.UTF_8));
        return new GameProfile(var2, var1.getName());
    }
}

