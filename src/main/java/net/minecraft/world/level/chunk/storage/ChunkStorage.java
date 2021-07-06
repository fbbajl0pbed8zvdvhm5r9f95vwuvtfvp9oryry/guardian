package net.minecraft.world.level.chunk.storage;

import com.mojang.datafixers.DataFixer;
import java.io.File;
import java.io.IOException;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.LegacyStructureDataHandler;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class ChunkStorage implements AutoCloseable {
    private final IOWorker worker;
    protected final DataFixer fixerUpper;
    @Nullable
    private LegacyStructureDataHandler legacyStructureHandler;

    public ChunkStorage(File regionFolder, DataFixer fixerUpper, boolean sync) {
        this.fixerUpper = fixerUpper;
        this.worker = new IOWorker(regionFolder, sync, "chunk");
    }

    public CompoundTag upgradeChunkTag(ResourceKey<Level> levelKey, Supplier<DimensionDataStorage> storage, CompoundTag chunkData) {
        int i = getVersion(chunkData);
        int j = 1493;
        if (i < 1493) {
            chunkData = NbtUtils.update(this.fixerUpper, DataFixTypes.CHUNK, chunkData, i, 1493);
            if (chunkData.getCompound("Level").getBoolean("hasLegacyStructureData")) {
                if (this.legacyStructureHandler == null) {
                    this.legacyStructureHandler = LegacyStructureDataHandler.getLegacyStructureHandler(levelKey, storage.get());
                }

                chunkData = this.legacyStructureHandler.updateFromLegacy(chunkData);
            }
        }

        chunkData = NbtUtils.update(this.fixerUpper, DataFixTypes.CHUNK, chunkData, Math.max(1493, i));
        if (i < SharedConstants.getCurrentVersion().getWorldVersion()) {
            chunkData.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        }

        return chunkData;
    }

    public static int getVersion(CompoundTag chunkData) {
        return chunkData.contains("DataVersion", 99) ? chunkData.getInt("DataVersion") : -1;
    }

    @Nullable
    public CompoundTag read(ChunkPos chunkPos) throws IOException {
        return this.worker.load(chunkPos);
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
}

