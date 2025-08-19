package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class LeashCommandRenderer {
    private static final int field_61845 = 24;
    private static final float field_61846 = 0.05F;

    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (BatchingEntityRenderCommandQueue.LeashCommand leashCommand : queue.method_73517()) {
            render(leashCommand.pose(), vertexConsumers, leashCommand.leashState());
        }
    }

    private static void render(Matrix4f matrix, VertexConsumerProvider vertexConsumers, EntityRenderState.LeashData data) {
        float f = (float)(data.endPos.x - data.startPos.x);
        float g = (float)(data.endPos.y - data.startPos.y);
        float h = (float)(data.endPos.z - data.startPos.z);
        float i = MathHelper.inverseSqrt(f * f + h * h) * 0.05F / 2.0F;
        float j = h * i;
        float k = f * i;
        matrix.translate((float)data.offset.x, (float)data.offset.y, (float)data.offset.z);
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLeash());

        for (int l = 0; l <= 24; l++) {
            method_73011(vertexConsumer, matrix, f, g, h, 0.05F, j, k, l, false, data);
        }

        for (int m = 24; m >= 0; m--) {
            method_73011(vertexConsumer, matrix, f, g, h, 0.0F, j, k, m, true, data);
        }
    }

    private static void method_73011(
        VertexConsumer vertexConsumer,
        Matrix4f matrix,
        float offsetX,
        float offsetY,
        float offsetZ,
        float f,
        float g,
        float h,
        int i,
        boolean bl,
        EntityRenderState.LeashData data
    ) {
        float j = i / 24.0F;
        int k = (int)MathHelper.lerp(j, (float)data.leashedEntityBlockLight, (float)data.leashHolderBlockLight);
        int l = (int)MathHelper.lerp(j, (float)data.leashedEntitySkyLight, (float)data.leashHolderSkyLight);
        int m = LightmapTextureManager.pack(k, l);
        float n = i % 2 == (bl ? 1 : 0) ? 0.7F : 1.0F;
        float o = 0.5F * n;
        float p = 0.4F * n;
        float q = 0.3F * n;
        float r = offsetX * j;
        float s;
        if (data.field_60161) {
            s = offsetY > 0.0F ? offsetY * j * j : offsetY - offsetY * (1.0F - j) * (1.0F - j);
        } else {
            s = offsetY * j;
        }

        float u = offsetZ * j;
        vertexConsumer.vertex(matrix, r - g, s + f, u + h).color(o, p, q, 1.0F).light(m);
        vertexConsumer.vertex(matrix, r + g, s + 0.05F - f, u - h).color(o, p, q, 1.0F).light(m);
    }
}

