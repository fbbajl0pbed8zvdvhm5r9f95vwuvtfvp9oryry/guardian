package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.ServerActivity;
import com.mojang.realmsclient.dto.ServerActivityList;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsDefaultVertexFormat;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RealmsScrolledSelectionList;
import net.minecraft.realms.Tezzelator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_7150973 extends RealmsScreen {
    private static final Logger f_2147603 = LogManager.getLogger();
    private final RealmsScreen f_5955050;
    private final RealmsServer f_7053403;
    private volatile List<C_7150973.C_2839575> f_7788124 = new ArrayList<>();
    private C_7150973.C_4514404 f_3488112;
    private int f_6702339;
    private String f_5126722;
    private volatile List<C_7150973.C_8489744> f_6438824 = new ArrayList<>();
    private final List<C_7150973.C_1278987> f_4513460 = Arrays.asList(
        new C_7150973.C_1278987(79, 243, 29),
        new C_7150973.C_1278987(243, 175, 29),
        new C_7150973.C_1278987(243, 29, 190),
        new C_7150973.C_1278987(29, 165, 243),
        new C_7150973.C_1278987(29, 243, 130),
        new C_7150973.C_1278987(243, 29, 64),
        new C_7150973.C_1278987(29, 74, 243)
    );
    private int f_4216440;
    private long f_2649989;
    private int f_6473153;
    private Boolean f_4000613 = false;
    private int f_8213961;
    private int f_4849422;
    private double f_8772584;
    private double f_9705867;
    private final int f_6766332 = 0;

    public C_7150973(RealmsScreen realmsScreen, RealmsServer realmsServer) {
        this.f_5955050 = realmsScreen;
        this.f_7053403 = realmsServer;
        this.m_8925447();
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_6702339 = this.width();
        this.f_3488112 = new C_7150973.C_4514404();
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 100, this.height() - 30, 200, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_7150973.this.f_5955050);
            }
        });
        this.addWidget(this.f_3488112);
    }

    private C_7150973.C_1278987 m_2094395() {
        if (this.f_4216440 > this.f_4513460.size() - 1) {
            this.f_4216440 = 0;
        }

        return this.f_4513460.get(this.f_4216440++);
    }

    private void m_8925447() {
        (new Thread() {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    ServerActivityList serverActivityList = c_5868496.m_2124322(C_7150973.this.f_7053403.f_4106262);
                    C_7150973.this.f_7788124 = C_7150973.this.m_1167928(serverActivityList);
                    List<C_7150973.C_8489744> list = new ArrayList<>();

                    for (C_7150973.C_2839575 c_2839575 : C_7150973.this.f_7788124) {
                        for (C_7150973.C_8312317 c_8312317 : c_2839575.f_5252067) {
                            String string = new SimpleDateFormat("dd/MM").format(new Date(c_8312317.f_1242713));
                            C_7150973.C_8489744 c_8489744 = new C_7150973.C_8489744(string, c_8312317.f_1242713);
                            if (!list.contains(c_8489744)) {
                                list.add(c_8489744);
                            }
                        }
                    }

                    Collections.sort(list);

                    for (C_7150973.C_2839575 c_28395752 : C_7150973.this.f_7788124) {
                        for (C_7150973.C_8312317 c_83123172 : c_28395752.f_5252067) {
                            String string2 = new SimpleDateFormat("dd/MM").format(new Date(c_83123172.f_1242713));
                            C_7150973.C_8489744 c_84897442 = new C_7150973.C_8489744(string2, c_83123172.f_1242713);
                            c_83123172.f_8827214 = list.indexOf(c_84897442) + 1;
                        }
                    }

                    C_7150973.this.f_6438824 = list;
                } catch (C_7267878 c_7267878) {
                    c_7267878.printStackTrace();
                }
            }
        }).start();
    }

    private List<C_7150973.C_2839575> m_1167928(ServerActivityList serverActivityList) {
        List<C_7150973.C_2839575> list = Lists.newArrayList();
        this.f_2649989 = serverActivityList.periodInMillis;
        long l = System.currentTimeMillis() - serverActivityList.periodInMillis;

        for (ServerActivity serverActivity : serverActivityList.serverActivities) {
            C_7150973.C_2839575 c_2839575 = this.m_1472416(serverActivity.profileUuid, list);
            Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
            calendar.setTimeInMillis(serverActivity.joinTime);
            Calendar calendar2 = Calendar.getInstance(TimeZone.getDefault());
            calendar2.setTimeInMillis(serverActivity.leaveTime);
            C_7150973.C_8312317 c_8312317 = new C_7150973.C_8312317(l, calendar.getTimeInMillis(), calendar2.getTimeInMillis());
            if (c_2839575 == null) {
                String string = "";

                try {
                    string = C_1506493.m_8219556(serverActivity.profileUuid);
                } catch (Exception exception) {
                    f_2147603.error("Could not get name for " + serverActivity.profileUuid, exception);
                    continue;
                }

                c_2839575 = new C_7150973.C_2839575(serverActivity.profileUuid, new ArrayList<>(), string, serverActivity.profileUuid);
                c_2839575.f_5252067.add(c_8312317);
                list.add(c_2839575);
            } else {
                c_2839575.f_5252067.add(c_8312317);
            }
        }

        Collections.sort(list);

        for (C_7150973.C_2839575 c_28395752 : list) {
            c_28395752.f_5026045 = this.m_2094395();
            Collections.sort(c_28395752.f_5252067);
        }

        this.f_4000613 = list.size() == 0;
        return list;
    }

    private C_7150973.C_2839575 m_1472416(String string, List<C_7150973.C_2839575> list) {
        for (C_7150973.C_2839575 c_2839575 : list) {
            if (c_2839575.f_9369544.equals(string)) {
                return c_2839575;
            }
        }

        return null;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_5955050);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_5126722 = null;
        this.renderBackground();

        for (C_7150973.C_2839575 c_2839575 : this.f_7788124) {
            int k = this.fontWidth(c_2839575.f_7223319) + 2;
            if (k > this.f_6473153) {
                this.f_6473153 = k + 10;
            }
        }

        int l = 25;
        this.f_8213961 = this.f_6473153 + 25;
        int m = this.f_6702339 - this.f_8213961 - 10;
        int n = this.f_6438824.size() < 1 ? 1 : this.f_6438824.size();
        this.f_4849422 = m / n;
        this.f_8772584 = this.f_4849422 / 24.0;
        this.f_9705867 = this.f_8772584 / 60.0;
        if (this.f_3488112 != null) {
            this.f_3488112.render(i, j, f);
        }

        if (this.f_7788124 != null && this.f_7788124.size() > 0) {
            Tezzelator tezzelator = Tezzelator.instance;
            GlStateManager.disableTexture();
            tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
            tezzelator.vertex(this.f_8213961, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.f_8213961 + 1, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.f_8213961 + 1, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.f_8213961, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.end();
            GlStateManager.enableTexture();

            for (C_7150973.C_8489744 c_8489744 : this.f_6438824) {
                int o = this.f_6438824.indexOf(c_8489744) + 1;
                this.drawString(
                    c_8489744.f_4377443,
                    this.f_8213961 + (o - 1) * this.f_4849422 + (this.f_4849422 - this.fontWidth(c_8489744.f_4377443)) / 2 + 2,
                    this.height() - 52,
                    16777215
                );
                GlStateManager.disableTexture();
                tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.vertex(this.f_8213961 + o * this.f_4849422, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.f_8213961 + o * this.f_4849422 + 1, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.f_8213961 + o * this.f_4849422 + 1, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.f_8213961 + o * this.f_4849422, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.end();
                GlStateManager.enableTexture();
            }
        }

        super.render(i, j, f);
        this.drawCenteredString(getLocalizedString("mco.activity.title"), this.width() / 2, 10, 16777215);
        if (this.f_5126722 != null) {
            this.m_7252452(this.f_5126722, i, j);
        }

        if (this.f_4000613) {
            this.drawCenteredString(
                getLocalizedString("mco.activity.noactivity", TimeUnit.DAYS.convert(this.f_2649989, TimeUnit.MILLISECONDS)),
                this.width() / 2,
                this.height() / 2 - 20,
                16777215
            );
        }
    }

    protected void m_7252452(String string, int i, int j) {
        if (string != null) {
            int k = 0;
            int l = 0;

            for (String string2 : string.split("\n")) {
                int m = this.fontWidth(string2);
                if (m > l) {
                    l = m;
                }
            }

            int n = i - l - 5;
            int o = j;
            if (n < 0) {
                n = i + 12;
            }

            for (String string3 : string.split("\n")) {
                this.fillGradient(n - 3, o - (k == 0 ? 3 : 0) + k, n + l + 3, o + 8 + 3 + k, -1073741824, -1073741824);
                this.fontDrawShadow(string3, n, o + k, -1);
                k += 10;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_1278987 {
        int f_6803112;
        int f_0803048;
        int f_1568516;

        C_1278987(int i, int j, int k) {
            this.f_6803112 = i;
            this.f_0803048 = j;
            this.f_1568516 = k;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_2839575 implements Comparable<C_7150973.C_2839575> {
        String f_9369544;
        List<C_7150973.C_8312317> f_5252067;
        C_7150973.C_1278987 f_5026045;
        String f_7223319;
        String f_7852437;

        public int compareTo(C_7150973.C_2839575 c_2839575) {
            return this.f_7223319.compareTo(c_2839575.f_7223319);
        }

        C_2839575(String string, List<C_7150973.C_8312317> list, String string2, String string3) {
            this.f_9369544 = string;
            this.f_5252067 = list;
            this.f_7223319 = string2;
            this.f_7852437 = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_4514404 extends RealmsScrolledSelectionList {
        public C_4514404() {
            super(C_7150973.this.width(), C_7150973.this.height(), 30, C_7150973.this.height() - 40, C_7150973.this.fontLineHeight() + 1);
        }

        @Override
        public int getItemCount() {
            return C_7150973.this.f_7788124.size();
        }

        @Override
        public boolean isSelectedItem(int i) {
            return false;
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * (C_7150973.this.fontLineHeight() + 1) + 15;
        }

        @Override
        public void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            if (C_7150973.this.f_7788124 != null && C_7150973.this.f_7788124.size() > i) {
                C_7150973.C_2839575 c_2839575 = C_7150973.this.f_7788124.get(i);
                C_7150973.this.drawString(c_2839575.f_7223319, 20, k, C_7150973.this.f_7788124.get(i).f_7852437.equals(Realms.getUUID()) ? 8388479 : 16777215);
                int o = c_2839575.f_5026045.f_6803112;
                int p = c_2839575.f_5026045.f_0803048;
                int q = c_2839575.f_5026045.f_1568516;
                GlStateManager.disableTexture();
                tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.vertex(C_7150973.this.f_8213961 - 8, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(C_7150973.this.f_8213961 - 3, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(C_7150973.this.f_8213961 - 3, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(C_7150973.this.f_8213961 - 8, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.end();
                GlStateManager.enableTexture();
                List<C_7150973.C_5780858> list = new ArrayList<>();

                for (C_7150973.C_8312317 c_8312317 : c_2839575.f_5252067) {
                    int r = c_8312317.m_2846090();
                    int s = c_8312317.m_2040635();
                    double d = C_7150973.this.f_9705867 * TimeUnit.MINUTES.convert(c_8312317.f_4450668 - c_8312317.f_1242713, TimeUnit.MILLISECONDS);
                    if (d < 3.0) {
                        d = 3.0;
                    }

                    double e = C_7150973.this.f_8213961 + (C_7150973.this.f_4849422 * c_8312317.f_8827214 - C_7150973.this.f_4849422)
                        + s * C_7150973.this.f_8772584
                        + r * C_7150973.this.f_9705867;
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
                    Date date = new Date(c_8312317.f_1242713);
                    Date date2 = new Date(c_8312317.f_4450668);
                    int t = (int)Math.ceil(TimeUnit.SECONDS.convert(c_8312317.f_4450668 - c_8312317.f_1242713, TimeUnit.MILLISECONDS) / 60.0);
                    if (t < 1) {
                        t = 1;
                    }

                    String string = "[" + simpleDateFormat.format(date) + " - " + simpleDateFormat.format(date2) + "] " + t + (t > 1 ? " minutes" : " minute");
                    boolean bl = false;

                    for (C_7150973.C_5780858 c_5780858 : list) {
                        if (c_5780858.f_9723354 + c_5780858.f_0598053 >= e - 0.5) {
                            double f = c_5780858.f_9723354 + c_5780858.f_0598053 - e;
                            double g = Math.max(0.0, e - (c_5780858.f_9723354 + c_5780858.f_0598053));
                            c_5780858.f_0598053 = c_5780858.f_0598053 - Math.max(0.0, f) + d + g;
                            c_5780858.f_5635253 = c_5780858.f_5635253 + "\n" + string;
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        list.add(new C_7150973.C_5780858(e, d, string));
                    }
                }

                for (C_7150973.C_5780858 c_57808582 : list) {
                    GlStateManager.disableTexture();
                    tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                    tezzelator.vertex(c_57808582.f_9723354, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(c_57808582.f_9723354 + c_57808582.f_0598053, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(c_57808582.f_9723354 + c_57808582.f_0598053, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(c_57808582.f_9723354, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.end();
                    GlStateManager.enableTexture();
                    if (m >= c_57808582.f_9723354 && m <= c_57808582.f_9723354 + c_57808582.f_0598053 && n >= k + 1.5 && n <= k + 6.5) {
                        C_7150973.this.f_5126722 = c_57808582.f_5635253.trim();
                    }
                }

                RealmsScreen.bind("realms:textures/gui/realms/user_icon.png");
                C_0637276.m_9842454(C_7150973.this.f_7788124.get(i).f_7852437, () -> {
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    RealmsScreen.blit(10, k, 8.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                    RealmsScreen.blit(10, k, 40.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                });
            }
        }

        @Override
        public int getScrollbarPosition() {
            return this.width() - 7;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_5780858 {
        double f_9723354;
        double f_0598053;
        String f_5635253;

        private C_5780858(double d, double e, String string) {
            this.f_9723354 = d;
            this.f_0598053 = e;
            this.f_5635253 = string;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_8312317 implements Comparable<C_7150973.C_8312317> {
        long f_0071062;
        long f_1242713;
        long f_4450668;
        int f_8827214;

        private C_8312317(long l, long m, long n) {
            this.f_0071062 = l;
            this.f_1242713 = m;
            this.f_4450668 = n;
        }

        public int compareTo(C_7150973.C_8312317 c_8312317) {
            return (int)(this.f_1242713 - c_8312317.f_1242713);
        }

        public int m_2040635() {
            String string = new SimpleDateFormat("HH").format(new Date(this.f_1242713));
            return Integer.parseInt(string);
        }

        public int m_2846090() {
            String string = new SimpleDateFormat("mm").format(new Date(this.f_1242713));
            return Integer.parseInt(string);
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_8489744 implements Comparable<C_7150973.C_8489744> {
        String f_4377443;
        Long f_2839208;

        public int compareTo(C_7150973.C_8489744 c_8489744) {
            return this.f_2839208.compareTo(c_8489744.f_2839208);
        }

        C_8489744(String string, Long long_) {
            this.f_4377443 = string;
            this.f_2839208 = long_;
        }

        @Override
        public boolean equals(Object object) {
            if (!(object instanceof C_7150973.C_8489744)) {
                return false;
            }

            C_7150973.C_8489744 c_8489744 = (C_7150973.C_8489744)object;
            return this.f_4377443.equals(c_8489744.f_4377443);
        }
    }
}

