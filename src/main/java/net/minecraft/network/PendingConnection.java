package net.minecraft.network;

import java.net.InetAddress;
import java.net.Socket;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Arrays;
import java.util.Random;
import java.util.logging.Logger;
import javax.crypto.SecretKey;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginKeyC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.s2c.EmptyS2CPacket;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginHelloS2CPacket;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.class_774;
import net.minecraft.util.ChatUtil;

public class PendingConnection extends PacketListener {
    private byte[] nonce;
    public static Logger LOGGER = Logger.getLogger("Minecraft");
    private static Random RANDOM = new Random();
    public OutboundConnection connection;
    public boolean field_2883 = false;
    private MinecraftServer server;
    private int loginTicks = 0;
    private String username = null;
    private volatile boolean field_2889 = false;
    private String field_2890 = "";
    private boolean field_5304 = false;
    private SecretKey field_2891 = null;

    public PendingConnection(MinecraftServer var1, Socket var2, String var3) {
        this.server = var1;
        this.connection = new OutboundConnection(var2, var3, this, var1.getKeyPair().getPrivate());
        this.connection.field_2318 = 0;
    }

    public void tick() {
        if (this.field_2889) {
            this.method_2194();
        }

        if (this.loginTicks++ == 600) {
            this.disconnect("Took too long to log in");
        } else {
            this.connection.applyQueuedPackets();
        }
    }

    public void disconnect(String var1) {
        try {
            LOGGER.info("Disconnecting " + this.getUsernameAndAddress() + ": " + var1);
            this.connection.send(new DisconnectS2CPacket(var1));
            this.connection.scheduleDisconnect();
            this.field_2883 = true;
        } catch (Exception var3) {
            var3.printStackTrace();
        }
    }

    @Override
    public void onHello(HelloC2SPacket var1) {
        this.username = var1.getUsername();
        if (!this.username.equals(ChatUtil.stripTextFormat(this.username))) {
            this.disconnect("Invalid username!");
        } else {
            PublicKey var2 = this.server.getKeyPair().getPublic();
            if (var1.getProtocol() != 51) {
                if (var1.getProtocol() > 51) {
                    this.disconnect("Outdated server!");
                } else {
                    this.disconnect("Outdated client!");
                }
            } else {
                this.field_2890 = this.server.isOnlineMode() ? Long.toString(RANDOM.nextLong(), 16) : "-";
                this.nonce = new byte[4];
                RANDOM.nextBytes(this.nonce);
                this.connection.send(new LoginHelloS2CPacket(this.field_2890, var2, this.nonce));
            }
        }
    }

    @Override
    public void onKey(LoginKeyC2SPacket var1) {
        PrivateKey var2 = this.server.getKeyPair().getPrivate();
        this.field_2891 = var1.method_1935(var2);
        if (!Arrays.equals(this.nonce, var1.decryptNonce(var2))) {
            this.disconnect("Invalid client reply");
        }

        this.connection.send(new LoginKeyC2SPacket());
    }

    @Override
    public void onClientStatus(ClientStatusC2SPacket var1) {
        if (var1.mode == 0) {
            if (this.field_5304) {
                this.disconnect("Duplicate login");
                return;
            }

            this.field_5304 = true;
            if (this.server.isOnlineMode()) {
                new class_802(this).start();
            } else {
                this.field_2889 = true;
            }
        }
    }

    @Override
    public void onGameJoin(GameJoinS2CPacket var1) {
    }

    public void method_2194() {
        String var1 = this.server.getPlayerManager().checkCanJoin(this.connection.getAddress(), this.username);
        if (var1 != null) {
            this.disconnect(var1);
        } else {
            ServerPlayerEntity var2 = this.server.getPlayerManager().createPlayer(this.username);
            if (var2 != null) {
                this.server.getPlayerManager().onPlayerConnect(this.connection, var2);
            }
        }

        this.field_2883 = true;
    }

    @Override
    public void onDisconnected(String var1, Object[] var2) {
        LOGGER.info(this.getUsernameAndAddress() + " lost connection");
        this.field_2883 = true;
    }

    @Override
    public void handleEmptyS2CPacket(EmptyS2CPacket var1) {
        try {
            PlayerManager var2 = this.server.getPlayerManager();
            String var3 = null;
            if (var1.field_5274 == 1) {
                for (Object var6 : Arrays.asList(
                    1, 51, this.server.getVersion(), this.server.getServerMotd(), var2.getCurrentPlayerCount(), var2.getMaxPlayerCount()
                )) {
                    if (var3 == null) {
                        var3 = "§";
                    } else {
                        var3 = var3 + "\u0000";
                    }

                    var3 = var3 + var6.toString().replaceAll("\u0000", "");
                }
            } else {
                var3 = this.server.getServerMotd() + "§" + var2.getCurrentPlayerCount() + "§" + var2.getMaxPlayerCount();
            }

            InetAddress var9 = null;
            if (this.connection.getSocket() != null) {
                var9 = this.connection.getSocket().getInetAddress();
            }

            this.connection.send(new DisconnectS2CPacket(var3));
            this.connection.scheduleDisconnect();
            if (var9 != null && this.server.getLAN() instanceof class_774) {
                ((class_774)this.server.getLAN()).method_2071(var9);
            }

            this.field_2883 = true;
        } catch (Exception var7) {
            var7.printStackTrace();
        }
    }

    @Override
    public void onPacketError(Packet var1) {
        this.disconnect("Protocol error");
    }

    /**
     * Returns a string in the format of {@code {@link PendingConnection#username} [{@link OutboundConnection#getAddress}]}
     */
    public String getUsernameAndAddress() {
        return this.username != null ? this.username + " [" + this.connection.getAddress().toString() + "]" : this.connection.getAddress().toString();
    }

    @Override
    public boolean method_1846() {
        return true;
    }
}

