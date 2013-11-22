package net.minecraft.util.snooper;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Snooper {
    private Map gameInfo = new HashMap();
    private final String token = UUID.randomUUID().toString();
    private final URL snooperUrl;
    private final Snoopable snooped;
    private final Timer timer = new Timer("Snooper Timer", true);
    private final Object lock = new Object();
    private final long startTime;
    private boolean active;
    private int snooperCount;

    public Snooper(String var1, Snoopable var2, long var3) {
        try {
            this.snooperUrl = new URL("http://snoop.minecraft.net/" + var1 + "?version=" + 1);
        } catch (MalformedURLException var6) {
            throw new IllegalArgumentException();
        }

        this.snooped = var2;
        this.startTime = var3;
    }

    public void setActive() {
        if (!this.active) {
            this.active = true;
            this.addJavaInfo();
            this.timer.schedule(new SnooperTask(this), 0L, 900000L);
        }
    }

    private void addJavaInfo() {
        this.addJvmArgs();
        this.addGameInfo("snooper_token", this.token);
        this.addGameInfo("os_name", System.getProperty("os.name"));
        this.addGameInfo("os_version", System.getProperty("os.version"));
        this.addGameInfo("os_architecture", System.getProperty("os.arch"));
        this.addGameInfo("java_version", System.getProperty("java.version"));
        this.addGameInfo("version", "13w47e");
        this.snooped.addSnooper(this);
    }

    private void addJvmArgs() {
        RuntimeMXBean var1 = ManagementFactory.getRuntimeMXBean();
        List var2 = var1.getInputArguments();
        int var3 = 0;

        for (String var5 : var2) {
            if (var5.startsWith("-X")) {
                this.addGameInfo("jvm_arg[" + var3++ + "]", var5);
            }
        }

        this.addGameInfo("jvm_args", var3);
    }

    public void addCpuInfo() {
        this.addGameInfo("memory_total", Runtime.getRuntime().totalMemory());
        this.addGameInfo("memory_max", Runtime.getRuntime().maxMemory());
        this.addGameInfo("memory_free", Runtime.getRuntime().freeMemory());
        this.addGameInfo("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.snooped.addSnooperInfo(this);
    }

    public void addGameInfo(String var1, Object var2) {
        synchronized (this.lock) {
            this.gameInfo.put(var1, var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map getAllInfo() {
        LinkedHashMap var1 = new LinkedHashMap();
        synchronized (this.lock) {
            this.addCpuInfo();

            for (Entry var4 : this.gameInfo.entrySet()) {
                var1.put(var4.getKey(), var4.getValue().toString());
            }

            return var1;
        }
    }

    public boolean isActive() {
        return this.active;
    }

    public void cancel() {
        this.timer.cancel();
    }

    @Environment(EnvType.CLIENT)
    public String getSnooperToken() {
        return this.token;
    }

    public long getStartTime() {
        return this.startTime;
    }
}

