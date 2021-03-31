package com.mojang.blaze3d.platform;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import java.util.concurrent.ThreadLocalRandom;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
@DontObfuscate
public class TextureUtil {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int MIN_MIPMAP_LEVEL = 0;
    private static final int DEFAULT_IMAGE_BUFFER_SIZE = 8192;

    public static int generateTextureId() {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            int[] is = new int[ThreadLocalRandom.current().nextInt(15) + 1];
            GlStateManager._genTextures(is);
            int i = GlStateManager._genTexture();
            GlStateManager._deleteTextures(is);
            return i;
        } else {
            return GlStateManager._genTexture();
        }
    }

    public static void releaseTextureId(int i) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        GlStateManager._deleteTexture(i);
    }

    public static void prepareImage(int i, int j, int k) {
        prepareImage(NativeImage.InternalGlFormat.RGBA, i, 0, j, k);
    }

    public static void prepareImage(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k) {
        prepareImage(internalGlFormat, i, 0, j, k);
    }

    public static void prepareImage(int i, int j, int k, int l) {
        prepareImage(NativeImage.InternalGlFormat.RGBA, i, j, k, l);
    }

    public static void prepareImage(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k, int l) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        bind(i);
        if (j >= 0) {
            GlStateManager._texParameter(3553, 33085, j);
            GlStateManager._texParameter(3553, 33082, 0);
            GlStateManager._texParameter(3553, 33083, j);
            GlStateManager._texParameter(3553, 34049, 0.0F);
        }

        for(int m = 0; m <= j; ++m) {
            GlStateManager._texImage2D(3553, m, internalGlFormat.glFormat(), k >> m, l >> m, 0, 6408, 5121, (IntBuffer)null);
        }

    }

    private static void bind(int i) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThreadOrInit);
        GlStateManager._bindTexture(i);
    }

    public static ByteBuffer readResource(InputStream inputStream) throws IOException {
        ByteBuffer byteBuffer2;
        if (inputStream instanceof FileInputStream) {
            FileInputStream fileInputStream = (FileInputStream)inputStream;
            FileChannel fileChannel = fileInputStream.getChannel();
            byteBuffer2 = MemoryUtil.memAlloc((int)fileChannel.size() + 1);

            while(true) {
                if (fileChannel.read(byteBuffer2) != -1) {
                    continue;
                }
            }
        } else {
            byteBuffer2 = MemoryUtil.memAlloc(8192);
            ReadableByteChannel readableByteChannel = Channels.newChannel(inputStream);

            while(readableByteChannel.read(byteBuffer2) != -1) {
                if (byteBuffer2.remaining() == 0) {
                    byteBuffer2 = MemoryUtil.memRealloc(byteBuffer2, byteBuffer2.capacity() * 2);
                }
            }
        }

        return byteBuffer2;
    }

    @Nullable
    public static String readResourceAsString(InputStream inputStream) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        ByteBuffer byteBuffer = null;

        try {
            byteBuffer = readResource(inputStream);
            int i = byteBuffer.position();
            byteBuffer.rewind();
            String var3 = MemoryUtil.memASCII(byteBuffer, i);
            return var3;
        } catch (IOException var7) {
        } finally {
            if (byteBuffer != null) {
                MemoryUtil.memFree((Buffer)byteBuffer);
            }

        }

        return null;
    }

    public static void writeAsPNG(String string, int i, int j, int k, int l) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        bind(i);

        for(int m = 0; m <= j; ++m) {
            String string2 = string + "_" + m + ".png";
            int n = k >> m;
            int o = l >> m;

            try {
                NativeImage nativeImage = new NativeImage(n, o, false);
                Throwable var10 = null;

                try {
                    nativeImage.downloadTexture(m, false);
                    nativeImage.writeToFile(string2);
                    LOGGER.debug((String)"Exported png to: {}", (Object)(new File(string2)).getAbsolutePath());
                } catch (Throwable var20) {
                    var10 = var20;
                    throw var20;
                } finally {
                    if (nativeImage != null) {
                        if (var10 != null) {
                            try {
                                nativeImage.close();
                            } catch (Throwable var19) {
                                var10.addSuppressed(var19);
                            }
                        } else {
                            nativeImage.close();
                        }
                    }

                }
            } catch (IOException var22) {
                LOGGER.debug((String)"Unable to write: ", (Throwable)var22);
            }
        }

    }

    public static void initTexture(IntBuffer intBuffer, int i, int j) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        GL11.glPixelStorei(3312, 0);
        GL11.glPixelStorei(3313, 0);
        GL11.glPixelStorei(3314, 0);
        GL11.glPixelStorei(3315, 0);
        GL11.glPixelStorei(3316, 0);
        GL11.glPixelStorei(3317, 4);
        GL11.glTexImage2D(3553, 0, 6408, i, j, 0, 32993, 33639, (IntBuffer)intBuffer);
        GL11.glTexParameteri(3553, 10240, 9728);
        GL11.glTexParameteri(3553, 10241, 9729);
    }
}

