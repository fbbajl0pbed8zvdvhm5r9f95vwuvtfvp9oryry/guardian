package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;

class IsFeatureChunkProvider implements Callable {
    IsFeatureChunkProvider(StructureFeature var1, int var2, int var3) {
        this.structureFeature = var1;
        this.x = var2;
        this.z = var3;
    }

    public String call() {
        return this.structureFeature.shouldStartAt(this.x, this.z) ? "True" : "False";
    }
}

