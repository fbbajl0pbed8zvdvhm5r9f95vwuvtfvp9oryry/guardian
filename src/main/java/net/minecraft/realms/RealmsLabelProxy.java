package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public class RealmsLabelProxy implements GuiEventListener {
    private final RealmsLabel f_99617065;

    public RealmsLabelProxy(RealmsLabel realmsLabel) {
        this.f_99617065 = realmsLabel;
    }

    public RealmsLabel m_60300979() {
        return this.f_99617065;
    }
}

