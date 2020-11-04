package net.minecraft.client.gl;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Pair;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.util.math.Matrix4f;

@Environment(EnvType.CLIENT)
public class VertexBuffer implements AutoCloseable {
    private int id;
    private int field_27366;
    private VertexFormat.IntType field_27367;
    private int vertexCount;
    private VertexFormat.DrawMode field_27368;
    private boolean field_27369;

    public VertexBuffer() {
        RenderSystem.glGenBuffers(integer -> this.id = integer);
        RenderSystem.glGenBuffers(integer -> this.field_27366 = integer);
    }

    public void bind() {
        RenderSystem.glBindBuffer(34962, () -> this.id);
        if (this.field_27369) {
            RenderSystem.glBindBuffer(34963, () -> {
                RenderSystem.class_5590 lvt1 = RenderSystem.getSequentialBuffer(this.field_27368, this.vertexCount);
                this.field_27367 = lvt1.method_31924();
                return lvt1.method_31919();
            });
        } else {
            RenderSystem.glBindBuffer(34963, () -> this.field_27366);
        }
    }

    public void upload(BufferBuilder buffer) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> this.uploadInternal(buffer));
        } else {
            this.uploadInternal(buffer);
        }
    }

    public CompletableFuture<Void> submitUpload(BufferBuilder buffer) {
        if (!RenderSystem.isOnRenderThread()) {
            return CompletableFuture.runAsync(() -> this.uploadInternal(buffer), runnable -> RenderSystem.recordRenderCall(runnable::run));
        }

        this.uploadInternal(buffer);
        return CompletableFuture.completedFuture(null);
    }

    private void uploadInternal(BufferBuilder buffer) {
        Pair<BufferBuilder.DrawArrayParameters, ByteBuffer> pair = buffer.popData();
        if (this.id != -1) {
            BufferBuilder.DrawArrayParameters drawArrayParameters = pair.getFirst();
            ByteBuffer byteBuffer = pair.getSecond();
            int i = drawArrayParameters.method_31957();
            this.vertexCount = drawArrayParameters.method_31955();
            this.field_27367 = drawArrayParameters.method_31956();
            this.field_27368 = drawArrayParameters.getMode();
            this.field_27369 = drawArrayParameters.method_31960();
            this.bind();
            if (!drawArrayParameters.method_31959()) {
                ((Buffer)byteBuffer).limit(i);
                RenderSystem.glBufferData(34962, byteBuffer, 35044);
                ((Buffer)byteBuffer).position(i);
            }

            if (!this.field_27369) {
                ((Buffer)byteBuffer).limit(drawArrayParameters.method_31958());
                RenderSystem.glBufferData(34963, byteBuffer, 35044);
                ((Buffer)byteBuffer).position(0);
            } else {
                ((Buffer)byteBuffer).limit(drawArrayParameters.method_31958());
                ((Buffer)byteBuffer).position(0);
            }

            unbind();
        }
    }

    public void draw(Matrix4f matrix) {
        if (this.vertexCount != 0) {
            RenderSystem.pushMatrix();
            RenderSystem.loadIdentity();
            RenderSystem.multMatrix(matrix);
            RenderSystem.drawElements(this.field_27368.mode, this.vertexCount, this.field_27367.field_27374);
            RenderSystem.popMatrix();
        }
    }

    public static void unbind() {
        RenderSystem.glBindBuffer(34962, () -> 0);
        RenderSystem.glBindBuffer(34963, () -> 0);
    }

    @Override
    public void close() {
        if (this.id >= 0) {
            RenderSystem.glDeleteBuffers(this.id);
            this.id = -1;
        }

        if (this.field_27366 >= 0) {
            RenderSystem.glDeleteBuffers(this.field_27366);
            this.field_27366 = -1;
        }
    }
}

