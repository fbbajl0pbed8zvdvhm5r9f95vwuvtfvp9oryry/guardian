package net.minecraft;

import java.io.EOFException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.channels.ReadableByteChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
class class_1050$class_1052 extends class_1050$class_1051 {
    private final ReadableByteChannel field_5229;
    private long field_5233 = MemoryUtil.nmemAlloc(128L);
    private int field_5232 = 128;
    private int field_5231;
    private int field_5230;

    private class_1050$class_1052(ReadableByteChannel readableByteChannel) {
        this.field_5229 = readableByteChannel;
    }

    private void method_4548(int i) throws IOException {
        ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(this.field_5233, this.field_5232);
        if (i + this.field_5230 > this.field_5232) {
            this.field_5232 = i + this.field_5230;
            byteBuffer = MemoryUtil.memRealloc(byteBuffer, this.field_5232);
            this.field_5233 = MemoryUtil.memAddress(byteBuffer);
        }

        ((Buffer)byteBuffer).position(this.field_5231);

        while (i + this.field_5230 > this.field_5231) {
            try {
                int j = this.field_5229.read(byteBuffer);
                if (j == -1) {
                    break;
                }
            } finally {
                this.field_5231 = byteBuffer.position();
            }
        }
    }

    @Override
    public int method_4544(long l, int i) throws IOException {
        this.method_4548(i);
        if (i + this.field_5230 > this.field_5231) {
            i = this.field_5231 - this.field_5230;
        }

        MemoryUtil.memCopy(this.field_5233 + this.field_5230, l, i);
        this.field_5230 += i;
        return i;
    }

    @Override
    public void method_4545(int i) throws IOException {
        if (i > 0) {
            this.method_4548(i);
            if (i + this.field_5230 > this.field_5231) {
                throw new EOFException("Can't skip past the EOF.");
            }
        }

        if (this.field_5230 + i < 0) {
            throw new IOException("Can't seek before the beginning: " + (this.field_5230 + i));
        }

        this.field_5230 += i;
    }

    @Override
    public void close() throws IOException {
        MemoryUtil.nmemFree(this.field_5233);
        this.field_5229.close();
    }
}

