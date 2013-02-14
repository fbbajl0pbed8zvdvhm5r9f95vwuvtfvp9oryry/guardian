package net.minecraft.snooper;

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
    private Map<String, Object> data = new HashMap<>();
    private final String token = UUID.randomUUID().toString();
    private final URL url;
    private final SnooperPopulator populator;
    private final Timer timer = new Timer("Snooper Timer", true);
    private final Object lock = new Object();
    private final long initTime = System.currentTimeMillis();
    private boolean initialized = false;
    private int count = 0;

    public Snooper(String var1, SnooperPopulator var2) {
        try {
            this.url = new URL("http://snoop.minecraft.net/" + var1 + "?version=" + 1);
        } catch (MalformedURLException var4) {
            throw new IllegalArgumentException();
        }

        this.populator = var2;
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
        this.put("snooper_token", this.token);
        this.put("os_name", System.getProperty("os.name"));
        this.put("os_version", System.getProperty("os.version"));
        this.put("os_architecture", System.getProperty("os.arch"));
        this.put("java_version", System.getProperty("java.version"));
        this.put("version", "13w07a");
        this.populator.initSnooper(this);
    }

    private void putJvmArgs() {
        RuntimeMXBean var1 = ManagementFactory.getRuntimeMXBean();
        List var2 = var1.getInputArguments();
        int var3 = 0;

        for (String var5 : var2) {
            if (var5.startsWith("-X")) {
                this.put("jvm_arg[" + var3++ + "]", var5);
            }
        }

        this.put("jvm_args", var3);
    }

    public void populate() {
        this.put("memory_total", Runtime.getRuntime().totalMemory());
        this.put("memory_max", Runtime.getRuntime().maxMemory());
        this.put("memory_free", Runtime.getRuntime().freeMemory());
        this.put("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.put("run_time", (System.currentTimeMillis() - this.initTime) / 60L * 1000L);
        this.populator.populateSnooper(this);
    }

    public void put(String var1, Object var2) {
        synchronized (this.lock) {
            this.data.put(var1, var2);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<String, String> getAll() {
        LinkedHashMap var1 = new LinkedHashMap();
        synchronized (this.lock) {
            this.populate();

            for (Entry var4 : this.data.entrySet()) {
                var1.put(var4.getKey(), var4.getValue().toString());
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
}

