package net.minecraft.client;

import java.awt.BorderLayout;
import java.awt.Canvas;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.awt.CrashReportPanel;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.crash.CrashReport;

@Environment(EnvType.CLIENT)
public class AppletMinecraft extends Minecraft {
    public AppletMinecraft(MinecraftApplet var1, Canvas var2, MinecraftApplet var3, int var4, int var5, boolean var6) {
        super(var2, var3, var4, var5, var6);
        this._applet = var1;
    }

    @Override
    public void onCrash(CrashReport var1) {
        this._applet.removeAll();
        this._applet.setLayout(new BorderLayout());
        this._applet.add(new CrashReportPanel(var1), "Center");
        this._applet.validate();
    }

    @Override
    public void initializeGame() {
        this.runDirectory = getGameFolder();
        this.options = new GameOptions(this, this.runDirectory);
        if (this.options.overrideHeight > 0
            && this.options.overrideWidth > 0
            && this._applet.getParent() != null
            && this._applet.getParent().getParent() != null) {
            this._applet.getParent().getParent().setSize(this.options.overrideWidth, this.options.overrideHeight);
        }

        super.initializeGame();
    }
}

