package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.IntBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.util.TextureAllocationException;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class DrawableTexture implements AutoCloseable {
    private final int glId;
    private final TextureType type;
    private final int width;
    private final int height;
    private final int mipLevels;
    private final String name;
    private boolean closed;
    private ClampedTexture clampedU = ClampedTexture.REPEAT;
    private ClampedTexture clampedV = ClampedTexture.REPEAT;
    private FilteredTexture nearFilter = FilteredTexture.NEAREST;
    private FilteredTexture farFilter = FilteredTexture.LINEAR;
    private boolean hasMipmap = true;
    private boolean dirty = true;

    public DrawableTexture(@Nullable Supplier<String> nameSupplier, TextureType type, int width, int height, int mipLevels) {
        this((String)null, type, width, height, mipLevels);
    }

    public DrawableTexture(@Nullable String name, TextureType type, int width, int height, int mipLevels) {
        this.type = type;
        this.width = width;
        this.height = height;
        this.glId = GlStateManager._genTexture();
        this.mipLevels = mipLevels;
        this.name = name == null ? String.valueOf(this.glId) : name;
        if (mipLevels < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        this.bindTexture();
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, mipLevels - 1);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MIN_LOD, 0);
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LOD, mipLevels - 1);
        if (type == TextureType.DEPTH32) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_COMPARE_MODE, 0);
        }

        for (int i = 0; i < mipLevels; i++) {
            GlStateManager._texImage2D(GlConst.GL_TEXTURE_2D, i, type.getGlId(), width >> i, height >> i, 0, type.getFormatId(), type.getGlType(), null);
        }

        int j = GlStateManager._getError();
        if (j == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate texture of " + width + "x" + height + " for " + this.name);
        }

        if (j != 0) {
            throw new IllegalStateException("OpenGL error " + j);
        }
    }

    public int getMippedWidth(int mipLevel) {
        return this.width >> mipLevel;
    }

    public int getMippedHeight(int mipLevel) {
        return this.height >> mipLevel;
    }

    public int getMipLevels() {
        return this.mipLevels;
    }

    public TextureType getType() {
        return this.type;
    }

    public void setClamp(ClampedTexture uv) {
        this.setClamp(uv, uv);
    }

    public void setClamp(ClampedTexture u, ClampedTexture v) {
        this.clampedU = u;
        this.clampedV = v;
        this.dirty = true;
    }

    public void setFilter(FilteredTexture all, boolean hasMipMap) {
        this.setFilter(all, all, hasMipMap);
    }

    public void setFilter(FilteredTexture near, FilteredTexture far, boolean hasMipMap) {
        this.nearFilter = near;
        this.farFilter = far;
        this.hasMipmap = hasMipMap;
        this.dirty = true;
    }

    public void replaceWith(NativeImage source) {
        if (source.getWidth() == this.width && source.getHeight() == this.height) {
            this.replaceWith(source, 0, 0, 0, this.width, this.height, 0, 0);
        } else {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + this.width + "x" + this.height + " with image of size " + source.getWidth() + "x" + source.getHeight()
            );
        }
    }

    public void replaceWith(NativeImage source, int mipLevel, int destX, int destY, int width, int height, int srcX, int srcY) {
        if (mipLevel >= 0 && mipLevel < this.mipLevels) {
            if (srcX + width > source.getWidth() || srcY + height > source.getHeight()) {
                throw new IllegalArgumentException(
                    "Copy source ("
                        + source.getWidth()
                        + "x"
                        + source.getHeight()
                        + ") is not large enough to read a rectangle of "
                        + width
                        + "x"
                        + height
                        + " from "
                        + srcX
                        + "x"
                        + srcY
                );
            }

            if (destX + width <= this.getMippedWidth(mipLevel) && destY + height <= this.getMippedHeight(mipLevel)) {
                this.bindTexture();
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, source.getWidth());
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, srcX);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, srcY);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, source.getFormat().getChannelCount());
                GlStateManager._texSubImage2D(
                    GlConst.GL_TEXTURE_2D, mipLevel, destX, destY, width, height, source.getFormat().toGl(), GlConst.GL_UNSIGNED_BYTE, source.imageId()
                );
            } else {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + width
                        + "x"
                        + height
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + destX
                        + "x"
                        + destY
                        + " (at mip level "
                        + mipLevel
                        + ")"
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + this.mipLevels);
        }
    }

    public void copyTo(GpuBuffer buffer, int bufferOffset, Runnable callback, int mipLevel) {
        this.copyTo(buffer, bufferOffset, callback, mipLevel, 0, 0, this.getMippedWidth(mipLevel), this.getMippedHeight(mipLevel));
    }

    public void copyTo(GpuBuffer buffer, int bufferOffset, Runnable callback, int mipLevel, int srcX, int srcY, int width, int height) {
        if (mipLevel >= 0 && mipLevel < this.mipLevels) {
            if (this.getMippedWidth(mipLevel) * this.getMippedHeight(mipLevel) * this.type.getPixelSize() + bufferOffset > buffer.getSize()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + buffer.getSize()
                        + " is not large enough to hold "
                        + width
                        + "x"
                        + height
                        + " pixels ("
                        + this.type.getPixelSize()
                        + " bytes each) starting from offset "
                        + bufferOffset
                );
            }

            if (buffer.getTarget() != GlBufferTarget.PIXEL_PACK) {
                throw new IllegalArgumentException("Buffer of type " + buffer.getTarget() + " cannot be used to retrieve a texture");
            }

            if (srcX + width <= this.getMippedWidth(mipLevel) && srcY + height <= this.getMippedHeight(mipLevel)) {
                int i = GlStateManager.glGenFramebuffers();
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, i);
                buffer.bind();
                GlStateManager._glFramebufferTexture2D(GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, this.glId, mipLevel);
                GlStateManager._pixelStore(3330, width);
                GlStateManager._readPixels(srcX, srcY, width, height, this.type.getFormatId(), this.type.getGlType(), bufferOffset);
                RenderSystem.queueFencedTask(callback);
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
                GlStateManager._glDeleteFramebuffers(i);
                buffer.unbind();
                int j = GlStateManager._getError();
                if (j != 0) {
                    throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + this.name + ": GL error " + j);
                }
            } else {
                throw new IllegalArgumentException(
                    "Copy source texture ("
                        + this.getMippedWidth(mipLevel)
                        + "x"
                        + this.getMippedHeight(mipLevel)
                        + ") is not large enough to read a rectangle of "
                        + width
                        + "x"
                        + height
                        + " from "
                        + srcX
                        + ","
                        + srcY
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + this.mipLevels);
        }
    }

    public void replaceWith(IntBuffer source, NativeImage.Format format, int mipLevel, int x, int y, int width, int height) {
        if (mipLevel >= 0 && mipLevel < this.mipLevels) {
            if (width * height > source.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + source.remaining() + ", but copy is " + width + "x" + height + ")"
                );
            }

            if (x + width <= this.getMippedWidth(mipLevel) && y + height <= this.getMippedHeight(mipLevel)) {
                this.bindTexture();
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, width);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, format.getChannelCount());
                GlStateManager._texSubImage2D(3553, mipLevel, x, y, width, height, format.toGl(), 5121, source);
            } else {
                throw new IllegalArgumentException(
                    "Dest texture (" + width + "x" + height + ") is not large enough to write a rectangle of " + width + "x" + height + " at " + x + "x" + y
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + this.mipLevels);
        }
    }

    public void bindTexture() {
        GlStateManager._bindTexture(this.glId);
        if (this.dirty) {
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_S, this.clampedU.identifier);
            GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_T, this.clampedV.identifier);
            switch (this.nearFilter) {
                case NEAREST:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_NEAREST_MIPMAP_LINEAR : GlConst.GL_NEAREST
                    );
                    break;
                case LINEAR:
                    GlStateManager._texParameter(
                        GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, this.hasMipmap ? GlConst.GL_LINEAR_MIPMAP_LINEAR : GlConst.GL_LINEAR
                    );
            }

            switch (this.farFilter) {
                case NEAREST:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_NEAREST);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_LINEAR);
            }

            this.dirty = false;
        }
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            GlStateManager._deleteTexture(this.glId);
        }
    }

    public int getGlId() {
        return this.glId;
    }

    public String getName() {
        return this.name;
    }
}

