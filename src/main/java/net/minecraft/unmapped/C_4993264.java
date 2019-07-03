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
public class C_4993264 extends RealmsButton {
    private final Supplier<RealmsServer> f_1140860;
    private final Consumer<String> f_5281694;
    private final C_4993264.C_2268500 f_6594674;
    private final int f_8986479;
    private int f_7237780;
    private C_4993264.C_0120771 f_4441878;

    public C_4993264(int i, int j, int k, int l, Supplier<RealmsServer> supplier, Consumer<String> consumer, int m, int n, C_4993264.C_2268500 c_2268500) {
        super(m, i, j, k, l, "");
        this.f_1140860 = supplier;
        this.f_8986479 = n;
        this.f_5281694 = consumer;
        this.f_6594674 = c_2268500;
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
    }

    @Override
    public void tick() {
        this.f_7237780++;
        RealmsServer realmsServer = this.f_1140860.get();
        if (realmsServer != null) {
            RealmsWorldOptions realmsWorldOptions = realmsServer.slots.get(this.f_8986479);
            boolean bl = this.f_8986479 == 4;
            boolean bl2;
            String string;
            long l;
            String string2;
            boolean bl3;
            if (bl) {
                bl2 = realmsServer.worldType.equals(RealmsServer.c.f_8018306);
                string = "Minigame";
                l = realmsServer.minigameId;
                string2 = realmsServer.minigameImage;
                bl3 = realmsServer.minigameId == -1;
            } else {
                bl2 = realmsServer.activeSlot == this.f_8986479 && !realmsServer.worldType.equals(RealmsServer.c.f_8018306);
                string = realmsWorldOptions.getSlotName(this.f_8986479);
                l = realmsWorldOptions.templateId;
                string2 = realmsWorldOptions.templateImage;
                bl3 = realmsWorldOptions.empty;
            }

            String string5 = null;
            C_4993264.C_7097918 c_70979182;
            if (bl2) {
                boolean bl6 = realmsServer.state == RealmsServer.b.f_1078129 || realmsServer.state == RealmsServer.b.f_0240671;
                if (!realmsServer.expired && bl6) {
                    c_70979182 = C_4993264.C_7097918.f_6649399;
                    string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip.active");
                } else {
                    c_70979182 = C_4993264.C_7097918.f_4920845;
                }
            } else if (bl) {
                if (realmsServer.expired) {
                    c_70979182 = C_4993264.C_7097918.f_4920845;
                } else {
                    c_70979182 = C_4993264.C_7097918.f_5479368;
                    string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip.minigame");
                }
            } else {
                c_70979182 = C_4993264.C_7097918.f_5479368;
                string5 = Realms.getLocalizedString("mco.configure.world.slot.tooltip");
            }

            this.f_4441878 = new C_4993264.C_0120771(bl2, string, l, string2, bl3, bl, c_70979182, string5);
            String string6;
            if (c_70979182 == C_4993264.C_7097918.f_4920845) {
                string6 = string;
            } else if (bl) {
                if (bl3) {
                    string6 = string5;
                } else {
                    string6 = string5 + " " + string + " " + realmsServer.minigameName;
                }
            } else {
                string6 = string5 + " " + string;
            }

            this.setMessage(string6);
        }
    }

    @Override
    public void renderButton(int i, int j, float f) {
        if (this.f_4441878 != null) {
            RealmsButtonProxy realmsButtonProxy = this.getProxy();
            this.m_9238886(
                realmsButtonProxy.x,
                realmsButtonProxy.y,
                i,
                j,
                this.f_4441878.f_1254444,
                this.f_4441878.f_7740863,
                this.f_8986479,
                this.f_4441878.f_0680734,
                this.f_4441878.f_8359721,
                this.f_4441878.f_7043590,
                this.f_4441878.f_7821304,
                this.f_4441878.f_5667938,
                this.f_4441878.f_2685981
            );
        }
    }

    private void m_9238886(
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
        C_4993264.C_7097918 c_7097918,
        @Nullable String string3
    ) {
        boolean bl4 = this.getProxy().isHovered();
        if (this.getProxy().isMouseOver(k, l) && string3 != null) {
            this.f_5281694.accept(string3);
        }

        if (bl3) {
            C_0637276.m_1570859(String.valueOf(n), string2);
        } else if (bl2) {
            Realms.bind("realms:textures/gui/realms/empty_frame.png");
        } else if (string2 != null && n != -1L) {
            C_0637276.m_1570859(String.valueOf(n), string2);
        } else if (m == 1) {
            Realms.bind("textures/gui/title/background/panorama_0.png");
        } else if (m == 2) {
            Realms.bind("textures/gui/title/background/panorama_2.png");
        } else if (m == 3) {
            Realms.bind("textures/gui/title/background/panorama_3.png");
        }

        if (bl) {
            float f = 0.85F + 0.15F * RealmsMth.cos(this.f_7237780 * 0.2F);
            GlStateManager.color4f(f, f, f, 1.0F);
        } else {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.blit(i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        Realms.bind("realms:textures/gui/realms/slot_frame.png");
        boolean bl5 = bl4 && c_7097918 != C_4993264.C_7097918.f_4920845;
        if (bl5) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (bl) {
            GlStateManager.color4f(0.8F, 0.8F, 0.8F, 1.0F);
        } else {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.blit(i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        this.drawCenteredString(string, i + 40, j + 66, 16777215);
    }

    @Override
    public void onPress() {
        this.f_6594674.m_4340783(this.f_8986479, this.f_4441878.f_5667938, this.f_4441878.f_7821304, this.f_4441878.f_7043590);
    }

    @Environment(EnvType.CLIENT)
    public static class C_0120771 {
        final boolean f_1254444;
        final String f_7740863;
        final long f_0680734;
        public final String f_8359721;
        public final boolean f_7043590;
        final boolean f_7821304;
        public final C_4993264.C_7097918 f_5667938;
        final String f_2685981;

        C_0120771(
            boolean bl,
            String string,
            long l,
            @Nullable String string2,
            boolean bl2,
            boolean bl3,
            @Nonnull C_4993264.C_7097918 c_7097918,
            @Nullable String string3
        ) {
            this.f_1254444 = bl;
            this.f_7740863 = string;
            this.f_0680734 = l;
            this.f_8359721 = string2;
            this.f_7043590 = bl2;
            this.f_7821304 = bl3;
            this.f_5667938 = c_7097918;
            this.f_2685981 = string3;
        }
    }

    @Environment(EnvType.CLIENT)
    public interface C_2268500 {
        void m_4340783(int i, @Nonnull C_4993264.C_7097918 c_7097918, boolean bl, boolean bl2);
    }

    @Environment(EnvType.CLIENT)
    public enum C_7097918 {
        f_4920845,
        f_5479368,
        f_6649399;
    }
}

