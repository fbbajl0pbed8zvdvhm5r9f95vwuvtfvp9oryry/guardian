package net.minecraft.server.network.handler;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.net.InetAddress;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.crypto.SecretKey;
import net.minecraft.network.PacketHandler;
import net.minecraft.network.RemoteConnection;
import net.minecraft.network.packet.ClientReplyPacket;
import net.minecraft.network.packet.ClientStatusPacket;
import net.minecraft.network.packet.DisconnectPacket;
import net.minecraft.network.packet.HandshakePacket;
import net.minecraft.network.packet.KeyPacket;
import net.minecraft.network.packet.LoginPacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.PingHostPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.dedicated.DedicatedConnectionListener;
import net.minecraft.text.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerLoginNetworkHandler extends PacketHandler {
    private static final AtomicInteger authenticatorThreadId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private byte[] nonce;
    private final MinecraftServer server;
    public final RemoteConnection connection;
    public boolean disconnected;
    private int ticks;
    private String playerName;
    private GameProfile profile;
    private volatile boolean accepted;
    private String key = "";
    private boolean authenticating;
    private SecretKey secretKey;

    public ServerLoginNetworkHandler(MinecraftServer var1, Socket var2, String var3) {
        this.server = var1;
        this.connection = new RemoteConnection(var2, var3, this, var1.getKeyPair().getPrivate());
        this.connection.lag = 0;
    }

    public void tick() {
        if (this.accepted) {
            this.acceptLogin();
        }

        if (this.ticks++ == 600) {
            this.disconnect("Took too long to log in");
        } else {
            this.connection.tick();
        }
    }

    public void disconnect(String var1) {
        try {
            LOGGER.info("Disconnecting " + this.getConnectionInfo() + ": " + var1);
            this.connection.send(new DisconnectPacket(var1));
            this.connection.close();
            this.disconnected = true;
        } catch (Exception var3) {
            LOGGER.error("Error whilst disconnecting player", var3);
        }
    }

    @Override
    public void handleHandshake(HandshakePacket var1) {
        if (this.playerName != null) {
            this.disconnect("Quit repeating yourself!");
        } else {
            this.playerName = var1.getUsername();
            if (!this.playerName.equals(StringUtils.stripFormatting(this.playerName))) {
                this.disconnect("Invalid username!");
            } else {
                PublicKey var2 = this.server.getKeyPair().getPublic();
                if (var1.getVersion() != 80) {
                    if (var1.getVersion() > 80) {
                        this.disconnect("Outdated server!");
                    } else {
                        this.disconnect("Outdated client!");
                    }
                } else {
                    this.key = this.server.isOnlineMode() ? Long.toString(RANDOM.nextLong(), 16) : "-";
                    this.nonce = new byte[4];
                    RANDOM.nextBytes(this.nonce);
                    this.connection.send(new KeyPacket(this.key, var2, this.nonce));
                }
            }
        }
    }

    @Override
    public void handleClientReply(ClientReplyPacket var1) {
        PrivateKey var2 = this.server.getKeyPair().getPrivate();
        this.secretKey = var1.getSecretKey(var2);
        if (!Arrays.equals(this.nonce, var1.getNonce(var2))) {
            this.disconnect("Invalid client reply");
        }

        this.connection.send(new ClientReplyPacket());
    }

    @Override
    public void handleClientStatus(ClientStatusPacket var1) {
        if (var1.status == 0) {
            if (this.authenticating) {
                this.disconnect("Duplicate login");
                return;
            }

            this.authenticating = true;
            if (this.server.isOnlineMode()) {
                new ServerLoginNetworkHandler__15575233(this, "User Authenticator #" + authenticatorThreadId.incrementAndGet()).start();
            } else {
                this.accepted = true;
            }
        }
    }

    @Override
    public void handleLogin(LoginPacket var1) {
    }

    public void acceptLogin() {
        if (this.profile == null) {
            UUID var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + this.playerName).getBytes(Charsets.UTF_8));
            this.profile = new GameProfile(var1.toString().replaceAll("-", ""), this.playerName);
        }

        String var2 = this.server.getPlayerManager().canLogin(this.connection.getAddress(), this.profile);
        if (var2 != null) {
            this.disconnect(var2);
        } else {
            this.server.getPlayerManager().onLogin(this.connection, this.server.getPlayerManager().createForLogin(this.profile));
        }

        this.disconnected = true;
    }

    @Override
    public void onDisconnect(String var1, Object[] var2) {
        LOGGER.info(this.getConnectionInfo() + " lost connection");
        this.disconnected = true;
    }

    @Override
    public void handlePingHost(PingHostPacket var1) {
        try {
            PlayerManager var2 = this.server.getPlayerManager();
            String var3 = null;
            if (var1.m_66003000()) {
                var3 = this.server.getServerMotd() + "§" + var2.getCount() + "§" + var2.getMaxCount();
            } else {
                for (Object var6 : Arrays.asList(1, 80, this.server.getGameVersion(), this.server.getServerMotd(), var2.getCount(), var2.getMaxCount())) {
                    if (var3 == null) {
                        var3 = "§";
                    } else {
                        var3 = var3 + "\u0000";
                    }

                    var3 = var3 + var6.toString().replaceAll("\u0000", "");
                }
            }

            InetAddress var9 = null;
            if (this.connection.getSocket() != null) {
                var9 = this.connection.getSocket().getInetAddress();
            }

            this.connection.send(new DisconnectPacket(var3));
            this.connection.close();
            if (var9 != null && this.server.getConnection() instanceof DedicatedConnectionListener) {
                ((DedicatedConnectionListener)this.server.getConnection()).close(var9);
            }

            this.disconnected = true;
        } catch (Exception var7) {
            LOGGER.error("Couldn't handle ping from player", var7);
        }
    }

    @Override
    public void handleUnknownPacket(Packet var1) {
        this.disconnect("Protocol error");
    }

    public String getConnectionInfo() {
        return this.playerName != null ? this.playerName + " [" + this.connection.getAddress().toString() + "]" : this.connection.getAddress().toString();
    }

    @Override
    public boolean isServer() {
        return true;
    }

    @Override
    public boolean isDisconnected() {
        return this.disconnected;
    }
}

