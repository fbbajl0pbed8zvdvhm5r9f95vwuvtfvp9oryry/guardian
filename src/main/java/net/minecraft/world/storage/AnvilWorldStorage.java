package net.minecraft.world.storage;

import java.io.File;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.chunk.storage.RegionIo;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;

public class AnvilWorldStorage extends AlphaWorldStorage {
    public AnvilWorldStorage(File var1, String var2, boolean var3) {
        super(var1, var2, var3);
    }

    @Override
    public ChunkStorage getChunkStorage(Dimension var1) {
        File var2 = this.getDirectory();
        if (var1 instanceof NetherDimension) {
            File var4 = new File(var2, "DIM-1");
            var4.mkdirs();
            return new AnvilChunkStorage(var4);
        } else if (var1 instanceof TheEndDimension) {
            File var3 = new File(var2, "DIM1");
            var3.mkdirs();
            return new AnvilChunkStorage(var3);
        } else {
            return new AnvilChunkStorage(var2);
        }
    }

    @Override
    public void saveData(WorldData var1, NbtCompound var2) {
        var1.setVersion(19133);
        super.saveData(var1, var2);
    }

    @Override
    public void forceSave() {
        try {
            ChunkIo.getInstance().waitUntilFinished();
        } catch (InterruptedException var2) {
            var2.printStackTrace();
        }

        RegionIo.flush();
    }
}

