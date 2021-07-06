package net.minecraft.client.multiplayer;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.BitSet;
import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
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
    static final Logger LOGGER = LogManager.getLogger();
    private final LevelChunk emptyChunk;
    private final LevelLightEngine lightEngine;
    volatile ClientChunkCache.Storage storage;
    final ClientLevel level;

    public ClientChunkCache(ClientLevel level, int viewDistance) {
        this.level = level;
        this.emptyChunk = new EmptyLevelChunk(level, new ChunkPos(0, 0));
        this.lightEngine = new LevelLightEngine(this, true, level.dimensionType().hasSkyLight());
        this.storage = new ClientChunkCache.Storage(calculateStorageRange(viewDistance));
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

    /**
     * Gets the chunk at the provided position, if it exists.
     * Note: This method <strong>can deadlock</strong> when called from within an existing chunk load, as it will be stuck waiting for the current chunk to load!
     * 
     * @param load If this should force a chunk load. When {@code false}, this will return null if the chunk is not loaded.
     */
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
        int i, int j, ChunkBiomeContainer chunkBiomeContainer, FriendlyByteBuf friendlyByteBuf, CompoundTag compoundTag, BitSet bitSet
    ) {
        if (!this.storage.inRange(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int k = this.storage.getIndex(i, j);
        LevelChunk levelChunk = this.storage.chunks.get(k);
        ChunkPos chunkPos = new ChunkPos(i, j);
        if (!isValidChunk(levelChunk, i, j)) {
            levelChunk = new LevelChunk(this.level, chunkPos, chunkBiomeContainer);
            levelChunk.replaceWithPacketData(chunkBiomeContainer, friendlyByteBuf, compoundTag, bitSet);
            this.storage.replace(k, levelChunk);
        } else {
            levelChunk.replaceWithPacketData(chunkBiomeContainer, friendlyByteBuf, compoundTag, bitSet);
        }

        LevelChunkSection[] levelChunkSections = levelChunk.getSections();
        LevelLightEngine levelLightEngine = this.getLightEngine();
        levelLightEngine.enableLightSources(chunkPos, true);

        for (int l = 0; l < levelChunkSections.length; l++) {
            LevelChunkSection levelChunkSection = levelChunkSections[l];
            int m = this.level.getSectionYFromSectionIndex(l);
            levelLightEngine.updateSectionStatus(SectionPos.of(i, m, j), LevelChunkSection.isEmpty(levelChunkSection));
        }

        this.level.onChunkLoaded(chunkPos);
        return levelChunk;
    }

    @Override
    public void tick(BooleanSupplier hasTimeLeft) {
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
        return this.storage.chunks.length() + ", " + this.getLoadedChunksCount();
    }

    @Override
    public int getLoadedChunksCount() {
        return this.storage.chunkCount;
    }

    @Override
    public void onLightUpdate(LightLayer type, SectionPos pos) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(pos.x(), pos.y(), pos.z());
    }

    @Environment(EnvType.CLIENT)
    final class Storage {
        final AtomicReferenceArray<LevelChunk> chunks;
        final int chunkRadius;
        private final int viewRange;
        volatile int viewCenterX;
        volatile int viewCenterZ;
        int chunkCount;

        Storage(int chunkRadius) {
            this.chunkRadius = chunkRadius;
            this.viewRange = chunkRadius * 2 + 1;
            this.chunks = new AtomicReferenceArray<>(this.viewRange * this.viewRange);
        }

        int getIndex(int x, int z) {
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

        boolean inRange(int x, int z) {
            return Math.abs(x - this.viewCenterX) <= this.chunkRadius && Math.abs(z - this.viewCenterZ) <= this.chunkRadius;
        }

        @Nullable
        protected LevelChunk getChunk(int chunkIndex) {
            return this.chunks.get(chunkIndex);
        }

        private void dumpChunks(String string) {
            try (FileOutputStream fileOutputStream = new FileOutputStream(new File(string))) {
                int i = ClientChunkCache.this.storage.chunkRadius;

                for (int j = this.viewCenterZ - i; j <= this.viewCenterZ + i; j++) {
                    for (int k = this.viewCenterX - i; k <= this.viewCenterX + i; k++) {
                        LevelChunk levelChunk = ClientChunkCache.this.storage.chunks.get(ClientChunkCache.this.storage.getIndex(k, j));
                        if (levelChunk != null) {
                            ChunkPos chunkPos = levelChunk.getPos();
                            fileOutputStream.write((chunkPos.x + "\t" + chunkPos.z + "\t" + levelChunk.isEmpty() + "\n").getBytes(StandardCharsets.UTF_8));
                        }
                    }
                }
            } catch (IOException iOException) {
                ClientChunkCache.LOGGER.error(iOException);
            }
        }
    }
}

