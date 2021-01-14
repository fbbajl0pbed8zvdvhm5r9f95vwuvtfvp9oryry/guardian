package net.minecraft.client.multiplayer;

import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.chunk.ChunkBiomeContainer;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.lighting.LevelLightEngine;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LevelChunk emptyChunk;
    private final LevelLightEngine lightEngine;
    private volatile ClientChunkCache.Storage storage;
    private final ClientLevel level;

    public ClientChunkCache(ClientLevel clientLevel, int i) {
        this.level = clientLevel;
        this.emptyChunk = new EmptyLevelChunk(clientLevel, new ChunkPos(0, 0));
        this.lightEngine = new LevelLightEngine(this, true, clientLevel.dimensionType().hasSkyLight());
        this.storage = new ClientChunkCache.Storage(calculateStorageRange(i));
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.lightEngine;
    }

    private static boolean isValidChunk(@Nullable LevelChunk chunk, int x, int z) {
        if (chunk == null) {
            return false;
        }

        ChunkPos chunkPos = chunk.getPos();
        return chunkPos.x == x && chunkPos.z == z;
    }

    /**
     * Unload chunk from ChunkProviderClient's hashmap. Called in response to a Packet50PreChunk with its mode field set to false
     */
    public void drop(int x, int z) {
        if (this.storage.inRange(x, z)) {
            int i = this.storage.getIndex(x, z);
            LevelChunk levelChunk = this.storage.getChunk(i);
            if (isValidChunk(levelChunk, x, z)) {
                this.storage.replace(i, levelChunk, null);
            }
        }
    }

    @Nullable
    public LevelChunk getChunk(int chunkX, int chunkZ, ChunkStatus requiredStatus, boolean load) {
        if (this.storage.inRange(chunkX, chunkZ)) {
            LevelChunk levelChunk = this.storage.getChunk(this.storage.getIndex(chunkX, chunkZ));
            if (isValidChunk(levelChunk, chunkX, chunkZ)) {
                return levelChunk;
            }
        }

        return load ? this.emptyChunk : null;
    }

    @Override
    public BlockGetter getLevel() {
        return this.level;
    }

    @Nullable
    public LevelChunk replaceWithPacketData(
        int i, int j, @Nullable ChunkBiomeContainer chunkBiomeContainer, FriendlyByteBuf friendlyByteBuf, CompoundTag compoundTag, int k, boolean bl
    ) {
        if (!this.storage.inRange(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int l = this.storage.getIndex(i, j);
        LevelChunk levelChunk = this.storage.chunks.get(l);
        if (!bl && isValidChunk(levelChunk, i, j)) {
            levelChunk.replaceWithPacketData(chunkBiomeContainer, friendlyByteBuf, compoundTag, k);
        } else {
            if (chunkBiomeContainer == null) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            levelChunk = new LevelChunk(this.level, new ChunkPos(i, j), chunkBiomeContainer);
            levelChunk.replaceWithPacketData(chunkBiomeContainer, friendlyByteBuf, compoundTag, k);
            this.storage.replace(l, levelChunk);
        }

        LevelChunkSection[] levelChunkSections = levelChunk.getSections();
        LevelLightEngine levelLightEngine = this.getLightEngine();
        levelLightEngine.enableLightSources(new ChunkPos(i, j), true);

        for (int m = 0; m < levelChunkSections.length; m++) {
            LevelChunkSection levelChunkSection = levelChunkSections[m];
            levelLightEngine.updateSectionStatus(SectionPos.of(i, m, j), LevelChunkSection.isEmpty(levelChunkSection));
        }

        this.level.onChunkLoaded(i, j);
        return levelChunk;
    }

    public void tick(BooleanSupplier booleanSupplier) {
    }

    public void updateViewCenter(int x, int z) {
        this.storage.viewCenterX = x;
        this.storage.viewCenterZ = z;
    }

    public void updateViewRadius(int viewDistance) {
        int i = this.storage.chunkRadius;
        int j = calculateStorageRange(viewDistance);
        if (i != j) {
            ClientChunkCache.Storage storage = new ClientChunkCache.Storage(j);
            storage.viewCenterX = this.storage.viewCenterX;
            storage.viewCenterZ = this.storage.viewCenterZ;

            for (int k = 0; k < this.storage.chunks.length(); k++) {
                LevelChunk levelChunk = this.storage.chunks.get(k);
                if (levelChunk != null) {
                    ChunkPos chunkPos = levelChunk.getPos();
                    if (storage.inRange(chunkPos.x, chunkPos.z)) {
                        storage.replace(storage.getIndex(chunkPos.x, chunkPos.z), levelChunk);
                    }
                }
            }

            this.storage = storage;
        }
    }

    private static int calculateStorageRange(int viewDistance) {
        return Math.max(2, viewDistance) + 3;
    }

    /**
     * Converts the instance data to a readable string.
     */
    @Override
    public String gatherStats() {
        return "Client Chunk Cache: " + this.storage.chunks.length() + ", " + this.getLoadedChunksCount();
    }

    public int getLoadedChunksCount() {
        return this.storage.chunkCount;
    }

    @Override
    public void onLightUpdate(LightLayer type, SectionPos pos) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(pos.x(), pos.y(), pos.z());
    }

    @Override
    public boolean isTickingChunk(BlockPos blockPos) {
        return this.hasChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    @Override
    public boolean isEntityTickingChunk(ChunkPos chunkPos) {
        return this.hasChunk(chunkPos.x, chunkPos.z);
    }

    @Override
    public boolean isEntityTickingChunk(Entity entity) {
        return this.hasChunk(Mth.floor(entity.getX()) >> 4, Mth.floor(entity.getZ()) >> 4);
    }

    @Environment(EnvType.CLIENT)
    final class Storage {
        private final AtomicReferenceArray<LevelChunk> chunks;
        private final int chunkRadius;
        private final int viewRange;
        private volatile int viewCenterX;
        private volatile int viewCenterZ;
        private int chunkCount;

        private Storage(int i) {
            this.chunkRadius = i;
            this.viewRange = i * 2 + 1;
            this.chunks = new AtomicReferenceArray<>(this.viewRange * this.viewRange);
        }

        private int getIndex(int x, int z) {
            return Math.floorMod(z, this.viewRange) * this.viewRange + Math.floorMod(x, this.viewRange);
        }

        protected void replace(int chunkIndex, @Nullable LevelChunk chunk) {
            LevelChunk levelChunk = this.chunks.getAndSet(chunkIndex, chunk);
            if (levelChunk != null) {
                this.chunkCount--;
                ClientChunkCache.this.level.unload(levelChunk);
            }

            if (chunk != null) {
                this.chunkCount++;
            }
        }

        protected LevelChunk replace(int chunkIndex, LevelChunk chunk, @Nullable LevelChunk replaceWith) {
            if (this.chunks.compareAndSet(chunkIndex, chunk, replaceWith) && replaceWith == null) {
                this.chunkCount--;
            }

            ClientChunkCache.this.level.unload(chunk);
            return chunk;
        }

        private boolean inRange(int x, int z) {
            return Math.abs(x - this.viewCenterX) <= this.chunkRadius && Math.abs(z - this.viewCenterZ) <= this.chunkRadius;
        }

        @Nullable
        protected LevelChunk getChunk(int chunkIndex) {
            return this.chunks.get(chunkIndex);
        }
    }
}

