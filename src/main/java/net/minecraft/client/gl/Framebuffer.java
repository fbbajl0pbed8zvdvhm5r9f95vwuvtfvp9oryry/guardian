package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10883;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.ClampedTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.texture.TextureType;

@Environment(EnvType.CLIENT)
public abstract class Framebuffer {
    private static int index = 0;
    public int textureWidth;
    public int textureHeight;
    public int viewportWidth;
    public int viewportHeight;
    protected final String name;
    public final boolean useDepthAttachment;
    @Nullable
    protected DrawableTexture colorAttachment;
    @Nullable
    protected DrawableTexture depthAttachment;
    public FilteredTexture texFilter;

    public Framebuffer(@Nullable String name, boolean useDepthAttachment) {
        this.name = name == null ? "FBO " + index++ : name;
        this.useDepthAttachment = useDepthAttachment;
    }

    public void resize(int width, int height) {
        RenderSystem.assertOnRenderThread();
        this.delete();
        this.initFbo(width, height);
    }

    public void delete() {
        RenderSystem.assertOnRenderThread();
        this.endRead();
        if (this.depthAttachment != null) {
            this.depthAttachment.close();
            this.depthAttachment = null;
        }

        if (this.colorAttachment != null) {
            this.colorAttachment.close();
            this.colorAttachment = null;
        }
    }

    public void copyDepthFrom(Framebuffer framebuffer) {
        RenderSystem.assertOnRenderThread();
        if (this.depthAttachment == null) {
            throw new IllegalStateException("Trying to copy depth texture to a RenderTarget without a depth texture");
        }

        if (framebuffer.depthAttachment == null) {
            throw new IllegalStateException("Trying to copy depth texture from a RenderTarget without a depth texture");
        }

        RenderSystem.getDevice()
            .method_68389()
            .method_68365(framebuffer.depthAttachment, this.depthAttachment, 0, 0, 0, 0, 0, this.textureWidth, this.textureHeight);
    }

    public void initFbo(int width, int height) {
        RenderSystem.assertOnRenderThread();
        int i = RenderSystem.getDevice().method_68399();
        if (width > 0 && width <= i && height > 0 && height <= i) {
            this.viewportWidth = width;
            this.viewportHeight = height;
            this.textureWidth = width;
            this.textureHeight = height;
            if (this.useDepthAttachment) {
                this.depthAttachment = RenderSystem.getDevice().method_68388(() -> this.name + " / Depth", TextureType.DEPTH32, width, height, 1);
                this.depthAttachment.setFilter(FilteredTexture.NEAREST, false);
                this.depthAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            }

            this.colorAttachment = RenderSystem.getDevice().method_68388(() -> this.name + " / Color", TextureType.RGBA8, width, height, 1);
            this.colorAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            this.setTexFilter(FilteredTexture.NEAREST, true);
        } else {
            throw new IllegalArgumentException("Window " + width + "x" + height + " size out of bounds (max. size: " + i + ")");
        }
    }

    public void setTexFilter(FilteredTexture filter) {
        this.setTexFilter(filter, false);
    }

    private void setTexFilter(FilteredTexture filter, boolean force) {
        if (this.colorAttachment == null) {
            throw new IllegalStateException("Can't change filter mode, color texture doesn't exist yet");
        }

        if (force || filter != this.texFilter) {
            this.texFilter = filter;
            this.colorAttachment.setFilter(filter, false);
        }
    }

    public void endRead() {
        RenderSystem.assertOnRenderThread();
        GlStateManager._bindTexture(0);
    }

    public void draw() {
        if (this.colorAttachment == null) {
            throw new IllegalStateException("Can't blit to screen, color texture doesn't exist yet");
        }

        RenderSystem.getDevice().method_68389().method_68357(this.colorAttachment);
    }

    public void method_68445(DrawableTexture drawableTexture) {
        RenderSystem.assertOnRenderThread();

        try (class_10883 autoCloseable = RenderSystem.getDevice().method_68389().method_68367(drawableTexture, OptionalInt.empty())) {
            RenderSystem.ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
            GpuBuffer gpuBuffer = RenderSystem.getQuadVertexBuffer(() -> "Entity outline blit vertex buffer");
            autoCloseable.method_68412(ShaderPipelines.ENTITY_OUTLINE_BLIT);
            autoCloseable.method_68410(0, gpuBuffer);
            autoCloseable.method_68411(shapeIndexBuffer.method_68274(6), shapeIndexBuffer.getIndexType());
            autoCloseable.method_68414("InSampler", this.colorAttachment);
            autoCloseable.method_68408(0, 6);
        }
    }

    @Nullable
    public DrawableTexture getColorAttachment() {
        return this.colorAttachment;
    }

    @Nullable
    public DrawableTexture getDepthAttachment() {
        return this.depthAttachment;
    }
}

