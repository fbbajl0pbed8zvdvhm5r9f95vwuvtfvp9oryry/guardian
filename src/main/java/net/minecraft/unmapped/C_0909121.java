package net.minecraft.unmapped;

import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface C_0909121 extends Closeable {
    AudioFormat m_6390557();

    ByteBuffer m_1283323() throws IOException;

    @Nullable
    ByteBuffer m_2699807(int i) throws IOException;
}

