package net.minecraft.client.util.tracy;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.jtracy.TracyClient;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderPipelines;

@Environment(EnvType.CLIENT)
public class TracyFrameCapturer implements AutoCloseable {
    private static final int MAX_WIDTH = 320;
    private static final int MAX_HEIGHT = 180;
    private static final int field_54254 = 4;
    private int framebufferWidth;
    private int framebufferHeight;
    private int width;
    private int height;
    @Nullable
    private GpuTexture field_54259;
    @Nullable
    private GpuBuffer field_54260;
    private int offset;
    private boolean captured;
    private TracyFrameCapturer.Status status = TracyFrameCapturer.Status.WAITING_FOR_CAPTURE;

    private void resize(int framebufferWidth, int framebufferHeight) {
        float f = (float)framebufferWidth / framebufferHeight;
        if (framebufferWidth > 320) {
            framebufferWidth = 320;
            framebufferHeight = (int)(320.0F / f);
        }

        if (framebufferHeight > 180) {
            framebufferWidth = (int)(180.0F * f);
            framebufferHeight = 180;
        }

        framebufferWidth = framebufferWidth / 4 * 4;
        framebufferHeight = framebufferHeight / 4 * 4;
        if (this.width != framebufferWidth || this.height != framebufferHeight) {
            this.width = framebufferWidth;
            this.height = framebufferHeight;
            if (this.field_54259 != null) {
                this.field_54259.close();
            }

            this.field_54259 = RenderSystem.getDevice().createTexture("Tracy Frame Capture", TextureFormat.RGBA8, framebufferWidth, framebufferHeight, 1);
            if (this.field_54260 != null) {
                this.field_54260.close();
            }

            this.field_54260 = RenderSystem.getDevice()
                .createBuffer(() -> "Tracy Frame Capture buffer", BufferType.PIXEL_PACK, BufferUsage.STREAM_READ, framebufferWidth * framebufferHeight * 4);
        }
    }

    public void capture(Framebuffer framebuffer) {
        if (this.status == TracyFrameCapturer.Status.WAITING_FOR_CAPTURE
            && !this.captured
            && framebuffer.getColorAttachment() != null
            && this.field_54260 != null
            && this.field_54259 != null) {
            this.captured = true;
            if (framebuffer.textureWidth != this.framebufferWidth || framebuffer.textureHeight != this.framebufferHeight) {
                this.framebufferWidth = framebuffer.textureWidth;
                this.framebufferHeight = framebuffer.textureHeight;
                this.resize(this.framebufferWidth, this.framebufferHeight);
            }

            this.status = TracyFrameCapturer.Status.WAITING_FOR_COPY;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
            GpuBuffer gpuBuffer = shapeIndexBuffer.getIndexBuffer(6);

            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(this.field_54259, OptionalInt.empty())) {
                renderPass.setPipeline(ShaderPipelines.TRACY_BLIT);
                renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
                renderPass.setIndexBuffer(gpuBuffer, shapeIndexBuffer.getIndexType());
                renderPass.bindSampler("InSampler", framebuffer.getColorAttachment());
                renderPass.drawIndexed(0, 6);
            }

            commandEncoder.copyTextureToBuffer(this.field_54259, this.field_54260, 0, () -> this.status = TracyFrameCapturer.Status.WAITING_FOR_UPLOAD, 0);
            this.offset = 0;
        }
    }

    public void upload() {
        if (this.status == TracyFrameCapturer.Status.WAITING_FOR_UPLOAD && this.field_54260 != null) {
            this.status = TracyFrameCapturer.Status.WAITING_FOR_CAPTURE;

            try (GpuBuffer.ReadView readView = RenderSystem.getDevice().createCommandEncoder().readBuffer(this.field_54260)) {
                TracyClient.frameImage(readView.data(), this.width, this.height, this.offset, true);
            }
        }
    }

    public void markFrame() {
        this.offset++;
        this.captured = false;
        TracyClient.markFrame();
    }

    @Override
    public void close() {
        if (this.field_54259 != null) {
            this.field_54259.close();
        }

        if (this.field_54260 != null) {
            this.field_54260.close();
        }
    }

    @Environment(EnvType.CLIENT)
    enum Status {
        WAITING_FOR_CAPTURE,
        WAITING_FOR_COPY,
        WAITING_FOR_UPLOAD;
    }
}

