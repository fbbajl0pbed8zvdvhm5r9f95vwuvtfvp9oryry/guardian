package net.minecraft.unmapped;

import java.io.File;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class C_9136012 implements C_8440064 {
    public static final C_9136012 f_0646008 = new C_9136012();

    private C_9136012() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List<C_0774272> m_1690627(String string) {
        return Collections.emptyList();
    }

    @Override
    public boolean m_7482084(File file) {
        return false;
    }

    @Override
    public long m_5948010() {
        return 0L;
    }

    @Override
    public int m_9183098() {
        return 0;
    }

    @Override
    public long m_1390475() {
        return 0L;
    }

    @Override
    public int m_4152086() {
        return 0;
    }

    @Override
    public String m_0734266() {
        return "";
    }
}

