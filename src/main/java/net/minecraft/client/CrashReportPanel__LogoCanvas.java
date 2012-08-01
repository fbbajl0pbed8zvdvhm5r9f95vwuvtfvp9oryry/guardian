package net.minecraft.client;

import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class CrashReportPanel__LogoCanvas extends Canvas {
    private BufferedImage logo;

    public CrashReportPanel__LogoCanvas() {
        try {
            this.logo = ImageIO.read(CrashReportPanel.class.getResource("/gui/crash_logo.png"));
        } catch (IOException var2) {
        }

        byte var1 = 100;
        this.setPreferredSize(new Dimension(var1, var1));
        this.setMinimumSize(new Dimension(var1, var1));
    }

    @Override
    public void paint(Graphics var1) {
        super.paint(var1);
        var1.drawImage(this.logo, this.getWidth() / 2 - this.logo.getWidth() / 2, 32, null);
    }
}

