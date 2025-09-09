package net.minecraft.client.texture;

import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public record TextureSetup(@Nullable GpuTextureView texure0, @Nullable GpuTextureView texure1, @Nullable GpuTextureView texure2) {
    private static final TextureSetup EMPTY = new TextureSetup(null, null, null);
    private static int field_60313;

    public static TextureSetup withoutGlTexture(GpuTextureView texture) {
        return new TextureSetup(texture, null, null);
    }

    public static TextureSetup of(GpuTextureView texture) {
        return new TextureSetup(texture, null, MinecraftClient.getInstance().gameRenderer.getLightmapTextureManager().getGlTextureView());
    }

    public static TextureSetup of(GpuTextureView texture0, GpuTextureView texture1) {
        return new TextureSetup(texture0, texture1, null);
    }

    public static TextureSetup empty() {
        return EMPTY;
    }

    public int getSortKey() {
        return SharedConstants.SHUFFLE_UI_RENDERING_ORDER ? this.hashCode() * (field_60313 + 1) : this.hashCode();
    }

    public static void method_71298() {
        field_60313 = Math.round(100000.0F * (float)Math.random());
    }
}

