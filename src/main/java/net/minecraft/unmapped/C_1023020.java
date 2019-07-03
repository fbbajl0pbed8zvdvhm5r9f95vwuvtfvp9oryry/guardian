package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.realmsclient.dto.RealmsNews;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerPlayerLists;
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
import net.minecraft.realms.Realms;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_1023020 {
    private static final Logger f_7794964 = LogManager.getLogger();
    private final ScheduledExecutorService f_7012338 = Executors.newScheduledThreadPool(3);
    private volatile boolean f_0447832 = true;
    private final C_1023020.C_7875867 f_2412850 = new C_1023020.C_7875867();
    private final C_1023020.C_7710654 f_6345630 = new C_1023020.C_7710654();
    private final C_1023020.C_2566540 f_8721118 = new C_1023020.C_2566540();
    private final C_1023020.C_6766851 f_9856626 = new C_1023020.C_6766851();
    private final C_1023020.C_5280162 f_3637686 = new C_1023020.C_5280162();
    private final Set<RealmsServer> f_2925346 = Sets.newHashSet();
    private List<RealmsServer> f_1987153 = Lists.newArrayList();
    private RealmsServerPlayerLists f_0811513;
    private int f_9382967;
    private boolean f_2781714;
    private boolean f_4241259;
    private String f_3368032;
    private ScheduledFuture<?> f_0071040;
    private ScheduledFuture<?> f_0154472;
    private ScheduledFuture<?> f_8580240;
    private ScheduledFuture<?> f_3380301;
    private ScheduledFuture<?> f_8414385;
    private final Map<C_1023020.C_9092118, Boolean> f_1791397 = new ConcurrentHashMap<>(C_1023020.C_9092118.values().length);

    public boolean m_2793805() {
        return this.f_0447832;
    }

    public synchronized void m_3551912() {
        if (this.f_0447832) {
            this.f_0447832 = false;
            this.m_1472398();
            this.m_7228572();
        }
    }

    public synchronized void m_5172027(List<C_1023020.C_9092118> list) {
        if (this.f_0447832) {
            this.f_0447832 = false;
            this.m_1472398();

            for (C_1023020.C_9092118 c_9092118 : list) {
                this.f_1791397.put(c_9092118, false);
                switch (c_9092118) {
                    case f_6416895:
                        this.f_0071040 = this.f_7012338.scheduleAtFixedRate(this.f_2412850, 0L, 60L, TimeUnit.SECONDS);
                        break;
                    case f_7221767:
                        this.f_0154472 = this.f_7012338.scheduleAtFixedRate(this.f_6345630, 0L, 10L, TimeUnit.SECONDS);
                        break;
                    case f_2288756:
                        this.f_8580240 = this.f_7012338.scheduleAtFixedRate(this.f_8721118, 0L, 60L, TimeUnit.SECONDS);
                        break;
                    case f_2099978:
                        this.f_3380301 = this.f_7012338.scheduleAtFixedRate(this.f_9856626, 0L, 10L, TimeUnit.SECONDS);
                        break;
                    case f_4427137:
                        this.f_8414385 = this.f_7012338.scheduleAtFixedRate(this.f_3637686, 0L, 300L, TimeUnit.SECONDS);
                }
            }
        }
    }

    public boolean m_2047935(C_1023020.C_9092118 c_9092118) {
        Boolean boolean_ = this.f_1791397.get(c_9092118);
        return boolean_ == null ? false : boolean_;
    }

    public void m_9677566() {
        for (C_1023020.C_9092118 c_9092118 : this.f_1791397.keySet()) {
            this.f_1791397.put(c_9092118, false);
        }
    }

    public synchronized void m_0932414() {
        this.m_9333557();
        this.m_3551912();
    }

    public synchronized List<RealmsServer> m_7320283() {
        return Lists.newArrayList(this.f_1987153);
    }

    public synchronized int m_9088665() {
        return this.f_9382967;
    }

    public synchronized boolean m_3091265() {
        return this.f_2781714;
    }

    public synchronized RealmsServerPlayerLists m_7610070() {
        return this.f_0811513;
    }

    public synchronized boolean m_6000913() {
        return this.f_4241259;
    }

    public synchronized String m_3914584() {
        return this.f_3368032;
    }

    public synchronized void m_9333557() {
        this.f_0447832 = true;
        this.m_1472398();
    }

    private void m_7228572() {
        for (C_1023020.C_9092118 c_9092118 : C_1023020.C_9092118.values()) {
            this.f_1791397.put(c_9092118, false);
        }

        this.f_0071040 = this.f_7012338.scheduleAtFixedRate(this.f_2412850, 0L, 60L, TimeUnit.SECONDS);
        this.f_0154472 = this.f_7012338.scheduleAtFixedRate(this.f_6345630, 0L, 10L, TimeUnit.SECONDS);
        this.f_8580240 = this.f_7012338.scheduleAtFixedRate(this.f_8721118, 0L, 60L, TimeUnit.SECONDS);
        this.f_3380301 = this.f_7012338.scheduleAtFixedRate(this.f_9856626, 0L, 10L, TimeUnit.SECONDS);
        this.f_8414385 = this.f_7012338.scheduleAtFixedRate(this.f_3637686, 0L, 300L, TimeUnit.SECONDS);
    }

    private void m_1472398() {
        try {
            if (this.f_0071040 != null) {
                this.f_0071040.cancel(false);
            }

            if (this.f_0154472 != null) {
                this.f_0154472.cancel(false);
            }

            if (this.f_8580240 != null) {
                this.f_8580240.cancel(false);
            }

            if (this.f_3380301 != null) {
                this.f_3380301.cancel(false);
            }

            if (this.f_8414385 != null) {
                this.f_8414385.cancel(false);
            }
        } catch (Exception exception) {
            f_7794964.error("Failed to cancel Realms tasks", exception);
        }
    }

    private synchronized void m_0629535(List<RealmsServer> list) {
        int i = 0;

        for (RealmsServer realmsServer : this.f_2925346) {
            if (list.remove(realmsServer)) {
                i++;
            }
        }

        if (i == 0) {
            this.f_2925346.clear();
        }

        this.f_1987153 = list;
    }

    public synchronized void m_8979837(RealmsServer realmsServer) {
        this.f_1987153.remove(realmsServer);
        this.f_2925346.add(realmsServer);
    }

    private void m_7000871(List<RealmsServer> list) {
        Collections.sort(list, new RealmsServer.a(Realms.getName()));
    }

    private boolean m_9673565() {
        return !this.f_0447832;
    }

    @Environment(EnvType.CLIENT)
    class C_2566540 implements Runnable {
        private C_2566540() {
        }

        @Override
        public void run() {
            if (C_1023020.this.m_9673565()) {
                this.m_9141173();
            }
        }

        private void m_9141173() {
            try {
                C_5868496 c_5868496 = C_5868496.m_9436733();
                if (c_5868496 != null) {
                    C_1023020.this.f_2781714 = c_5868496.m_4131072();
                    C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_2288756, true);
                }
            } catch (Exception exception) {
                C_1023020.f_7794964.error("Couldn't get trial availability", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_5280162 implements Runnable {
        private C_5280162() {
        }

        @Override
        public void run() {
            if (C_1023020.this.m_9673565()) {
                this.m_8486800();
            }
        }

        private void m_8486800() {
            try {
                C_5868496 c_5868496 = C_5868496.m_9436733();
                if (c_5868496 != null) {
                    RealmsNews realmsNews = null;

                    try {
                        realmsNews = c_5868496.m_4681184();
                    } catch (Exception var5) {
                    }

                    C_3731072.C_7103068 c_7103068 = C_3731072.m_2065440();
                    if (realmsNews != null) {
                        String string = realmsNews.newsLink;
                        if (string != null && !string.equals(c_7103068.f_3074066)) {
                            c_7103068.f_7932189 = true;
                            c_7103068.f_3074066 = string;
                            C_3731072.m_3852648(c_7103068);
                        }
                    }

                    C_1023020.this.f_4241259 = c_7103068.f_7932189;
                    C_1023020.this.f_3368032 = c_7103068.f_3074066;
                    C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_4427137, true);
                }
            } catch (Exception exception) {
                C_1023020.f_7794964.error("Couldn't get unread news", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6766851 implements Runnable {
        private C_6766851() {
        }

        @Override
        public void run() {
            if (C_1023020.this.m_9673565()) {
                this.m_7682177();
            }
        }

        private void m_7682177() {
            try {
                C_5868496 c_5868496 = C_5868496.m_9436733();
                if (c_5868496 != null) {
                    C_1023020.this.f_0811513 = c_5868496.m_0895511();
                    C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_2099978, true);
                }
            } catch (Exception exception) {
                C_1023020.f_7794964.error("Couldn't get live stats", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_7710654 implements Runnable {
        private C_7710654() {
        }

        @Override
        public void run() {
            if (C_1023020.this.m_9673565()) {
                this.m_4329397();
            }
        }

        private void m_4329397() {
            try {
                C_5868496 c_5868496 = C_5868496.m_9436733();
                if (c_5868496 != null) {
                    C_1023020.this.f_9382967 = c_5868496.m_4927553();
                    C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_7221767, true);
                }
            } catch (Exception exception) {
                C_1023020.f_7794964.error("Couldn't get pending invite count", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_7875867 implements Runnable {
        private C_7875867() {
        }

        @Override
        public void run() {
            if (C_1023020.this.m_9673565()) {
                this.m_5356473();
            }
        }

        private void m_5356473() {
            try {
                C_5868496 c_5868496 = C_5868496.m_9436733();
                if (c_5868496 != null) {
                    List<RealmsServer> list = c_5868496.m_8503183().servers;
                    if (list != null) {
                        C_1023020.this.m_7000871(list);
                        C_1023020.this.m_0629535(list);
                        C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_6416895, true);
                    } else {
                        C_1023020.f_7794964.warn("Realms server list was null or empty");
                    }
                }
            } catch (Exception exception) {
                C_1023020.this.f_1791397.put(C_1023020.C_9092118.f_6416895, true);
                C_1023020.f_7794964.error("Couldn't get server list", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_9092118 {
        f_6416895,
        f_7221767,
        f_2288756,
        f_2099978,
        f_4427137;
    }
}

