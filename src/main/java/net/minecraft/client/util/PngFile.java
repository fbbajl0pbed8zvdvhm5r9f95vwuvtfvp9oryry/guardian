package net.minecraft.client.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import java.nio.channels.Channels;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1050$class_1051;
import net.minecraft.class_1050$class_1052;
import net.minecraft.class_1050$class_1053;
import org.lwjgl.stb.STBIEOFCallback;
import org.lwjgl.stb.STBIIOCallbacks;
import org.lwjgl.stb.STBIReadCallback;
import org.lwjgl.stb.STBISkipCallback;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class PngFile {
    public final int width;
    public final int height;

    public PngFile(String string, InputStream inputStream) throws IOException {
        try (
            MemoryStack memoryStack = MemoryStack.stackPush();
            class_1050$class_1051 autoCloseable = method_4542(inputStream);
            STBIReadCallback sTBIReadCallback = STBIReadCallback.create(autoCloseable::method_4543);
            STBISkipCallback sTBISkipCallback = STBISkipCallback.create(autoCloseable::method_4547);
            STBIEOFCallback sTBIEOFCallback = STBIEOFCallback.create(autoCloseable::method_4546);
        ) {
            STBIIOCallbacks sTBIIOCallbacks = STBIIOCallbacks.mallocStack(memoryStack);
            sTBIIOCallbacks.read(sTBIReadCallback);
            sTBIIOCallbacks.skip(sTBISkipCallback);
            sTBIIOCallbacks.eof(sTBIEOFCallback);
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);
            IntBuffer intBuffer3 = memoryStack.mallocInt(1);
            if (!STBImage.stbi_info_from_callbacks(sTBIIOCallbacks, 0L, intBuffer, intBuffer2, intBuffer3)) {
                throw new IOException("Could not read info from the PNG file " + string + " " + STBImage.stbi_failure_reason());
            }

            this.width = intBuffer.get(0);
            this.height = intBuffer2.get(0);
        }
    }

    private static class_1050$class_1051 method_4542(InputStream inputStream) {
        return inputStream instanceof FileInputStream
            ? new class_1050$class_1053(((FileInputStream)inputStream).getChannel())
            : new class_1050$class_1052(Channels.newChannel(inputStream));
    }
}

