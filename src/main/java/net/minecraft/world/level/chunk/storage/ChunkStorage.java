package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class ChunkStorage implements AutoCloseable {
    public static final int LAST_MONOLYTH_STRUCTURE_DATA_VERSION = 1493;
    private final IOWorker worker;
    protected final DataFixer fixerUpper;
    @Nullable
    private volatile LegacyStructureDataHandler legacyStructureHandler;

    public ChunkStorage(Path regionFolder, DataFixer fixerUpper, boolean sync) {
        this.fixerUpper = fixerUpper;
        this.worker = new IOWorker(regionFolder, sync, "chunk");
    }

    public boolean isOldChunkAround(ChunkPos chunkPos, int i) {
        return this.worker.isOldChunkAround(chunkPos, i);
    }

    public CompoundTag upgradeChunkTag(
        ResourceKey<Level> levelKey,
        Supplier<DimensionDataStorage> storage,
        CompoundTag chunkData,
        Optional<ResourceKey<Codec<? extends ChunkGenerator>>> chunkGeneratorKey
    ) {
        int i = getVersion(chunkData);
        if (i < 1493) {
            chunkData = NbtUtils.update(this.fixerUpper, DataFixTypes.CHUNK, chunkData, i, 1493);
            if (chunkData.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                LegacyStructureDataHandler legacyStructureDataHandler = this.getLegacyStructureHandler(levelKey, storage);
                chunkData = legacyStructureDataHandler.updateFromLegacy(chunkData);
            }
        }

        injectDatafixingContext(chunkData, levelKey, chunkGeneratorKey);
        chunkData = NbtUtils.update(this.fixerUpper, DataFixTypes.CHUNK, chunkData, Math.max(1493, i));
        if (i < SharedConstants.getCurrentVersion().getWorldVersion()) {
            chunkData.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        }

        chunkData.remove("__context");
        return chunkData;
    }

    private LegacyStructureDataHandler getLegacyStructureHandler(ResourceKey<Level> resourceKey, Supplier<DimensionDataStorage> supplier) {
        LegacyStructureDataHandler legacyStructureDataHandler = this.legacyStructureHandler;
        if (legacyStructureDataHandler == null) {
            synchronized (this) {
                legacyStructureDataHandler = this.legacyStructureHandler;
                if (legacyStructureDataHandler == null) {
                    this.legacyStructureHandler = legacyStructureDataHandler = LegacyStructureDataHandler.getLegacyStructureHandler(resourceKey, supplier.get());
                }
            }
        }

        return legacyStructureDataHandler;
    }

    public static void injectDatafixingContext(
        CompoundTag chunkData, ResourceKey<Level> levelKey, Optional<ResourceKey<Codec<? extends ChunkGenerator>>> chunkGeneratorKey
    ) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("dimension", levelKey.location().toString());
        chunkGeneratorKey.ifPresent(generator -> compoundTag.putString("generator", generator.location().toString()));
        chunkData.put("__context", compoundTag);
    }

    public static int getVersion(CompoundTag chunkData) {
        return chunkData.contains("DataVersion", 99) ? chunkData.getInt("DataVersion") : -1;
    }

    public CompletableFuture<Optional<CompoundTag>> read(ChunkPos chunkPos) {
        return this.worker.loadAsync(chunkPos);
    }

    public void write(ChunkPos chunkPos, CompoundTag chunkData) {
        this.worker.store(chunkPos, chunkData);
        if (this.legacyStructureHandler != null) {
            this.legacyStructureHandler.removeIndex(chunkPos.toLong());
        }
    }

    public void flushWorker() {
        this.worker.synchronize(true).join();
    }

    @Override
    public void close() throws IOException {
        this.worker.close();
    }

    public ChunkScanAccess chunkScanner() {
        return this.worker;
    }
}

