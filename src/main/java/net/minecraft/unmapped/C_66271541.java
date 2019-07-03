package net.minecraft.unmapped;

import com.google.common.util.concurrent.RateLimiter;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.WorldDownload;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsDefaultVertexFormat;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.Tezzelator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_66271541 extends RealmsScreen {
    private static final Logger f_25504582 = LogManager.getLogger();
    private final RealmsScreen f_10228290;
    private final WorldDownload f_32289476;
    private final String f_75578171;
    private final RateLimiter f_50482442;
    private RealmsButton f_73734528;
    private final String f_07844084;
    private final C_66271541.C_05877045 f_47078226;
    private volatile String f_60887772;
    private volatile String f_61854724;
    private volatile String f_22380957;
    private volatile boolean f_93333375;
    private volatile boolean f_37905088 = true;
    private volatile boolean f_62620358;
    private volatile boolean f_22924834;
    private Long f_40355852;
    private Long f_65091845;
    private long f_84180136;
    private int f_71169975;
    private static final String[] f_55850011 = new String[]{"", ".", ". .", ". . ."};
    private int f_22881252;
    private final int f_45214009 = 100;
    private int f_34430725 = -1;
    private boolean f_12515002;
    private static final ReentrantLock f_71812161 = new ReentrantLock();

    public C_66271541(RealmsScreen realmsScreen, WorldDownload worldDownload, String string) {
        this.f_10228290 = realmsScreen;
        this.f_07844084 = string;
        this.f_32289476 = worldDownload;
        this.f_47078226 = new C_66271541.C_05877045();
        this.f_75578171 = m_05352511("mco.download.title");
        this.f_50482442 = RateLimiter.create(0.1F);
    }

    public void m_94441636(int i) {
        this.f_34430725 = i;
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.addButton(this.f_73734528 = new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() - 42, 200, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                C_66271541.this.f_93333375 = true;
                C_66271541.this.m_03205447();
            }
        });
        this.m_67015578();
    }

    private void m_67015578() {
        if (!this.f_62620358) {
            if (!this.f_12515002 && this.m_44121993(this.f_32289476.f_75941806) >= 5368709120L) {
                String string = m_87326710("mco.download.confirmation.line1", m_50866919(5368709120L));
                String string2 = m_05352511("mco.download.confirmation.line2");
                Realms.setScreen(new C_45790653(this, C_45790653.C_57785477.WARNING, string, string2, false, 100));
            } else {
                this.m_11312522();
            }
        }
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        this.f_12515002 = true;
        Realms.setScreen(this);
        this.m_11312522();
    }

    private long m_44121993(String string) {
        C_56708277 c_56708277 = new C_56708277();
        return c_56708277.m_04995911(string);
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
        this.f_71169975++;
        if (this.f_61854724 != null && this.f_50482442.tryAcquire(1)) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(this.f_75578171);
            arrayList.add(this.f_61854724);
            if (this.f_22380957 != null) {
                arrayList.add(this.f_22380957 + "%");
                arrayList.add(m_68182826(this.f_84180136));
            }

            if (this.f_60887772 != null) {
                arrayList.add(this.f_60887772);
            }

            String string = String.join(System.lineSeparator(), arrayList);
            Realms.m_58352341(string);
        }
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.f_93333375 = true;
            this.m_03205447();
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_03205447() {
        if (this.f_62620358 && this.f_34430725 != -1 && this.f_60887772 == null) {
            this.f_10228290.m_81123431(true, this.f_34430725);
        }

        Realms.setScreen(this.f_10228290);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.f_22924834 && !this.f_62620358) {
            this.f_61854724 = m_05352511("mco.download.extracting");
        }

        this.drawCenteredString(this.f_75578171, this.getWidth() / 2, 20, 16777215);
        this.drawCenteredString(this.f_61854724, this.getWidth() / 2, 50, 16777215);
        if (this.f_37905088) {
            this.m_15887950();
        }

        if (this.f_47078226.f_09703686 != 0L && !this.f_93333375) {
            this.m_86477469();
            this.m_04827349();
        }

        if (this.f_60887772 != null) {
            this.drawCenteredString(this.f_60887772, this.getWidth() / 2, 110, 16711680);
        }

        super.render(i, j, f);
    }

    private void m_15887950() {
        int i = this.m_60030915(this.f_61854724);
        if (this.f_71169975 % 10 == 0) {
            this.f_22881252++;
        }

        this.m_77885516(f_55850011[this.f_22881252 % f_55850011.length], this.getWidth() / 2 + i / 2 + 5, 50, 16777215);
    }

    private void m_86477469() {
        double d = this.f_47078226.f_09703686.doubleValue() / this.f_47078226.f_62328415.doubleValue() * 100.0;
        this.f_22380957 = String.format(Locale.ROOT, "%.1f", d);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBoundTexture();
        Tezzelator tezzelator = Tezzelator.INSTANCE;
        tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
        double e = this.getWidth() / 2 - 100;
        double f = 0.5;
        tezzelator.m_74800724(e - 0.5, 95.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0 + 0.5, 95.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0 + 0.5, 79.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e - 0.5, 79.5, 0.0).m_88702480(217, 210, 210, 255).m_34013104();
        tezzelator.m_74800724(e, 95.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0, 95.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e + 200.0 * d / 100.0, 80.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_74800724(e, 80.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
        tezzelator.m_58652306();
        GlStateManager.enableBoundTexture();
        this.drawCenteredString(this.f_22380957 + " %", this.getWidth() / 2, 84, 16777215);
    }

    private void m_04827349() {
        if (this.f_71169975 % 20 == 0) {
            if (this.f_40355852 != null) {
                long l = System.currentTimeMillis() - this.f_65091845;
                if (l == 0L) {
                    l = 1L;
                }

                this.f_84180136 = 1000L * (this.f_47078226.f_09703686 - this.f_40355852) / l;
                this.m_82463268(this.f_84180136);
            }

            this.f_40355852 = this.f_47078226.f_09703686;
            this.f_65091845 = System.currentTimeMillis();
        } else {
            this.m_82463268(this.f_84180136);
        }
    }

    private void m_82463268(long l) {
        if (l > 0L) {
            int i = this.m_60030915(this.f_22380957);
            String string = "(" + m_68182826(l) + ")";
            this.m_77885516(string, this.getWidth() / 2 + i / 2 + 15, 84, 16777215);
        }
    }

    public static String m_68182826(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B/s";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.1f %sB/s", l / Math.pow(1024.0, j), string);
    }

    public static String m_50866919(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.0f %sB", l / Math.pow(1024.0, j), string);
    }

    private void m_11312522() {
        (new Thread() {
            @Override
            public void run() {
                try {
                    try {
                        if (!C_66271541.f_71812161.tryLock(1L, TimeUnit.SECONDS)) {
                            return;
                        }

                        C_66271541.this.f_61854724 = RealmsScreen.m_05352511("mco.download.preparing");
                        if (C_66271541.this.f_93333375) {
                            C_66271541.this.m_91036603();
                            return;
                        }

                        C_66271541.this.f_61854724 = RealmsScreen.m_87326710("mco.download.downloading", C_66271541.this.f_07844084);
                        C_56708277 c_56708277 = new C_56708277();
                        c_56708277.m_04995911(C_66271541.this.f_32289476.f_75941806);
                        c_56708277.m_48071494(C_66271541.this.f_32289476, C_66271541.this.f_07844084, C_66271541.this.f_47078226, C_66271541.this.m_26277836());

                        while (!c_56708277.m_46232761()) {
                            if (c_56708277.m_08920260()) {
                                c_56708277.m_03090739();
                                C_66271541.this.f_60887772 = RealmsScreen.m_05352511("mco.download.failed");
                                C_66271541.this.f_73734528.m_81866445(RealmsScreen.m_05352511("gui.done"));
                                return;
                            }

                            if (c_56708277.m_75074686()) {
                                C_66271541.this.f_22924834 = true;
                            }

                            if (C_66271541.this.f_93333375) {
                                c_56708277.m_03090739();
                                C_66271541.this.m_91036603();
                                return;
                            }

                            try {
                                Thread.sleep(500L);
                            } catch (InterruptedException interruptedException) {
                                C_66271541.f_25504582.error("Failed to check Realms backup download status");
                            }
                        }

                        C_66271541.this.f_62620358 = true;
                        C_66271541.this.f_61854724 = RealmsScreen.m_05352511("mco.download.done");
                        C_66271541.this.f_73734528.m_81866445(RealmsScreen.m_05352511("gui.done"));
                        return;
                    } catch (InterruptedException interruptedException2) {
                        C_66271541.f_25504582.error("Could not acquire upload lock");
                    } catch (Exception exception) {
                        C_66271541.this.f_60887772 = RealmsScreen.m_05352511("mco.download.failed");
                        exception.printStackTrace();
                    }
                } finally {
                    if (!C_66271541.f_71812161.isHeldByCurrentThread()) {
                        return;
                    }

                    C_66271541.f_71812161.unlock();
                    C_66271541.this.f_37905088 = false;
                    C_66271541.this.f_62620358 = true;
                }
            }
        }).start();
    }

    private void m_91036603() {
        this.f_61854724 = m_05352511("mco.download.cancelled");
    }

    @Environment(EnvType.CLIENT)
    public class C_05877045 {
        public volatile Long f_09703686 = 0L;
        public volatile Long f_62328415 = 0L;
    }
}

