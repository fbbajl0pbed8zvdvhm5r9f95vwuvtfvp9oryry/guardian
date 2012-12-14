package net.minecraft.util.crash.provider;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;
import net.minecraft.util.math.ChunkPos;

class ChunkPosHashProvider implements Callable {
    ChunkPosHashProvider(StructureFeature var1, int var2, int var3) {
        this.structureFeature = var1;
        this.x = var2;
        this.z = var3;
    }

    public String call() {
        return String.valueOf(ChunkPos.getIdFromCoords(this.x, this.z));
    }
}

