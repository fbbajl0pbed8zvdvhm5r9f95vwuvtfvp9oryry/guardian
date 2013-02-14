package net.minecraft.client.realms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.RealmsServer;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private volatile boolean needsNewTimer = false;
    private RealmsServerList__ServerListTimerTask timerTask;
    private Timer timer = new Timer();
    private List<RealmsServer> pendingServers = new ArrayList<>();
    private boolean set = false;
    private String f_34526761;

    public RealmsServerList(String var1) {
        this.f_34526761 = var1;
        this.timerTask = new RealmsServerList__ServerListTimerTask(this, null);
        this.timer.schedule(this.timerTask, 0L, 10000L);
    }

    public synchronized boolean isSet() {
        return this.set;
    }

    public synchronized void unset() {
        this.set = false;
    }

    public synchronized List<RealmsServer> getServerList() {
        return Collections.unmodifiableList(this.pendingServers);
    }

    private synchronized void setList(List<RealmsServer> var1) {
        if (!var1.equals(this.pendingServers)) {
            this.pendingServers = var1;
            this.set = true;
        }
    }

    public synchronized void cancelTimer() {
        this.needsNewTimer = true;
        this.timerTask.cancel();
        this.timer.cancel();
    }
}

