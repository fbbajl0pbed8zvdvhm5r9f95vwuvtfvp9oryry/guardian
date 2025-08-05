package net.minecraft.server.network;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.CollisionView;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.chunk.WorldChunk;

public class SpawnLocating {
    private static final EntityDimensions PLAYER_DIMENSIONS = EntityType.PLAYER.getDimensions();
    private static final int field_61085 = 1024;
    private final ServerWorld world;
    private final BlockPos spawnPos;
    private final int spawnRadius;
    private final int field_61089;
    private final int field_61090;
    private final int field_61091;
    private int field_61092;
    private final CompletableFuture<Vec3d> field_61093 = new CompletableFuture<>();

    private SpawnLocating(ServerWorld world, BlockPos spawnPos, int spawnRadius) {
        this.world = world;
        this.spawnPos = spawnPos;
        this.spawnRadius = spawnRadius;
        long l = spawnRadius * 2L + 1L;
        this.field_61089 = (int)Math.min(1024L, l * l);
        this.field_61090 = method_72256(this.field_61089);
        this.field_61091 = Random.create().nextInt(this.field_61089);
    }

    public static CompletableFuture<Vec3d> locateSpawnPos(ServerWorld world, BlockPos spawnPos) {
        if (world.getDimension().hasSkyLight() && world.getServer().getSaveProperties().getGameMode() != GameMode.ADVENTURE) {
            int i = Math.max(0, world.getGameRules().getInt(GameRules.SPAWN_RADIUS));
            int j = MathHelper.floor(world.getWorldBorder().getDistanceInsideBorder(spawnPos.getX(), spawnPos.getZ()));
            if (j < i) {
                i = j;
            }

            if (j <= 1) {
                i = 1;
            }

            SpawnLocating spawnLocating = new SpawnLocating(world, spawnPos, i);
            spawnLocating.method_72255();
            return spawnLocating.field_61093;
        } else {
            return CompletableFuture.completedFuture(method_72260(world, spawnPos));
        }
    }

    private void method_72255() {
        int i = this.field_61092++;
        if (i < this.field_61089) {
            int j = (this.field_61091 + this.field_61090 * i) % this.field_61089;
            int k = j % (this.spawnRadius * 2 + 1);
            int l = j / (this.spawnRadius * 2 + 1);
            int m = this.spawnPos.getX() + k - this.spawnRadius;
            int n = this.spawnPos.getZ() + l - this.spawnRadius;
            this.method_72258(m, n, i, () -> {
                BlockPos blockPos = findOverworldSpawn(this.world, m, n);
                return blockPos != null && method_72265(this.world, blockPos) ? Optional.of(Vec3d.ofBottomCenter(blockPos)) : Optional.empty();
            });
        } else {
            this.method_72258(this.spawnPos.getX(), this.spawnPos.getZ(), i, () -> Optional.of(method_72260(this.world, this.spawnPos)));
        }
    }

    private static Vec3d method_72260(CollisionView collisionView, BlockPos blockPos) {
        BlockPos.Mutable mutable = blockPos.mutableCopy();

        while (!method_72265(collisionView, mutable) && mutable.getY() < collisionView.getTopYInclusive()) {
            mutable.move(Direction.UP);
        }

        mutable.move(Direction.DOWN);

        while (method_72265(collisionView, mutable) && mutable.getY() > collisionView.getBottomY()) {
            mutable.move(Direction.DOWN);
        }

        mutable.move(Direction.UP);
        return Vec3d.ofBottomCenter(mutable);
    }

    private static boolean method_72265(CollisionView collisionView, BlockPos blockPos) {
        return collisionView.isSpaceEmpty(null, PLAYER_DIMENSIONS.getBoxAt(blockPos.toBottomCenterPos()), true);
    }

    private static int method_72256(int i) {
        return i <= 16 ? i - 1 : 17;
    }

    private void method_72258(int i, int j, int k, Supplier<Optional<Vec3d>> supplier) {
        if (!this.field_61093.isDone()) {
            int l = ChunkSectionPos.getSectionCoord(i);
            int m = ChunkSectionPos.getSectionCoord(j);
            this.world.getChunkManager().addChunkLoadingTicket(ChunkTicketType.SPAWN_SEARCH, new ChunkPos(l, m), 0).whenCompleteAsync((object, throwable) -> {
                if (throwable == null) {
                    try {
                        Optional<Vec3d> optional = supplier.get();
                        if (optional.isPresent()) {
                            this.field_61093.complete(optional.get());
                        } else {
                            this.method_72255();
                        }
                    } catch (Exception exception) {
                        throwable = exception;
                    }
                }

                if (throwable != null) {
                    CrashReport crashReport = CrashReport.create(throwable, "Searching for spawn");
                    CrashReportSection crashReportSection = crashReport.addElement("Spawn Lookup");
                    crashReportSection.add("Origin", this.spawnPos::toString);
                    crashReportSection.add("Radius", () -> Integer.toString(this.spawnRadius));
                    crashReportSection.add("Candidate", () -> "[" + i + "," + j + "]");
                    crashReportSection.add("Progress", () -> k + " out of " + this.field_61089);
                    this.field_61093.completeExceptionally(new CrashException(crashReport));
                }
            }, this.world.getServer());
        }
    }

    @Nullable
    protected static BlockPos findOverworldSpawn(ServerWorld world, int x, int z) {
        boolean bl = world.getDimension().hasCeiling();
        WorldChunk worldChunk = world.getChunk(ChunkSectionPos.getSectionCoord(x), ChunkSectionPos.getSectionCoord(z));
        int i = bl
            ? world.getChunkManager().getChunkGenerator().getSpawnHeight(world)
            : worldChunk.sampleHeightmap(Heightmap.Type.MOTION_BLOCKING, x & 15, z & 15);
        if (i < world.getBottomY()) {
            return null;
        }

        int j = worldChunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE, x & 15, z & 15);
        if (j <= i && j > worldChunk.sampleHeightmap(Heightmap.Type.OCEAN_FLOOR, x & 15, z & 15)) {
            return null;
        }

        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = i + 1; k >= world.getBottomY(); k--) {
            mutable.set(x, k, z);
            BlockState blockState = world.getBlockState(mutable);
            if (!blockState.getFluidState().isEmpty()) {
                break;
            }

            if (Block.isFaceFullSquare(blockState.getCollisionShape(world, mutable), Direction.UP)) {
                return mutable.up().toImmutable();
            }
        }

        return null;
    }

    @Nullable
    public static BlockPos findServerSpawnPoint(ServerWorld world, ChunkPos chunkPos) {
        if (SharedConstants.isOutsideGenerationArea(chunkPos)) {
            return null;
        }

        for (int i = chunkPos.getStartX(); i <= chunkPos.getEndX(); i++) {
            for (int j = chunkPos.getStartZ(); j <= chunkPos.getEndZ(); j++) {
                BlockPos blockPos = findOverworldSpawn(world, i, j);
                if (blockPos != null) {
                    return blockPos;
                }
            }
        }

        return null;
    }
}

