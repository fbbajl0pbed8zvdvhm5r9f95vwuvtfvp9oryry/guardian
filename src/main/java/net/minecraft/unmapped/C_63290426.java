package net.minecraft.unmapped;

import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_63290426 {
    @Environment(EnvType.CLIENT)
    List<C_85689233> m_83593755(String string);

    boolean m_78896463(File file);

    long m_35160572();

    int m_34478304();

    long m_42939321();

    int m_44448188();

    default long m_63357556() {
        return this.m_42939321() - this.m_35160572();
    }

    default int m_99509726() {
        return this.m_44448188() - this.m_34478304();
    }

    String m_74989049();

    static String m_96267000(String string) {
        return string.replace('\u001e', '.');
    }
}

