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
public class C_00904319 extends RealmsScreen {
    private static final C_89927324 f_36779867 = new C_89927324();
    private volatile int f_80719170;
    private static boolean f_01146485;
    private static boolean f_23038612;
    private static boolean f_15560408;
    private static boolean f_68602178;
    private static final List<C_89927324.C_88275477> f_09939952 = Arrays.asList(
        C_89927324.C_88275477.PENDING_INVITE, C_89927324.C_88275477.TRIAL_AVAILABLE, C_89927324.C_88275477.UNREAD_NEWS
    );

    public C_00904319(RealmsScreen realmsScreen) {
    }

    @Override
    public void init() {
        this.m_41299213();
        this.m_32307124(true);
    }

    @Override
    public void m_39245299() {
        if ((!Realms.m_33703933() || !Realms.m_20928277() || !f_15560408) && !f_36779867.m_05295726()) {
            f_36779867.m_66654098();
        } else if (f_15560408 && Realms.m_33703933()) {
            f_36779867.m_70839712(f_09939952);
            if (f_36779867.m_17440044(C_89927324.C_88275477.PENDING_INVITE)) {
                this.f_80719170 = f_36779867.m_47631566();
            }

            if (f_36779867.m_17440044(C_89927324.C_88275477.TRIAL_AVAILABLE)) {
                f_23038612 = f_36779867.m_99119286();
            }

            if (f_36779867.m_17440044(C_89927324.C_88275477.UNREAD_NEWS)) {
                f_68602178 = f_36779867.m_71394410();
            }

            f_36779867.m_21237389();
        }
    }

    private void m_41299213() {
        if (!f_01146485) {
            f_01146485 = true;
            (new Thread("Realms Notification Availability checker #1") {
                @Override
                public void run() {
                    C_57614091 c_57614091 = C_57614091.m_16096503();

                    try {
                        C_57614091.C_56366272 c_56366272 = c_57614091.m_37304336();
                        if (!c_56366272.equals(C_57614091.C_56366272.COMPATIBLE)) {
                            return;
                        }
                    } catch (C_83700169 c_83700169) {
                        if (c_83700169.f_44940031 != 401) {
                            C_00904319.f_01146485 = false;
                        }

                        return;
                    } catch (IOException iOException) {
                        C_00904319.f_01146485 = false;
                        return;
                    }

                    C_00904319.f_15560408 = true;
                }
            }).start();
        }
    }

    @Override
    public void render(int i, int j, float f) {
        if (f_15560408) {
            this.m_62439632(i, j);
        }

        super.render(i, j, f);
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return super.m_10802945(d, e, i);
    }

    private void m_62439632(int i, int j) {
        int k = this.f_80719170;
        int l = 24;
        int m = this.getHeight() / 4 + 48;
        int n = this.getWidth() / 2 + 80;
        int o = m + 48 + 2;
        int p = 0;
        if (f_68602178) {
            RealmsScreen.m_25897787("realms:textures/gui/realms/news_notification_mainscreen.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.4F, 0.4F, 0.4F);
            RealmsScreen.m_83808953((int)((n + 2 - p) * 2.5), (int)(o * 2.5), 0.0F, 0.0F, 40, 40, 40, 40);
            GlStateManager.popMatrix();
            p += 14;
        }

        if (k != 0) {
            RealmsScreen.m_25897787("realms:textures/gui/realms/invite_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            RealmsScreen.m_83808953(n - p, o - 6, 0.0F, 0.0F, 15, 25, 31, 25);
            GlStateManager.popMatrix();
            p += 16;
        }

        if (f_23038612) {
            RealmsScreen.m_25897787("realms:textures/gui/realms/trial_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            int q = 0;
            if ((System.currentTimeMillis() / 800L & 1L) == 1L) {
                q = 8;
            }

            RealmsScreen.m_83808953(n + 4 - p, o + 4, 0.0F, q, 8, 8, 8, 16);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public void removed() {
        f_36779867.m_66654098();
    }
}

