package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;

@Environment(EnvType.CLIENT)
public class class_2394 {
    private final int[] field_10658;
    private final VertexFormat field_10659;

    public class_2394(BufferBuilder var1, int[] var2, VertexFormat var3) {
        this.field_10657 = var1;
        this.field_10658 = var2;
        this.field_10659 = var3;
    }

    public int[] method_9760() {
        return this.field_10658;
    }

    public int method_9761() {
        return this.field_10658.length / this.field_10659.getVertexSizeInteger();
    }

    public VertexFormat method_9762() {
        return this.field_10659;
    }
}

