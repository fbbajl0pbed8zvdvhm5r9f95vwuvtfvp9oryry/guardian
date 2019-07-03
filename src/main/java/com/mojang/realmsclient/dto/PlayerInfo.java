package com.mojang.realmsclient.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;

@Environment(EnvType.CLIENT)
public class PlayerInfo extends C_41700214 {
    private String f_88048797;
    private String f_56557388;
    private boolean f_78291670 = false;
    private boolean f_79583366 = false;
    private boolean f_61544163 = false;

    public String m_72043454() {
        return this.f_88048797;
    }

    public void m_63285773(String string) {
        this.f_88048797 = string;
    }

    public String m_02185453() {
        return this.f_56557388;
    }

    public void m_49294742(String string) {
        this.f_56557388 = string;
    }

    public boolean m_32897637() {
        return this.f_78291670;
    }

    public void m_73277335(boolean bl) {
        this.f_78291670 = bl;
    }

    public boolean m_28815843() {
        return this.f_79583366;
    }

    public void m_80298065(boolean bl) {
        this.f_79583366 = bl;
    }

    public boolean m_62127490() {
        return this.f_61544163;
    }

    public void m_19867142(boolean bl) {
        this.f_61544163 = bl;
    }
}

