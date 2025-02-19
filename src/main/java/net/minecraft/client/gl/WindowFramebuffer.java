package net.minecraft.client.gl;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.ClampedTexture;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.FilteredTexture;
import net.minecraft.client.texture.TextureType;
import net.minecraft.client.util.TextureAllocationException;

@Environment(EnvType.CLIENT)
public class WindowFramebuffer extends Framebuffer {
    public static final int DEFAULT_WIDTH = 854;
    public static final int DEFAULT_HEIGHT = 480;
    static final WindowFramebuffer.Size DEFAULT = new WindowFramebuffer.Size(854, 480);

    public WindowFramebuffer(int width, int height) {
        super("Main", true);
        this.init(width, height);
    }

    private void init(int width, int height) {
        WindowFramebuffer.Size size = this.findSuitableSize(width, height);
        if (this.colorAttachment != null && this.depthAttachment != null) {
            this.fbo = GlStateManager.glGenFramebuffers();
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, this.fbo);
            this.colorAttachment.setFilter(FilteredTexture.NEAREST, false);
            this.colorAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            GlStateManager._glFramebufferTexture2D(
                GlConst.GL_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, this.colorAttachment.getGlId(), 0
            );
            this.colorAttachment.setFilter(FilteredTexture.NEAREST, false);
            this.colorAttachment.setClamp(ClampedTexture.CLAMP_TO_EDGE);
            GlStateManager._glFramebufferTexture2D(
                GlConst.GL_FRAMEBUFFER, GlConst.GL_DEPTH_ATTACHMENT, GlConst.GL_TEXTURE_2D, this.depthAttachment.getGlId(), 0
            );
            GlStateManager._bindTexture(0);
            this.viewportWidth = size.width;
            this.viewportHeight = size.height;
            this.textureWidth = size.width;
            this.textureHeight = size.height;
            this.checkFramebufferStatus();
            GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
        } else {
            throw new IllegalStateException("Missing color and/or depth textures");
        }
    }

    private WindowFramebuffer.Size findSuitableSize(int width, int height) {
        RenderSystem.assertOnRenderThread();

        for (WindowFramebuffer.Size size : WindowFramebuffer.Size.findCompatible(width, height)) {
            if (this.colorAttachment != null) {
                this.colorAttachment.close();
                this.colorAttachment = null;
            }

            if (this.depthAttachment != null) {
                this.depthAttachment.close();
                this.depthAttachment = null;
            }

            this.colorAttachment = this.createColorAttachment(size);
            this.depthAttachment = this.createDepthAttachment(size);
            if (this.colorAttachment != null && this.depthAttachment != null) {
                return size;
            }
        }

        throw new RuntimeException(
            "Unrecoverable GL_OUT_OF_MEMORY ("
                + (this.colorAttachment == null ? "missing color" : "have color")
                + ", "
                + (this.depthAttachment == null ? "missing depth" : "have depth")
                + ")"
        );
    }

    @Nullable
    private DrawableTexture createColorAttachment(WindowFramebuffer.Size size) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._getError();

        try {
            return new DrawableTexture(() -> this.name + " / Color", TextureType.RGBA8, size.width, size.height, 1);
        } catch (TextureAllocationException textureAllocationException) {
            return null;
        }
    }

    @Nullable
    private DrawableTexture createDepthAttachment(WindowFramebuffer.Size size) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._getError();

        try {
            return new DrawableTexture(() -> this.name + " / Depth", TextureType.DEPTH32, size.width, size.height, 1);
        } catch (TextureAllocationException textureAllocationException) {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Size {
        public final int width;
        public final int height;

        Size(int width, int height) {
            this.width = width;
            this.height = height;
        }

        static List<WindowFramebuffer.Size> findCompatible(int width, int height) {
            RenderSystem.assertOnRenderThread();
            int i = RenderSystem.maxSupportedTextureSize();
            return width > 0 && width <= i && height > 0 && height <= i
                ? ImmutableList.of(new WindowFramebuffer.Size(width, height), WindowFramebuffer.DEFAULT)
                : ImmutableList.of(WindowFramebuffer.DEFAULT);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            } else if (o != null && this.getClass() == o.getClass()) {
                WindowFramebuffer.Size size = (WindowFramebuffer.Size)o;
                return this.width == size.width && this.height == size.height;
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.width, this.height);
        }

        @Override
        public String toString() {
            return this.width + "x" + this.height;
        }
    }
}

