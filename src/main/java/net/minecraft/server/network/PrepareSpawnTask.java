package net.minecraft.server.network;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.NbtReadView;
import net.minecraft.storage.ReadView;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkLoadProgress;
import net.minecraft.world.chunk.ChunkLoadingCounter;
import org.slf4j.Logger;

public class PrepareSpawnTask implements ServerPlayerConfigurationTask {
    static final Logger LOGGER = LogUtils.getLogger();
    public static final ServerPlayerConfigurationTask.Key KEY = new ServerPlayerConfigurationTask.Key("prepare_spawn");
    public static final int field_61129 = 3;
    final MinecraftServer server;
    final PlayerConfigEntry player;
    final ChunkLoadProgress field_61133;
    @Nullable
    private PrepareSpawnTask.Stage field_61134;

    public PrepareSpawnTask(MinecraftServer server, PlayerConfigEntry player) {
        this.server = server;
        this.player = player;
        this.field_61133 = server.method_73046();
    }

    @Override
    public void sendPacket(Consumer<Packet<?>> sender) {
        try (ErrorReporter.Logging logging = new ErrorReporter.Logging(LOGGER)) {
            Optional<ReadView> optional = this.server
                .getPlayerManager()
                .loadPlayerData(this.player)
                .map(nbt -> NbtReadView.create(logging, this.server.getRegistryManager(), nbt));
            ServerPlayerEntity.SavePos savePos = optional.<ServerPlayerEntity.SavePos>flatMap(view -> view.read(ServerPlayerEntity.SavePos.CODEC))
                .orElse(ServerPlayerEntity.SavePos.EMPTY);
            ServerWorld serverWorld = savePos.dimension().map(this.server::getWorld).orElse(this.server.getOverworld());
            CompletableFuture<Vec3d> completableFuture = savePos.position()
                .map(CompletableFuture::completedFuture)
                .orElseGet(() -> SpawnLocating.locateSpawnPos(serverWorld, serverWorld.getSpawnPos()));
            Vec2f vec2f = savePos.rotation().orElse(new Vec2f(serverWorld.getSpawnAngle(), 0.0F));
            this.field_61134 = new PrepareSpawnTask.LoadPlayerChunks(serverWorld, completableFuture, vec2f);
        }
    }

    @Override
    public boolean method_72292() {
        return switch (this.field_61134) {
            case null -> false;
            case PrepareSpawnTask.LoadPlayerChunks loadPlayerChunks -> {
                PrepareSpawnTask.PlayerSpawn playerSpawn = loadPlayerChunks.method_72301();
                if (playerSpawn != null) {
                    this.field_61134 = playerSpawn;
                    yield true;
                } else {
                    yield false;
                }
            }
            case PrepareSpawnTask.PlayerSpawn playerSpawn2 -> true;
            default -> throw new MatchException(null, null);
        };
    }

    public ServerPlayerEntity method_72296(ClientConnection connection, ConnectedClientData clientData) {
        if (this.field_61134 instanceof PrepareSpawnTask.PlayerSpawn playerSpawn) {
            return playerSpawn.method_72305(connection, clientData);
        } else {
            throw new IllegalStateException("Player spawn was not ready");
        }
    }

    public void method_72297() {
        if (this.field_61134 instanceof PrepareSpawnTask.PlayerSpawn playerSpawn) {
            playerSpawn.method_72302();
        }
    }

    public void method_72298() {
        if (this.field_61134 instanceof PrepareSpawnTask.LoadPlayerChunks loadPlayerChunks) {
            loadPlayerChunks.cancel();
        }

        this.field_61134 = null;
    }

    @Override
    public ServerPlayerConfigurationTask.Key getKey() {
        return KEY;
    }

    final class LoadPlayerChunks implements PrepareSpawnTask.Stage {
        private final ServerWorld world;
        private final CompletableFuture<Vec3d> spawnPos;
        private final Vec2f rotation;
        @Nullable
        private CompletableFuture<?> field_61139;
        private final ChunkLoadingCounter chunkCounter = new ChunkLoadingCounter();

