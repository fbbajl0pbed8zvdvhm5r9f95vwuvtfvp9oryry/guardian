package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.InputStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.List;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public class C_05141817 implements C_80178284 {
    private long f_88938178;
    private final AudioFormat f_99936711;
    private final InputStream f_90945036;
    private ByteBuffer f_25397293 = MemoryUtil.memAlloc(8192);

    public C_05141817(InputStream inputStream) throws IOException {
        this.f_90945036 = inputStream;
        ((Buffer)this.f_25397293).limit(0);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);

            while (this.f_88938178 == 0L) {
                if (!this.m_25557751()) {
                    throw new IOException("Failed to find Ogg header");
                }

                int i = this.f_25397293.position();
                ((Buffer)this.f_25397293).position(0);
                this.f_88938178 = STBVorbis.stb_vorbis_open_pushdata(this.f_25397293, intBuffer, intBuffer2, null);
                ((Buffer)this.f_25397293).position(i);
                int j = intBuffer2.get(0);
                if (j == 1) {
                    this.m_51282116();
                } else if (j != 0) {
                    throw new IOException("Failed to read Ogg file " + j);
                }
            }

            ((Buffer)this.f_25397293).position(this.f_25397293.position() + intBuffer.get(0));
            STBVorbisInfo sTBVorbisInfo = STBVorbisInfo.mallocStack(memoryStack);
            STBVorbis.stb_vorbis_get_info(this.f_88938178, sTBVorbisInfo);
            this.f_99936711 = new AudioFormat(sTBVorbisInfo.sample_rate(), 16, sTBVorbisInfo.channels(), true, false);
        }
    }

    private boolean m_25557751() throws IOException {
        int i = this.f_25397293.limit();
        int j = this.f_25397293.capacity() - i;
        if (j == 0) {
            return true;
        }

        byte[] bs = new byte[j];
        int k = this.f_90945036.read(bs);
        if (k == -1) {
            return false;
        }

        int l = this.f_25397293.position();
        ((Buffer)this.f_25397293).limit(i + k);
        ((Buffer)this.f_25397293).position(i);
        this.f_25397293.put(bs, 0, k);
        ((Buffer)this.f_25397293).position(l);
        return true;
    }

    private void m_51282116() {
        boolean bl = this.f_25397293.position() == 0;
        boolean bl2 = this.f_25397293.position() == this.f_25397293.limit();
        if (bl2 && !bl) {
            ((Buffer)this.f_25397293).position(0);
            ((Buffer)this.f_25397293).limit(0);
        } else {
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(bl ? 2 * this.f_25397293.capacity() : this.f_25397293.capacity());
            byteBuffer.put(this.f_25397293);
            MemoryUtil.memFree(this.f_25397293);
            ((Buffer)byteBuffer).flip();
            this.f_25397293 = byteBuffer;
        }
    }

    private boolean m_86904289(C_05141817.C_26415843 c_26415843) throws IOException {
        if (this.f_88938178 == 0L) {
            return false;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);

            while (true) {
                int i = STBVorbis.stb_vorbis_decode_frame_pushdata(this.f_88938178, this.f_25397293, intBuffer, pointerBuffer, intBuffer2);
                ((Buffer)this.f_25397293).position(this.f_25397293.position() + i);
                int j = STBVorbis.stb_vorbis_get_error(this.f_88938178);
                if (j == 1) {
                    this.m_51282116();
                    if (!this.m_25557751()) {
                        return false;
                    }
                } else {
                    if (j != 0) {
                        throw new IOException("Failed to read Ogg file " + j);
                    }

                    int k = intBuffer2.get(0);
                    if (k != 0) {
                        int l = intBuffer.get(0);
                        PointerBuffer pointerBuffer2 = pointerBuffer.getPointerBuffer(l);
                        if (l == 1) {
                            this.m_09503789(pointerBuffer2.getFloatBuffer(0, k), c_26415843);
                            return true;
                        }

                        if (l == 2) {
                            this.m_17195606(pointerBuffer2.getFloatBuffer(0, k), pointerBuffer2.getFloatBuffer(1, k), c_26415843);
                            return true;
                        }

                        throw new IllegalStateException("Invalid number of channels: " + l);
                    }
                }
            }
        }
    }

    private void m_09503789(FloatBuffer floatBuffer, C_05141817.C_26415843 c_26415843) {
        while (floatBuffer.hasRemaining()) {
            c_26415843.m_43884544(floatBuffer.get());
        }
    }

    private void m_17195606(FloatBuffer floatBuffer, FloatBuffer floatBuffer2, C_05141817.C_26415843 c_26415843) {
        while (floatBuffer.hasRemaining() && floatBuffer2.hasRemaining()) {
            c_26415843.m_43884544(floatBuffer.get());
            c_26415843.m_43884544(floatBuffer2.get());
        }
    }

    @Override
    public void close() throws IOException {
        if (this.f_88938178 != 0L) {
            STBVorbis.stb_vorbis_close(this.f_88938178);
            this.f_88938178 = 0L;
        }

        MemoryUtil.memFree(this.f_25397293);
        this.f_90945036.close();
    }

    @Override
    public AudioFormat m_27120833() {
        return this.f_99936711;
    }

    @Nullable
    @Override
    public ByteBuffer m_38669181(int i) throws IOException {
        C_05141817.C_26415843 c_26415843 = new C_05141817.C_26415843(i + 8192);

        while (this.m_86904289(c_26415843) && c_26415843.f_54719172 < i) {
        }

        return c_26415843.m_71245276();
    }

    @Override
    public ByteBuffer m_12372116() throws IOException {
        C_05141817.C_26415843 c_26415843 = new C_05141817.C_26415843(16384);

        while (this.m_86904289(c_26415843)) {
        }

        return c_26415843.m_71245276();
    }

    @Environment(EnvType.CLIENT)
    static class C_26415843 {
        private final List<ByteBuffer> f_34443222 = Lists.newArrayList();
        private final int f_31941358;
        private int f_54719172;
        private ByteBuffer f_06352382;

        public C_26415843(int i) {
            this.f_31941358 = i + 1 & -2;
            this.m_08384537();
        }

        private void m_08384537() {
            this.f_06352382 = BufferUtils.createByteBuffer(this.f_31941358);
        }

        public void m_43884544(float f) {
            if (this.f_06352382.remaining() == 0) {
                ((Buffer)this.f_06352382).flip();
                this.f_34443222.add(this.f_06352382);
                this.m_08384537();
            }

            int i = MathHelper.clamp((int)(f * 32767.5F - 0.5F), -32768, 32767);
            this.f_06352382.putShort((short)i);
            this.f_54719172 += 2;
        }

        public ByteBuffer m_71245276() {
            ((Buffer)this.f_06352382).flip();
            if (this.f_34443222.isEmpty()) {
                return this.f_06352382;
            }

            ByteBuffer byteBuffer = BufferUtils.createByteBuffer(this.f_54719172);
            this.f_34443222.forEach(byteBuffer::put);
            byteBuffer.put(this.f_06352382);
            ((Buffer)byteBuffer).flip();
            return byteBuffer;
        }
    }
}

