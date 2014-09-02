package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.structure.StructureFeature;
import net.minecraft.util.math.ChunkPos;

class class_4697 implements Callable {
    class_4697(StructureFeature var1, int var2, int var3) {
        this.field_4969 = var1;
        this.field_4967 = var2;
        this.field_4968 = var3;
    }

    public String call() {
        return String.valueOf(ChunkPos.getIdFromCoords(this.field_4967, this.field_4968));
    }
}

