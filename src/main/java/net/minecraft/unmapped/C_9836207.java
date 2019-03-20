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
public class C_9836207 implements C_0909121 {
    private long f_9333847;
    private final AudioFormat f_9941421;
    private final InputStream f_9091267;
    private ByteBuffer f_8311021 = MemoryUtil.memAlloc(8192);

    public C_9836207(InputStream inputStream) throws IOException {
        this.f_9091267 = inputStream;
        ((Buffer)this.f_8311021).limit(0);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);

            while (this.f_9333847 == 0L) {
                if (!this.m_3522103()) {
                    throw new IOException("Failed to find Ogg header");
                }

                int i = this.f_8311021.position();
                ((Buffer)this.f_8311021).position(0);
                this.f_9333847 = STBVorbis.stb_vorbis_open_pushdata(this.f_8311021, intBuffer, intBuffer2, null);
                ((Buffer)this.f_8311021).position(i);
                int j = intBuffer2.get(0);
                if (j == 1) {
                    this.m_6405894();
                } else if (j != 0) {
                    throw new IOException("Failed to read Ogg file " + j);
                }
            }

            ((Buffer)this.f_8311021).position(this.f_8311021.position() + intBuffer.get(0));
            STBVorbisInfo sTBVorbisInfo = STBVorbisInfo.mallocStack(memoryStack);
            STBVorbis.stb_vorbis_get_info(this.f_9333847, sTBVorbisInfo);
            this.f_9941421 = new AudioFormat(sTBVorbisInfo.sample_rate(), 16, sTBVorbisInfo.channels(), true, false);
        }
    }

    private boolean m_3522103() throws IOException {
        int i = this.f_8311021.limit();
        int j = this.f_8311021.capacity() - i;
        if (j == 0) {
            return true;
        }

        byte[] bs = new byte[j];
        int k = this.f_9091267.read(bs);
        if (k == -1) {
            return false;
        }

        int l = this.f_8311021.position();
        ((Buffer)this.f_8311021).limit(i + k);
        ((Buffer)this.f_8311021).position(i);
        this.f_8311021.put(bs, 0, k);
        ((Buffer)this.f_8311021).position(l);
        return true;
    }

    private void m_6405894() {
        boolean bl = this.f_8311021.position() == 0;
        boolean bl2 = this.f_8311021.position() == this.f_8311021.limit();
        if (bl2 && !bl) {
            ((Buffer)this.f_8311021).position(0);
            ((Buffer)this.f_8311021).limit(0);
        } else {
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(bl ? 2 * this.f_8311021.capacity() : this.f_8311021.capacity());
            byteBuffer.put(this.f_8311021);
            MemoryUtil.memFree(this.f_8311021);
            ((Buffer)byteBuffer).flip();
            this.f_8311021 = byteBuffer;
        }
    }

    private boolean m_0030238(C_9836207.C_5513270 c_5513270) throws IOException {
        if (this.f_9333847 == 0L) {
            return false;
        }

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            PointerBuffer pointerBuffer = memoryStack.mallocPointer(1);
            IntBuffer intBuffer = memoryStack.mallocInt(1);
            IntBuffer intBuffer2 = memoryStack.mallocInt(1);

            while (true) {
                int i = STBVorbis.stb_vorbis_decode_frame_pushdata(this.f_9333847, this.f_8311021, intBuffer, pointerBuffer, intBuffer2);
                ((Buffer)this.f_8311021).position(this.f_8311021.position() + i);
                int j = STBVorbis.stb_vorbis_get_error(this.f_9333847);
                if (j == 1) {
                    this.m_6405894();
                    if (!this.m_3522103()) {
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
                            this.m_4716405(pointerBuffer2.getFloatBuffer(0, k), c_5513270);
                            return true;
                        }

                        if (l == 2) {
                            this.m_4238699(pointerBuffer2.getFloatBuffer(0, k), pointerBuffer2.getFloatBuffer(1, k), c_5513270);
                            return true;
                        }

                        throw new IllegalStateException("Invalid number of channels: " + l);
                    }
                }
            }
        }
    }

    private void m_4716405(FloatBuffer floatBuffer, C_9836207.C_5513270 c_5513270) {
        while (floatBuffer.hasRemaining()) {
            c_5513270.m_8650373(floatBuffer.get());
        }
    }

    private void m_4238699(FloatBuffer floatBuffer, FloatBuffer floatBuffer2, C_9836207.C_5513270 c_5513270) {
        while (floatBuffer.hasRemaining() && floatBuffer2.hasRemaining()) {
            c_5513270.m_8650373(floatBuffer.get());
            c_5513270.m_8650373(floatBuffer2.get());
        }
    }

    @Override
    public void close() throws IOException {
        if (this.f_9333847 != 0L) {
            STBVorbis.stb_vorbis_close(this.f_9333847);
            this.f_9333847 = 0L;
        }

        MemoryUtil.memFree(this.f_8311021);
        this.f_9091267.close();
    }

    @Override
    public AudioFormat m_6390557() {
        return this.f_9941421;
    }

    @Nullable
    @Override
    public ByteBuffer m_2699807(int i) throws IOException {
        C_9836207.C_5513270 c_5513270 = new C_9836207.C_5513270(i + 8192);

        while (this.m_0030238(c_5513270) && c_5513270.f_4145246 < i) {
        }

        return c_5513270.m_7227226();
    }

    @Override
    public ByteBuffer m_1283323() throws IOException {
        C_9836207.C_5513270 c_5513270 = new C_9836207.C_5513270(16384);

        while (this.m_0030238(c_5513270)) {
        }

        return c_5513270.m_7227226();
    }

    @Environment(EnvType.CLIENT)
    static class C_5513270 {
        private final List<ByteBuffer> f_8270091 = Lists.newArrayList();
        private final int f_1338376;
        private int f_4145246;
        private ByteBuffer f_2724055;

        public C_5513270(int i) {
            this.f_1338376 = i + 1 & -2;
            this.m_9566537();
        }

        private void m_9566537() {
            this.f_2724055 = BufferUtils.createByteBuffer(this.f_1338376);
        }

        public void m_8650373(float f) {
            if (this.f_2724055.remaining() == 0) {
                ((Buffer)this.f_2724055).flip();
                this.f_8270091.add(this.f_2724055);
                this.m_9566537();
            }

            int i = MathHelper.clamp((int)(f * 32767.5F - 0.5F), -32768, 32767);
            this.f_2724055.putShort((short)i);
            this.f_4145246 += 2;
        }

        public ByteBuffer m_7227226() {
            ((Buffer)this.f_2724055).flip();
            if (this.f_8270091.isEmpty()) {
                return this.f_2724055;
            }

            ByteBuffer byteBuffer = BufferUtils.createByteBuffer(this.f_4145246);
            this.f_8270091.forEach(byteBuffer::put);
            byteBuffer.put(this.f_2724055);
            ((Buffer)byteBuffer).flip();
            return byteBuffer;
        }
    }
}

