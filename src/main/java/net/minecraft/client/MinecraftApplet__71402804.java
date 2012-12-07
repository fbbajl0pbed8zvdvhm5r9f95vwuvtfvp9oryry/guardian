package net.minecraft.client;

import java.awt.BorderLayout;
import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.util.crash.CrashReport;

@Environment(EnvType.CLIENT)
public class MinecraftApplet__71402804 extends Minecraft {
    public MinecraftApplet__71402804(MinecraftApplet var1, Canvas var2, MinecraftApplet var3, int var4, int var5, boolean var6) {
        super(var2, var3, var4, var5, var6);
        this.f_68983579 = var1;
    }

    @Override
    public void handleCrash(CrashReport var1) {
        this.f_68983579.removeAll();
        this.f_68983579.setLayout(new BorderLayout());
        this.f_68983579.add(new CrashReportPanel(var1), "Center");
        this.f_68983579.validate();
    }

    @Override
    public void init() {
        this.gameDir = getWorkingDirectory();
        this.options = new GameOptions(this, this.gameDir);
        if (this.options.overrideHeight > 0
            && this.options.overrideWidth > 0
            && this.f_68983579.getParent() != null
            && this.f_68983579.getParent().getParent() != null) {
            this.f_68983579.getParent().getParent().setSize(this.options.overrideWidth, this.options.overrideHeight);
        }

        super.init();
    }
}

