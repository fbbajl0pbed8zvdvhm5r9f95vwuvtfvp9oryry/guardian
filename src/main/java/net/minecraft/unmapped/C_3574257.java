package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.openal.ALCapabilities;

@Environment(EnvType.CLIENT)
public class C_3574257 {
    private static final Logger f_0090756 = LogManager.getLogger();
    private long f_2966275;
    private long f_0229561;
    private final C_3574257.C_7126101 f_1117158 = new C_3574257.C_7126101(28);
    private final C_3574257.C_7126101 f_7126185 = new C_3574257.C_7126101(8);
    private final C_7017829 f_6936784 = new C_7017829();

    public void m_7794083() {
        this.f_2966275 = m_4408244();
        ALCCapabilities aLCCapabilities = ALC.createCapabilities(this.f_2966275);
        if (C_1255463.m_8948016(this.f_2966275, "Get capabilities")) {
            throw new IllegalStateException("Failed to get OpenAL capabilities");
        }

        if (!aLCCapabilities.OpenALC10) {
            throw new IllegalStateException("OpenAL 1.0 not supported");
        }

        this.f_0229561 = ALC10.alcCreateContext(this.f_2966275, (IntBuffer)null);
        ALC10.alcMakeContextCurrent(this.f_0229561);
        ALCapabilities aLCapabilities = AL.createCapabilities(aLCCapabilities);
        C_1255463.m_3585974("Initialization");
        if (!aLCapabilities.AL_EXT_source_distance_model) {
            throw new IllegalStateException("AL_EXT_source_distance_model is not supported");
        }

        AL10.alEnable(512);
        if (!aLCapabilities.AL_EXT_LINEAR_DISTANCE) {
            throw new IllegalStateException("AL_EXT_LINEAR_DISTANCE is not supported");
        }

        C_1255463.m_3585974("Enable per-source distance models");
        f_0090756.info("OpenAL initialized.");
    }

    private static long m_4408244() {
        for (int i = 0; i < 3; i++) {
            long l = ALC10.alcOpenDevice((ByteBuffer)null);
            if (l != 0L && !C_1255463.m_8948016(l, "Open device")) {
                return l;
            }
        }

        throw new IllegalStateException("Failed to open OpenAL device");
    }

    public void m_1439506() {
        this.f_1117158.m_2488325();
        this.f_7126185.m_2488325();
        ALC10.alcDestroyContext(this.f_0229561);
        if (this.f_2966275 != 0L) {
            ALC10.alcCloseDevice(this.f_2966275);
        }
    }

    public C_7017829 m_0156796() {
        return this.f_6936784;
    }

    @Nullable
    public C_8913799 m_5592619(C_3574257.C_5005995 c_5005995) {
        return (c_5005995 == C_3574257.C_5005995.f_6162173 ? this.f_7126185 : this.f_1117158).m_0933220();
    }

    public void m_4112156(C_8913799 c_8913799) {
        if (!this.f_1117158.m_6079621(c_8913799) && !this.f_7126185.m_6079621(c_8913799)) {
            throw new IllegalStateException("Tried to release unknown channel");
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_5005995 {
        f_7839174,
        f_6162173;
    }

    @Environment(EnvType.CLIENT)
    static class C_7126101 {
        private final int f_5433992;
        private final Set<C_8913799> f_1997898 = Sets.newIdentityHashSet();

        public C_7126101(int i) {
            this.f_5433992 = i;
        }

        @Nullable
        public C_8913799 m_0933220() {
            if (this.f_1997898.size() >= this.f_5433992) {
                return null;
            }

            C_8913799 c_8913799 = C_8913799.m_3763742();
            if (c_8913799 != null) {
                this.f_1997898.add(c_8913799);
            }

            return c_8913799;
        }

        public boolean m_6079621(C_8913799 c_8913799) {
            if (!this.f_1997898.remove(c_8913799)) {
                return false;
            }

            c_8913799.m_1075023();
            return true;
        }

        public void m_2488325() {
            this.f_1997898.forEach(C_8913799::m_1075023);
            this.f_1997898.clear();
        }
    }
}

