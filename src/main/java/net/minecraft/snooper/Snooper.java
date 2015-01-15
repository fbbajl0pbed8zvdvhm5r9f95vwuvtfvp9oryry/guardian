package net.minecraft.snooper;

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

public class Snooper {
    private final Map fixedData = Maps.newHashMap();
    private final Map dynamicData = Maps.newHashMap();
    private final String token = UUID.randomUUID().toString();
    private final URL url;
    private final SnooperPopulator populator;
    private final Timer timer = new Timer("Snooper Timer", true);
    private final Object lock = new Object();
    private final long initTime;
    private boolean initialized;
    private int count;

    public Snooper(String var1, SnooperPopulator var2, long var3) {
        try {
            this.url = new URL("http://snoop.minecraft.net/" + var1 + "?version=" + 2);
        } catch (MalformedURLException var6) {
            throw new IllegalArgumentException();
        }

        this.populator = var2;
        this.initTime = var3;
    }

    public void init() {
        if (!this.initialized) {
            this.initialized = true;
            this.doInit();
            this.timer.schedule(new Snooper__47666066(this), 0L, 900000L);
        }
    }

    private void doInit() {
        this.putJvmArgs();
        this.putDynamic("snooper_token", this.token);
        this.putFixed("snooper_token", this.token);
        this.putFixed("os_name", System.getProperty("os.name"));
        this.putFixed("os_version", System.getProperty("os.version"));
        this.putFixed("os_architecture", System.getProperty("os.arch"));
        this.putFixed("java_version", System.getProperty("java.version"));
        this.putDynamic("version", "1.8.2-pre2");
        this.populator.initSnooper(this);
    }

    private void putJvmArgs() {
        RuntimeMXBean var1 = ManagementFactory.getRuntimeMXBean();
        List var2 = var1.getInputArguments();
        int var3 = 0;

        for (String var5 : var2) {
            if (var5.startsWith("-X")) {
                this.putDynamic("jvm_arg[" + var3++ + "]", var5);
            }
        }

        this.putDynamic("jvm_args", var3);
    }

    public void populate() {
        this.putFixed("memory_total", Runtime.getRuntime().totalMemory());
        this.putFixed("memory_max", Runtime.getRuntime().maxMemory());
        this.putFixed("memory_free", Runtime.getRuntime().freeMemory());
        this.putFixed("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.populator.populateSnooper(this);
    }

    public void putDynamic(String var1, Object var2) {
        synchronized (this.lock) {
            this.dynamicData.put(var1, var2);
        }
    }

    public void putFixed(String var1, Object var2) {
        synchronized (this.lock) {
            this.fixedData.put(var1, var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map getAll() {
        LinkedHashMap var1 = Maps.newLinkedHashMap();
        synchronized (this.lock) {
            this.populate();

            for (Entry var4 : this.fixedData.entrySet()) {
                var1.put(var4.getKey(), var4.getValue().toString());
            }

            for (Entry var8 : this.dynamicData.entrySet()) {
                var1.put(var8.getKey(), var8.getValue().toString());
            }

            return var1;
        }
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public void interrupt() {
        this.timer.cancel();
    }

    @Environment(EnvType.CLIENT)
    public String getToken() {
        return this.token;
    }

    public long getInitTime() {
        return this.initTime;
    }
}

