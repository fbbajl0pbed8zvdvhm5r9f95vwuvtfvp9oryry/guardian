package com.mojang.blaze3d.vertex;

import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BufferUploader {
    @Nullable
    private static VertexBuffer lastImmediateBuffer;

    public static void reset() {
        if (lastImmediateBuffer != null) {
            invalidate();
            VertexBuffer.unbind();
        }
    }

    public static void invalidate() {
        lastImmediateBuffer = null;
    }

    public static void drawWithShader(BufferBuilder.RenderedBuffer buffer) {
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            RenderSystem.recordRenderCall(() -> _drawWithShader(buffer));
        } else {
            _drawWithShader(buffer);
        }
    }

    private static void _drawWithShader(BufferBuilder.RenderedBuffer buffer) {
        VertexBuffer vertexBuffer = upload(buffer);
        if (vertexBuffer != null) {
            vertexBuffer.drawWithShader(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
        }
    }

    public static void draw(BufferBuilder.RenderedBuffer buffer) {
        VertexBuffer vertexBuffer = upload(buffer);
        if (vertexBuffer != null) {
            vertexBuffer.draw();
        }
    }

    @Nullable
    private static VertexBuffer upload(BufferBuilder.RenderedBuffer buffer) {
        RenderSystem.assertOnRenderThread();
        if (buffer.isEmpty()) {
            buffer.release();
            return null;
        } else {
            VertexBuffer vertexBuffer = bindImmediateBuffer(buffer.drawState().format());
            vertexBuffer.upload(buffer);
            return vertexBuffer;
        }
    }

    private static VertexBuffer bindImmediateBuffer(VertexFormat format) {
        VertexBuffer vertexBuffer = format.getImmediateDrawVertexBuffer();
        bindImmediateBuffer(vertexBuffer);
        return vertexBuffer;
    }

    private static void bindImmediateBuffer(VertexBuffer buffer) {
        if (buffer != lastImmediateBuffer) {
            buffer.bind();
            lastImmediateBuffer = buffer;
        }
    }
}

