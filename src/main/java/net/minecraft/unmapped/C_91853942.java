package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsButtonProxy;
import net.minecraft.realms.RealmsMth;
import net.minecraft.realms.RealmsScreen;

@Environment(EnvType.CLIENT)
public class C_91853942 extends RealmsButton {
    private final Supplier<RealmsServer> f_85999182;
    private final Consumer<String> f_34383176;
    private final C_91853942.C_83586337 f_51957450;
    private final int f_93668619;
    private int f_45636635;
    private C_91853942.C_71966820 f_65464816;

    public C_91853942(int i, int j, int k, int l, Supplier<RealmsServer> supplier, Consumer<String> consumer, int m, int n, C_91853942.C_83586337 c_83586337) {
        super(m, i, j, k, l, "");
        this.f_85999182 = supplier;
        this.f_93668619 = n;
        this.f_34383176 = consumer;
        this.f_51957450 = c_83586337;
    }

    @Override
    public void m_24171260(int i, int j, float f) {
        super.m_24171260(i, j, f);
    }

    @Override
    public void m_87132460() {
        this.f_45636635++;
        RealmsServer realmsServer = this.f_85999182.get();
        if (realmsServer != null) {
            RealmsWorldOptions realmsWorldOptions = realmsServer.f_79242154.get(this.f_93668619);
            boolean bl = this.f_93668619 == 4;
            boolean bl2;
            String string;
            long l;
            String string2;
            boolean bl3;
            if (bl) {
                bl2 = realmsServer.f_06215524.equals(RealmsServer.C_50513764.MINIGAME);
                string = "Minigame";
                l = realmsServer.f_15939296;
                string2 = realmsServer.f_31718061;
                bl3 = realmsServer.f_15939296 == -1;
            } else {
                bl2 = realmsServer.f_08327869 == this.f_93668619 && !realmsServer.f_06215524.equals(RealmsServer.C_50513764.MINIGAME);
                string = realmsWorldOptions.m_87784982(this.f_93668619);
                l = realmsWorldOptions.f_13369411;
                string2 = realmsWorldOptions.f_51859826;
                bl3 = realmsWorldOptions.f_35634139;
            }

            String string5 = null;
            C_91853942.C_16362464 c_163624642;
            if (bl2) {
                boolean bl6 = realmsServer.f_79840634 == RealmsServer.C_72251616.OPEN || realmsServer.f_79840634 == RealmsServer.C_72251616.CLOSED;
                if (!realmsServer.f_69160603 && bl6) {
                    c_163624642 = C_91853942.C_16362464.JOIN;
                    string5 = Realms.m_59894250("mco.configure.world.slot.tooltip.active");
                } else {
                    c_163624642 = C_91853942.C_16362464.NOTHING;
                }
            } else if (bl) {
                if (realmsServer.f_69160603) {
                    c_163624642 = C_91853942.C_16362464.NOTHING;
                } else {
                    c_163624642 = C_91853942.C_16362464.SWITCH_SLOT;
                    string5 = Realms.m_59894250("mco.configure.world.slot.tooltip.minigame");
                }
            } else {
                c_163624642 = C_91853942.C_16362464.SWITCH_SLOT;
                string5 = Realms.m_59894250("mco.configure.world.slot.tooltip");
            }

            this.f_65464816 = new C_91853942.C_71966820(bl2, string, l, string2, bl3, bl, c_163624642, string5);
            String string6;
            if (c_163624642 == C_91853942.C_16362464.NOTHING) {
                string6 = string;
            } else if (bl) {
                if (bl3) {
                    string6 = string5;
                } else {
                    string6 = string5 + " " + string + " " + realmsServer.f_82442916;
                }
            } else {
                string6 = string5 + " " + string;
            }

            this.m_81866445(string6);
        }
    }

    @Override
    public void m_53785999(int i, int j, float f) {
        if (this.f_65464816 != null) {
            RealmsButtonProxy realmsButtonProxy = this.getProxy();
            this.m_30569814(
                realmsButtonProxy.x,
                realmsButtonProxy.y,
                i,
                j,
                this.f_65464816.f_38112165,
                this.f_65464816.f_17670953,
                this.f_93668619,
                this.f_65464816.f_58353339,
                this.f_65464816.f_91689791,
                this.f_65464816.f_83316804,
                this.f_65464816.f_52243208,
                this.f_65464816.f_56424057,
                this.f_65464816.f_24690952
            );
        }
    }

    private void m_30569814(
        int i,
        int j,
        int k,
        int l,
        boolean bl,
        String string,
        int m,
        long n,
        @Nullable String string2,
        boolean bl2,
        boolean bl3,
        C_91853942.C_16362464 c_16362464,
        @Nullable String string3
    ) {
        boolean bl4 = this.getProxy().isHovered();
        if (this.getProxy().m_74503738(k, l) && string3 != null) {
            this.f_34383176.accept(string3);
        }

        if (bl3) {
            C_92564577.m_29223869(String.valueOf(n), string2);
        } else if (bl2) {
            Realms.m_91524756("realms:textures/gui/realms/empty_frame.png");
        } else if (string2 != null && n != -1L) {
            C_92564577.m_29223869(String.valueOf(n), string2);
        } else if (m == 1) {
            Realms.m_91524756("textures/gui/title/background/panorama_0.png");
        } else if (m == 2) {
            Realms.m_91524756("textures/gui/title/background/panorama_2.png");
        } else if (m == 3) {
            Realms.m_91524756("textures/gui/title/background/panorama_3.png");
        }

        if (bl) {
            float f = 0.85F + 0.15F * RealmsMth.m_97628228(this.f_45636635 * 0.2F);
            GlStateManager.color(f, f, f, 1.0F);
        } else {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.m_83808953(i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        Realms.m_91524756("realms:textures/gui/realms/slot_frame.png");
        boolean bl5 = bl4 && c_16362464 != C_91853942.C_16362464.NOTHING;
        if (bl5) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (bl) {
            GlStateManager.color(0.8F, 0.8F, 0.8F, 1.0F);
        } else {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        this.m_91678109(string, i + 40, j + 66, 16777215);
    }

    @Override
    public void mouseClicked() {
        this.f_51957450.m_15816831(this.f_93668619, this.f_65464816.f_56424057, this.f_65464816.f_52243208, this.f_65464816.f_83316804);
    }

    @Environment(EnvType.CLIENT)
    public enum C_16362464 {
        NOTHING,
        SWITCH_SLOT,
        JOIN;
    }

    @Environment(EnvType.CLIENT)
    public static class C_71966820 {
        final boolean f_38112165;
        final String f_17670953;
        final long f_58353339;
        public final String f_91689791;
        public final boolean f_83316804;
        final boolean f_52243208;
        public final C_91853942.C_16362464 f_56424057;
        final String f_24690952;

        C_71966820(
            boolean bl,
            String string,
            long l,
            @Nullable String string2,
            boolean bl2,
            boolean bl3,
            @Nonnull C_91853942.C_16362464 c_16362464,
            @Nullable String string3
        ) {
            this.f_38112165 = bl;
            this.f_17670953 = string;
            this.f_58353339 = l;
            this.f_91689791 = string2;
            this.f_83316804 = bl2;
            this.f_52243208 = bl3;
            this.f_56424057 = c_16362464;
            this.f_24690952 = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_83586337 {
        void m_15816831(int i, @Nonnull C_91853942.C_16362464 c_16362464, boolean bl, boolean bl2);
    }
}

