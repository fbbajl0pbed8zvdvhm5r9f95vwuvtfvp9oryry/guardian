package net.minecraft;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
class class_1050$class_1053 extends class_1050$class_1051 {
    private final SeekableByteChannel field_5234;

    private class_1050$class_1053(SeekableByteChannel seekableByteChannel) {
        this.field_5234 = seekableByteChannel;
    }

    @Override
    public int method_4544(long l, int i) throws IOException {
        ByteBuffer byteBuffer = MemoryUtil.memByteBuffer(l, i);
        return this.field_5234.read(byteBuffer);
    }

    @Override
    public void method_4545(int i) throws IOException {
        this.field_5234.position(this.field_5234.position() + i);
    }

    @Override
    public int method_4546(long l) {
        return super.method_4546(l) != 0 && this.field_5234.isOpen() ? 1 : 0;
    }

    @Override
    public void close() throws IOException {
        this.field_5234.close();
    }
}

