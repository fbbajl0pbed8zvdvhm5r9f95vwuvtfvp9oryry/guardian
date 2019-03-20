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
public class C_53519563 {
    @Nullable
    private ByteBuffer f_56146028;
    private final AudioFormat f_13572634;
    private boolean f_85872623;
    private int f_07465809;

    public C_53519563(ByteBuffer byteBuffer, AudioFormat audioFormat) {
        this.f_56146028 = byteBuffer;
        this.f_13572634 = audioFormat;
    }

    OptionalInt m_11301547() {
        if (!this.f_85872623) {
            if (this.f_56146028 == null) {
                return OptionalInt.empty();
            }

            int i = C_32052139.m_35068693(this.f_13572634);
            int[] is = new int[1];
            AL10.alGenBuffers(is);
            if (C_32052139.m_47589736("Creating buffer")) {
                return OptionalInt.empty();
            }

            AL10.alBufferData(is[0], i, this.f_56146028, (int)this.f_13572634.getSampleRate());
            if (C_32052139.m_47589736("Assigning buffer data")) {
                return OptionalInt.empty();
            }

            this.f_07465809 = is[0];
            this.f_85872623 = true;
            this.f_56146028 = null;
        }

        return OptionalInt.of(this.f_07465809);
    }

    public void m_99237579() {
        if (this.f_85872623) {
            AL11.alDeleteBuffers(new int[]{this.f_07465809});
            if (C_32052139.m_47589736("Deleting stream buffers")) {
                return;
            }
        }

        this.f_85872623 = false;
    }

    public OptionalInt m_93591164() {
        OptionalInt optionalInt = this.m_11301547();
        this.f_85872623 = false;
        return optionalInt;
    }
}

