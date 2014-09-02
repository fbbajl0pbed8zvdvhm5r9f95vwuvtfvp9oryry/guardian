package net.minecraft.world;

import java.io.File;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.FileIoThread;
import net.minecraft.world.chunk.ChunkStorage;
import net.minecraft.world.chunk.RegionIo;
import net.minecraft.world.chunk.ThreadedAnvilChunkStorage;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.TheNetherDimension;
import net.minecraft.world.level.LevelProperties;

public class AnvilWorldSaveHandler extends WorldSaveHandler {
    public AnvilWorldSaveHandler(File var1, String var2, boolean var3) {
        super(var1, var2, var3);
    }

    @Override
    public ChunkStorage getChunkWriter(Dimension var1) {
        File var2 = this.getWorldFolder();
        if (var1 instanceof TheNetherDimension) {
            File var4 = new File(var2, "DIM-1");
            var4.mkdirs();
            return new ThreadedAnvilChunkStorage(var4);
        } else if (var1 instanceof TheEndDimension) {
            File var3 = new File(var2, "DIM1");
            var3.mkdirs();
            return new ThreadedAnvilChunkStorage(var3);
        } else {
            return new ThreadedAnvilChunkStorage(var2);
        }
    }

    @Override
    public void saveWorld(LevelProperties var1, NbtCompound var2) {
        var1.setVersion(19133);
        super.saveWorld(var1, var2);
    }

    @Override
    public void clear() {
        try {
            FileIoThread.getInstance().waitUntilComplete();
        } catch (InterruptedException var2) {
            var2.printStackTrace();
        }

        RegionIo.clearRegionFormats();
    }
}

