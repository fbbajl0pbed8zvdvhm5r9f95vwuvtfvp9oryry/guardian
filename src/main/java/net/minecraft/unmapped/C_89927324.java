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
public class C_89927324 {
    private static final Logger f_74752604 = LogManager.getLogger();
    private final ScheduledExecutorService f_57397380 = Executors.newScheduledThreadPool(3);
    private volatile boolean f_71238532 = true;
    private final C_89927324.C_04139776 f_68407972 = new C_89927324.C_04139776();
    private final C_89927324.C_35819641 f_59220797 = new C_89927324.C_35819641();
    private final C_89927324.C_39340630 f_24037581 = new C_89927324.C_39340630();
    private final C_89927324.C_01786400 f_83871721 = new C_89927324.C_01786400();
    private final C_89927324.C_86948158 f_03967130 = new C_89927324.C_86948158();
    private final Set<RealmsServer> f_70296333 = Sets.newHashSet();
    private List<RealmsServer> f_04403242 = Lists.newArrayList();
    private RealmsServerPlayerLists f_52879404;
    private int f_77886271;
    private boolean f_72717212;
    private boolean f_02551597;
    private String f_57582768;
    private ScheduledFuture<?> f_40596063;
    private ScheduledFuture<?> f_75073668;
    private ScheduledFuture<?> f_14906923;
    private ScheduledFuture<?> f_87090008;
    private ScheduledFuture<?> f_19661757;
    private final Map<C_89927324.C_88275477, Boolean> f_43371482 = new ConcurrentHashMap<>(C_89927324.C_88275477.values().length);

    public boolean m_05295726() {
        return this.f_71238532;
    }

    public synchronized void m_47750639() {
        if (this.f_71238532) {
            this.f_71238532 = false;
            this.m_95413965();
            this.m_76631531();
        }
    }

    public synchronized void m_70839712(List<C_89927324.C_88275477> list) {
        if (this.f_71238532) {
            this.f_71238532 = false;
            this.m_95413965();

            for (C_89927324.C_88275477 c_88275477 : list) {
                this.f_43371482.put(c_88275477, false);
                switch (c_88275477) {
                    case SERVER_LIST:
                        this.f_40596063 = this.f_57397380.scheduleAtFixedRate(this.f_68407972, 0L, 60L, TimeUnit.SECONDS);
                        break;
                    case PENDING_INVITE:
                        this.f_75073668 = this.f_57397380.scheduleAtFixedRate(this.f_59220797, 0L, 10L, TimeUnit.SECONDS);
                        break;
                    case TRIAL_AVAILABLE:
                        this.f_14906923 = this.f_57397380.scheduleAtFixedRate(this.f_24037581, 0L, 60L, TimeUnit.SECONDS);
                        break;
                    case LIVE_STATS:
                        this.f_87090008 = this.f_57397380.scheduleAtFixedRate(this.f_83871721, 0L, 10L, TimeUnit.SECONDS);
                        break;
                    case UNREAD_NEWS:
                        this.f_19661757 = this.f_57397380.scheduleAtFixedRate(this.f_03967130, 0L, 300L, TimeUnit.SECONDS);
                }
            }
        }
    }

    public boolean m_17440044(C_89927324.C_88275477 c_88275477) {
        Boolean boolean_ = this.f_43371482.get(c_88275477);
        return boolean_ == null ? false : boolean_;
    }

    public void m_21237389() {
        for (C_89927324.C_88275477 c_88275477 : this.f_43371482.keySet()) {
            this.f_43371482.put(c_88275477, false);
        }
    }

    public synchronized void m_83393873() {
        this.m_66654098();
        this.m_47750639();
    }

    public synchronized List<RealmsServer> m_59943448() {
        return Lists.newArrayList(this.f_04403242);
    }

    public synchronized int m_47631566() {
        return this.f_77886271;
    }

    public synchronized boolean m_99119286() {
        return this.f_72717212;
    }

    public synchronized RealmsServerPlayerLists m_12311171() {
        return this.f_52879404;
    }

    public synchronized boolean m_71394410() {
        return this.f_02551597;
    }

    public synchronized String m_40234264() {
        return this.f_57582768;
    }

    public synchronized void m_66654098() {
        this.f_71238532 = true;
        this.m_95413965();
    }

    private void m_76631531() {
        for (C_89927324.C_88275477 c_88275477 : C_89927324.C_88275477.values()) {
            this.f_43371482.put(c_88275477, false);
        }

        this.f_40596063 = this.f_57397380.scheduleAtFixedRate(this.f_68407972, 0L, 60L, TimeUnit.SECONDS);
        this.f_75073668 = this.f_57397380.scheduleAtFixedRate(this.f_59220797, 0L, 10L, TimeUnit.SECONDS);
        this.f_14906923 = this.f_57397380.scheduleAtFixedRate(this.f_24037581, 0L, 60L, TimeUnit.SECONDS);
        this.f_87090008 = this.f_57397380.scheduleAtFixedRate(this.f_83871721, 0L, 10L, TimeUnit.SECONDS);
        this.f_19661757 = this.f_57397380.scheduleAtFixedRate(this.f_03967130, 0L, 300L, TimeUnit.SECONDS);
    }

