package net.minecraft.client.util.tracy;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.jtracy.TracyClient;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipelines;
import net.minecraft.client.render.RenderPass;
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.TextureType;

@Environment(EnvType.CLIENT)
public class TracyFrameCapturer implements AutoCloseable {
    private static final int MAX_WIDTH = 320;
    private static final int MAX_HEIGHT = 180;
    private static final int field_54254 = 4;
    private int framebufferWidth;
    private int framebufferHeight;
    private int width;
    private int height;
    private DrawableTexture framebuffer;
    private final GpuBuffer buffer;
    private int offset;
    private boolean captured;
    private TracyFrameCapturer.class_10857 field_57833 = TracyFrameCapturer.class_10857.WAITING_FOR_CAPTURE;

    public TracyFrameCapturer() {
        this.framebuffer = RenderSystem.getDevice().createTexture("Tracy Frame Capture", TextureType.RGBA8, 320, 180, 1);
        this.buffer = RenderSystem.getDevice().createBuffer(() -> "Tracy Frame Capture buffer", GlBufferTarget.PIXEL_PACK, GlUsage.STREAM_READ, 0);
    }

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
            this.framebuffer.close();
            this.framebuffer = RenderSystem.getDevice().createTexture("Tracy Frame Capture", TextureType.RGBA8, framebufferWidth, framebufferHeight, 1);
            RenderSystem.getDevice().getResourceManager().clearAndResizeBuffer(this.buffer, framebufferWidth * framebufferHeight * 4);
        }
    }

    public void capture(Framebuffer framebuffer) {
        if (this.field_57833 == TracyFrameCapturer.class_10857.WAITING_FOR_CAPTURE && !this.captured && framebuffer.getColorAttachment() != null) {
            this.captured = true;
            if (framebuffer.textureWidth != this.framebufferWidth || framebuffer.textureHeight != this.framebufferHeight) {
                this.framebufferWidth = framebuffer.textureWidth;
                this.framebufferHeight = framebuffer.textureHeight;
                this.resize(this.framebufferWidth, this.framebufferHeight);
            }

            this.field_57833 = TracyFrameCapturer.class_10857.WAITING_FOR_COPY;
            RenderResourceManager renderResourceManager = RenderSystem.getDevice().getResourceManager();

            try (RenderPass renderPass = RenderSystem.getDevice().getResourceManager().newRenderPassNoDepth(this.framebuffer, OptionalInt.empty())) {
                RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
                renderPass.bindShader(ShaderPipelines.field_57928);
                renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer(() -> "Tracy vertex buffer"));
                renderPass.setIndexBuffer(shapeIndexBuffer.method_68274(6), shapeIndexBuffer.getIndexType());
                renderPass.setSamplerUniform("InSampler", framebuffer.getColorAttachment());
                renderPass.drawObjects(0, 6);
            }

            renderResourceManager.setImageBufferFull(
                this.framebuffer, this.buffer, 0, () -> this.field_57833 = TracyFrameCapturer.class_10857.WAITING_FOR_UPLOAD, 0
            );
            this.offset = 0;
        }
    }

    public void upload() {
        if (this.field_57833 == TracyFrameCapturer.class_10857.WAITING_FOR_UPLOAD) {
            this.field_57833 = TracyFrameCapturer.class_10857.WAITING_FOR_CAPTURE;

            try (GpuBuffer.ReadResult readResult = RenderSystem.getDevice().getResourceManager().readBufferFully(this.buffer)) {
                TracyClient.frameImage(readResult.getBuf(), this.width, this.height, this.offset, true);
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
        this.framebuffer.close();
        this.buffer.close();
    }

    @Environment(EnvType.CLIENT)
    enum class_10857 {
        WAITING_FOR_CAPTURE,
        WAITING_FOR_COPY,
        WAITING_FOR_UPLOAD;
    }
}

