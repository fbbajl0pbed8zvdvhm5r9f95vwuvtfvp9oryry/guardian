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
public class C_80885335 extends RealmsScreen {
    private static final Logger f_11573372 = LogManager.getLogger();
    private final RealmsScreen f_77798115;
    private final RealmsServer f_89059215;
    private volatile List<C_80885335.C_02196199> f_72125603 = new ArrayList<>();
    private C_80885335.C_71354752 f_85048697;
    private int f_70683191;
    private String f_13465597;
    private volatile List<C_80885335.C_95261875> f_82930041 = new ArrayList<>();
    private final List<C_80885335.C_64381225> f_43820213 = Arrays.asList(
        new C_80885335.C_64381225(79, 243, 29),
        new C_80885335.C_64381225(243, 175, 29),
        new C_80885335.C_64381225(243, 29, 190),
        new C_80885335.C_64381225(29, 165, 243),
        new C_80885335.C_64381225(29, 243, 130),
        new C_80885335.C_64381225(243, 29, 64),
        new C_80885335.C_64381225(29, 74, 243)
    );
    private int f_53057137;
    private long f_03372546;
    private int f_43475107;
    private Boolean f_78133427 = false;
    private int f_81859092;
    private int f_01281687;
    private double f_54164685;
    private double f_53544533;
    private final int f_18845607 = 0;

