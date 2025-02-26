package net.minecraft;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Collection;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.BlendPrograms;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureType;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.ColorHelper;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class class_10860 implements class_10881 {
    private static final Logger field_57843 = LogUtils.getLogger();
    private final class_10865 field_57844;
    private final int field_57845;
    private final int field_57846;
    @Nullable
    private ShaderPipeline field_57847;
    private boolean field_57848;
    @Nullable
    private ShaderProgram field_57849;

    protected class_10860(class_10865 lvt1) {
        this.field_57844 = lvt1;
        this.field_57845 = lvt1.method_68401().method_68431();
        this.field_57846 = lvt1.method_68401().method_68431();
    }

    @Override
    public class_10883 method_68367(DrawableTexture drawableTexture, OptionalInt optionalInt) {
        return this.method_68368(drawableTexture, optionalInt, null, OptionalDouble.empty());
    }

    @Override
    public class_10883 method_68368(
        DrawableTexture drawableTexture, OptionalInt optionalInt, @Nullable DrawableTexture drawableTexture2, OptionalDouble optionalDouble
    ) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (optionalDouble.isPresent() && drawableTexture2 == null) {
            field_57843.warn("Depth clear value was provided but no depth texture is being used");
        }

        this.field_57848 = true;
        int i = ((class_10868)drawableTexture).method_68426(this.field_57844.method_68401(), drawableTexture2);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        int j = 0;
        if (optionalInt.isPresent()) {
            int k = optionalInt.getAsInt();
            GL11.glClearColor(ColorHelper.getRedFloat(k), ColorHelper.getGreenFloat(k), ColorHelper.getBlueFloat(k), ColorHelper.getAlphaFloat(k));
            j |= 16384;
        }

        if (drawableTexture2 != null && optionalDouble.isPresent()) {
            GL11.glClearDepth(optionalDouble.getAsDouble());
            j |= 256;
        }

        if (j != 0) {
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(j);
        }

        GlStateManager._viewport(0, 0, drawableTexture.getMippedWidth(0), drawableTexture.getMippedHeight(0));
        return new class_10866(this, drawableTexture2 != null);
    }

    @Override
    public void method_68359(DrawableTexture drawableTexture, int i) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (drawableTexture.getType() == TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a depth texture as a color texture!");
        }

        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, this.field_57846);
        this.field_57844.method_68401().method_68432(this.field_57846, ((class_10868)drawableTexture).field_57882, 0, 0);
        GL11.glClearColor(ColorHelper.getRedFloat(i), ColorHelper.getGreenFloat(i), ColorHelper.getBlueFloat(i), ColorHelper.getAlphaFloat(i));
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void method_68360(DrawableTexture drawableTexture, int i, DrawableTexture drawableTexture2, double d) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (drawableTexture.getType() == TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a depth texture as a color texture!");
        }

        if (drawableTexture2.getType() != TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a color texture as a depth texture!");
        }

        int j = ((class_10868)drawableTexture).method_68426(this.field_57844.method_68401(), drawableTexture2);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, j);
        GL11.glClearDepth(d);
        GL11.glClearColor(ColorHelper.getRedFloat(i), ColorHelper.getGreenFloat(i), ColorHelper.getBlueFloat(i), ColorHelper.getAlphaFloat(i));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void method_68358(DrawableTexture drawableTexture, double d) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (drawableTexture.getType() != TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a color texture as a depth texture!");
        }

        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, this.field_57846);
        GL11.glDrawBuffer(0);
        this.field_57844.method_68401().method_68432(this.field_57846, 0, ((class_10868)drawableTexture).field_57882, 0);
        GL11.glClearDepth(d);
        GlStateManager._depthMask(true);
        GlStateManager._clear(256);
        GL11.glDrawBuffer(36064);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void method_68350(GpuBuffer gpuBuffer, ByteBuffer byteBuffer, int i) {
        class_10859 gpuBuffer2 = (class_10859)gpuBuffer;
        if (gpuBuffer2.field_57839) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!gpuBuffer2.method_68343().method_68342()) {
            throw new IllegalStateException("Buffer is not writable");
        }

        int j = byteBuffer.remaining();
        if (j + i > gpuBuffer2.size) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + j
                    + " bytes at offset "
                    + i
                    + " to "
                    + gpuBuffer2.size
                    + " size buffer)"
            );
        }

        GlStateManager._glBindBuffer(GlConst.toGl(gpuBuffer2.getTarget()), gpuBuffer2.field_57842);
        if (gpuBuffer2.field_57840) {
            GlStateManager._glBufferSubData(GlConst.toGl(gpuBuffer2.getTarget()), i, byteBuffer);
        } else if (i == 0 && j == gpuBuffer2.size) {
            GlStateManager._glBufferData(GlConst.toGl(gpuBuffer2.getTarget()), byteBuffer, GlConst.toGl(gpuBuffer2.method_68343()));
            class_10859.field_57838.malloc(gpuBuffer2.field_57842, gpuBuffer2.size);
            gpuBuffer2.field_57840 = true;
            this.field_57844.method_68377().method_68371(gpuBuffer2);
        } else {
            GlStateManager._glBufferData(GlConst.toGl(gpuBuffer2.getTarget()), gpuBuffer2.size, GlConst.toGl(gpuBuffer2.method_68343()));
            GlStateManager._glBufferSubData(GlConst.toGl(gpuBuffer2.getTarget()), i, byteBuffer);
            class_10859.field_57838.malloc(gpuBuffer2.field_57842, gpuBuffer2.size);
            gpuBuffer2.field_57840 = true;
            this.field_57844.method_68377().method_68371(gpuBuffer2);
        }
    }

    @Override
    public void method_68348(GpuBuffer gpuBuffer, int i) {
        class_10859 gpuBuffer2 = (class_10859)gpuBuffer;
        if (gpuBuffer2.field_57839) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (gpuBuffer2.field_57840) {
            class_10859.field_57838.free(gpuBuffer2.field_57842);
        }

        gpuBuffer2.size = i;
        if (gpuBuffer2.method_68343().method_68342()) {
            gpuBuffer2.field_57840 = false;
        } else {
            GlStateManager._glBindBuffer(GlConst.toGl(gpuBuffer2.getTarget()), gpuBuffer2.field_57842);
            GlStateManager._glBufferData(GlConst.toGl(gpuBuffer2.getTarget()), i, GlConst.toGl(gpuBuffer2.method_68343()));
            class_10859.field_57838.malloc(gpuBuffer2.field_57842, i);
            gpuBuffer2.field_57840 = true;
            this.field_57844.method_68377().method_68371(gpuBuffer2);
        }
    }

    @Override
    public GpuBuffer.class_10858 method_68347(GpuBuffer gpuBuffer) {
        return this.method_68349(gpuBuffer, 0, gpuBuffer.getSize());
    }

    @Override
    public GpuBuffer.class_10858 method_68349(GpuBuffer gpuBuffer, int i, int j) {
        class_10859 gpuBuffer2 = (class_10859)gpuBuffer;
        if (gpuBuffer2.field_57839) {
            throw new IllegalStateException("Buffer already closed");
        } else if (!gpuBuffer2.method_68343().method_68341()) {
            throw new IllegalStateException("Buffer is not readable");
        } else if (i + j > gpuBuffer2.size) {
            throw new IllegalArgumentException(
                "Cannot read more data than this buffer can hold (attempting to read "
                    + j
                    + " bytes at offset "
                    + i
                    + " from "
                    + gpuBuffer2.size
                    + " size buffer)"
            );
        } else {
            GlStateManager.clearGlErrors();
            GlStateManager._glBindBuffer(GlConst.toGl(gpuBuffer2.getTarget()), gpuBuffer2.field_57842);
            ByteBuffer byteBuffer = GlStateManager._glMapBufferRange(GlConst.toGl(gpuBuffer2.getTarget()), i, j, 1);
            if (byteBuffer == null) {
                throw new IllegalStateException("Can't read buffer, opengl error " + GlStateManager._getError());
            } else {
                return new class_10859.ReadResult(GlConst.toGl(gpuBuffer2.getTarget()), byteBuffer);
            }
        }
    }

    @Override
    public void method_68363(DrawableTexture drawableTexture, NativeImage nativeImage) {
        int i = drawableTexture.getMippedWidth(0);
        int j = drawableTexture.getMippedHeight(0);
        if (nativeImage.getWidth() == i && nativeImage.getHeight() == j) {
            this.method_68364(drawableTexture, nativeImage, 0, 0, 0, i, j, 0, 0);
        } else {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + i + "x" + j + " with image of size " + nativeImage.getWidth() + "x" + nativeImage.getHeight()
            );
        }
    }

    @Override
    public void method_68364(DrawableTexture drawableTexture, NativeImage nativeImage, int i, int j, int k, int l, int m, int n, int o) {
        if (i >= 0 && i < drawableTexture.getMipLevels()) {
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

            if (j + l <= drawableTexture.getMippedWidth(i) && k + m <= drawableTexture.getMippedHeight(i)) {
                GlStateManager._bindTexture(((class_10868)drawableTexture).field_57882);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, nativeImage.getWidth());
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, n);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, o);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, nativeImage.getFormat().getChannelCount());
                GlStateManager._texSubImage2D(
                    GlConst.GL_TEXTURE_2D, i, j, k, l, m, GlConst.toGl(nativeImage.getFormat()), GlConst.GL_UNSIGNED_BYTE, nativeImage.imageId()
                );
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
            throw new IllegalArgumentException("Invalid mipLevel " + i + ", must be >= 0 and < " + drawableTexture.getMipLevels());
        }
    }

    @Override
    public void method_68366(DrawableTexture drawableTexture, IntBuffer intBuffer, NativeImage.Format format, int i, int j, int k, int l, int m) {
        if (i >= 0 && i < drawableTexture.getMipLevels()) {
            if (l * m > intBuffer.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + intBuffer.remaining() + ", but copy is " + l + "x" + m + ")"
                );
            }

            if (j + l <= drawableTexture.getMippedWidth(i) && k + m <= drawableTexture.getMippedHeight(i)) {
                GlStateManager._bindTexture(((class_10868)drawableTexture).field_57882);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, l);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, format.getChannelCount());
                GlStateManager._texSubImage2D(3553, i, j, k, l, m, GlConst.toGl(format), 5121, intBuffer);
            } else {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + drawableTexture.getMippedWidth(i)
                        + "x"
                        + drawableTexture.getMippedHeight(i)
                        + ") is not large enough to write a rectangle of "
                        + l
                        + "x"
                        + m
                        + " at "
                        + j
                        + "x"
                        + k
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + drawableTexture.getMipLevels());
        }
    }

    @Override
    public void method_68361(DrawableTexture drawableTexture, GpuBuffer gpuBuffer, int i, Runnable runnable, int j) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.method_68362(drawableTexture, gpuBuffer, i, runnable, j, 0, 0, drawableTexture.getMippedWidth(j), drawableTexture.getMippedHeight(j));
    }

    @Override
    public void method_68362(DrawableTexture drawableTexture, GpuBuffer gpuBuffer, int i, Runnable runnable, int j, int k, int l, int m, int n) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (j >= 0 && j < drawableTexture.getMipLevels()) {
            if (drawableTexture.getMippedWidth(j) * drawableTexture.getMippedHeight(j) * drawableTexture.getType().getPixelSize() + i > gpuBuffer.getSize()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + gpuBuffer.getSize()
                        + " is not large enough to hold "
                        + m
                        + "x"
                        + n
                        + " pixels ("
                        + drawableTexture.getType().getPixelSize()
                        + " bytes each) starting from offset "
                        + i
                );
            }

            if (gpuBuffer.getTarget() != GlBufferTarget.PIXEL_PACK) {
                throw new IllegalArgumentException("Buffer of type " + gpuBuffer.getTarget() + " cannot be used to retrieve a texture");
            }

            if (k + m <= drawableTexture.getMippedWidth(j) && l + n <= drawableTexture.getMippedHeight(j)) {
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.field_57845);
                GlStateManager._glBindBuffer(GlConst.toGl(gpuBuffer.getTarget()), ((class_10859)gpuBuffer).field_57842);
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((class_10868)drawableTexture).method_68427(), j
                );
                GlStateManager._pixelStore(3330, m);
                GlStateManager._readPixels(k, l, m, n, GlConst.toGlExternalId(drawableTexture.getType()), GlConst.toGlType(drawableTexture.getType()), i);
                RenderSystem.queueFencedTask(runnable);
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
                GlStateManager._glBindBuffer(GlConst.toGl(gpuBuffer.getTarget()), 0);
                int o = GlStateManager._getError();
                if (o != 0) {
                    throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + drawableTexture.getName() + ": GL error " + o);
                }
            } else {
                throw new IllegalArgumentException(
                    "Copy source texture ("
                        + drawableTexture.getMippedWidth(j)
                        + "x"
                        + drawableTexture.getMippedHeight(j)
                        + ") is not large enough to read a rectangle of "
                        + m
                        + "x"
                        + n
                        + " from "
                        + k
                        + ","
                        + l
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + j + ", must be >= 0 and < " + drawableTexture.getMipLevels());
        }
    }

    @Override
    public void method_68365(DrawableTexture drawableTexture, DrawableTexture drawableTexture2, int i, int j, int k, int l, int m, int n, int o) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (i >= 0 && i < drawableTexture.getMipLevels() && i < drawableTexture2.getMipLevels()) {
            if (j + n > drawableTexture2.getMippedWidth(i) || k + o > drawableTexture2.getMippedHeight(i)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + drawableTexture2.getMippedWidth(i)
                        + "x"
                        + drawableTexture2.getMippedHeight(i)
                        + ") is not large enough to write a rectangle of "
                        + n
                        + "x"
                        + o
                        + " at "
                        + j
                        + "x"
                        + k
                );
            }

            if (l + n <= drawableTexture.getMippedWidth(i) && m + o <= drawableTexture.getMippedHeight(i)) {
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.field_57845);
                GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, this.field_57846);
                boolean bl = drawableTexture.getType() == TextureType.DEPTH32;
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_READ_FRAMEBUFFER,
                    bl ? GlConst.GL_DEPTH_ATTACHMENT : GlConst.GL_COLOR_ATTACHMENT0,
                    GlConst.GL_TEXTURE_2D,
                    ((class_10868)drawableTexture).method_68427(),
                    i
                );
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_DRAW_FRAMEBUFFER,
                    bl ? GlConst.GL_DEPTH_ATTACHMENT : GlConst.GL_COLOR_ATTACHMENT0,
                    GlConst.GL_TEXTURE_2D,
                    ((class_10868)drawableTexture2).method_68427(),
                    i
                );
                GlStateManager._glBlitFrameBuffer(l, m, n, o, j, k, n, o, bl ? 256 : 16384, GlConst.GL_NEAREST);
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
                GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, 0);
                int p = GlStateManager._getError();
                if (p != 0) {
                    throw new IllegalStateException(
                        "Couldn't perform copyToTexture for texture " + drawableTexture.getName() + " to " + drawableTexture2.getName() + ": GL error " + p
                    );
                }
            } else {
                throw new IllegalArgumentException(
                    "Source texture ("
                        + drawableTexture.getMippedWidth(i)
                        + "x"
                        + drawableTexture.getMippedHeight(i)
                        + ") is not large enough to read a rectangle of "
                        + n
                        + "x"
                        + o
                        + " at "
                        + l
                        + "x"
                        + m
                );
            }
        } else {
            throw new IllegalArgumentException(
                "Invalid mipLevel " + i + ", must be >= 0 and < " + drawableTexture.getMipLevels() + " and < " + drawableTexture2.getMipLevels()
            );
        }
    }

    @Override
    public void method_68357(DrawableTexture drawableTexture) {
        if (this.field_57848) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.field_57846);
        GlStateManager._glFramebufferTexture2D(
            GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((class_10868)drawableTexture).method_68427(), 0
        );
        GlStateManager._glBlitFrameBuffer(
            0,
            0,
            drawableTexture.getMippedWidth(0),
            drawableTexture.getMippedHeight(0),
            0,
            0,
            drawableTexture.getMippedWidth(0),
            drawableTexture.getMippedHeight(0),
            16384,
            GlConst.GL_NEAREST
        );
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
    }

    protected void method_68355(class_10866 autoCloseable, Collection<class_10883.class_10884> collection) {
        if (this.method_68351(autoCloseable)) {
            for (class_10883.class_10884 record : collection) {
                autoCloseable.method_68411(record.indexBuffer(), record.indexType());
                autoCloseable.method_68410(record.slot(), record.vertexBuffer());
                if (class_10866.field_57867) {
                    if (autoCloseable.field_57870 == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (autoCloseable.field_57869[0] == null) {
                        throw new IllegalStateException("Missing vertex buffer at slot 0");
                    }
                }

                Consumer<class_10883.class_10885> consumer = record.uniformUploaderConsumer();
                if (consumer != null) {
                    consumer.accept((string, fs) -> {
                        GlUniform glUniform = autoCloseable.field_57868.program().getUniform(string);
                        if (glUniform != null) {
                            glUniform.set(fs);
                            glUniform.upload();
                        }
                    });
                }

                this.method_68353(autoCloseable, record.firstIndex(), record.indexCount(), record.indexType(), autoCloseable.field_57868);
            }
        }
    }

    protected void method_68352(class_10866 autoCloseable, int i, int j, @Nullable VertexFormat.IndexType indexType) {
        if (this.method_68351(autoCloseable)) {
            if (class_10866.field_57867) {
                if (autoCloseable.field_57870 == null && indexType != null) {
                    throw new IllegalStateException("Missing index buffer");
                }

                if (autoCloseable.field_57869[0] == null) {
                    throw new IllegalStateException("Missing vertex buffer at slot 0");
                }
            }

            this.method_68353(autoCloseable, i, j, indexType, autoCloseable.field_57868);
        }
    }

    private void method_68353(class_10866 autoCloseable, int i, int j, @Nullable VertexFormat.IndexType indexType, class_10867 record) {
        this.field_57844.method_68402().method_68428(record.info().getFormat(), (class_10859)autoCloseable.field_57869[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(GlConst.GL_ELEMENT_ARRAY_BUFFER, ((class_10859)autoCloseable.field_57870).field_57842);
            GlStateManager._drawElements(GlConst.toGl(record.info().getDrawMode()), j, GlConst.toGl(indexType), (long)i * indexType.size);
        } else {
            GlStateManager._drawArrays(GlConst.toGl(record.info().getDrawMode()), i, j);
        }
    }

    private boolean method_68351(class_10866 autoCloseable) {
        if (class_10866.field_57867) {
            if (autoCloseable.field_57868 == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }

            if (autoCloseable.field_57868.program() == ShaderProgram.INVALID) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }

            for (ShaderPipeline.Uniform uniform : autoCloseable.field_57868.info().getGlUniforms()) {
                Object object = autoCloseable.field_57873.get(uniform.name());
                if (object == null && !ShaderProgram.field_57863.contains(uniform.name())) {
                    throw new IllegalStateException("Missing uniform " + uniform.name() + " (should be " + uniform.type() + ")");
                }
            }

            for (String string : autoCloseable.field_57868.info().getSamples()) {
                if (!autoCloseable.field_57874.containsKey(string)) {
                    throw new IllegalStateException("Missing sampler " + string);
                }
            }

            if (autoCloseable.field_57868.info().method_68442() && !autoCloseable.method_68407()) {
                field_57843.warn(
                    "Render pipeline {} wants a depth texture but none was provided - this is probably a bug", autoCloseable.field_57868.info().getId()
                );
            }
        } else if (autoCloseable.field_57868 == null || autoCloseable.field_57868.program() == ShaderProgram.INVALID) {
            return false;
        }

        ShaderPipeline shaderPipeline = autoCloseable.field_57868.info();
        ShaderProgram shaderProgram = autoCloseable.field_57868.program();

        for (ShaderPipeline.Uniform uniform2 : shaderPipeline.getGlUniforms()) {
            if (autoCloseable.field_57875.contains(uniform2.name())) {
                Object object2 = autoCloseable.field_57873.get(uniform2.name());
                if (object2 instanceof int[]) {
                    shaderProgram.getUniformOrDefault(uniform2.name()).method_68344((int[])object2);
                } else if (object2 instanceof float[]) {
                    shaderProgram.getUniformOrDefault(uniform2.name()).set((float[])object2);
                } else if (object2 != null) {
                    throw new IllegalStateException("Unknown uniform type - expected " + uniform2.type() + ", found " + object2);
                }
            }
        }

        autoCloseable.field_57875.clear();
        this.method_68356(shaderPipeline);
        boolean bl = this.field_57849 != shaderProgram;
        if (bl) {
            GlStateManager._glUseProgram(shaderProgram.getGlRef());
            this.field_57849 = shaderProgram;
        }

        IntList intList = shaderProgram.method_68405();

        for (int i = 0; i < shaderPipeline.getSamples().size(); i++) {
            String string2 = shaderPipeline.getSamples().get(i);
            class_10868 drawableTexture = (class_10868)autoCloseable.field_57874.get(string2);
            if (drawableTexture != null) {
                if (bl || autoCloseable.field_57876.contains(string2)) {
                    int j = intList.getInt(i);
                    GlUniform.setUniform(j, i);
                    RenderSystem.activeTexture(GlConst.GL_TEXTURE0 + i);
                }

                GlStateManager._bindTexture(drawableTexture.method_68427());
                drawableTexture.method_68424();
            }
        }

        Window window = MinecraftClient.getInstance() == null ? null : MinecraftClient.getInstance().getWindow();
        shaderProgram.initializeUniforms(
            shaderPipeline.getDrawMode(),
            RenderSystem.getModelViewMatrix(),
            RenderSystem.getProjectionMatrix(),
            window == null ? 0.0F : window.getFramebufferWidth(),
            window == null ? 0.0F : window.getFramebufferHeight()
        );

        for (GlUniform glUniform : shaderProgram.method_68406()) {
            glUniform.upload();
        }

        if (autoCloseable.field_57872.method_68455()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox(
                autoCloseable.field_57872.method_68456(),
                autoCloseable.field_57872.method_68457(),
                autoCloseable.field_57872.method_68458(),
                autoCloseable.field_57872.method_68459()
            );
        } else {
            GlStateManager._disableScissorTest();
        }

        return true;
    }

    private void method_68356(ShaderPipeline shaderPipeline) {
        if (this.field_57847 != shaderPipeline) {
            this.field_57847 = shaderPipeline;
            if (shaderPipeline.method_68433() != DepthTestState.NO_DEPTH_TEST) {
                GlStateManager._enableDepthTest();
                GlStateManager._depthFunc(GlConst.toGl(shaderPipeline.method_68433()));
            } else {
                GlStateManager._disableDepthTest();
            }

            if (shaderPipeline.hasCulling()) {
                GlStateManager._enableCull();
            } else {
                GlStateManager._disableCull();
            }

            if (shaderPipeline.method_68436().isPresent()) {
                GlStateManager._enableBlend();
                BlendPrograms blendPrograms = shaderPipeline.method_68436().get();
                GlStateManager._blendFuncSeparate(
                    GlConst.toGl(blendPrograms.sourceColor()),
                    GlConst.toGl(blendPrograms.destColor()),
                    GlConst.toGl(blendPrograms.sourceAlpha()),
                    GlConst.toGl(blendPrograms.destAlpha())
                );
            } else {
                GlStateManager._disableBlend();
            }

            GlStateManager._polygonMode(1032, GlConst.toGl(shaderPipeline.method_68434()));
            GlStateManager._depthMask(shaderPipeline.method_68439());
            GlStateManager._colorMask(
                shaderPipeline.method_68437(), shaderPipeline.method_68437(), shaderPipeline.method_68437(), shaderPipeline.method_68438()
            );
            if (shaderPipeline.method_68441() == 0.0F && shaderPipeline.method_68440() == 0.0F) {
                GlStateManager._disablePolygonOffset();
            } else {
                GlStateManager._polygonOffset(shaderPipeline.method_68440(), shaderPipeline.method_68441());
                GlStateManager._enablePolygonOffset();
            }

            switch (shaderPipeline.method_68435()) {
                case NONE:
                    GlStateManager._disableColorLogicOp();
                    break;
                case OR_REVERSE:
                    GlStateManager._enableColorLogicOp();
                    GlStateManager._logicOp(5387);
            }
        }
    }

    public void method_68346() {
        this.field_57848 = false;
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    protected class_10865 method_68369() {
        return this.field_57844;
    }
}

