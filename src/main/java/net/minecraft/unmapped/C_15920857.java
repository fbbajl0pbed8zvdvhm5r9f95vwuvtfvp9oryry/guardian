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
public class C_15920857 {
    private static final Logger f_38259739 = LogManager.getLogger();
    private final int f_78042809;
    private AtomicBoolean f_32450070 = new AtomicBoolean(true);
    private int f_09400308 = 16384;
    @Nullable
    private C_80178284 f_56494323;

    @Nullable
    static C_15920857 m_32918760() {
        int[] is = new int[1];
        AL10.alGenSources(is);
        return C_32052139.m_47589736("Allocate new source") ? null : new C_15920857(is[0]);
    }

    private C_15920857(int i) {
        this.f_78042809 = i;
    }

    public void m_34487499() {
        if (this.f_32450070.compareAndSet(true, false)) {
            AL10.alSourceStop(this.f_78042809);
            C_32052139.m_47589736("Stop");
            if (this.f_56494323 != null) {
                try {
                    this.f_56494323.close();
                } catch (IOException iOException) {
                    f_38259739.error("Failed to close audio stream", iOException);
                }

                this.m_80369821();
                this.f_56494323 = null;
            }

            AL10.alDeleteSources(new int[]{this.f_78042809});
            C_32052139.m_47589736("Cleanup");
        }
    }

    public void m_42680874() {
        AL10.alSourcePlay(this.f_78042809);
    }

    private int m_79789419() {
        return !this.f_32450070.get() ? 4116 : AL10.alGetSourcei(this.f_78042809, 4112);
    }

    public void m_25952205() {
        if (this.m_79789419() == 4114) {
            AL10.alSourcePause(this.f_78042809);
        }
    }

    public void m_25783204() {
        if (this.m_79789419() == 4115) {
            AL10.alSourcePlay(this.f_78042809);
        }
    }

    public void m_70591291() {
        if (this.f_32450070.get()) {
            AL10.alSourceStop(this.f_78042809);
            C_32052139.m_47589736("Stop");
        }
    }

    public boolean m_12456477() {
        return this.m_79789419() == 4116;
    }

    public void m_61398017(Vec3d vec3d) {
        AL10.alSourcefv(this.f_78042809, 4100, new float[]{(float)vec3d.x, (float)vec3d.y, (float)vec3d.z});
    }

    public void m_48772044(float f) {
        AL10.alSourcef(this.f_78042809, 4099, f);
    }

    public void m_45252498(boolean bl) {
        AL10.alSourcei(this.f_78042809, 4103, bl ? 1 : 0);
    }

    public void m_67172009(float f) {
        AL10.alSourcef(this.f_78042809, 4106, f);
    }

    public void m_07702550() {
        AL10.alSourcei(this.f_78042809, 53248, 0);
    }

    public void m_76454103(float f) {
        AL10.alSourcei(this.f_78042809, 53248, 53251);
        AL10.alSourcef(this.f_78042809, 4131, f);
        AL10.alSourcef(this.f_78042809, 4129, 1.0F);
        AL10.alSourcef(this.f_78042809, 4128, 0.0F);
    }

    public void m_86037618(boolean bl) {
        AL10.alSourcei(this.f_78042809, 514, bl ? 1 : 0);
    }

    public void m_32726592(C_53519563 c_53519563) {
        c_53519563.m_11301547().ifPresent(i -> AL10.alSourcei(this.f_78042809, 4105, i));
    }

    public void m_44737503(C_80178284 c_80178284) {
        this.f_56494323 = c_80178284;
        AudioFormat audioFormat = c_80178284.m_27120833();
        this.f_09400308 = m_29603903(audioFormat, 1);
        this.m_05956853(4);
    }

    private static int m_29603903(AudioFormat audioFormat, int i) {
        return (int)(i * audioFormat.getSampleSizeInBits() / 8.0F * audioFormat.getChannels() * audioFormat.getSampleRate());
    }

    private void m_05956853(int i) {
        if (this.f_56494323 != null) {
            try {
                for (int j = 0; j < i; j++) {
                    ByteBuffer byteBuffer = this.f_56494323.m_38669181(this.f_09400308);
                    if (byteBuffer != null) {
                        new C_53519563(byteBuffer, this.f_56494323.m_27120833())
                            .m_93591164()
                            .ifPresent(ix -> AL10.alSourceQueueBuffers(this.f_78042809, new int[]{ix}));
                    }
                }
            } catch (IOException iOException) {
                f_38259739.error("Failed to read from audio stream", iOException);
            }
        }
    }

    public void m_80667427() {
        if (this.f_56494323 != null) {
            int i = this.m_80369821();
            this.m_05956853(i);
        }
    }

    private int m_80369821() {
        int i = AL10.alGetSourcei(this.f_78042809, 4118);
        if (i > 0) {
            int[] is = new int[i];
            AL10.alSourceUnqueueBuffers(this.f_78042809, is);
            C_32052139.m_47589736("Unqueue buffers");
            AL10.alDeleteBuffers(is);
            C_32052139.m_47589736("Remove processed buffers");
        }

        return i;
    }
}

