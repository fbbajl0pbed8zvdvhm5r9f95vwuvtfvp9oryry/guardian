package net.minecraft.server.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.Timer;
import net.minecraft.Util;
import net.minecraft.server.MinecraftServer;

public class StatsComponent extends JComponent {
    private static final DecimalFormat DECIMAL_FORMAT = (DecimalFormat)Util.make(new DecimalFormat("########0.000"), (decimalFormat) -> {
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
    });
    private final int[] values = new int[256];
    private int vp;
    private final String[] msgs = new String[11];
    private final MinecraftServer server;
    private final Timer timer;

    public StatsComponent(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        this.setPreferredSize(new Dimension(456, 246));
        this.setMinimumSize(new Dimension(456, 246));
        this.setMaximumSize(new Dimension(456, 246));
        this.timer = new Timer(500, (actionEvent) -> {
            this.tick();
        });
        this.timer.start();
        this.setBackground(Color.BLACK);
    }

    private void tick() {
        long l = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        this.msgs[0] = "Memory use: " + l / 1024L / 1024L + " mb (" + Runtime.getRuntime().freeMemory() * 100L / Runtime.getRuntime().maxMemory() + "% free)";
        String[] var10000 = this.msgs;
        DecimalFormat var10002 = DECIMAL_FORMAT;
        double var10003 = this.getAverage(this.server.tickTimes);
        var10000[1] = "Avg tick: " + var10002.format(var10003 * 1.0E-6) + " ms";
        this.values[this.vp++ & 255] = (int)(l * 100L / Runtime.getRuntime().maxMemory());
        this.repaint();
    }

    private double getAverage(long[] ls) {
        long l = 0L;
        long[] var4 = ls;
        int var5 = ls.length;

        for(int var6 = 0; var6 < var5; ++var6) {
            long m = var4[var6];
            l += m;
        }

        return (double)l / (double)ls.length;
    }

    public void paint(Graphics graphics) {
        graphics.setColor(new Color(16777215));
        graphics.fillRect(0, 0, 456, 246);

        int k;
        for(k = 0; k < 256; ++k) {
            int j = this.values[k + this.vp & 255];
            graphics.setColor(new Color(j + 28 << 16));
            graphics.fillRect(k, 100 - j, 1, j);
        }

        graphics.setColor(Color.BLACK);

        for(k = 0; k < this.msgs.length; ++k) {
            String string = this.msgs[k];
            if (string != null) {
                graphics.drawString(string, 32, 116 + k * 16);
            }
        }

    }

    public void close() {
        this.timer.stop();
    }
}

