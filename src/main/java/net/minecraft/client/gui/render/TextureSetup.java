package net.minecraft.client.gui.render;

import com.mojang.blaze3d.textures.GpuTexture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public record TextureSetup(@Nullable GpuTexture texure0, @Nullable GpuTexture texure1, @Nullable GpuTexture texure2) {
    private static final TextureSetup NO_TEXTURE_SETUP = new TextureSetup(null, null, null);
    private static int sortKeySeed;

    public static TextureSetup singleTexture(GpuTexture gpuTexture) {
        return new TextureSetup(gpuTexture, null, null);
    }

    public static TextureSetup singleTextureWithLightmap(GpuTexture gpuTexture) {
        return new TextureSetup(gpuTexture, null, Minecraft.getInstance().gameRenderer.lightTexture().getTexture());
    }

    public static TextureSetup doubleTexture(GpuTexture gpuTexture, GpuTexture gpuTexture2) {
        return new TextureSetup(gpuTexture, gpuTexture2, null);
    }

    public static TextureSetup noTexture() {
        return NO_TEXTURE_SETUP;
    }

    public int getSortKey() {
        return this.hashCode();
    }

    public static void updateSortKeySeed() {
        sortKeySeed = Math.round(100000.0F * (float)Math.random());
    }
}

