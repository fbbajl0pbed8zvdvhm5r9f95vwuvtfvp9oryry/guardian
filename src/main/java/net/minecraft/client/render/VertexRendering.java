package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class VertexRendering {
    public static void drawOutline(
        MatrixStack matrices, VertexConsumer vertexConsumers, VoxelShape shape, double offsetX, double offsetY, double offsetZ, int color, float f
    ) {
        MatrixStack.Entry entry = matrices.peek();
        shape.forEachEdge(
            (h, j, k, l, m, n) -> {
                Vector3f vector3f = new Vector3f((float)(l - h), (float)(m - j), (float)(n - k)).normalize();
                vertexConsumers.vertex(entry, (float)(h + offsetX), (float)(j + offsetY), (float)(k + offsetZ))
                    .color(color)
                    .normal(entry, vector3f)
                    .method_75298(f);
                vertexConsumers.vertex(entry, (float)(l + offsetX), (float)(m + offsetY), (float)(n + offsetZ))
                    .color(color)
                    .normal(entry, vector3f)
                    .method_75298(f);
            }
        );
    }
}

