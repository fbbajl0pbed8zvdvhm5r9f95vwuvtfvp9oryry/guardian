package net.minecraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_287$class_7433;
import net.minecraft.client.gl.VertexBuffer;

@Environment(EnvType.CLIENT)
public class BufferRenderer {
    @Nullable
    private static VertexBuffer currentVertexBuffer;

    public static void unbindAll() {
        if (currentVertexBuffer != null) {
            resetCurrentVertexBuffer();
            VertexBuffer.unbind();
        }
    }

    public static void resetCurrentVertexBuffer() {
        currentVertexBuffer = null;
    }

    public static void drawWithShader(class_287$class_7433 lvt0) {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            RenderSystem.recordRenderCall(() -> drawWithShaderInternal(lvt0));
        } else {
            drawWithShaderInternal(lvt0);
        }
    }

    private static void drawWithShaderInternal(class_287$class_7433 lvt0) {
        VertexBuffer vertexBuffer = getVertexBuffer(lvt0);
        if (vertexBuffer != null) {
            vertexBuffer.draw(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        }
    }

    public static void drawWithoutShader(class_287$class_7433 lvt0) {
        VertexBuffer vertexBuffer = getVertexBuffer(lvt0);
        if (vertexBuffer != null) {
            vertexBuffer.drawElements();
        }
    }

    @Nullable
    private static VertexBuffer getVertexBuffer(class_287$class_7433 lvt0) {
        RenderSystem.assertOnRenderThread();
        if (lvt0.method_43584()) {
            lvt0.method_43585();
            return null;
        } else {
            VertexBuffer vertexBuffer = bindAndSet(lvt0.method_43583().format());
            vertexBuffer.upload(lvt0);
            return vertexBuffer;
        }
    }

    private static VertexBuffer bindAndSet(VertexFormat vertexFormat) {
        VertexBuffer vertexBuffer = vertexFormat.getBuffer();
        bindAndSet(vertexBuffer);
        return vertexBuffer;
    }

    private static void bindAndSet(VertexBuffer vertexBuffer) {
        if (vertexBuffer != currentVertexBuffer) {
            vertexBuffer.bind();
            currentVertexBuffer = vertexBuffer;
        }
    }
}

