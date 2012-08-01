package net.minecraft.client.awt;

import java.awt.Canvas;
import java.awt.Dimension;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Spacer extends Canvas {
    public Spacer(int var1) {
        this.setPreferredSize(new Dimension(var1, var1));
        this.setMinimumSize(new Dimension(var1, var1));
    }
}

