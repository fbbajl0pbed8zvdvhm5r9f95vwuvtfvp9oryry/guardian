package net.minecraft.world.storage;

import java.io.File;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.chunk.storage.RegionIo;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;

public class AnvilWorldStorage extends AlphaWorldStorage {
    public AnvilWorldStorage(File file, String string, @Nullable MinecraftServer minecraftServer, DataFixerUpper dataFixerUpper) {
        super(file, string, minecraftServer, dataFixerUpper);
    }

    @Override
    public ChunkStorage getChunkStorage(Dimension dimension) {
        File file = this.getDirectory();
        if (dimension instanceof NetherDimension) {
            File file2 = new File(file, "DIM-1");
            file2.mkdirs();
            return new AnvilChunkStorage(file2, this.datafixer);
        } else if (dimension instanceof TheEndDimension) {
            File file3 = new File(file, "DIM1");
            file3.mkdirs();
            return new AnvilChunkStorage(file3, this.datafixer);
        } else {
            return new AnvilChunkStorage(file, this.datafixer);
        }
    }

    @Override
    public void saveData(WorldData worldData, @Nullable NbtCompound nbtCompound) {
        worldData.setVersion(19133);
        super.saveData(worldData, nbtCompound);
    }

    @Override
    public void forceSave() {
        try {
            ChunkIo.getInstance().waitUntilFinished();
        } catch (InterruptedException interruptedException) {
            interruptedException.printStackTrace();
        }

        RegionIo.flush();
    }
}

