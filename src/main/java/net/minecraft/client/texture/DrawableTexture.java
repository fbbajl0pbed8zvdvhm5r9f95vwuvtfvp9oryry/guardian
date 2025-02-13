package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.IntBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.TextureAllocationException;
import org.lwjgl.opengl.GL12;

@Environment(EnvType.CLIENT)
public class DrawableTexture implements AutoCloseable {
    private final int glId;
    private final TextureType type;
    private final int width;
    private final int height;
    private final int mipLevels;
    private final String debugName;
    private boolean closed;
    private ClampedTexture clampedU = ClampedTexture.REPEAT;
    private ClampedTexture clampedV = ClampedTexture.REPEAT;
    private FilteredTexture nearFilter = FilteredTexture.NEAREST;
    private FilteredTexture farFilter = FilteredTexture.LINEAR;
    private boolean hasMipmap = true;
    private boolean dirty = true;

    public DrawableTexture(@Nullable Supplier<String> supplier, TextureType type, int width, int height, int mipLevels) {
        this((String)null, type, width, height, mipLevels);
    }

    public DrawableTexture(@Nullable String debugName, TextureType type, int width, int height, int mipLevels) {
        this.type = type;
        this.width = width;
        this.height = height;
        this.glId = GlStateManager._genTexture();
        this.mipLevels = mipLevels;
        this.debugName = debugName == null ? String.valueOf(this.glId) : debugName;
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
            GlStateManager._texImage2D(GlConst.GL_TEXTURE_2D, i, type.glId(), width >> i, height >> i, 0, type.formatId(), type.glType(), null);
        }

        int j = GlStateManager._getError();
        if (j == GlConst.GL_OUT_OF_MEMORY) {
            throw new TextureAllocationException("Could not allocate texture of " + width + "x" + height + " for " + this.debugName);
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

    public void replaceImage(NativeImage newImage) {
        if (newImage.getWidth() == this.width && newImage.getHeight() == this.height) {
            this.copyTo(newImage, 0, 0, 0, this.width, this.height, 0, 0);
        } else {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + this.width + "x" + this.height + " with image of size " + newImage.getWidth() + "x" + newImage.getHeight()
            );
        }
    }

    public void copyTo(NativeImage image, int mipLevel, int destX, int destY, int width, int height, int srcX, int srcY) {
        if (mipLevel >= 0 && mipLevel < this.mipLevels) {
            if (srcX + width > image.getWidth() || srcY + height > image.getHeight()) {
                throw new IllegalArgumentException(
                    "Copy source ("
                        + image.getWidth()
                        + "x"
                        + image.getHeight()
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
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, image.getWidth());
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, srcX);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, srcY);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, image.getFormat().getChannelCount());
                GlStateManager._texSubImage2D(
                    GlConst.GL_TEXTURE_2D, mipLevel, destX, destY, width, height, image.getFormat().toGl(), GlConst.GL_UNSIGNED_BYTE, image.imageId()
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

    public void upload(IntBuffer buffer, NativeImage.Format format, int mipLevel, int x, int y, int width, int height) {
        if (mipLevel >= 0 && mipLevel < this.mipLevels) {
            if (width * height > buffer.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + buffer.remaining() + ", but copy is " + width + "x" + height + ")"
                );
            }

            if (x + width <= this.getMippedWidth(mipLevel) && y + height <= this.getMippedHeight(mipLevel)) {
                this.bindTexture();
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, width);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, format.getChannelCount());
                GlStateManager._texSubImage2D(3553, mipLevel, x, y, width, height, format.toGl(), 5121, buffer);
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

    public String getDebugName() {
        return this.debugName;
    }
}

