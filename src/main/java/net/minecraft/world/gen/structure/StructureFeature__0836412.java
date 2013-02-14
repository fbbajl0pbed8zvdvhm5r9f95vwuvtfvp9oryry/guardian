package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;

class StructureFeature__0836412 implements Callable<String> {
    StructureFeature__0836412(StructureFeature var1) {
        this.feature = var1;
    }

    public String call() {
        return this.feature.getClass().getCanonicalName();
    }
}

