package net.minecraft;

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
public class class_4372 extends RealmsScreen {
    private static final Logger field_19694 = LogManager.getLogger();
    private final RealmsScreen field_19695;
    private final RealmsServer field_19696;
    private volatile List<class_4372.class_4375> field_19697 = new ArrayList<>();
    private class_4372.class_4378 field_19698;
    private int field_19699;
    private String field_19700;
    private volatile List<class_4372.class_4377> field_19701 = new ArrayList<>();
    private final List<class_4372.class_4376> field_19702 = Arrays.asList(
        new class_4372.class_4376(79, 243, 29),
        new class_4372.class_4376(243, 175, 29),
        new class_4372.class_4376(243, 29, 190),
        new class_4372.class_4376(29, 165, 243),
        new class_4372.class_4376(29, 243, 130),
        new class_4372.class_4376(243, 29, 64),
        new class_4372.class_4376(29, 74, 243)
    );
    private int field_19703;
    private long field_19704;
    private int field_19705;
    private Boolean field_19706 = false;
    private int field_19707;
    private int field_19708;
    private double field_19709;
    private double field_19710;
    private final int field_19711 = 0;

    public class_4372(RealmsScreen realmsScreen, RealmsServer realmsServer) {
        this.field_19695 = realmsScreen;
        this.field_19696 = realmsServer;
        this.method_21124();
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.field_19699 = this.width();
        this.field_19698 = new class_4372.class_4378();
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 100, this.height() - 30, 200, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(class_4372.this.field_19695);
            }
        });
        this.addWidget(this.field_19698);
    }

    private class_4372.class_4376 method_21116() {
        if (this.field_19703 > this.field_19702.size() - 1) {
            this.field_19703 = 0;
        }

        return this.field_19702.get(this.field_19703++);
    }

    private void method_21124() {
        (new Thread() {
            @Override
            public void run() {
                class_4341 lvt1 = class_4341.method_20989();

                try {
                    ServerActivityList serverActivityList = lvt1.method_21002(class_4372.this.field_19696.id);
                    class_4372.this.field_19697 = class_4372.this.method_21117(serverActivityList);
                    List<class_4372.class_4377> list = new ArrayList<>();

                    for (class_4372.class_4375 comparable : class_4372.this.field_19697) {
                        for (class_4372.class_4373 comparable2 : comparable.field_19722) {
                            String string = new SimpleDateFormat("dd/MM").format(new Date(comparable2.field_19715));
                            class_4372.class_4377 comparable3 = new class_4372.class_4377(string, comparable2.field_19715);
                            if (!list.contains(comparable3)) {
                                list.add(comparable3);
                            }
                        }
                    }

                    Collections.sort(list);

                    for (class_4372.class_4375 comparable4 : class_4372.this.field_19697) {
                        for (class_4372.class_4373 comparable5 : comparable4.field_19722) {
                            String string2 = new SimpleDateFormat("dd/MM").format(new Date(comparable5.field_19715));
                            class_4372.class_4377 comparable6 = new class_4372.class_4377(string2, comparable5.field_19715);
                            comparable5.field_19717 = list.indexOf(comparable6) + 1;
                        }
                    }

                    class_4372.this.field_19701 = list;
                } catch (class_4355 exception) {
                    exception.printStackTrace();
                }
            }
        }).start();
    }

    private List<class_4372.class_4375> method_21117(ServerActivityList serverActivityList) {
        List<class_4372.class_4375> list = Lists.newArrayList();
        this.field_19704 = serverActivityList.periodInMillis;
        long l = System.currentTimeMillis() - serverActivityList.periodInMillis;

        for (ServerActivity serverActivity : serverActivityList.serverActivities) {
            class_4372.class_4375 comparable = this.method_21123(serverActivity.profileUuid, list);
            Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
            calendar.setTimeInMillis(serverActivity.joinTime);
            Calendar calendar2 = Calendar.getInstance(TimeZone.getDefault());
            calendar2.setTimeInMillis(serverActivity.leaveTime);
            class_4372.class_4373 comparable2 = new class_4372.class_4373(l, calendar.getTimeInMillis(), calendar2.getTimeInMillis());
            if (comparable == null) {
                String string = "";

                try {
                    string = class_4448.method_21568(serverActivity.profileUuid);
                } catch (Exception exception) {
                    field_19694.error("Could not get name for " + serverActivity.profileUuid, exception);
                    continue;
                }

                comparable = new class_4372.class_4375(serverActivity.profileUuid, new ArrayList<>(), string, serverActivity.profileUuid);
                comparable.field_19722.add(comparable2);
                list.add(comparable);
            } else {
                comparable.field_19722.add(comparable2);
            }
        }

        Collections.sort(list);

        for (class_4372.class_4375 comparable3 : list) {
            comparable3.field_19723 = this.method_21116();
            Collections.sort(comparable3.field_19722);
        }

        this.field_19706 = list.size() == 0;
        return list;
    }

    private class_4372.class_4375 method_21123(String string, List<class_4372.class_4375> list) {
        for (class_4372.class_4375 comparable : list) {
            if (comparable.field_19721.equals(string)) {
                return comparable;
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
            Realms.setScreen(this.field_19695);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.field_19700 = null;
        this.renderBackground();

        for (class_4372.class_4375 comparable : this.field_19697) {
            int k = this.fontWidth(comparable.field_19724) + 2;
            if (k > this.field_19705) {
                this.field_19705 = k + 10;
            }
        }

        int l = 25;
        this.field_19707 = this.field_19705 + 25;
        int m = this.field_19699 - this.field_19707 - 10;
        int n = this.field_19701.size() < 1 ? 1 : this.field_19701.size();
        this.field_19708 = m / n;
        this.field_19709 = this.field_19708 / 24.0;
        this.field_19710 = this.field_19709 / 60.0;
        if (this.field_19698 != null) {
            this.field_19698.render(i, j, f);
        }

        if (this.field_19697 != null && this.field_19697.size() > 0) {
            Tezzelator tezzelator = Tezzelator.instance;
            GlStateManager.disableTexture();
            tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
            tezzelator.vertex(this.field_19707, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.field_19707 + 1, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.field_19707 + 1, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.vertex(this.field_19707, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
            tezzelator.end();
            GlStateManager.enableTexture();

            for (class_4372.class_4377 comparable2 : this.field_19701) {
                int o = this.field_19701.indexOf(comparable2) + 1;
                this.drawString(
                    comparable2.field_19729,
                    this.field_19707 + (o - 1) * this.field_19708 + (this.field_19708 - this.fontWidth(comparable2.field_19729)) / 2 + 2,
                    this.height() - 52,
                    16777215
                );
                GlStateManager.disableTexture();
                tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.vertex(this.field_19707 + o * this.field_19708, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.field_19707 + o * this.field_19708 + 1, this.height() - 40, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.field_19707 + o * this.field_19708 + 1, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.vertex(this.field_19707 + o * this.field_19708, 30.0, 0.0).color(128, 128, 128, 255).endVertex();
                tezzelator.end();
                GlStateManager.enableTexture();
            }
        }

        super.render(i, j, f);
        this.drawCenteredString(getLocalizedString("mco.activity.title"), this.width() / 2, 10, 16777215);
        if (this.field_19700 != null) {
            this.method_21122(this.field_19700, i, j);
        }

        if (this.field_19706) {
            this.drawCenteredString(
                getLocalizedString("mco.activity.noactivity", TimeUnit.DAYS.convert(this.field_19704, TimeUnit.MILLISECONDS)),
                this.width() / 2,
                this.height() / 2 - 20,
                16777215
            );
        }
    }

    protected void method_21122(String string, int i, int j) {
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
    static class class_4373 implements Comparable<class_4372.class_4373> {
        long field_19714;
        long field_19715;
        long field_19716;
        int field_19717;

        private class_4373(long l, long m, long n) {
            this.field_19714 = l;
            this.field_19715 = m;
            this.field_19716 = n;
        }

        public int method_21133(class_4372.class_4373 comparable) {
            return (int)(this.field_19715 - comparable.field_19715);
        }

        public int method_21132() {
            String string = new SimpleDateFormat("HH").format(new Date(this.field_19715));
            return Integer.parseInt(string);
        }

        public int method_21134() {
            String string = new SimpleDateFormat("mm").format(new Date(this.field_19715));
            return Integer.parseInt(string);
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_4374 {
        double field_19718;
        double field_19719;
        String field_19720;

        private class_4374(double d, double e, String string) {
            this.field_19718 = d;
            this.field_19719 = e;
            this.field_19720 = string;
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_4375 implements Comparable<class_4372.class_4375> {
        String field_19721;
        List<class_4372.class_4373> field_19722;
        class_4372.class_4376 field_19723;
        String field_19724;
        String field_19725;

        public int method_21135(class_4372.class_4375 comparable) {
            return this.field_19724.compareTo(comparable.field_19724);
        }

        class_4375(String string, List<class_4372.class_4373> list, String string2, String string3) {
            this.field_19721 = string;
            this.field_19722 = list;
            this.field_19724 = string2;
            this.field_19725 = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_4376 {
        int field_19726;
        int field_19727;
        int field_19728;

        class_4376(int i, int j, int k) {
            this.field_19726 = i;
            this.field_19727 = j;
            this.field_19728 = k;
        }
    }

    @Environment(EnvType.CLIENT)
    static class class_4377 implements Comparable<class_4372.class_4377> {
        String field_19729;
        Long field_19730;

        public int method_21136(class_4372.class_4377 comparable) {
            return this.field_19730.compareTo(comparable.field_19730);
        }

        class_4377(String string, Long long_) {
            this.field_19729 = string;
            this.field_19730 = long_;
        }

        @Override
        public boolean equals(Object object) {
            if (!(object instanceof class_4372.class_4377)) {
                return false;
            }

            class_4372.class_4377 comparable = (class_4372.class_4377)object;
            return this.field_19729.equals(comparable.field_19729);
        }
    }

    @Environment(EnvType.CLIENT)
    class class_4378 extends RealmsScrolledSelectionList {
        public class_4378() {
            super(class_4372.this.width(), class_4372.this.height(), 30, class_4372.this.height() - 40, class_4372.this.fontLineHeight() + 1);
        }

        @Override
        public int getItemCount() {
            return class_4372.this.field_19697.size();
        }

        @Override
        public boolean isSelectedItem(int i) {
            return false;
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * (class_4372.this.fontLineHeight() + 1) + 15;
        }

        @Override
        public void renderItem(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
            if (class_4372.this.field_19697 != null && class_4372.this.field_19697.size() > i) {
                class_4372.class_4375 comparable = class_4372.this.field_19697.get(i);
                class_4372.this.drawString(
                    comparable.field_19724, 20, k, class_4372.this.field_19697.get(i).field_19725.equals(Realms.getUUID()) ? 8388479 : 16777215
                );
                int o = comparable.field_19723.field_19726;
                int p = comparable.field_19723.field_19727;
                int q = comparable.field_19723.field_19728;
                GlStateManager.disableTexture();
                tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                tezzelator.vertex(class_4372.this.field_19707 - 8, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(class_4372.this.field_19707 - 3, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(class_4372.this.field_19707 - 3, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.vertex(class_4372.this.field_19707 - 8, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                tezzelator.end();
                GlStateManager.enableTexture();
                List<class_4372.class_4374> list = new ArrayList<>();

                for (class_4372.class_4373 comparable2 : comparable.field_19722) {
                    int r = comparable2.method_21134();
                    int s = comparable2.method_21132();
                    double d = class_4372.this.field_19710 * TimeUnit.MINUTES.convert(comparable2.field_19716 - comparable2.field_19715, TimeUnit.MILLISECONDS);
                    if (d < 3.0) {
                        d = 3.0;
                    }

                    double e = class_4372.this.field_19707 + (class_4372.this.field_19708 * comparable2.field_19717 - class_4372.this.field_19708)
                        + s * class_4372.this.field_19709
                        + r * class_4372.this.field_19710;
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm");
                    Date date = new Date(comparable2.field_19715);
                    Date date2 = new Date(comparable2.field_19716);
                    int t = (int)Math.ceil(TimeUnit.SECONDS.convert(comparable2.field_19716 - comparable2.field_19715, TimeUnit.MILLISECONDS) / 60.0);
                    if (t < 1) {
                        t = 1;
                    }

                    String string = "[" + simpleDateFormat.format(date) + " - " + simpleDateFormat.format(date2) + "] " + t + (t > 1 ? " minutes" : " minute");
                    boolean bl = false;

                    for (class_4372.class_4374 lvt28 : list) {
                        if (lvt28.field_19718 + lvt28.field_19719 >= e - 0.5) {
                            double f = lvt28.field_19718 + lvt28.field_19719 - e;
                            double g = Math.max(0.0, e - (lvt28.field_19718 + lvt28.field_19719));
                            lvt28.field_19719 = lvt28.field_19719 - Math.max(0.0, f) + d + g;
                            lvt28.field_19720 = lvt28.field_19720 + "\n" + string;
                            bl = true;
                            break;
                        }
                    }

                    if (!bl) {
                        list.add(new class_4372.class_4374(e, d, string));
                    }
                }

                for (class_4372.class_4374 lvt14 : list) {
                    GlStateManager.disableTexture();
                    tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_COLOR);
                    tezzelator.vertex(lvt14.field_19718, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(lvt14.field_19718 + lvt14.field_19719, k + 6.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(lvt14.field_19718 + lvt14.field_19719, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.vertex(lvt14.field_19718, k + 1.5, 0.0).color(o, p, q, 255).endVertex();
                    tezzelator.end();
                    GlStateManager.enableTexture();
                    if (m >= lvt14.field_19718 && m <= lvt14.field_19718 + lvt14.field_19719 && n >= k + 1.5 && n <= k + 6.5) {
                        class_4372.this.field_19700 = lvt14.field_19720.trim();
                    }
                }

                RealmsScreen.bind("realms:textures/gui/realms/user_icon.png");
                class_4446.method_21559(class_4372.this.field_19697.get(i).field_19725, () -> {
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
}

