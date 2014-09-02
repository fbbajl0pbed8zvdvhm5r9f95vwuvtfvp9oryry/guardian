package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;

@Environment(EnvType.CLIENT)
public class class_2394 {
    private final int[] field_10658;
    private final int field_22408;
    private final int field_22409;
    private final VertexFormat field_10659;

    public class_2394(BufferBuilder var1, int[] var2, int var3, int var4, VertexFormat var5) {
        this.field_10657 = var1;
        this.field_10658 = var2;
        this.field_22408 = var3;
        this.field_22409 = var4;
        this.field_10659 = var5;
    }

    public int[] method_9760() {
        return this.field_10658;
    }

    public int method_21825() {
        return this.field_22408;
    }

    public int method_9761() {
        return this.field_22409;
    }

    public VertexFormat method_9762() {
        return this.field_10659;
    }
}

