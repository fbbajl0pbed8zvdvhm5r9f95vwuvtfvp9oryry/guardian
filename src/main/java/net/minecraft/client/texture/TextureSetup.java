package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.GpuTexture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public record TextureSetup(@Nullable GpuTexture texure0, @Nullable GpuTexture texure1, @Nullable GpuTexture texure2) {
    private static final TextureSetup EMPTY = new TextureSetup(null, null, null);
    private static int field_60313;

    public static TextureSetup withoutGlTexture(GpuTexture texture) {
        return new TextureSetup(texture, null, null);
    }

    public static TextureSetup of(GpuTexture texture) {
        return new TextureSetup(texture, null, MinecraftClient.getInstance().gameRenderer.getLightmapTextureManager().getGlTexture());
    }

    public static TextureSetup of(GpuTexture texture0, GpuTexture texture1) {
        return new TextureSetup(texture0, texture1, null);
    }

    public static TextureSetup empty() {
        return EMPTY;
    }

    public int getSortKey() {
        return this.hashCode();
    }

    public static void method_71298() {
        field_60313 = Math.round(100000.0F * (float)Math.random());
    }
}