    public C_80885335(RealmsScreen realmsScreen, RealmsServer realmsServer) {
        this.f_77798115 = realmsScreen;
        this.f_89059215 = realmsServer;
        this.m_40569678();
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_70683191 = this.getWidth();
        this.f_85048697 = new C_80885335.C_71354752();
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 100, this.getHeight() - 30, 200, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_80885335.this.f_77798115);
            }
        });
        this.m_74837724(this.f_85048697);
    }

    private C_80885335.C_64381225 m_53553091() {
        if (this.f_53057137 > this.f_43820213.size() - 1) {
            this.f_53057137 = 0;
        }

        return this.f_43820213.get(this.f_53057137++);
    }

    private void m_40569678() {
        (new Thread() {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    ServerActivityList serverActivityList = c_57614091.m_23729863(C_80885335.this.f_89059215.f_78917313);
                    C_80885335.this.f_72125603 = C_80885335.this.m_63156729(serverActivityList);
                    List<C_80885335.C_95261875> list = new ArrayList<>();

                    for (C_80885335.C_02196199 c_02196199 : C_80885335.this.f_72125603) {
                        for (C_80885335.C_60443265 c_60443265 : c_02196199.f_72058976) {
                            String string = new SimpleDateFormat("dd/MM").format(new Date(c_60443265.f_66234625));
                            C_80885335.C_95261875 c_95261875 = new C_80885335.C_95261875(string, c_60443265.f_66234625);
                            if (!list.contains(c_95261875)) {
                                list.add(c_95261875);
                            }
                        }
                    }

                    Collections.sort(list);

                    for (C_80885335.C_02196199 c_021961992 : C_80885335.this.f_72125603) {
                        for (C_80885335.C_60443265 c_604432652 : c_021961992.f_72058976) {
                            String string2 = new SimpleDateFormat("dd/MM").format(new Date(c_604432652.f_66234625));
                            C_80885335.C_95261875 c_952618752 = new C_80885335.C_95261875(string2, c_604432652.f_66234625);
                            c_604432652.f_36857326 = list.indexOf(c_952618752) + 1;
                        }
                    }

                    C_80885335.this.f_82930041 = list;
                } catch (C_83700169 c_83700169) {
                    c_83700169.printStackTrace();
                }
            }
        }).start();
    }

    private List<C_80885335.C_02196199> m_63156729(ServerActivityList serverActivityList) {
        List<C_80885335.C_02196199> list = Lists.newArrayList();
        this.f_03372546 = serverActivityList.f_65712973;
        long l = System.currentTimeMillis() - serverActivityList.f_65712973;

        for (ServerActivity serverActivity : serverActivityList.f_62500737) {
            C_80885335.C_02196199 c_02196199 = this.m_55345415(serverActivity.f_88094046, list);
            Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
            calendar.setTimeInMillis(serverActivity.f_60240658);
            Calendar calendar2 = Calendar.getInstance(TimeZone.getDefault());
            calendar2.setTimeInMillis(serverActivity.f_33652104);
            C_80885335.C_60443265 c_60443265 = new C_80885335.C_60443265(l, calendar.getTimeInMillis(), calendar2.getTimeInMillis());
            if (c_02196199 == null) {
                String string = "";

                try {
                    string = C_87704077.m_55317023(serverActivity.f_88094046);
                } catch (Exception exception) {
                    f_11573372.error("Could not get name for " + serverActivity.f_88094046, exception);
                    continue;
                }

                c_02196199 = new C_80885335.C_02196199(serverActivity.f_88094046, new ArrayList<>(), string, serverActivity.f_88094046);
                c_02196199.f_72058976.add(c_60443265);
                list.add(c_02196199);
            } else {
                c_02196199.f_72058976.add(c_60443265);
            }
        }

        Collections.sort(list);

        for (C_80885335.C_02196199 c_021961992 : list) {
            c_021961992.f_81802947 = this.m_53553091();
            Collections.sort(c_021961992.f_72058976);
        }

        this.f_78133427 = list.size() == 0;
        return list;
    }

    private C_80885335.C_02196199 m_55345415(String string, List<C_80885335.C_02196199> list) {
        for (C_80885335.C_02196199 c_02196199 : list) {
            if (c_02196199.f_18001035.equals(string)) {
                return c_02196199;
            }
        }

        return null;
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_77798115);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_13465597 = null;
        this.renderBackground();

        for (C_80885335.C_02196199 c_02196199 : this.f_72125603) {
            int k = this.m_60030915(c_02196199.f_05458915) + 2;
            if (k > this.f_43475107) {
                this.f_43475107 = k + 10;
            }
        }

        int l = 25;
        this.f_81859092 = this.f_43475107 + 25;
        int m = this.f_70683191 - this.f_81859092 - 10;
        int n = this.f_82930041.size() < 1 ? 1 : this.f_82930041.size();
        this.f_01281687 = m / n;
        this.f_54164685 = this.f_01281687 / 24.0;
        this.f_53544533 = this.f_54164685 / 60.0;
        if (this.f_85048697 != null) {
            this.f_85048697.m_89072669(i, j, f);
        }

        if (this.f_72125603 != null && this.f_72125603.size() > 0) {
            Tezzelator tezzelator = Tezzelator.INSTANCE;
            GlStateManager.disableBoundTexture();
            tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
            tezzelator.m_74800724(this.f_81859092, this.getHeight() - 40, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
            tezzelator.m_74800724(this.f_81859092 + 1, this.getHeight() - 40, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
            tezzelator.m_74800724(this.f_81859092 + 1, 30.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
            tezzelator.m_74800724(this.f_81859092, 30.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
            tezzelator.m_58652306();
            GlStateManager.enableBoundTexture();

            for (C_80885335.C_95261875 c_95261875 : this.f_82930041) {
                int o = this.f_82930041.indexOf(c_95261875) + 1;
                this.m_77885516(
                    c_95261875.f_77554846,
                    this.f_81859092 + (o - 1) * this.f_01281687 + (this.f_01281687 - this.m_60030915(c_95261875.f_77554846)) / 2 + 2,
                    this.getHeight() - 52,
                    16777215
                );
                GlStateManager.disableBoundTexture();
                tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.m_74800724(this.f_81859092 + o * this.f_01281687, this.getHeight() - 40, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
                tezzelator.m_74800724(this.f_81859092 + o * this.f_01281687 + 1, this.getHeight() - 40, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
                tezzelator.m_74800724(this.f_81859092 + o * this.f_01281687 + 1, 30.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
                tezzelator.m_74800724(this.f_81859092 + o * this.f_01281687, 30.0, 0.0).m_88702480(128, 128, 128, 255).m_34013104();
                tezzelator.m_58652306();
                GlStateManager.enableBoundTexture();
            }
        }

        super.render(i, j, f);
        this.drawCenteredString(m_05352511("mco.activity.title"), this.getWidth() / 2, 10, 16777215);
        if (this.f_13465597 != null) {
            this.m_35544229(this.f_13465597, i, j);
        }

        if (this.f_78133427) {
            this.drawCenteredString(
                m_87326710("mco.activity.noactivity", TimeUnit.DAYS.convert(this.f_03372546, TimeUnit.MILLISECONDS)),
                this.getWidth() / 2,
                this.getHeight() / 2 - 20,
                16777215
            );
        }
    }

    protected void m_35544229(String string, int i, int j) {
        if (string != null) {
            int k = 0;
            int l = 0;

            for (String string2 : string.split("\n")) {
                int m = this.m_60030915(string2);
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
                this.m_00772877(n - 3, o - (k == 0 ? 3 : 0) + k, n + l + 3, o + 8 + 3 + k, -1073741824, -1073741824);
                this.m_87518961(string3, n, o + k, -1);
                k += 10;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_02196199 implements Comparable<C_80885335.C_02196199> {
        String f_18001035;
        List<C_80885335.C_60443265> f_72058976;
        C_80885335.C_64381225 f_81802947;
        String f_05458915;
        String f_34053809;

        public int compareTo(C_80885335.C_02196199 c_02196199) {
            return this.f_05458915.compareTo(c_02196199.f_05458915);
        }

        C_02196199(String string, List<C_80885335.C_60443265> list, String string2, String string3) {
            this.f_18001035 = string;
            this.f_72058976 = list;
            this.f_05458915 = string2;
            this.f_34053809 = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_60443265 implements Comparable<C_80885335.C_60443265> {
        long f_73917123;
        long f_66234625;
        long f_27440617;
        int f_36857326;

        private C_60443265(long l, long m, long n) {
            this.f_73917123 = l;
            this.f_66234625 = m;
            this.f_27440617 = n;
        }

        public int compareTo(C_80885335.C_60443265 c_60443265) {
            return (int)(this.f_66234625 - c_60443265.f_66234625);
        }

        public int m_77902184() {
            String string = new SimpleDateFormat("HH").format(new Date(this.f_66234625));
            return Integer.parseInt(string);
        }

        public int m_71542281() {
            String string = new SimpleDateFormat("mm").format(new Date(this.f_66234625));
            return Integer.parseInt(string);
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_64381225 {
        int f_06337423;
        int f_84195066;
        int f_90226006;

        C_64381225(int i, int j, int k) {
            this.f_06337423 = i;
            this.f_84195066 = j;
            this.f_90226006 = k;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_71354752 extends RealmsScrolledSelectionList {
        public C_71354752() {
            super(C_80885335.this.getWidth(), C_80885335.this.getHeight(), 30, C_80885335.this.getHeight() - 40, C_80885335.this.getFontHeight() + 1);
        }

        @Override
        public int m_84863416() {
            return C_80885335.this.f_72125603.size();
        }

        @Override
        public boolean m_08164471(int i) {
            return false;
        }

        @Override
        public int m_14555163() {
            return this.m_84863416() * (C_80885335.this.getFontHeight() + 1) + 15;
        }

        @Override
        public void m_59319414(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            if (C_80885335.this.f_72125603 != null && C_80885335.this.f_72125603.size() > i) {
                C_80885335.C_02196199 c_02196199 = C_80885335.this.f_72125603.get(i);
                C_80885335.this.m_77885516(
                    c_02196199.f_05458915, 20, k, C_80885335.this.f_72125603.get(i).f_34053809.equals(Realms.m_33456782()) ? 8388479 : 16777215
                );
                int o = c_02196199.f_81802947.f_06337423;
                int p = c_02196199.f_81802947.f_84195066;
                int q = c_02196199.f_81802947.f_90226006;
                GlStateManager.disableBoundTexture();
                tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.m_74800724(C_80885335.this.f_81859092 - 8, k + 6.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                tezzelator.m_74800724(C_80885335.this.f_81859092 - 3, k + 6.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                tezzelator.m_74800724(C_80885335.this.f_81859092 - 3, k + 1.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                tezzelator.m_74800724(C_80885335.this.f_81859092 - 8, k + 1.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                tezzelator.m_58652306();
                GlStateManager.enableBoundTexture();
                List<C_80885335.C_92229919> list = new ArrayList<>();

                for (C_80885335.C_60443265 c_60443265 : c_02196199.f_72058976) {
                    int r = c_60443265.m_71542281();
                    int s = c_60443265.m_77902184();
                    double d = C_80885335.this.f_53544533 * TimeUnit.MINUTES.convert(c_60443265.f_27440617 - c_60443265.f_66234625, TimeUnit.MILLISECONDS);
                    if (d < 3.0) {
                        d = 3.0;
                    }

                    double e = C_80885335.this.f_81859092 + (C_80885335.this.f_01281687 * c_60443265.f_36857326 - C_80885335.this.f_01281687)
                        + s * C_80885335.this.f_54164685
                        + r * C_80885335.this.f_53544533;
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
                    Date date = new Date(c_60443265.f_66234625);
                    Date date2 = new Date(c_60443265.f_27440617);
                    int t = (int)Math.ceil(TimeUnit.SECONDS.convert(c_60443265.f_27440617 - c_60443265.f_66234625, TimeUnit.MILLISECONDS) / 60.0);
                    if (t < 1) {
                        t = 1;
                    }

                    String string = "[" + simpleDateFormat.format(date) + " - " + simpleDateFormat.format(date2) + "] " + t + (t > 1 ? " minutes" : " minute");
                    boolean bl = false;

                    for (C_80885335.C_92229919 c_92229919 : list) {
                        if (c_92229919.f_95976214 + c_92229919.f_10157797 >= e - 0.5) {
                            double f = c_92229919.f_95976214 + c_92229919.f_10157797 - e;
                            double g = Math.max(0.0, e - (c_92229919.f_95976214 + c_92229919.f_10157797));
                            c_92229919.f_10157797 = c_92229919.f_10157797 - Math.max(0.0, f) + d + g;
                            c_92229919.f_55678343 = c_92229919.f_55678343 + "\n" + string;
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        list.add(new C_80885335.C_92229919(e, d, string));
                    }
                }

                for (C_80885335.C_92229919 c_922299192 : list) {
                    GlStateManager.disableBoundTexture();
                    tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                    tezzelator.m_74800724(c_922299192.f_95976214, k + 6.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                    tezzelator.m_74800724(c_922299192.f_95976214 + c_922299192.f_10157797, k + 6.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                    tezzelator.m_74800724(c_922299192.f_95976214 + c_922299192.f_10157797, k + 1.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                    tezzelator.m_74800724(c_922299192.f_95976214, k + 1.5, 0.0).m_88702480(o, p, q, 255).m_34013104();
                    tezzelator.m_58652306();
                    GlStateManager.enableBoundTexture();
                    if (m >= c_922299192.f_95976214 && m <= c_922299192.f_95976214 + c_922299192.f_10157797 && n >= k + 1.5 && n <= k + 6.5) {
                        C_80885335.this.f_13465597 = c_922299192.f_55678343.trim();
                    }
                }

                RealmsScreen.m_25897787("realms:textures/gui/realms/user_icon.png");
                C_92564577.m_79902059(C_80885335.this.f_72125603.get(i).f_34053809, () -> {
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    RealmsScreen.m_33853223(10, k, 8.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                    RealmsScreen.m_33853223(10, k, 40.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                });
            }
        }

        @Override
        public int m_97779025() {
            return this.m_18427624() - 7;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_92229919 {
        double f_95976214;
        double f_10157797;
        String f_55678343;

        private C_92229919(double d, double e, String string) {
            this.f_95976214 = d;
            this.f_10157797 = e;
            this.f_55678343 = string;
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_95261875 implements Comparable<C_80885335.C_95261875> {
        String f_77554846;
        Long f_30433667;

        public int compareTo(C_80885335.C_95261875 c_95261875) {
            return this.f_30433667.compareTo(c_95261875.f_30433667);
        }

        C_95261875(String string, Long long_) {
            this.f_77554846 = string;
            this.f_30433667 = long_;
        }

        @Override
        public boolean equals(Object object) {
            if (!(object instanceof C_80885335.C_95261875)) {
                return false;
            }

            C_80885335.C_95261875 c_95261875 = (C_80885335.C_95261875)object;
            return this.f_77554846.equals(c_95261875.f_77554846);
        }
    }
}

