package net.minecraft.server.dedicated;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4933;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedServerWatchdog implements Runnable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftDedicatedServer server;
    private final long maxTickTime;

    public DedicatedServerWatchdog(MinecraftDedicatedServer var1) {
        this.server = var1;
        this.maxTickTime = var1.getMaxTickTime();
    }

    @Override
    public void run() {
        while (this.server.isRunning()) {
            long var1 = this.server.getServerStartTime();
            long var3 = MinecraftServer.getTimeMillis();
            long var5 = var3 - var1;
            if (var5 > this.maxTickTime) {
                LOGGER.fatal(
                    "A single server tick took "
                        + String.format("%.2f", (float)var5 / 1000.0F)
                        + " seconds (should be max "
                        + String.format("%.2f", 0.05F)
                        + ")"
                );
                LOGGER.fatal("Considering it to be crashed, server will forcibly shutdown.");
                ThreadMXBean var7 = ManagementFactory.getThreadMXBean();
                ThreadInfo[] var8 = var7.dumpAllThreads(true, true);
                StringBuilder var9 = new StringBuilder();
                Error var10 = new Error();

                for (ThreadInfo var14 : var8) {
                    if (var14.getThreadId() == this.server.getThread().getId()) {
                        var10.setStackTrace(var14.getStackTrace());
                    }

                    var9.append(var14);
                    var9.append("\n");
                }

                CrashReport var16 = new CrashReport("Watching Server", var10);
                this.server.populateCrashReport(var16);
                CrashReportSection var17 = var16.addElement("Thread Dump");
                var17.add("Threads", var9);
                File var18 = new File(
                    new File(this.server.getRunDirectory(), "crash-reports"),
                    "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-server.txt"
                );
                if (var16.writeToFile(var18)) {
                    LOGGER.error("This crash report has been saved to: " + var18.getAbsolutePath());
                } else {
                    LOGGER.error("We were unable to save this crash report to disk.");
                }

                this.shutdown();
            }

            try {
                Thread.sleep(var1 + this.maxTickTime - var3);
            } catch (InterruptedException var15) {
            }
        }
    }

    private void shutdown() {
        try {
            Timer var1 = new Timer();
            var1.schedule(new class_4933(this), 10000L);
            System.exit(1);
        } catch (Throwable var2) {
            Runtime.getRuntime().halt(1);
        }
    }
}

