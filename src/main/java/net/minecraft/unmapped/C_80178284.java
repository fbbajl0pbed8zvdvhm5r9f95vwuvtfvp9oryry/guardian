package net.minecraft.unmapped;

import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;
import javax.sound.sampled.AudioFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface C_80178284 extends Closeable {
    AudioFormat m_27120833();

    ByteBuffer m_12372116() throws IOException;

    @Nullable
    ByteBuffer m_38669181(int i) throws IOException;
}

