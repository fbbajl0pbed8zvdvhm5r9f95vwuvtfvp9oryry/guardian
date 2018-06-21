package net.minecraft.util.datafix;

import net.minecraft.unmapped.C_00455740;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_50967849;

public enum References implements C_17592268.C_73437414, Schema {
    LEVEL("level"),
    PLAYER("player"),
    CHUNK("chunk"),
    HOTBAR("hotbar"),
    OPTIONS("options"),
    STRUCTURE("structure"),
    STATS("stats"),
    SAVED_DATA("saved_data"),
    ADVANCEMENTS("advancements");

    private final String f_69291074;

    References(String string) {
        this.f_69291074 = string;
    }

    @Override
    public C_50967849<?> m_52853153(int i) {
        return DataFixes.m_90405696(DataFixes.m_82267464(i)).m_12844247(this);
    }

    @Override
    public C_00455740 m_97104800(C_16776919 c_16776919) {
        return c_16776919.m_44095975(this.f_69291074);
    }

    @Override
    public String m_39296074() {
        return this.f_69291074;
    }
}

