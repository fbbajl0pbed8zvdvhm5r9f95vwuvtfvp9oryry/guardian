package net.minecraft.unmapped;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Vec3d;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.openal.AL10;

@Environment(EnvType.CLIENT)
public class C_8913799 {
    private static final Logger f_7220211 = LogManager.getLogger();
    private final int f_7699249;
    private AtomicBoolean f_1629976 = new AtomicBoolean(true);
    private int f_8657377 = 16384;
    @Nullable
    private C_0909121 f_8530036;

    @Nullable
    static C_8913799 m_3763742() {
        int[] is = new int[1];
        AL10.alGenSources(is);
        return C_1255463.m_3585974("Allocate new source") ? null : new C_8913799(is[0]);
    }

    private C_8913799(int i) {
        this.f_7699249 = i;
    }

    public void m_1075023() {
        if (this.f_1629976.compareAndSet(true, false)) {
            AL10.alSourceStop(this.f_7699249);
            C_1255463.m_3585974("Stop");
            if (this.f_8530036 != null) {
                try {
                    this.f_8530036.close();
                } catch (IOException iOException) {
                    f_7220211.error("Failed to close audio stream", iOException);
                }

                this.m_3279372();
                this.f_8530036 = null;
            }

            AL10.alDeleteSources(new int[]{this.f_7699249});
            C_1255463.m_3585974("Cleanup");
        }
    }

    public void m_9545335() {
        AL10.alSourcePlay(this.f_7699249);
    }

    private int m_2774631() {
        return !this.f_1629976.get() ? 4116 : AL10.alGetSourcei(this.f_7699249, 4112);
    }

    public void m_6231607() {
        if (this.m_2774631() == 4114) {
            AL10.alSourcePause(this.f_7699249);
        }
    }

    public void m_5981672() {
        if (this.m_2774631() == 4115) {
            AL10.alSourcePlay(this.f_7699249);
        }
    }

    public void m_0973982() {
        if (this.f_1629976.get()) {
            AL10.alSourceStop(this.f_7699249);
            C_1255463.m_3585974("Stop");
        }
    }

    public boolean m_1978596() {
        return this.m_2774631() == 4116;
    }

    public void m_4815806(Vec3d vec3d) {
        AL10.alSourcefv(this.f_7699249, 4100, new float[]{(float)vec3d.x, (float)vec3d.y, (float)vec3d.z});
    }

    public void m_3487287(float f) {
        AL10.alSourcef(this.f_7699249, 4099, f);
    }

    public void m_0227959(boolean bl) {
        AL10.alSourcei(this.f_7699249, 4103, bl ? 1 : 0);
    }

    public void m_4917846(float f) {
        AL10.alSourcef(this.f_7699249, 4106, f);
    }

    public void m_6858725() {
        AL10.alSourcei(this.f_7699249, 53248, 0);
    }

    public void m_3839447(float f) {
        AL10.alSourcei(this.f_7699249, 53248, 53251);
        AL10.alSourcef(this.f_7699249, 4131, f);
        AL10.alSourcef(this.f_7699249, 4129, 1.0F);
        AL10.alSourcef(this.f_7699249, 4128, 0.0F);
    }

    public void m_7431402(boolean bl) {
        AL10.alSourcei(this.f_7699249, 514, bl ? 1 : 0);
    }

    public void m_4694838(C_0056035 c_0056035) {
        c_0056035.m_0750250().ifPresent(i -> AL10.alSourcei(this.f_7699249, 4105, i));
    }

    public void m_0325500(C_0909121 c_0909121) {
        this.f_8530036 = c_0909121;
        AudioFormat audioFormat = c_0909121.m_6390557();
        this.f_8657377 = m_5453077(audioFormat, 1);
        this.m_1471553(4);
    }

    private static int m_5453077(AudioFormat audioFormat, int i) {
        return (int)(i * audioFormat.getSampleSizeInBits() / 8.0F * audioFormat.getChannels() * audioFormat.getSampleRate());
    }

    private void m_1471553(int i) {
        if (this.f_8530036 != null) {
            try {
                for (int j = 0; j < i; j++) {
                    ByteBuffer byteBuffer = this.f_8530036.m_2699807(this.f_8657377);
                    if (byteBuffer != null) {
                        new C_0056035(byteBuffer, this.f_8530036.m_6390557())
                            .m_9161225()
                            .ifPresent(ix -> AL10.alSourceQueueBuffers(this.f_7699249, new int[]{ix}));
                    }
                }
            } catch (IOException iOException) {
                f_7220211.error("Failed to read from audio stream", iOException);
            }
        }
    }

    public void m_3988173() {
        if (this.f_8530036 != null) {
            int i = this.m_3279372();
            this.m_1471553(i);
        }
    }

    private int m_3279372() {
        int i = AL10.alGetSourcei(this.f_7699249, 4118);
        if (i > 0) {
            int[] is = new int[i];
            AL10.alSourceUnqueueBuffers(this.f_7699249, is);
            C_1255463.m_3585974("Unqueue buffers");
            AL10.alDeleteBuffers(is);
            C_1255463.m_3585974("Remove processed buffers");
        }

        return i;
    }
}

