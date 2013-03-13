package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class class_1556 implements Texture {
    private final Texture field_6095;
    private final boolean field_6096;
    private final boolean field_6097;

    public class_1556(Texture var1, boolean var2, boolean var3) {
        this.field_6095 = var1;
        this.field_6096 = var2;
        this.field_6097 = var3;
    }

    @Override
    public int getWidth() {
        return this.field_6095.getWidth();
    }

    @Override
    public int getHeight() {
        return this.field_6095.getHeight();
    }

    @Override
    public float getMinU() {
        return this.field_6096 ? this.field_6095.getMaxU() : this.field_6095.getMinU();
    }

    @Override
    public float getMaxU() {
        return this.field_6096 ? this.field_6095.getMinU() : this.field_6095.getMaxU();
    }

    @Override
    public float getFrameU(double var1) {
        float var3 = this.getMaxU() - this.getMinU();
        return this.getMinU() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public float getMinV() {
        return this.field_6097 ? this.field_6095.getMinV() : this.field_6095.getMinV();
    }

    @Override
    public float getMaxV() {
        return this.field_6097 ? this.field_6095.getMinV() : this.field_6095.getMaxV();
    }

    @Override
    public float getFrameV(double var1) {
        float var3 = this.getMaxV() - this.getMinV();
        return this.getMinV() + var3 * ((float)var1 / 16.0F);
    }

    @Override
    public String getName() {
        return this.field_6095.getName();
    }

    @Override
    public int method_5349() {
        return this.field_6095.method_5349();
    }

    @Override
    public int method_5350() {
        return this.field_6095.method_5350();
    }
}

