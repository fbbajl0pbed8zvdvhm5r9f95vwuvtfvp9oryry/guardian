package net.minecraft.client.font;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface TextDrawable {
    void render(Matrix4f matrix4f, VertexConsumer consumer, int LIGHT, boolean noDepth);

    RenderLayer getRenderLayer(TextRenderer.TextLayerType type);

    @Nullable
    GpuTextureView textureView();

    RenderPipeline getPipeline();

    float getEffectiveMinX();

    float getEffectiveMinY();

    float getEffectiveMaxX();

    float getEffectiveMaxY();
}

