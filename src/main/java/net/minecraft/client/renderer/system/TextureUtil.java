package net.minecraft.client.renderer.system;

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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TextureUtil {
    private static final Logger f_55606962 = LogManager.getLogger();
    public static final int f_35856338 = 0;
    private static final int f_39293431 = 8192;

    public static int m_92095050() {
        return GlStateManager.genTextures();
    }

    public static void m_63913887(int i) {
        GlStateManager.deleteTextures(i);
    }

    public static void m_31360690(int i, int j, int k) {
        m_61203225(NativeImage.InternalGlFormat.RGBA, i, 0, j, k);
    }

    public static void m_31947251(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k) {
        m_61203225(internalGlFormat, i, 0, j, k);
    }

    public static void m_46691186(int i, int j, int k, int l) {
        m_61203225(NativeImage.InternalGlFormat.RGBA, i, j, k, l);
    }

    public static void m_61203225(NativeImage.InternalGlFormat internalGlFormat, int i, int j, int k, int l) {
        m_95833410(i);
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

    private static void m_95833410(int i) {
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

    public static ByteBuffer m_21306410(InputStream inputStream) throws IOException {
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
            byteBuffer = m_21306410(inputStream);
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

    public static void m_78825757(String string, int i, int j, int k, int l) {
        m_95833410(i);

        for (int m = 0; m <= j; m++) {
            String string2 = string + "_" + m + ".png";
            int n = k >> m;
            int o = l >> m;

            try (NativeImage nativeImage = new NativeImage(n, o, false)) {
                nativeImage.downloadTexture(m, false);
                nativeImage.write(string2);
                f_55606962.debug("Exported png to: {}", new File(string2).getAbsolutePath());
            } catch (IOException iOException) {
                f_55606962.debug("Unable to write: ", iOException);
            }
        }
    }

    public static void m_50873293(IntBuffer intBuffer, int i, int j) {
        GL11.glPixelStorei(3312, 0);
        GL11.glPixelStorei(3313, 0);
        GL11.glPixelStorei(3314, 0);
        GL11.glPixelStorei(3315, 0);
        GL11.glPixelStorei(3316, 0);
        GL11.glPixelStorei(3317, 4);
        GL11.glTexImage2D(3553, 0, 6408, i, j, 0, 32993, 33639, intBuffer);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        GL11.glTexParameteri(3553, 10240, 9728);
        GL11.glTexParameteri(3553, 10241, 9729);
    }
}

