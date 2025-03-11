package com.mojang.blaze3d;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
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
import net.minecraft.client.renderer.RenderPipelines;

@Environment(EnvType.CLIENT)
public class TracyFrameCapture implements AutoCloseable {
    private static final int MAX_WIDTH = 320;
    private static final int MAX_HEIGHT = 180;
    private static final int BYTES_PER_PIXEL = 4;
    private int targetWidth;
    private int targetHeight;
    private int width;
    private int height;
    @Nullable
    private GpuTexture frameBuffer;
    @Nullable
    private GpuBuffer pixelbuffer;
    private int lastCaptureDelay;
    private boolean capturedThisFrame;
    private TracyFrameCapture.Status status = TracyFrameCapture.Status.WAITING_FOR_CAPTURE;

    private void resize(int i, int j) {
        float f = (float)i / j;
        if (i > 320) {
            i = 320;
            j = (int)(320.0F / f);
        }

        if (j > 180) {
            i = (int)(180.0F * f);
            j = 180;
        }

        i = i / 4 * 4;
        j = j / 4 * 4;
        if (this.width != i || this.height != j) {
            this.width = i;
            this.height = j;
            if (this.frameBuffer != null) {
                this.frameBuffer.close();
            }

            this.frameBuffer = RenderSystem.getDevice().createTexture("Tracy Frame Capture", TextureFormat.RGBA8, i, j, 1);
            if (this.pixelbuffer != null) {
                this.pixelbuffer.close();
            }

            this.pixelbuffer = RenderSystem.getDevice()
                .createBuffer(() -> "Tracy Frame Capture buffer", BufferType.PIXEL_PACK, BufferUsage.STREAM_READ, i * j * 4);
        }
    }

    public void capture(RenderTarget renderTarget) {
        if (this.status == TracyFrameCapture.Status.WAITING_FOR_CAPTURE
            && !this.capturedThisFrame
            && renderTarget.getColorTexture() != null
            && this.pixelbuffer != null
            && this.frameBuffer != null) {
            this.capturedThisFrame = true;
            if (renderTarget.width != this.targetWidth || renderTarget.height != this.targetHeight) {
                this.targetWidth = renderTarget.width;
                this.targetHeight = renderTarget.height;
                this.resize(this.targetWidth, this.targetHeight);
            }

            this.status = TracyFrameCapture.Status.WAITING_FOR_COPY;
            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
            RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(6);

            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(this.frameBuffer, OptionalInt.empty())) {
                renderPass.setPipeline(RenderPipelines.TRACY_BLIT);
                renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
                renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());
                renderPass.bindSampler("InSampler", renderTarget.getColorTexture());
                renderPass.drawIndexed(0, 6);
            }

            commandEncoder.copyTextureToBuffer(this.frameBuffer, this.pixelbuffer, 0, () -> this.status = TracyFrameCapture.Status.WAITING_FOR_UPLOAD, 0);
            this.lastCaptureDelay = 0;
        }
    }

    public void upload() {
        if (this.status == TracyFrameCapture.Status.WAITING_FOR_UPLOAD && this.pixelbuffer != null) {
            this.status = TracyFrameCapture.Status.WAITING_FOR_CAPTURE;

            try (GpuBuffer.ReadView readView = RenderSystem.getDevice().createCommandEncoder().readBuffer(this.pixelbuffer)) {
                TracyClient.frameImage(readView.data(), this.width, this.height, this.lastCaptureDelay, true);
            }
        }
    }

    public void endFrame() {
        this.lastCaptureDelay++;
        this.capturedThisFrame = false;
        TracyClient.markFrame();
    }

    @Override
    public void close() {
        if (this.frameBuffer != null) {
            this.frameBuffer.close();
        }

        if (this.pixelbuffer != null) {
            this.pixelbuffer.close();
        }
    }

    @Environment(EnvType.CLIENT)
    enum Status {
        WAITING_FOR_CAPTURE,
        WAITING_FOR_COPY,
        WAITING_FOR_UPLOAD;
    }
}

