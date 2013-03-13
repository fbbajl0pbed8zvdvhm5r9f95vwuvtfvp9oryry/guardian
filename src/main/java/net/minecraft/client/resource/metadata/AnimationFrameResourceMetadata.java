package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnimationFrameResourceMetadata {
    private int index;
    private int field_5939;
    private int field_5940;
    private int time;

    public AnimationFrameResourceMetadata(int var1, int var2, int var3, int var4) {
        this.index = var1;
        this.field_5939 = var2;
        this.field_5940 = var3;
        this.time = var4;
    }

    public AnimationFrameResourceMetadata method_5138(AnimationFrameResourceMetadata var1) {
        int var2 = this.index;
        int var3 = this.field_5939;
        int var4 = this.index + this.field_5940;
        int var5 = this.field_5939 + this.time;
        int var6 = var1.getIndex();
        int var7 = var1.method_5139();
        int var8 = var6 + var1.method_5140();
        int var9 = var7 + var1.getTime();
        this.index = Math.max(var2, var6);
        this.field_5939 = Math.max(var3, var7);
        this.field_5940 = Math.max(0, Math.min(var4, var8) - this.index);
        this.time = Math.max(0, Math.min(var5, var9) - this.field_5939);
        return this;
    }

    public int getIndex() {
        return this.index;
    }

    public int method_5139() {
        return this.field_5939;
    }

    public int method_5140() {
        return this.field_5940;
    }

    public int getTime() {
        return this.time;
    }
}

