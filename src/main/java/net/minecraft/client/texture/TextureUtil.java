package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.channels.ReadableByteChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4277;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class TextureUtil {
    private static final Logger LOGGER = LogManager.getLogger();

    public static int getTexLevelParameter() {
        return GlStateManager.getTexLevelParameter();
    }

    public static void deleteTexture(int id) {
        GlStateManager.deleteTexture(id);
    }

    public static void prepareImage(int id, int width, int height) {
        method_19532(class_4277.class_4279.RGBA, id, 0, width, height);
    }

    public static void method_19531(class_4277.class_4279 enum_, int i, int j, int k) {
        method_19532(enum_, i, 0, j, k);
    }

    public static void prepareImage(int id, int maxLevel, int width, int height) {
        method_19532(class_4277.class_4279.RGBA, id, maxLevel, width, height);
    }

    public static void method_19532(class_4277.class_4279 enum_, int i, int j, int k, int l) {
        bindTexture(i);
        if (j >= 0) {
            GlStateManager.method_12294(3553, 33085, j);
            GlStateManager.method_12294(3553, 33082, 0);
            GlStateManager.method_12294(3553, 33083, j);
            GlStateManager.method_12293(3553, 34049, 0.0F);
        }

        for (int m = 0; m <= j; m++) {
            GlStateManager.method_12276(3553, m, enum_.method_19499(), k >> m, l >> m, 0, 6408, 5121, null);
        }
    }

    private static void bindTexture(int texture) {
        GlStateManager.bindTexture(texture);
    }

    @Deprecated
    public static int[] method_19534(ResourceManager resourceManager, Identifier identifier) throws IOException {
        try (
            Resource resource = resourceManager.getResource(identifier);
            class_4277 autoCloseable = class_4277.method_19472(resource.getInputStream());
        ) {
            return autoCloseable.method_19482();
        }
    }

    public static ByteBuffer method_19533(InputStream inputStream) throws IOException {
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
}

