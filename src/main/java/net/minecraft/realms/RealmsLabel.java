package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public class RealmsLabel extends RealmsGuiEventListener {
    private final RealmsLabelProxy f_11067425 = new RealmsLabelProxy(this);
    private final String f_66711078;
    private final int f_54898524;
    private final int f_04938063;
    private final int f_46910460;

    public RealmsLabel(String string, int i, int j, int k) {
        this.f_66711078 = string;
        this.f_54898524 = i;
        this.f_04938063 = j;
        this.f_46910460 = k;
    }

    public void m_75175693(RealmsScreen realmsScreen) {
        realmsScreen.drawCenteredString(this.f_66711078, this.f_54898524, this.f_04938063, this.f_46910460);
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_11067425;
    }

    public String m_88386323() {
        return this.f_66711078;
    }
}

