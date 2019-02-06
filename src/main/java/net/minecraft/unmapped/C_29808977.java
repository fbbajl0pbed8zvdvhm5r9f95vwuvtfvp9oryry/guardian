package net.minecraft.unmapped;

import java.io.File;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class C_29808977 implements C_63290426 {
    public static final C_29808977 f_31927116 = new C_29808977();

    private C_29808977() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<C_85689233> m_83593755(String string) {
        return Collections.emptyList();
    }

    @Override
    public boolean m_78896463(File file) {
        return false;
    }

    @Override
    public long m_35160572() {
        return 0L;
    }

    @Override
    public int m_34478304() {
        return 0;
    }

    @Override
    public long m_42939321() {
        return 0L;
    }

    @Override
    public int m_44448188() {
        return 0;
    }

    @Override
    public String m_74989049() {
        return "";
    }
}

