package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;
import net.minecraft.util.math.ChunkPos;

class StructureFeature__9961123 implements Callable<String> {
    StructureFeature__9961123(StructureFeature var1, int var2, int var3) {
        this.feature = var1;
        this.x = var2;
        this.z = var3;
    }

    public String call() {
        return String.valueOf(ChunkPos.toLong(this.x, this.z));
    }
}

