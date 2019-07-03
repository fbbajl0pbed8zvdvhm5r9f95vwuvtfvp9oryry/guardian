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
public class C_3090157 extends RealmsScreen {
    private static final Logger f_8734238 = LogManager.getLogger();
    private final RealmsScreen f_2894695;
    private final WorldDownload f_5698668;
    private final String f_8407736;
    private final RateLimiter f_7843552;
    private RealmsButton f_1972662;
    private final String f_5511515;
    private final C_3090157.C_5467512 f_9698616;
    private volatile String f_5340734;
    private volatile String f_9508609;
    private volatile String f_4750378;
    private volatile boolean f_5140281;
    private volatile boolean f_7197009 = true;
    private volatile boolean f_1479053;
    private volatile boolean f_3615190;
    private Long f_6475600;
    private Long f_4818285;
    private long f_2022800;
    private int f_1312250;
    private static final String[] f_8119224 = new String[]{"", ".", ". .", ". . ."};
    private int f_6716986;
    private final int f_4262910 = 100;
    private int f_3143492 = -1;
    private boolean f_1602185;
    private static final ReentrantLock f_7655984 = new ReentrantLock();

    public C_3090157(RealmsScreen realmsScreen, WorldDownload worldDownload, String string) {
        this.f_2894695 = realmsScreen;
        this.f_5511515 = string;
        this.f_5698668 = worldDownload;
        this.f_9698616 = new C_3090157.C_5467512();
        this.f_8407736 = getLocalizedString("mco.download.title");
        this.f_7843552 = RateLimiter.create(0.1F);
    }

