package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_6907936 extends RealmsScreen {
    private static final C_1023020 f_4106902 = new C_1023020();
    private volatile int f_7265333;
    private static boolean f_8292298;
    private static boolean f_6993675;
    private static boolean f_5732924;
    private static boolean f_3209702;
    private static final List<C_1023020.C_9092118> f_5892991 = Arrays.asList(
        C_1023020.C_9092118.f_7221767, C_1023020.C_9092118.f_2288756, C_1023020.C_9092118.f_4427137
    );

    public C_6907936(RealmsScreen realmsScreen) {
    }

    @Override
    public void init() {
        this.m_0999428();
        this.setKeyboardHandlerSendRepeatsToGui(true);
    }

    @Override
    public void tick() {
        if ((!Realms.getRealmsNotificationsEnabled() || !Realms.inTitleScreen() || !f_5732924) && !f_4106902.m_2793805()) {
            f_4106902.m_9333557();
        } else if (f_5732924 && Realms.getRealmsNotificationsEnabled()) {
            f_4106902.m_5172027(f_5892991);
            if (f_4106902.m_2047935(C_1023020.C_9092118.f_7221767)) {
                this.f_7265333 = f_4106902.m_9088665();
            }

            if (f_4106902.m_2047935(C_1023020.C_9092118.f_2288756)) {
                f_6993675 = f_4106902.m_3091265();
            }

            if (f_4106902.m_2047935(C_1023020.C_9092118.f_4427137)) {
                f_3209702 = f_4106902.m_6000913();
            }

            f_4106902.m_9677566();
        }
    }

    private void m_0999428() {
        if (!f_8292298) {
            f_8292298 = true;
            (new Thread("Realms Notification Availability checker #1") {
                @Override
                public void run() {
                    C_5868496 c_5868496 = C_5868496.m_9436733();

                    try {
                        C_5868496.C_8923252 c_8923252 = c_5868496.m_7665043();
                        if (!c_8923252.equals(C_5868496.C_8923252.f_5283248)) {
                            return;
                        }
                    } catch (C_7267878 c_7267878) {
                        if (c_7267878.f_9810545 != 401) {
                            C_6907936.f_8292298 = false;
                        }

                        return;
                    } catch (IOException iOException) {
                        C_6907936.f_8292298 = false;
                        return;
                    }

                    C_6907936.f_5732924 = true;
                }
            }).start();
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (f_5732924) {
            this.m_6733365(i, j);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return super.mouseClicked(d, e, i);
    }

    private void m_6733365(int i, int j) {
        int k = this.f_7265333;
        int l = 24;
        int m = this.height() / 4 + 48;
        int n = this.width() / 2 + 80;
        int o = m + 48 + 2;
        int p = 0;
        if (f_3209702) {
            RealmsScreen.bind("realms:textures/gui/realms/news_notification_mainscreen.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.4F, 0.4F, 0.4F);
            RealmsScreen.blit((int)((n + 2 - p) * 2.5), (int)(o * 2.5), 0.0F, 0.0F, 40, 40, 40, 40);
            GlStateManager.popMatrix();
            p += 14;
        }

        if (k != 0) {
            RealmsScreen.bind("realms:textures/gui/realms/invite_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.blit(n - p, o - 6, 0.0F, 0.0F, 15, 25, 31, 25);
            GlStateManager.popMatrix();
            p += 16;
        }

        if (f_6993675) {
            RealmsScreen.bind("realms:textures/gui/realms/trial_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            int q = 0;
            if ((System.currentTimeMillis() / 800L & 1L) == 1L) {
                q = 8;
            }

            RealmsScreen.blit(n + 4 - p, o + 4, 0.0F, q, 8, 8, 8, 16);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public void removed() {
        f_4106902.m_9333557();
    }
}

