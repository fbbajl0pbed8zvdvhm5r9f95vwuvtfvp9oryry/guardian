package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;

class StructureFeature__61251464 implements Callable<String> {
    StructureFeature__61251464(StructureFeature var1, int var2, int var3) {
        this.feature = var1;
        this.x = var2;
        this.z = var3;
    }

    public String call() {
        return this.feature.isFeatureChunk(this.x, this.z) ? "True" : "False";
    }
}

