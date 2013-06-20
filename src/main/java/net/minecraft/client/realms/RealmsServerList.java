package net.minecraft.client.realms;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private volatile boolean needsNewTimer;
    private RealmsServerList__ServerListTimerTask timerTask;
    private Timer timer = new Timer();
    private List pendingServers = new ArrayList();
    private int clickable;
    private boolean set;
    private Session session;

    public RealmsServerList() {
        this.timerTask = new RealmsServerList__ServerListTimerTask(this, null);
        this.timer.schedule(this.timerTask, 0L, 10000L);
    }

    public synchronized void init(Session var1) {
        this.session = var1;
        if (!this.needsNewTimer) {
            this.timerTask.cancel();
            this.timer.cancel();
        }

        this.timerTask = new RealmsServerList__ServerListTimerTask(this, null);
        this.timer = new Timer();
        this.timer.schedule(this.timerTask, 0L, 10000L);
        if (this.needsNewTimer) {
            this.needsNewTimer = false;
        }
    }

    public synchronized boolean isSet() {
        return this.set;
    }

    public synchronized void unset() {
        this.set = false;
    }

    public synchronized List getServerList() {
        return Collections.unmodifiableList(this.pendingServers);
    }

    public int isClickable() {
        return this.clickable;
    }

    public synchronized void cancelTimer() {
        this.needsNewTimer = true;
        this.timerTask.cancel();
        this.timer.cancel();
    }

    private synchronized void setList(List var1) {
        if (!var1.equals(this.pendingServers)) {
            this.pendingServers = var1;
            this.set = true;
        }
    }

    private void setClickable(int var1) {
        this.clickable = var1;
    }
}

