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
import net.minecraft.unmapped.C_16001007;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

@Environment(EnvType.CLIENT)
public class RealmsServerList {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(3);
    private volatile boolean needsNewTimer;
    private RealmsServerList__ServerListTimerTask timerTask = new RealmsServerList__ServerListTimerTask(this, null);
    private RealmsServerList__C_85937944 f_78214504 = new RealmsServerList__C_85937944(this, null);
    private RealmsServerList__C_87471266 f_14954935 = new RealmsServerList__C_87471266(this, null);
    private Set foundServers = Sets.newHashSet();
    private List pendingServers = Lists.newArrayList();
    private int numberOfPendingInvites;
    private int subscriptionStatus;
    private ScheduledFuture f_76214009;
    private ScheduledFuture f_59168578;
    private ScheduledFuture f_54769011;
    private Map f_19497747 = new ConcurrentHashMap(C_16001007.values().length);

    public RealmsServerList() {
        this.m_36870448();

        for (C_16001007 var4 : C_16001007.values()) {
            this.f_19497747.put(var4.toString(), false);
        }
    }

    public synchronized void m_50898089() {
        if (this.needsNewTimer) {
            this.needsNewTimer = false;
            this.m_90886658();
            this.m_36870448();
        }
    }

    public synchronized boolean m_42326827(C_16001007 var1) {
        Boolean var2 = (Boolean)this.f_19497747.get(var1.toString());
        return var2 == null ? false : var2;
    }

    public synchronized void m_68894338() {
        for (String var2 : this.f_19497747.keySet()) {
            this.f_19497747.put(var2, false);
        }
    }

    public synchronized List getServerList() {
        return Lists.newArrayList(this.pendingServers);
    }

    public int m_92759803() {
        return this.numberOfPendingInvites;
    }

    public int m_72384008() {
        return this.subscriptionStatus;
    }

    public synchronized void m_88771675() {
        this.needsNewTimer = true;
        this.m_90886658();
    }

    private void m_36870448() {
        this.f_76214009 = this.executorService.scheduleAtFixedRate(this.timerTask, 0L, 60L, TimeUnit.SECONDS);
        this.f_59168578 = this.executorService.scheduleAtFixedRate(this.f_78214504, 0L, 10L, TimeUnit.SECONDS);
        this.f_54769011 = this.executorService.scheduleAtFixedRate(this.f_14954935, 0L, 10L, TimeUnit.SECONDS);
    }

    private void m_90886658() {
        try {
            this.f_76214009.cancel(false);
            this.f_59168578.cancel(false);
            this.f_54769011.cancel(false);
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

    private boolean m_52787635() {
        return !this.needsNewTimer && Display.isActive();
    }
}

