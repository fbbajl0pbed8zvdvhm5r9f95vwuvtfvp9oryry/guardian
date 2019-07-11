package net.minecraft.unmapped;

import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_8440064 {
    @Environment(EnvType.CLIENT)
    List<C_0774272> m_1690627(String string);

    boolean m_7482084(File file);

    long m_5948010();

    int m_9183098();

    long m_1390475();

    int m_4152086();

    default long m_8573415() {
        return this.m_1390475() - this.m_5948010();
    }

    default int m_5516881() {
        return this.m_4152086() - this.m_9183098();
    }

    String m_0734266();

    static String m_8454210(String string) {
        return string.replace('\u001e', '.');
    }
}

