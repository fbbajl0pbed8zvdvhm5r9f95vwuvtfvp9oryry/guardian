package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;

class StructureTypeProvider implements Callable {
    StructureTypeProvider(StructureFeature var1) {
        this.structureFeature = var1;
    }

    public String call() {
        return this.structureFeature.getClass().getCanonicalName();
    }
}

