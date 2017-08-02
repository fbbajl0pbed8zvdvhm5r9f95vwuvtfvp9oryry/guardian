package net.minecraft.snooper;

import com.google.common.collect.Maps;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.HttpUtil;

public class Snooper {
    private final Map<String, Object> fixedData = Maps.newHashMap();
    private final Map<String, Object> dynamicData = Maps.newHashMap();
    private final String token = UUID.randomUUID().toString();
    private final URL url;
    private final SnooperPopulator populator;
    private final Timer timer = new Timer("Snooper Timer", true);
    private final Object lock = new Object();
    private final long initTime;
    private boolean initialized;
    private int count;

    public Snooper(String string, SnooperPopulator snooperPopulator, long l) {
        try {
            this.url = new URL("http://snoop.minecraft.net/" + string + "?version=" + 2);
        } catch (MalformedURLException malformedURLException) {
            throw new IllegalArgumentException();
        }

        this.populator = snooperPopulator;
        this.initTime = l;
    }

    public void init() {
        if (!this.initialized) {
            this.initialized = true;
            this.doInit();
            this.timer.schedule(new TimerTask() {
                @Override
                public void run() {
                    if (Snooper.this.populator.isSnooperEnabled()) {
                        Map<String, Object> map;
                        synchronized (Snooper.this.lock) {
                            map = Maps.newHashMap(Snooper.this.dynamicData);
                            if (Snooper.this.count == 0) {
                                map.putAll(Snooper.this.fixedData);
                            }

                            map.put("snooper_count", Snooper.this.count++);
                            map.put("snooper_token", Snooper.this.token);
                        }

                        MinecraftServer minecraftServer = Snooper.this.populator instanceof MinecraftServer ? (MinecraftServer)Snooper.this.populator : null;
                        HttpUtil.post(Snooper.this.url, map, true, minecraftServer == null ? null : minecraftServer.getProxy());
                    }
                }
            }, 0L, 900000L);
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
        this.putDynamic("version", "1.12.1-pre1");
        this.populator.initSnooper(this);
    }

    private void putJvmArgs() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        List<String> list = runtimeMXBean.getInputArguments();
        int i = 0;

        for (String string : list) {
            if (string.startsWith("-X")) {
                this.putDynamic("jvm_arg[" + i++ + "]", string);
            }
        }

        this.putDynamic("jvm_args", i);
    }

    public void populate() {
        this.putFixed("memory_total", Runtime.getRuntime().totalMemory());
        this.putFixed("memory_max", Runtime.getRuntime().maxMemory());
        this.putFixed("memory_free", Runtime.getRuntime().freeMemory());
        this.putFixed("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.populator.populateSnooper(this);
    }

    public void putDynamic(String string, Object object) {
        synchronized (this.lock) {
            this.dynamicData.put(string, object);
        }
    }

    public void putFixed(String string, Object object) {
        synchronized (this.lock) {
            this.fixedData.put(string, object);
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<String, String> getAll() {
        Map<String, String> map = Maps.newLinkedHashMap();
        synchronized (this.lock) {
            this.populate();

            for (Entry<String, Object> entry : this.fixedData.entrySet()) {
                map.put(entry.getKey(), entry.getValue().toString());
            }

            for (Entry<String, Object> entry2 : this.dynamicData.entrySet()) {
                map.put(entry2.getKey(), entry2.getValue().toString());
            }

            return map;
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

