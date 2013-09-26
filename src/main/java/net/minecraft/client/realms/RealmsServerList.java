package net.minecraft.client.realms;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import java.util.Timer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.realms.dto.RealmsServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private volatile boolean needsNewTimer;
    private RealmsServerList__ServerListTimerTask timerTask;
    private Timer timer = new Timer();
    private Set foundServers = Sets.newHashSet();
    private List pendingServers = Lists.newArrayList();
    private int clickable;
    private boolean set;
    private Session session;
    private int subscriptionStatus;

    public RealmsServerList() {
        this.timerTask = new RealmsServerList__ServerListTimerTask(this, null);
        this.timer.schedule(this.timerTask, 0L, 10000L);
        this.session = Minecraft.getInstance().getSession();
    }

    public synchronized void init(Session var1) {
        this.session = var1;
        if (this.needsNewTimer) {
            this.needsNewTimer = false;
            this.timerTask = new RealmsServerList__ServerListTimerTask(this, null);
            this.timer = new Timer();
            this.timer.schedule(this.timerTask, 0L, 10000L);
        }
    }

    public synchronized boolean isSet() {
        return this.set;
    }

    public synchronized void unset() {
        this.set = false;
    }

    public synchronized List getServerList() {
        return Lists.newArrayList(this.pendingServers);
    }

    public int isClickable() {
        return this.clickable;
    }

    public int getSubscriptionStatus() {
        return this.subscriptionStatus;
    }

    public synchronized void cancelTimer() {
        this.needsNewTimer = true;
        this.timerTask.cancel();
        this.timer.cancel();
    }

    private synchronized void setList(List var1) {
        int var2 = 0;

        for (RealmsServer var4 : this.foundServers) {
            if (var1.remove(var4)) {
                var2++;
            }
        }

        if (var2 == 0) {
            this.foundServers.clear();
        }

        this.pendingServers = var1;
        this.set = true;
    }

    public synchronized void serverFound(RealmsServer var1) {
        this.pendingServers.remove(var1);
        this.foundServers.add(var1);
    }

    private void setClickable(int var1) {
        this.clickable = var1;
    }
}

