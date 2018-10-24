package net.minecraft.client.render.texture;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TextureUtil {
    private static final Logger LOGGER = LogManager.getLogger();

    public static int genTextures() {
        return GlStateManager.genTextures();
    }

    public static void deleteTextures(int i) {
        GlStateManager.deleteTextures(i);
    }

    public static void prepare(int i, int j, int k) {
        prepare(NativeImage.InternalGlFormat.RGBA, i, 0, j, k);
    }

    public static void m_31947251(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k) {
        prepare(internalGlFormat, i, 0, j, k);
    }

    public static void m_46691186(int i, int j, int k, int l) {
        prepare(NativeImage.InternalGlFormat.RGBA, i, j, k, l);
    }

    public static void prepare(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k, int l) {
        bind(i);
        if (j >= 0) {
            GlStateManager.texParameter(3553, 33085, j);
            GlStateManager.texParameter(3553, 33082, 0);
            GlStateManager.texParameter(3553, 33083, j);
            GlStateManager.texParameter(3553, 34049, 0.0F);
        }

        for (int m = 0; m <= j; m++) {
            GlStateManager.texImage2D(3553, m, internalGlFormat.glFormat(), k >> m, l >> m, 0, 6408, 5121, null);
        }
    }

    private static void bind(int i) {
        GlStateManager.bindTexture(i);
    }

    @Deprecated
    public static int[] m_20280302(ResourceManager resourceManager, Identifier identifier) throws IOException {
        try (
            Resource resource = resourceManager.getResource(identifier);
            NativeImage nativeImage = NativeImage.read(resource.asStream());
        ) {
            return nativeImage.makePixelArray();
        }
    }

    public static ByteBuffer readResource(InputStream inputStream) throws IOException {
        ByteBuffer byteBuffer;
        if (inputStream instanceof FileInputStream) {
            FileInputStream fileInputStream = (FileInputStream)inputStream;
            FileChannel fileChannel = fileInputStream.getChannel();
            byteBuffer = MemoryUtil.memAlloc((int)fileChannel.size() + 1);

            while (fileChannel.read(byteBuffer) != -1) {
            }
        } else {
            byteBuffer = MemoryUtil.memAlloc(8192);
            ReadableByteChannel readableByteChannel = Channels.newChannel(inputStream);

            while (readableByteChannel.read(byteBuffer) != -1) {
                if (byteBuffer.remaining() == 0) {
                    byteBuffer = MemoryUtil.memRealloc(byteBuffer, byteBuffer.capacity() * 2);
                }
            }
        }

        return byteBuffer;
    }

    public static String m_34512681(InputStream inputStream) {
        ByteBuffer byteBuffer = null;

        try {
            byteBuffer = readResource(inputStream);
            int i = byteBuffer.position();
            ((Buffer)byteBuffer).rewind();
            return MemoryUtil.memASCII(byteBuffer, i);
        } catch (IOException var7) {
        } finally {
            if (byteBuffer != null) {
                MemoryUtil.memFree(byteBuffer);
            }
        }

        return null;
    }
}