    private void m_95413965() {
        try {
            if (this.f_40596063 != null) {
                this.f_40596063.cancel(false);
            }

            if (this.f_75073668 != null) {
                this.f_75073668.cancel(false);
            }

            if (this.f_14906923 != null) {
                this.f_14906923.cancel(false);
            }

            if (this.f_87090008 != null) {
                this.f_87090008.cancel(false);
            }

            if (this.f_19661757 != null) {
                this.f_19661757.cancel(false);
            }
        } catch (Exception exception) {
            f_74752604.error("Failed to cancel Realms tasks", exception);
        }
    }

    private synchronized void m_99267180(List<RealmsServer> list) {
        int i = 0;

        for (RealmsServer realmsServer : this.f_70296333) {
            if (list.remove(realmsServer)) {
                i++;
            }
        }

        if (i == 0) {
            this.f_70296333.clear();
        }

        this.f_04403242 = list;
    }

    public synchronized void m_74374444(RealmsServer realmsServer) {
        this.f_04403242.remove(realmsServer);
        this.f_70296333.add(realmsServer);
    }

    private void m_17646424(List<RealmsServer> list) {
        Collections.sort(list, new RealmsServer.C_93158298(Realms.m_92587111()));
    }

    private boolean m_04317002() {
        return !this.f_71238532;
    }

    @Environment(EnvType.CLIENT)
    class C_01786400 implements Runnable {
        private C_01786400() {
        }

        @Override
        public void run() {
            if (C_89927324.this.m_04317002()) {
                this.m_37506908();
            }
        }

        private void m_37506908() {
            try {
                C_57614091 c_57614091 = C_57614091.m_16096503();
                if (c_57614091 != null) {
                    C_89927324.this.f_52879404 = c_57614091.m_62731609();
                    C_89927324.this.f_43371482.put(C_89927324.C_88275477.LIVE_STATS, true);
                }
            } catch (Exception exception) {
                C_89927324.f_74752604.error("Couldn't get live stats", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_04139776 implements Runnable {
        private C_04139776() {
        }

        @Override
        public void run() {
            if (C_89927324.this.m_04317002()) {
                this.m_44589042();
            }
        }

        private void m_44589042() {
            try {
                C_57614091 c_57614091 = C_57614091.m_16096503();
                if (c_57614091 != null) {
                    List<RealmsServer> list = c_57614091.m_16609790().f_42835415;
                    if (list != null) {
                        C_89927324.this.m_17646424(list);
                        C_89927324.this.m_99267180(list);
                        C_89927324.this.f_43371482.put(C_89927324.C_88275477.SERVER_LIST, true);
                    } else {
                        C_89927324.f_74752604.warn("Realms server list was null or empty");
                    }
                }
            } catch (Exception exception) {
                C_89927324.this.f_43371482.put(C_89927324.C_88275477.SERVER_LIST, true);
                C_89927324.f_74752604.error("Couldn't get server list", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_35819641 implements Runnable {
        private C_35819641() {
        }

        @Override
        public void run() {
            if (C_89927324.this.m_04317002()) {
                this.m_23432183();
            }
        }

        private void m_23432183() {
            try {
                C_57614091 c_57614091 = C_57614091.m_16096503();
                if (c_57614091 != null) {
                    C_89927324.this.f_77886271 = c_57614091.m_88268754();
                    C_89927324.this.f_43371482.put(C_89927324.C_88275477.PENDING_INVITE, true);
                }
            } catch (Exception exception) {
                C_89927324.f_74752604.error("Couldn't get pending invite count", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_39340630 implements Runnable {
        private C_39340630() {
        }

        @Override
        public void run() {
            if (C_89927324.this.m_04317002()) {
                this.m_85176380();
            }
        }

        private void m_85176380() {
            try {
                C_57614091 c_57614091 = C_57614091.m_16096503();
                if (c_57614091 != null) {
                    C_89927324.this.f_72717212 = c_57614091.m_38897663();
                    C_89927324.this.f_43371482.put(C_89927324.C_88275477.TRIAL_AVAILABLE, true);
                }
            } catch (Exception exception) {
                C_89927324.f_74752604.error("Couldn't get trial availability", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_86948158 implements Runnable {
        private C_86948158() {
        }

        @Override
        public void run() {
            if (C_89927324.this.m_04317002()) {
                this.m_39392804();
            }
        }

        private void m_39392804() {
            try {
                C_57614091 c_57614091 = C_57614091.m_16096503();
                if (c_57614091 != null) {
                    RealmsNews realmsNews = null;

                    try {
                        realmsNews = c_57614091.m_21366977();
                    } catch (Exception var5) {
                    }

                    C_82293542.C_73170288 c_73170288 = C_82293542.m_79092010();
                    if (realmsNews != null) {
                        String string = realmsNews.f_00898895;
                        if (string != null && !string.equals(c_73170288.f_04159199)) {
                            c_73170288.f_45414769 = true;
                            c_73170288.f_04159199 = string;
                            C_82293542.m_09349465(c_73170288);
                        }
                    }

                    C_89927324.this.f_02551597 = c_73170288.f_45414769;
                    C_89927324.this.f_57582768 = c_73170288.f_04159199;
                    C_89927324.this.f_43371482.put(C_89927324.C_88275477.UNREAD_NEWS, true);
                }
            } catch (Exception exception) {
                C_89927324.f_74752604.error("Couldn't get unread news", exception);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public enum C_88275477 {
        SERVER_LIST,
        PENDING_INVITE,
        TRIAL_AVAILABLE,
        LIVE_STATS,
        UNREAD_NEWS;
    }
}

