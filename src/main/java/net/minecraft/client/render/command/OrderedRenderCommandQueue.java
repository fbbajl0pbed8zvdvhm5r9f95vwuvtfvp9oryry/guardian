package net.minecraft.client.render.command;

import com.mojang.blaze3d.systems.RenderPass;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11977$class_12051;
import net.minecraft.client.particle.BillboardParticleSubmittable;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public interface OrderedRenderCommandQueue extends RenderCommandQueue {
    RenderCommandQueue getBatchingQueue(int order);

    @Environment(EnvType.CLIENT)
    interface Custom {
        void render(MatrixStack.Entry matricesEntry, VertexConsumer vertexConsumer);
    }

    @Environment(EnvType.CLIENT)
    interface LayeredCustom {
        @Nullable
        BillboardParticleSubmittable.class_12041 method_74755(class_11977$class_12051 autoCloseable);

        void draw(
            BillboardParticleSubmittable.class_12041 record,
            class_11977$class_12051 autoCloseable,
            RenderPass renderPass,
            TextureManager textureManager,
            boolean bl
        );
    }
}

