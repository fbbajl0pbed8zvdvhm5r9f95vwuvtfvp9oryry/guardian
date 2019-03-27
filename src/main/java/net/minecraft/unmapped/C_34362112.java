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
public class C_34362112 {
    private static final Logger f_87092892 = LogManager.getLogger();
    private long f_96901466;
    private long f_11965862;
    private final C_34362112.C_33638777 f_17718617 = new C_34362112.C_33638777(28);
    private final C_34362112.C_33638777 f_17320509 = new C_34362112.C_33638777(8);
    private final C_74689257 f_86183579 = new C_74689257();

    public void m_07816106() {
        this.f_96901466 = m_94166317();
        ALCCapabilities aLCCapabilities = ALC.createCapabilities(this.f_96901466);
        if (C_32052139.m_36548909(this.f_96901466, "Get capabilities")) {
            throw new IllegalStateException("Failed to get OpenAL capabilities");
        }

        if (!aLCCapabilities.OpenALC10) {
            throw new IllegalStateException("OpenAL 1.0 not supported");
        }

        this.f_11965862 = ALC10.alcCreateContext(this.f_96901466, (IntBuffer)null);
        ALC10.alcMakeContextCurrent(this.f_11965862);
        ALCapabilities aLCapabilities = AL.createCapabilities(aLCCapabilities);
        C_32052139.m_47589736("Initialization");
        if (!aLCapabilities.AL_EXT_source_distance_model) {
            throw new IllegalStateException("AL_EXT_source_distance_model is not supported");
        }

        AL10.alEnable(512);
        if (!aLCapabilities.AL_EXT_LINEAR_DISTANCE) {
            throw new IllegalStateException("AL_EXT_LINEAR_DISTANCE is not supported");
        }

        C_32052139.m_47589736("Enable per-source distance models");
        f_87092892.info("OpenAL initialized.");
    }

    private static long m_94166317() {
        for (int i = 0; i < 3; i++) {
            long l = ALC10.alcOpenDevice((ByteBuffer)null);
            if (l != 0L && !C_32052139.m_36548909(l, "Open device")) {
                return l;
            }
        }

        throw new IllegalStateException("Failed to open OpenAL device");
    }

    public void m_88721981() {
        this.f_17718617.m_24536422();
        this.f_17320509.m_24536422();
        ALC10.alcDestroyContext(this.f_11965862);
        if (this.f_96901466 != 0L) {
            ALC10.alcCloseDevice(this.f_96901466);
        }
    }

    public C_74689257 m_15827869() {
        return this.f_86183579;
    }

    @Nullable
    public C_15920857 m_65352804(C_34362112.C_38821694 c_38821694) {
        return (c_38821694 == C_34362112.C_38821694.STREAMING ? this.f_17320509 : this.f_17718617).m_36851173();
    }

    public void m_99753544(C_15920857 c_15920857) {
        if (!this.f_17718617.m_58675162(c_15920857) && !this.f_17320509.m_58675162(c_15920857)) {
            throw new IllegalStateException("Tried to release unknown channel");
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_33638777 {
        private final int f_22115616;
        private final Set<C_15920857> f_02675801 = Sets.newIdentityHashSet();

        public C_33638777(int i) {
            this.f_22115616 = i;
        }

        @Nullable
        public C_15920857 m_36851173() {
            if (this.f_02675801.size() >= this.f_22115616) {
                return null;
            }

            C_15920857 c_15920857 = C_15920857.m_32918760();
            if (c_15920857 != null) {
                this.f_02675801.add(c_15920857);
            }

            return c_15920857;
        }

        public boolean m_58675162(C_15920857 c_15920857) {
            if (!this.f_02675801.remove(c_15920857)) {
                return false;
            }

            c_15920857.m_34487499();
            return true;
        }

        public void m_24536422() {
            this.f_02675801.forEach(C_15920857::m_34487499);
            this.f_02675801.clear();
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_38821694 {
        STATIC,
        STREAMING;
    }
}