        LoadPlayerChunks(final ServerWorld world, final CompletableFuture<Vec3d> spawnPos, final Vec2f rotation) {
            this.world = world;
            this.spawnPos = spawnPos;
            this.rotation = rotation;
        }

        public void cancel() {
            this.spawnPos.cancel(false);
        }

        @Nullable
        public PrepareSpawnTask.PlayerSpawn method_72301() {
            if (!this.spawnPos.isDone()) {
                return null;
            }

            Vec3d vec3d = this.spawnPos.join();
            if (this.field_61139 == null) {
                ChunkPos chunkPos = new ChunkPos(BlockPos.ofFloored(vec3d));
                this.chunkCounter
                    .load(this.world, () -> this.field_61139 = this.world.getChunkManager().method_72267(ChunkTicketType.PLAYER_SPAWN, chunkPos, 3));
                PrepareSpawnTask.this.field_61133.init(ChunkLoadProgress.Stage.LOAD_PLAYER_CHUNKS, this.chunkCounter.getTotalChunks());
                PrepareSpawnTask.this.field_61133.initSpawnPos(this.world.getRegistryKey(), chunkPos);
            }

            PrepareSpawnTask.this.field_61133
                .progress(ChunkLoadProgress.Stage.LOAD_PLAYER_CHUNKS, this.chunkCounter.getFullChunks(), this.chunkCounter.getTotalChunks());
            if (!this.field_61139.isDone()) {
                return null;
            }

            PrepareSpawnTask.this.field_61133.finish(ChunkLoadProgress.Stage.LOAD_PLAYER_CHUNKS);
            return PrepareSpawnTask.this.new PlayerSpawn(this.world, vec3d, this.rotation);
        }
    }

    final class PlayerSpawn implements PrepareSpawnTask.Stage {
        private final ServerWorld world;
        private final Vec3d field_61143;
        private final Vec2f field_61144;

        PlayerSpawn(final ServerWorld world, final Vec3d vec3d, final Vec2f vec2f) {
            this.world = world;
            this.field_61143 = vec3d;
            this.field_61144 = vec2f;
        }

        public void method_72302() {
            this.world.getChunkManager().addTicket(ChunkTicketType.PLAYER_SPAWN, new ChunkPos(BlockPos.ofFloored(this.field_61143)), 3);
        }

        public ServerPlayerEntity method_72305(ClientConnection connection, ConnectedClientData clientData) {
            ChunkPos chunkPos = new ChunkPos(BlockPos.ofFloored(this.field_61143));
            this.world.method_72270(chunkPos, 3);
            ServerPlayerEntity serverPlayerEntity = new ServerPlayerEntity(
                PrepareSpawnTask.this.server, this.world, clientData.gameProfile(), clientData.syncedOptions()
            );

            try (ErrorReporter.Logging logging = new ErrorReporter.Logging(serverPlayerEntity.getErrorReporterContext(), PrepareSpawnTask.LOGGER)) {
                Optional<ReadView> optional = PrepareSpawnTask.this.server
                    .getPlayerManager()
                    .loadPlayerData(PrepareSpawnTask.this.player)
                    .map(nbtCompound -> NbtReadView.create(logging, PrepareSpawnTask.this.server.getRegistryManager(), nbtCompound));
                optional.ifPresent(serverPlayerEntity::readData);
                serverPlayerEntity.refreshPositionAndAngles(this.field_61143, this.field_61144.x, this.field_61144.y);
                PrepareSpawnTask.this.server.getPlayerManager().onPlayerConnect(connection, serverPlayerEntity, clientData);
                optional.ifPresent(readView -> {
                    serverPlayerEntity.readEnderPearls(readView);
                    serverPlayerEntity.readRootVehicle(readView);
                });
                return serverPlayerEntity;
            }
        }
    }

    sealed interface Stage permits PrepareSpawnTask.LoadPlayerChunks, PrepareSpawnTask.PlayerSpawn {
    }
}

