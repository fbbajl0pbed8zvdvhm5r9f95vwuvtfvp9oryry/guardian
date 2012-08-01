package net.minecraft.client;

import java.awt.Canvas;
import java.awt.Dimension;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class CrashReportPanel__BorderCanvas extends Canvas {
    public CrashReportPanel__BorderCanvas(int var1) {
        this.setPreferredSize(new Dimension(var1, var1));
        this.setMinimumSize(new Dimension(var1, var1));
    }
}

