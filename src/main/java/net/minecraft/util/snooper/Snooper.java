package net.minecraft.util.snooper;

import com.google.common.collect.Maps;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4975;

public class Snooper {
    private final Map systemInfo = Maps.newHashMap();
    private final Map gameInfo = Maps.newHashMap();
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
            this.snooperUrl = new URL("http://snoop.minecraft.net/" + var1 + "?version=" + 2);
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
            this.timer.schedule(new class_4975(this), 0L, 900000L);
        }
    }

    private void addJavaInfo() {
        this.addJvmArgs();
        this.addGameInfo("snooper_token", this.token);
        this.addSystemInfo("snooper_token", this.token);
        this.addSystemInfo("os_name", System.getProperty("os.name"));
        this.addSystemInfo("os_version", System.getProperty("os.version"));
        this.addSystemInfo("os_architecture", System.getProperty("os.arch"));
        this.addSystemInfo("java_version", System.getProperty("java.version"));
        this.addSystemInfo("version", "1.8.1-pre3");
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
        this.addSystemInfo("memory_total", Runtime.getRuntime().totalMemory());
        this.addSystemInfo("memory_max", Runtime.getRuntime().maxMemory());
        this.addSystemInfo("memory_free", Runtime.getRuntime().freeMemory());
        this.addSystemInfo("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.snooped.addSnooperInfo(this);
    }

    public void addGameInfo(String var1, Object var2) {
        synchronized (this.lock) {
            this.gameInfo.put(var1, var2);
        }
    }

    public void addSystemInfo(String var1, Object var2) {
        synchronized (this.lock) {
            this.systemInfo.put(var1, var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map getAllInfo() {
        LinkedHashMap var1 = Maps.newLinkedHashMap();
        synchronized (this.lock) {
            this.addCpuInfo();

            for (Entry var4 : this.systemInfo.entrySet()) {
                var1.put(var4.getKey(), var4.getValue().toString());
            }

            for (Entry var8 : this.gameInfo.entrySet()) {
                var1.put(var8.getKey(), var8.getValue().toString());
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

