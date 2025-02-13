package com.mojang.blaze3d.textures;

import com.mojang.blaze3d.GpuOutOfMemoryException;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.nio.IntBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GpuTexture implements AutoCloseable {
    private final int id;
    private final TextureFormat format;
    private final int width;
    private final int height;
    private final int mipLevels;
    private final String label;
    private boolean closed;
    private AddressMode addressModeU = AddressMode.REPEAT;
    private AddressMode addressModeV = AddressMode.REPEAT;
    private FilterMode minFilter = FilterMode.NEAREST;
    private FilterMode magFilter = FilterMode.LINEAR;
    private boolean useMipmaps = true;
    private boolean modesDirty = true;

    public GpuTexture(@Nullable Supplier<String> supplier, TextureFormat textureFormat, int i, int j, int k) {
        this((String)null, textureFormat, i, j, k);
    }

    public GpuTexture(@Nullable String string, TextureFormat textureFormat, int i, int j, int k) {
        this.format = textureFormat;
        this.width = i;
        this.height = j;
        this.id = GlStateManager._genTexture();
        this.mipLevels = k;
        this.label = string == null ? String.valueOf(this.id) : string;
        if (k < 1) {
            throw new IllegalArgumentException("mipLevels must be at least 1");
        }

        this.bind();
        GlStateManager._texParameter(3553, 33085, k - 1);
        GlStateManager._texParameter(3553, 33082, 0);
        GlStateManager._texParameter(3553, 33083, k - 1);
        if (textureFormat == TextureFormat.DEPTH32) {
            GlStateManager._texParameter(3553, 34892, 0);
        }

        for (int l = 0; l < k; l++) {
            GlStateManager._texImage2D(
                3553, l, textureFormat.glInternalFormatId(), i >> l, j >> l, 0, textureFormat.glExternalFormatId(), textureFormat.glType(), null
            );
        }

        int m = GlStateManager._getError();
        if (m == 1285) {
            throw new GpuOutOfMemoryException("Could not allocate texture of " + i + "x" + j + " for " + this.label);
        }

        if (m != 0) {
            throw new IllegalStateException("OpenGL error " + m);
        }
    }

    public int getWidth(int i) {
        return this.width >> i;
    }

    public int getHeight(int i) {
        return this.height >> i;
    }

    public int getMipLevels() {
        return this.mipLevels;
    }

    public TextureFormat getFormat() {
        return this.format;
    }

    public void setAddressMode(AddressMode addressMode) {
        this.setAddressMode(addressMode, addressMode);
    }

    public void setAddressMode(AddressMode addressMode, AddressMode addressMode2) {
        this.addressModeU = addressMode;
        this.addressModeV = addressMode2;
        this.modesDirty = true;
    }

    public void setTextureFilter(FilterMode filterMode, boolean bl) {
        this.setTextureFilter(filterMode, filterMode, bl);
    }

    public void setTextureFilter(FilterMode filterMode, FilterMode filterMode2, boolean bl) {
        this.minFilter = filterMode;
        this.magFilter = filterMode2;
        this.useMipmaps = bl;
        this.modesDirty = true;
    }

    public void write(NativeImage nativeImage) {
        if (nativeImage.getWidth() == this.width && nativeImage.getHeight() == this.height) {
            this.write(nativeImage, 0, 0, 0, this.width, this.height, 0, 0);
        } else {
            throw new IllegalArgumentException(
                "Cannot replace texture of size "
                    + this.width
                    + "x"
                    + this.height
                    + " with image of size "
                    + nativeImage.getWidth()
                    + "x"
                    + nativeImage.getHeight()
            );
        }
    }

    public void write(NativeImage nativeImage, int i, int j, int k, int l, int m, int n, int o) {
        if (i >= 0 && i < this.mipLevels) {
            if (n + l > nativeImage.getWidth() || o + m > nativeImage.getHeight()) {
                throw new IllegalArgumentException(
                    "Copy source ("
                        + nativeImage.getWidth()
                        + "x"
                        + nativeImage.getHeight()
                        + ") is not large enough to read a rectangle of "
                        + l
                        + "x"
                        + m
                        + " from "
                        + n
                        + "x"
                        + o
                );
            }

            if (j + l <= this.getWidth(i) && k + m <= this.getHeight(i)) {
                this.bind();
                GlStateManager._pixelStore(3314, nativeImage.getWidth());
                GlStateManager._pixelStore(3316, n);
                GlStateManager._pixelStore(3315, o);
                GlStateManager._pixelStore(3317, nativeImage.format().components());
                GlStateManager._texSubImage2D(3553, i, j, k, l, m, nativeImage.format().glFormat(), 5121, nativeImage.getPointer());
            } else {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + l
                        + "x"
                        + m
                        + ") is not large enough to write a rectangle of "
                        + l
                        + "x"
                        + m
                        + " at "
                        + j
                        + "x"
                        + k
                        + " (at mip level "
                        + i
                        + ")"
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + i + ", must be >= 0 and < " + this.mipLevels);
        }
    }

    public void write(IntBuffer intBuffer, NativeImage.Format format, int i, int j, int k, int l, int m) {
        if (i >= 0 && i < this.mipLevels) {
            if (l * m > intBuffer.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + intBuffer.remaining() + ", but copy is " + l + "x" + m + ")"
                );
            }

            if (j + l <= this.getWidth(i) && k + m <= this.getHeight(i)) {
                this.bind();
                GlStateManager._pixelStore(3314, l);
                GlStateManager._pixelStore(3316, 0);
                GlStateManager._pixelStore(3315, 0);
                GlStateManager._pixelStore(3317, format.components());
                GlStateManager._texSubImage2D(3553, i, j, k, l, m, format.glFormat(), 5121, intBuffer);
            } else {
                throw new IllegalArgumentException(
                    "Dest texture (" + l + "x" + m + ") is not large enough to write a rectangle of " + l + "x" + m + " at " + j + "x" + k
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + this.mipLevels);
        }
    }

    public void bind() {
        GlStateManager._bindTexture(this.id);
        if (this.modesDirty) {
            GlStateManager._texParameter(3553, 10242, this.addressModeU.id);
            GlStateManager._texParameter(3553, 10243, this.addressModeV.id);
            switch (this.minFilter) {
                case NEAREST:
                    GlStateManager._texParameter(3553, 10241, this.useMipmaps ? 9986 : 9728);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(3553, 10241, this.useMipmaps ? 9987 : 9729);
            }

            switch (this.magFilter) {
                case NEAREST:
                    GlStateManager._texParameter(3553, 10240, 9728);
                    break;
                case LINEAR:
                    GlStateManager._texParameter(3553, 10240, 9729);
            }

            this.modesDirty = false;
        }
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            GlStateManager._deleteTexture(this.id);
        }
    }

    public int glId() {
        return this.id;
    }

    public String getLabel() {
        return this.label;
    }
}

