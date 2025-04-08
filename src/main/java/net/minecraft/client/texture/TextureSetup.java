package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.GpuTexture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public record TextureSetup(@Nullable GpuTexture texure0, @Nullable GpuTexture texure1, @Nullable GpuTexture texure2) {
    private static final TextureSetup EMPTY = new TextureSetup(null, null, null);

    public static TextureSetup withoutGlTexture(GpuTexture gpuTexture) {
        return new TextureSetup(gpuTexture, null, null);
    }

    public static TextureSetup of(GpuTexture gpuTexture) {
        return new TextureSetup(gpuTexture, null, MinecraftClient.getInstance().gameRenderer.getLightmapTextureManager().getGlTexture());
    }

    public static TextureSetup of(GpuTexture gpuTexture, GpuTexture gpuTexture2) {
        return new TextureSetup(gpuTexture, gpuTexture2, null);
    }

    public static TextureSetup empty() {
        return EMPTY;
    }
}

