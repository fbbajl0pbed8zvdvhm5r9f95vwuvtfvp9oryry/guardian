package net.minecraft;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface class_11767 {
    void method_73403(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, boolean bl);

    RenderLayer method_73401(TextRenderer.TextLayerType textLayerType);

    @Nullable
    GpuTextureView textureView();

    RenderPipeline method_73400();

    float getEffectiveMinX();

    float getEffectiveMinY();

    float getEffectiveMaxX();

    float getEffectiveMaxY();
}

