package net.minecraft.server.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import java.math.BigInteger;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.security.PrivateKey;
import java.util.Arrays;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import javax.annotation.Nullable;
import javax.crypto.SecretKey;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.network.Connection;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.packet.c2s.login.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.login.KeyC2SPacket;
import net.minecraft.network.packet.s2c.login.CompressionThresholdS2CPacket;
import net.minecraft.network.packet.s2c.login.HelloS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginFailS2CPacket;
import net.minecraft.network.packet.s2c.login.LoginSuccessS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Tickable;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerLoginNetworkHandler implements ServerLoginPacketHandler, Tickable {
    private static final AtomicInteger authenticatorThreadId = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private final byte[] nonce = new byte[4];
    private final MinecraftServer server;
    public final Connection connection;
    private ServerLoginNetworkHandler.Stage stage = ServerLoginNetworkHandler.Stage.HELLO;
    private int ticks;
    private GameProfile profile;
    private final String key = "";
    private SecretKey secretKey;
    private ServerPlayerEntity player;

    public ServerLoginNetworkHandler(MinecraftServer minecraftServer, Connection connection) {
        this.server = minecraftServer;
        this.connection = connection;
        RANDOM.nextBytes(this.nonce);
    }

    @Override
    public void tick() {
        if (this.stage == ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT) {
            this.acceptLogin();
        } else if (this.stage == ServerLoginNetworkHandler.Stage.DELAY_ACCEPT) {
            ServerPlayerEntity serverPlayerEntity = this.server.getPlayerManager().get(this.profile.getId());
            if (serverPlayerEntity == null) {
                this.stage = ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT;
                this.server.getPlayerManager().onLogin(this.connection, this.player);
                this.player = null;
            }
        }

        if (this.ticks++ == 600) {
            this.disconnect(new TranslatableText("multiplayer.disconnect.slow_login"));
        }
    }

    public void disconnect(Text text) {
        try {
            LOGGER.info("Disconnecting {}: {}", this.getConnectionInfo(), text.getString());
            this.connection.send(new LoginFailS2CPacket(text));
            this.connection.disconnect(text);
        } catch (Exception exception) {
            LOGGER.error("Error whilst disconnecting player", exception);
        }
    }

    public void acceptLogin() {
        if (!this.profile.isComplete()) {
            this.profile = this.createFakeProfile(this.profile);
        }

        Text text = this.server.getPlayerManager().canLogin(this.connection.getAddress(), this.profile);
        if (text != null) {
            this.disconnect(text);
        } else {
            this.stage = ServerLoginNetworkHandler.Stage.ACCEPTED;
            if (this.server.getNetworkCompressionThreshold() >= 0 && !this.connection.isLocal()) {
                this.connection
                    .send(
                        new CompressionThresholdS2CPacket(this.server.getNetworkCompressionThreshold()),
                        new ChannelFutureListener() {
                            public void operationComplete(ChannelFuture channelFuture) throws Exception {
                                ServerLoginNetworkHandler.this.connection
                                    .setCompressionThreshold(ServerLoginNetworkHandler.this.server.getNetworkCompressionThreshold());
                            }
                        }
                    );
            }

            this.connection.send(new LoginSuccessS2CPacket(this.profile));
            ServerPlayerEntity serverPlayerEntity = this.server.getPlayerManager().get(this.profile.getId());
            if (serverPlayerEntity != null) {
                this.stage = ServerLoginNetworkHandler.Stage.DELAY_ACCEPT;
                this.player = this.server.getPlayerManager().createForLogin(this.profile);
            } else {
                this.server.getPlayerManager().onLogin(this.connection, this.server.getPlayerManager().createForLogin(this.profile));
            }
        }
    }

    @Override
    public void onDisconnect(Text text) {
        LOGGER.info("{} lost connection: {}", this.getConnectionInfo(), text.getString());
    }

    public String getConnectionInfo() {
        return this.profile != null ? this.profile + " (" + this.connection.getAddress() + ")" : String.valueOf(this.connection.getAddress());
    }

    @Override
    public void handleHello(HelloC2SPacket helloC2SPacket) {
        Validate.validState(this.stage == ServerLoginNetworkHandler.Stage.HELLO, "Unexpected hello packet");
        this.profile = helloC2SPacket.getProfile();
        if (this.server.isOnlineMode() && !this.connection.isLocal()) {
            this.stage = ServerLoginNetworkHandler.Stage.KEY;
            this.connection.send(new HelloS2CPacket("", this.server.getKeyPair().getPublic(), this.nonce));
        } else {
            this.stage = ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT;
        }
    }

    @Override
    public void handleKey(KeyC2SPacket keyC2SPacket) {
        Validate.validState(this.stage == ServerLoginNetworkHandler.Stage.KEY, "Unexpected key packet");
        PrivateKey privateKey = this.server.getKeyPair().getPrivate();
        if (!Arrays.equals(this.nonce, keyC2SPacket.getNonce(privateKey))) {
            throw new IllegalStateException("Invalid nonce!");
        }

        this.secretKey = keyC2SPacket.getSecretKey(privateKey);
        this.stage = ServerLoginNetworkHandler.Stage.AUTHENTICATING;
        this.connection.setupEncryption(this.secretKey);
        Thread thread = new Thread("User Authenticator #" + authenticatorThreadId.incrementAndGet()) {
            @Override
            public void run() {
                GameProfile gameProfile = ServerLoginNetworkHandler.this.profile;

                try {
                    String string = new BigInteger(
                            EncryptionUtils.digest("", ServerLoginNetworkHandler.this.server.getKeyPair().getPublic(), ServerLoginNetworkHandler.this.secretKey)
                        )
                        .toString(16);
                    ServerLoginNetworkHandler.this.profile = ServerLoginNetworkHandler.this.server
                        .getSessionService()
                        .hasJoinedServer(new GameProfile(null, gameProfile.getName()), string, this.getAddress());
                    if (ServerLoginNetworkHandler.this.profile != null) {
                        ServerLoginNetworkHandler.LOGGER
                            .info("UUID of player {} is {}", ServerLoginNetworkHandler.this.profile.getName(), ServerLoginNetworkHandler.this.profile.getId());
                        ServerLoginNetworkHandler.this.stage = ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT;
                    } else if (ServerLoginNetworkHandler.this.server.isSingleplayer()) {
                        ServerLoginNetworkHandler.LOGGER.warn("Failed to verify username but will let them in anyway!");
                        ServerLoginNetworkHandler.this.profile = ServerLoginNetworkHandler.this.createFakeProfile(gameProfile);
                        ServerLoginNetworkHandler.this.stage = ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT;
                    } else {
                        ServerLoginNetworkHandler.this.disconnect(new TranslatableText("multiplayer.disconnect.unverified_username"));
                        ServerLoginNetworkHandler.LOGGER.error("Username '{}' tried to join with an invalid session", gameProfile.getName());
                    }
                } catch (AuthenticationUnavailableException authenticationUnavailableException) {
                    if (ServerLoginNetworkHandler.this.server.isSingleplayer()) {
                        ServerLoginNetworkHandler.LOGGER.warn("Authentication servers are down but will let them in anyway!");
                        ServerLoginNetworkHandler.this.profile = ServerLoginNetworkHandler.this.createFakeProfile(gameProfile);
                        ServerLoginNetworkHandler.this.stage = ServerLoginNetworkHandler.Stage.READY_TO_ACCEPT;
                    } else {
                        ServerLoginNetworkHandler.this.disconnect(new TranslatableText("multiplayer.disconnect.authservers_down"));
                        ServerLoginNetworkHandler.LOGGER.error("Couldn't verify username because servers are unavailable");
                    }
                }
            }

            @Nullable
            private InetAddress getAddress() {
                SocketAddress socketAddress = ServerLoginNetworkHandler.this.connection.getAddress();
                return ServerLoginNetworkHandler.this.server.shouldPreventProxyConnections() && socketAddress instanceof InetSocketAddress
                    ? ((InetSocketAddress)socketAddress).getAddress()
                    : null;
            }
        };
        thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
        thread.start();
    }

    @Override
    public void handleCustomPayload(CustomPayloadC2SPacket customPayloadC2SPacket) {
        this.disconnect(new TranslatableText("multiplayer.disconnect.unexpected_query_response"));
    }

    protected GameProfile createFakeProfile(GameProfile gameProfile) {
        UUID uUID = PlayerEntity.getUuidForOffline(gameProfile.getName());
        return new GameProfile(uUID, gameProfile.getName());
    }

    enum Stage {
        HELLO,
        KEY,
        AUTHENTICATING,
        NEGOTIATING,
        READY_TO_ACCEPT,
        DELAY_ACCEPT,
        ACCEPTED;
    }
}

