package net.minecraft.client.realms;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.unmapped.C_8759485;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(3);
    private volatile boolean needsNewTimer;
    private RealmsServerList__ServerListTimerTask timerTask = new RealmsServerList__ServerListTimerTask(this, null);
    private RealmsServerList__C_7578932 f_6294967 = new RealmsServerList__C_7578932(this, null);
    private RealmsServerList__C_0649742 f_6220147 = new RealmsServerList__C_0649742(this, null);
    private Set foundServers = Sets.newHashSet();
    private List pendingServers = Lists.newArrayList();
    private int numberOfPendingInvites;
    private int subscriptionStatus;
    private ScheduledFuture f_6254721;
    private ScheduledFuture f_4963893;
    private ScheduledFuture f_1979447;
    private Map f_0176787 = new ConcurrentHashMap(C_8759485.values().length);

    public RealmsServerList() {
        this.m_1415711();

        for (C_8759485 var4 : C_8759485.values()) {
            this.f_0176787.put(var4.toString(), false);
        }
    }

    public synchronized void m_1191000() {
        if (this.needsNewTimer) {
            this.needsNewTimer = false;
            this.m_5522112();
            this.m_1415711();
        }
    }

    public synchronized boolean m_3835034(C_8759485 var1) {
        Boolean var2 = (Boolean)this.f_0176787.get(var1.toString());
        return var2 == null ? false : var2;
    }

    public synchronized void m_7668759() {
        for (String var2 : this.f_0176787.keySet()) {
            this.f_0176787.put(var2, false);
        }
    }

    public synchronized List getServerList() {
        return Lists.newArrayList(this.pendingServers);
    }

    public int m_1411184() {
        return this.numberOfPendingInvites;
    }

    public int m_1880680() {
        return this.subscriptionStatus;
    }

    public synchronized void m_6210533() {
        this.needsNewTimer = true;
        this.m_5522112();
    }

    private void m_1415711() {
        this.f_6254721 = this.executorService.scheduleAtFixedRate(this.timerTask, 0L, 60L, TimeUnit.SECONDS);
        this.f_4963893 = this.executorService.scheduleAtFixedRate(this.f_6294967, 0L, 10L, TimeUnit.SECONDS);
        this.f_1979447 = this.executorService.scheduleAtFixedRate(this.f_6220147, 0L, 10L, TimeUnit.SECONDS);
    }

    private void m_5522112() {
        try {
            this.f_6254721.cancel(false);
            this.f_4963893.cancel(false);
            this.f_1979447.cancel(false);
        } catch (Exception var2) {
            LOGGER.error("Failed to cancel Realms tasks");
        }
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
    }

    public synchronized void serverFound(RealmsServer var1) {
        this.pendingServers.remove(var1);
        this.foundServers.add(var1);
    }

    private void sortServers(List var1) {
        Collections.sort(var1, new RealmsServerList__ServerComparator(this, Minecraft.getInstance().getSession().getUsername(), null));
    }

    private boolean m_3668562() {
        return !this.needsNewTimer && Display.isActive();
    }
}

