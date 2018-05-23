package net.minecraft.snooper;

import com.google.common.collect.Maps;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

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
        }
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

