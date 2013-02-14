package net.minecraft.world.gen.structure;

import java.util.concurrent.Callable;

class StructureFeature__15661572 implements Callable<String> {
    StructureFeature__15661572(StructureFeature var1) {
        this.feature = var1;
    }

    public String call() {
        return this.feature.getClass().getCanonicalName();
    }
}

