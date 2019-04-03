package net.minecraft.unmapped;

import com.google.common.collect.Sets;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.ALCCapabilities;
import org.lwjgl.openal.ALCapabilities;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class C_34362112 {
    private static final Logger f_87092892 = LogManager.getLogger();
    private long f_96901466;
    private long f_11965862;
    private static final C_34362112.C_75555709 f_33417161 = new C_34362112.C_75555709() {
        @Nullable
        @Override
        public C_15920857 m_36851173() {
            return null;
        }

        @Override
        public boolean m_58675162(C_15920857 c_15920857) {
            return false;
        }

        @Override
        public void m_24536422() {
        }

        @Override
        public int m_25712887() {
            return 0;
        }

        @Override
        public int m_81502416() {
            return 0;
        }
    };
    private C_34362112.C_75555709 f_32244051 = f_33417161;
    private C_34362112.C_75555709 f_27416780 = f_33417161;
    private final C_74689257 f_86183579 = new C_74689257();

    public void m_07816106() {
        this.f_96901466 = m_94166317();
        ALCCapabilities aLCCapabilities = ALC.createCapabilities(this.f_96901466);
        if (C_32052139.m_36548909(this.f_96901466, "Get capabilities")) {
            throw new IllegalStateException("Failed to get OpenAL capabilities");
        }

        if (!aLCCapabilities.OpenALC11) {
            throw new IllegalStateException("OpenAL 1.1 not supported");
        }

        this.f_11965862 = ALC10.alcCreateContext(this.f_96901466, (IntBuffer)null);
        ALC10.alcMakeContextCurrent(this.f_11965862);
        int i = this.m_44445047();
        int j = MathHelper.clamp((int)MathHelper.sqrt(i), 2, 8);
        int k = MathHelper.clamp(i - j, 8, 255);
        this.f_32244051 = new C_34362112.C_33638777(k);
        this.f_27416780 = new C_34362112.C_33638777(j);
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

    private int m_44445047() {
        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            int i = ALC10.alcGetInteger(this.f_96901466, 4098);
            if (C_32052139.m_36548909(this.f_96901466, "Get attributes size")) {
                throw new IllegalStateException("Failed to get OpenAL attributes");
            }

            IntBuffer intBuffer = memoryStack.mallocInt(i);
            ALC10.alcGetIntegerv(this.f_96901466, 4099, intBuffer);
            if (C_32052139.m_36548909(this.f_96901466, "Get attributes")) {
                throw new IllegalStateException("Failed to get OpenAL attributes");
            }

            int j = 0;

            while (j < i) {
                int k = intBuffer.get(j++);
                if (k == 0) {
                    break;
                }

                int l = intBuffer.get(j++);
                if (k == 4112) {
                    return l;
                }
            }
        }

        return 30;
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
        this.f_32244051.m_24536422();
        this.f_27416780.m_24536422();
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
        return (c_38821694 == C_34362112.C_38821694.STREAMING ? this.f_27416780 : this.f_32244051).m_36851173();
    }

    public void m_99753544(C_15920857 c_15920857) {
        if (!this.f_32244051.m_58675162(c_15920857) && !this.f_27416780.m_58675162(c_15920857)) {
            throw new IllegalStateException("Tried to release unknown channel");
        }
    }

    public String m_23584208() {
        return String.format(
            "Sounds: %d/%d + %d/%d", this.f_32244051.m_81502416(), this.f_32244051.m_25712887(), this.f_27416780.m_81502416(), this.f_27416780.m_25712887()
        );
    }

    @Environment(EnvType.CLIENT)
    static class C_33638777 implements C_34362112.C_75555709 {
        private final int f_22115616;
        private final Set<C_15920857> f_02675801 = Sets.newIdentityHashSet();

        public C_33638777(int i) {
            this.f_22115616 = i;
        }

        @Nullable
        @Override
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

        @Override
        public boolean m_58675162(C_15920857 c_15920857) {
            if (!this.f_02675801.remove(c_15920857)) {
                return false;
            }

            c_15920857.m_34487499();
            return true;
        }

        @Override
        public void m_24536422() {
            this.f_02675801.forEach(C_15920857::m_34487499);
            this.f_02675801.clear();
        }

        @Override
        public int m_25712887() {
            return this.f_22115616;
        }

        @Override
        public int m_81502416() {
            return this.f_02675801.size();
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_38821694 {
        STATIC,
        STREAMING;
    }

    @Environment(EnvType.CLIENT)
    interface C_75555709 {
        @Nullable
        C_15920857 m_36851173();

        boolean m_58675162(C_15920857 c_15920857);

        void m_24536422();

        int m_25712887();

        int m_81502416();
    }
}