    public void m_9310548(int i) {
        this.f_3143492 = i;
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(this.f_1972662 = new RealmsButton(0, this.width() / 2 - 100, this.height() - 42, 200, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                C_3090157.this.f_5140281 = true;
                C_3090157.this.m_2577422();
            }
        });
        this.m_2045285();
    }

    private void m_2045285() {
        if (!this.f_1479053) {
            if (!this.f_1602185 && this.m_5487303(this.f_5698668.downloadLink) >= 5368709120L) {
                String string = getLocalizedString("mco.download.confirmation.line1", m_6634633(5368709120L));
                String string2 = getLocalizedString("mco.download.confirmation.line2");
                Realms.setScreen(new C_3837996(this, C_3837996.C_5246861.f_5227490, string, string2, false, 100));
            } else {
                this.m_5675360();
            }
        }
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        this.f_1602185 = true;
        Realms.setScreen(this);
        this.m_5675360();
    }

    private long m_5487303(String string) {
        C_3107505 c_3107505 = new C_3107505();
        return c_3107505.m_0458670(string);
    }

    @Override
    public void tick() {
        super.tick();
        this.f_1312250++;
        if (this.f_9508609 != null && this.f_7843552.tryAcquire(1)) {
            ArrayList<String> arrayList = new ArrayList<>();
            arrayList.add(this.f_8407736);
            arrayList.add(this.f_9508609);
            if (this.f_4750378 != null) {
                arrayList.add(this.f_4750378 + "%");
                arrayList.add(m_0066550(this.f_2022800));
            }

            if (this.f_5340734 != null) {
                arrayList.add(this.f_5340734);
            }

            String string = String.join(System.lineSeparator(), arrayList);
            Realms.narrateNow(string);
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.f_5140281 = true;
            this.m_2577422();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_2577422() {
        if (this.f_1479053 && this.f_3143492 != -1 && this.f_5340734 == null) {
            this.f_2894695.confirmResult(true, this.f_3143492);
        }

        Realms.setScreen(this.f_2894695);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        if (this.f_3615190 && !this.f_1479053) {
            this.f_9508609 = getLocalizedString("mco.download.extracting");
        }

        this.drawCenteredString(this.f_8407736, this.width() / 2, 20, 16777215);
        this.drawCenteredString(this.f_9508609, this.width() / 2, 50, 16777215);
        if (this.f_7197009) {
            this.m_2781358();
        }

        if (this.f_9698616.f_4805714 != 0L && !this.f_5140281) {
            this.m_5059977();
            this.m_6137492();
        }

        if (this.f_5340734 != null) {
            this.drawCenteredString(this.f_5340734, this.width() / 2, 110, 16711680);
        }

        super.render(i, j, f);
    }

    private void m_2781358() {
        int i = this.fontWidth(this.f_9508609);
        if (this.f_1312250 % 10 == 0) {
            this.f_6716986++;
        }

        this.drawString(f_8119224[this.f_6716986 % f_8119224.length], this.width() / 2 + i / 2 + 5, 50, 16777215);
    }

    private void m_5059977() {
        double d = this.f_9698616.f_4805714.doubleValue() / this.f_9698616.f_4960449.doubleValue() * 100.0;
        this.f_4750378 = String.format(Locale.ROOT, "%.1f", d);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableTexture();
        Tezzelator tezzelator = Tezzelator.instance;
        tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
        double e = this.width() / 2 - 100;
        double f = 0.5;
        tezzelator.vertex(e - 0.5, 95.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0 + 0.5, 95.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0 + 0.5, 79.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e - 0.5, 79.5, 0.0).color(217, 210, 210, 255).endVertex();
        tezzelator.vertex(e, 95.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0, 95.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e + 200.0 * d / 100.0, 80.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.vertex(e, 80.0, 0.0).color(128, 128, 128, 255).endVertex();
        tezzelator.end();
        GlStateManager.enableTexture();
        this.drawCenteredString(this.f_4750378 + " %", this.width() / 2, 84, 16777215);
    }

    private void m_6137492() {
        if (this.f_1312250 % 20 == 0) {
            if (this.f_6475600 != null) {
                long l = System.currentTimeMillis() - this.f_4818285;
                if (l == 0L) {
                    l = 1L;
                }

                this.f_2022800 = 1000L * (this.f_9698616.f_4805714 - this.f_6475600) / l;
                this.m_4976077(this.f_2022800);
            }

            this.f_6475600 = this.f_9698616.f_4805714;
            this.f_4818285 = System.currentTimeMillis();
        } else {
            this.m_4976077(this.f_2022800);
        }
    }

    private void m_4976077(long l) {
        if (l > 0L) {
            int i = this.fontWidth(this.f_4750378);
            String string = "(" + m_0066550(l) + ")";
            this.drawString(string, this.width() / 2 + i / 2 + 15, 84, 16777215);
        }
    }

    public static String m_0066550(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B/s";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.1f %sB/s", l / Math.pow(1024.0, j), string);
    }

    public static String m_6634633(long l) {
        int i = 1024;
        if (l < 1024L) {
            return l + " B";
        }

        int j = (int)(Math.log(l) / Math.log(1024.0));
        String string = "KMGTPE".charAt(j - 1) + "";
        return String.format(Locale.ROOT, "%.0f %sB", l / Math.pow(1024.0, j), string);
    }

    private void m_5675360() {
        (new Thread() {
                @Override
                public void run() {
                    try {
                        try {
                            if (!C_3090157.f_7655984.tryLock(1L, TimeUnit.SECONDS)) {
                                return;
                            }

                            C_3090157.this.f_9508609 = RealmsScreen.getLocalizedString("mco.download.preparing");
                            if (C_3090157.this.f_5140281) {
                                C_3090157.this.m_5371660();
                                return;
                            }

                            C_3090157.this.f_9508609 = RealmsScreen.getLocalizedString("mco.download.downloading", C_3090157.this.f_5511515);
                            C_3107505 c_3107505 = new C_3107505();
                            c_3107505.m_0458670(C_3090157.this.f_5698668.downloadLink);
                            c_3107505.m_8877008(
                                C_3090157.this.f_5698668, C_3090157.this.f_5511515, C_3090157.this.f_9698616, C_3090157.this.getLevelStorageSource()
                            );

                            while (!c_3107505.m_2661684()) {
                                if (c_3107505.m_0929245()) {
                                    c_3107505.m_6023244();
                                    C_3090157.this.f_5340734 = RealmsScreen.getLocalizedString("mco.download.failed");
                                    C_3090157.this.f_1972662.setMessage(RealmsScreen.getLocalizedString("gui.done"));
                                    return;
                                }

                                if (c_3107505.m_1034969()) {
                                    C_3090157.this.f_3615190 = true;
                                }

                                if (C_3090157.this.f_5140281) {
                                    c_3107505.m_6023244();
                                    C_3090157.this.m_5371660();
                                    return;
                                }

                                try {
                                    Thread.sleep(500L);
                                } catch (InterruptedException interruptedException) {
                                    C_3090157.f_8734238.error("Failed to check Realms backup download status");
                                }
                            }

                            C_3090157.this.f_1479053 = true;
                            C_3090157.this.f_9508609 = RealmsScreen.getLocalizedString("mco.download.done");
                            C_3090157.this.f_1972662.setMessage(RealmsScreen.getLocalizedString("gui.done"));
                            return;
                        } catch (InterruptedException interruptedException2) {
                            C_3090157.f_8734238.error("Could not acquire upload lock");
                        } catch (Exception exception) {
                            C_3090157.this.f_5340734 = RealmsScreen.getLocalizedString("mco.download.failed");
                            exception.printStackTrace();
                        }
                    } finally {
                        if (!C_3090157.f_7655984.isHeldByCurrentThread()) {
                            return;
                        }

                        C_3090157.f_7655984.unlock();
                        C_3090157.this.f_7197009 = false;
                        C_3090157.this.f_1479053 = true;
                    }
                }
            })
            .start();
    }

    private void m_5371660() {
        this.f_9508609 = getLocalizedString("mco.download.cancelled");
    }

    @Environment(EnvType.CLIENT)
    public class C_5467512 {
        public volatile Long f_4805714 = 0L;
        public volatile Long f_4960449 = 0L;
    }
}

