package net.minecraft.unmapped;

import java.nio.ByteBuffer;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;

@Environment(EnvType.CLIENT)
public class C_0056035 {
    @Nullable
    private ByteBuffer f_2952739;
    private final AudioFormat f_2881506;
    private boolean f_9116146;
    private int f_1696614;

    public C_0056035(ByteBuffer byteBuffer, AudioFormat audioFormat) {
        this.f_2952739 = byteBuffer;
        this.f_2881506 = audioFormat;
    }

    OptionalInt m_0750250() {
        if (!this.f_9116146) {
            if (this.f_2952739 == null) {
                return OptionalInt.empty();
            }

            int i = C_1255463.m_6259839(this.f_2881506);
            int[] is = new int[1];
            AL10.alGenBuffers(is);
            if (C_1255463.m_3585974("Creating buffer")) {
                return OptionalInt.empty();
            }

            AL10.alBufferData(is[0], i, this.f_2952739, (int)this.f_2881506.getSampleRate());
            if (C_1255463.m_3585974("Assigning buffer data")) {
                return OptionalInt.empty();
            }

            this.f_1696614 = is[0];
            this.f_9116146 = true;
            this.f_2952739 = null;
        }

        return OptionalInt.of(this.f_1696614);
    }

    public void m_4527225() {
        if (this.f_9116146) {
            AL11.alDeleteBuffers(new int[]{this.f_1696614});
            if (C_1255463.m_3585974("Deleting stream buffers")) {
                return;
            }
        }

        this.f_9116146 = false;
    }

    public OptionalInt m_9161225() {
        OptionalInt optionalInt = this.m_0750250();
        this.f_9116146 = false;
        return optionalInt;
    }
}

