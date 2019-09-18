package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class BufferRenderer {
    public static void draw(BufferBuilder bufferBuilder) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> {
                Pair<BufferBuilder.class_4574, ByteBuffer> pairx = bufferBuilder.method_22632();
                BufferBuilder.class_4574 lvt2x = pairx.getFirst();
                method_22639(pairx.getSecond(), lvt2x.method_22636(), lvt2x.method_22634(), lvt2x.method_22635());
            });
        } else {
            Pair<BufferBuilder.class_4574, ByteBuffer> pair = bufferBuilder.method_22632();
            BufferBuilder.class_4574 lvt2 = pair.getFirst();
            method_22639(pair.getSecond(), lvt2.method_22636(), lvt2.method_22634(), lvt2.method_22635());
        }
    }

    public static void method_22637(ByteBuffer byteBuffer, int i, VertexFormat vertexFormat, int j) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> method_22639(byteBuffer, i, vertexFormat, j));
        } else {
            method_22639(byteBuffer, i, vertexFormat, j);
        }
    }

    private static void method_22639(ByteBuffer byteBuffer, int i, VertexFormat vertexFormat, int j) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        ((Buffer)byteBuffer).clear();
        if (j > 0) {
            vertexFormat.method_22649(MemoryUtil.memAddress(byteBuffer));
            GlStateManager.drawArrays(i, 0, j);
            vertexFormat.method_22651();
        }
    }
}

