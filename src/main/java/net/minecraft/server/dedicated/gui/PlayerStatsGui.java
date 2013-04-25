package net.minecraft.server.dedicated.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.text.DecimalFormat;
import javax.swing.JComponent;
import javax.swing.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.RemoteConnection;
import net.minecraft.server.MinecraftServer;

@Environment(EnvType.SERVER)
public class PlayerStatsGui extends JComponent {
    private static final DecimalFormat AVG_TICK_FORMAT = new DecimalFormat("########0.000");
    private int[] memoryUsePercentage = new int[256];
    private int memoryUsage = 0;
    private String[] lines = new String[11];
    private final MinecraftServer server;

    public PlayerStatsGui(MinecraftServer var1) {
        this.server = var1;
        this.setPreferredSize(new Dimension(456, 246));
        this.setMinimumSize(new Dimension(456, 246));
        this.setMaximumSize(new Dimension(456, 246));
        new Timer(500, new PlayerStatsGui__94457548(this)).start();
        this.setBackground(Color.BLACK);
    }

    private void update() {
        long var1 = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        System.gc();
        this.lines[0] = "Memory use: "
            + var1 / 1024L / 1024L
            + " mb ("
            + Runtime.getRuntime().freeMemory() * 100L / Runtime.getRuntime().maxMemory()
            + "% free)";
        this.lines[1] = "Threads: " + RemoteConnection.READ_THREAD_COUNTER.get() + " + " + RemoteConnection.WRITE_THREAD_COUNTER.get();
        this.lines[2] = "Avg tick: " + AVG_TICK_FORMAT.format(this.average(this.server.averageTickTimes) * 1.0E-6) + " ms";
        this.lines[3] = "Avg sent: "
            + (int)this.average(this.server.averageSentPacketCount)
            + ", Avg size: "
            + (int)this.average(this.server.averageSentPacketSize);
        this.lines[4] = "Avg rec: "
            + (int)this.average(this.server.averageReceivedPacketCount)
            + ", Avg size: "
            + (int)this.average(this.server.averageReceivedPacketSize);
        if (this.server.worlds != null) {
            for (int var3 = 0; var3 < this.server.worlds.length; var3++) {
                this.lines[5 + var3] = "Lvl " + var3 + " tick: " + AVG_TICK_FORMAT.format(this.average(this.server.worldTickTimes[var3]) * 1.0E-6) + " ms";
                if (this.server.worlds[var3] != null && this.server.worlds[var3].chunkCache != null) {
                    this.lines[5 + var3] = this.lines[5 + var3] + ", " + this.server.worlds[var3].chunkCache.getDebugInfo();
                    this.lines[5 + var3] = this.lines[5 + var3]
                        + ", Vec3: "
                        + this.server.worlds[var3].getVec3dPool().getSizeThisTick()
                        + " / "
                        + this.server.worlds[var3].getVec3dPool().getSize();
                }
            }
        }

        double var5 = 12500.0;
        this.memoryUsePercentage[this.memoryUsage++ & 0xFF] = (int)(this.average(this.server.averageSentPacketSize) * 100.0 / 12500.0);
        this.repaint();
    }

    private double average(long[] var1) {
        long var2 = 0L;

        for (int var4 = 0; var4 < var1.length; var4++) {
            var2 += var1[var4];
        }

        return (double)var2 / var1.length;
    }

    @Override
    public void paint(Graphics var1) {
        var1.setColor(new Color(16777215));
        var1.fillRect(0, 0, 456, 246);

        for (int var2 = 0; var2 < 256; var2++) {
            int var3 = this.memoryUsePercentage[var2 + this.memoryUsage & 0xFF];
            var1.setColor(new Color(var3 + 28 << 16));
            var1.fillRect(var2, 100 - var3, 1, var3);
        }

        var1.setColor(Color.BLACK);

        for (int var4 = 0; var4 < this.lines.length; var4++) {
            String var5 = this.lines[var4];
            if (var5 != null) {
                var1.drawString(var5, 32, 116 + var4 * 16);
            }
        }
    }
}

