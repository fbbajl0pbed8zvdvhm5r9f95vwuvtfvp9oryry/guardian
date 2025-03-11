package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.BlockModelRenderer;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
class class_778$class_10931 {
    public final BlockPos.Mutable field_58159 = new BlockPos.Mutable();
    public boolean field_58160;
    public boolean field_58161;
    public final float[] field_58162 = new float[4];
    public final int[] field_58163 = new int[4];
    public int field_58164 = -1;
    public int field_58165;
    public final BlockModelRenderer.BrightnessCache field_58166 = BlockModelRenderer.BRIGHTNESS_CACHE.get();
}

