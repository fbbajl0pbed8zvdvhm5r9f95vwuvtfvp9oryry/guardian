package net.minecraft;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.gui.DedicatedServerGui;

@Environment(EnvType.SERVER)
class class_4937 extends FocusAdapter {
    class_4937(DedicatedServerGui var1) {
        this.field_2758 = var1;
    }

    @Override
    public void focusGained(FocusEvent var1) {
    }
}

