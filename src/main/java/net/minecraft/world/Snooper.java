package net.minecraft.world;

import com.google.common.collect.Maps;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Map;
import java.util.Timer;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Snooper {
    /**
     * The snooper Map of stats
     */
    private final Map<String, Object> fixedData = Maps.newHashMap();
    /**
     * The client Map of stats
     */
    private final Map<String, Object> dynamicData = Maps.newHashMap();
    private final String token = UUID.randomUUID().toString();
    private final URL url;
    private final SnooperPopulator populator;
    private final Timer timer = new Timer("Snooper Timer", true);
    private final Object lock = new Object();
    private final long startupTime;
    private boolean started;

    public Snooper(String string, SnooperPopulator snooperPopulator, long l) {
        try {
            this.url = new URL("http://snoop.minecraft.net/" + string + "?version=" + 2);
        } catch (MalformedURLException malformedURLException) {
            throw new IllegalArgumentException();
        }

        this.populator = snooperPopulator;
        this.startupTime = l;
    }

    /**
     * Note issuing start multiple times is not an error.
     */
    public void start() {
        if (!this.started) {
        }
    }

    public void prepare() {
        this.setFixedData("memory_total", Runtime.getRuntime().totalMemory());
        this.setFixedData("memory_max", Runtime.getRuntime().maxMemory());
        this.setFixedData("memory_free", Runtime.getRuntime().freeMemory());
        this.setFixedData("cpu_cores", Runtime.getRuntime().availableProcessors());
        this.populator.populateSnooper(this);
    }

    public void setDynamicData(String statName, Object statValue) {
        synchronized (this.lock) {
            this.dynamicData.put(statName, statValue);
        }
    }

    public void setFixedData(String statName, Object statValue) {
        synchronized (this.lock) {
            this.fixedData.put(statName, statValue);
        }
    }

    public boolean isStarted() {
        return this.started;
    }

    public void interrupt() {
        this.timer.cancel();
    }

    @Environment(EnvType.CLIENT)
    public String getToken() {
        return this.token;
    }

    /**
     * Returns the saved value of System#currentTimeMillis when the game started
     */
    public long getStartupTime() {
        return this.startupTime;
    }
}

