package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_68188649 extends C_53713755<WorldTemplate> {
    private static final Logger f_80892580 = LogManager.getLogger();
    private final RealmsScreen f_13421886;
    private final RealmsServer f_69643062;
    private final RealmsScreen f_12867904;
    private RealmsLabel f_18475806;
    private RealmsLabel f_82257798;
    private String f_98048266 = m_05352511("mco.reset.world.title");
    private String f_01417520 = m_05352511("mco.reset.world.warning");
    private String f_84848783 = m_05352511("gui.cancel");
    private int f_58578619 = 16711680;
    private final int f_93464609 = 0;
    private final int f_11222789 = 100;
    private WorldTemplatePaginatedList f_01460291 = null;
    private WorldTemplatePaginatedList f_12083908 = null;
    private WorldTemplatePaginatedList f_65460233 = null;
    private WorldTemplatePaginatedList f_53174996 = null;
    public int f_86778596 = -1;
    private C_68188649.C_47854939 f_82921395 = C_68188649.C_47854939.NONE;
    private C_68188649.C_99577639 f_04530704 = null;
    private WorldTemplate f_27327090 = null;
    private String f_13057328 = null;
    private int f_23713729 = -1;

    public C_68188649(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2) {
        this.f_13421886 = realmsScreen;
        this.f_69643062 = realmsServer;
        this.f_12867904 = realmsScreen2;
    }

    public C_68188649(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2, String string, String string2, int i, String string3) {
        this(realmsScreen, realmsServer, realmsScreen2);
        this.f_98048266 = string;
        this.f_01417520 = string2;
        this.f_58578619 = i;
        this.f_84848783 = string3;
    }

    public void m_05333031(int i) {
        this.f_23713729 = i;
    }

    public void m_08131379(int i) {
        this.f_86778596 = i;
    }

    public void m_01911347(String string) {
        this.f_13057328 = string;
    }

    @Override
    public void init() {
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 40, C_98027579.m_11231687(14) - 10, 80, 20, this.f_84848783) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_68188649.this.f_13421886);
            }
        });
        (new Thread("Realms-reset-world-fetcher") {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    WorldTemplatePaginatedList worldTemplatePaginatedList = c_57614091.m_60860478(1, 10, RealmsServer.C_50513764.NORMAL);
                    WorldTemplatePaginatedList worldTemplatePaginatedList2 = c_57614091.m_60860478(1, 10, RealmsServer.C_50513764.ADVENTUREMAP);
                    WorldTemplatePaginatedList worldTemplatePaginatedList3 = c_57614091.m_60860478(1, 10, RealmsServer.C_50513764.EXPERIENCE);
                    WorldTemplatePaginatedList worldTemplatePaginatedList4 = c_57614091.m_60860478(1, 10, RealmsServer.C_50513764.INSPIRATION);
                    Realms.m_20015322(() -> {
                        C_68188649.this.f_01460291 = worldTemplatePaginatedList;
                        C_68188649.this.f_12083908 = worldTemplatePaginatedList2;
                        C_68188649.this.f_65460233 = worldTemplatePaginatedList3;
                        C_68188649.this.f_53174996 = worldTemplatePaginatedList4;
                    });
                } catch (C_83700169 c_83700169) {
                    C_68188649.f_80892580.error("Couldn't fetch templates in reset world", c_83700169);
                }
            }
        }).start();
        this.m_74837724(this.f_18475806 = new RealmsLabel(this.f_98048266, this.getWidth() / 2, 7, 16777215));
        this.m_74837724(this.f_82257798 = new RealmsLabel(this.f_01417520, this.getWidth() / 2, 22, this.f_58578619));
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(1),
                C_98027579.m_11231687(0) + 10,
                m_05352511("mco.reset.world.generate"),
                -1L,
                "realms:textures/gui/realms/new_world.png",
                C_68188649.C_47854939.GENERATE
            ) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_96453435(C_68188649.this, C_68188649.this.f_98048266));
                }
            }
        );
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(2),
                C_98027579.m_11231687(0) + 10,
                m_05352511("mco.reset.world.upload"),
                -1L,
                "realms:textures/gui/realms/upload.png",
                C_68188649.C_47854939.UPLOAD
            ) {
                @Override
                public void mouseClicked() {
                    int var10003 = C_68188649.this.f_86778596 != -1 ? C_68188649.this.f_86778596 : C_68188649.this.f_69643062.f_08327869;
                    Realms.setScreen(new C_72907255(C_68188649.this.f_69643062.f_78917313, var10003, C_68188649.this));
                }
            }
        );
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(3),
                C_98027579.m_11231687(0) + 10,
                m_05352511("mco.reset.world.template"),
                -1L,
                "realms:textures/gui/realms/survival_spawn.png",
                C_68188649.C_47854939.SURVIVAL_SPAWN
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957 c_27622957 = new C_27622957(C_68188649.this, RealmsServer.C_50513764.NORMAL, C_68188649.this.f_01460291);
                    c_27622957.m_04012259(RealmsScreen.m_05352511("mco.reset.world.template"));
                    Realms.setScreen(c_27622957);
                }
            }
        );
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(1),
                C_98027579.m_11231687(6) + 20,
                m_05352511("mco.reset.world.adventure"),
                -1L,
                "realms:textures/gui/realms/adventure.png",
                C_68188649.C_47854939.ADVENTURE
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957 c_27622957 = new C_27622957(C_68188649.this, RealmsServer.C_50513764.ADVENTUREMAP, C_68188649.this.f_12083908);
                    c_27622957.m_04012259(RealmsScreen.m_05352511("mco.reset.world.adventure"));
                    Realms.setScreen(c_27622957);
                }
            }
        );
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(2),
                C_98027579.m_11231687(6) + 20,
                m_05352511("mco.reset.world.experience"),
                -1L,
                "realms:textures/gui/realms/experience.png",
                C_68188649.C_47854939.EXPERIENCE
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957 c_27622957 = new C_27622957(C_68188649.this, RealmsServer.C_50513764.EXPERIENCE, C_68188649.this.f_65460233);
                    c_27622957.m_04012259(RealmsScreen.m_05352511("mco.reset.world.experience"));
                    Realms.setScreen(c_27622957);
                }
            }
        );
        this.addButton(
            new C_68188649.C_40797366(
                this.m_39016331(3),
                C_98027579.m_11231687(6) + 20,
                m_05352511("mco.reset.world.inspiration"),
                -1L,
                "realms:textures/gui/realms/inspiration.png",
                C_68188649.C_47854939.INSPIRATION
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957 c_27622957 = new C_27622957(C_68188649.this, RealmsServer.C_50513764.INSPIRATION, C_68188649.this.f_53174996);
                    c_27622957.m_04012259(RealmsScreen.m_05352511("mco.reset.world.inspiration"));
                    Realms.setScreen(c_27622957);
                }
            }
        );
        this.m_45729157();
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_13421886);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return super.m_10802945(d, e, i);
    }

    private int m_39016331(int i) {
        return this.getWidth() / 2 - 130 + (i - 1) * 100;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_18475806.m_75175693(this);
        this.f_82257798.m_75175693(this);
        super.render(i, j, f);
    }

    private void m_16023631(int i, int j, String string, long l, String string2, C_68188649.C_47854939 c_47854939, boolean bl, boolean bl2) {
        if (l == -1L) {
            m_25897787(string2);
        } else {
            C_92564577.m_29223869(String.valueOf(l), string2);
        }

        if (bl) {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        } else {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }

        RealmsScreen.m_83808953(i + 2, j + 14, 0.0F, 0.0F, 56, 56, 56, 56);
        m_25897787("realms:textures/gui/realms/slot_frame.png");
        if (bl) {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        } else {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }

        RealmsScreen.m_83808953(i, j + 12, 0.0F, 0.0F, 60, 60, 60, 60);
        this.drawCenteredString(string, i + 30, j, bl ? 10526880 : 16777215);
    }

    void m_50511328(WorldTemplate worldTemplate) {
        if (worldTemplate != null) {
            if (this.f_86778596 == -1) {
                this.m_49497889(worldTemplate);
            } else {
                switch (worldTemplate.f_11409481) {
                    case WORLD_TEMPLATE:
                        this.f_82921395 = C_68188649.C_47854939.SURVIVAL_SPAWN;
                        break;
                    case ADVENTUREMAP:
                        this.f_82921395 = C_68188649.C_47854939.ADVENTURE;
                        break;
                    case EXPERIENCE:
                        this.f_82921395 = C_68188649.C_47854939.EXPERIENCE;
                        break;
                    case INSPIRATION:
                        this.f_82921395 = C_68188649.C_47854939.INSPIRATION;
                }

                this.f_27327090 = worldTemplate;
                this.m_57820286();
            }
        }
    }

    private void m_57820286() {
        this.m_84061164(this);
    }

    public void m_84061164(RealmsScreen realmsScreen) {
        C_04226737.C_35280324 c_35280324 = new C_04226737.C_35280324(this.f_69643062.f_78917313, this.f_86778596, realmsScreen, 100);
        C_27571446 c_27571446 = new C_27571446(this.f_13421886, c_35280324);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (i == 100 && bl) {
            switch (this.f_82921395) {
                case ADVENTURE:
                case SURVIVAL_SPAWN:
                case EXPERIENCE:
                case INSPIRATION:
                    if (this.f_27327090 != null) {
                        this.m_49497889(this.f_27327090);
                    }
                    break;
                case GENERATE:
                    if (this.f_04530704 != null) {
                        this.m_10979079(this.f_04530704);
                    }
                    break;
                default:
                    return;
            }
        } else {
            if (bl) {
                Realms.setScreen(this.f_12867904);
                if (this.f_23713729 != -1) {
                    this.f_12867904.m_81123431(true, this.f_23713729);
                }
            }
        }
    }

    public void m_49497889(WorldTemplate worldTemplate) {
        C_04226737.C_41385595 c_41385595 = new C_04226737.C_41385595(this.f_69643062.f_78917313, this.f_12867904, worldTemplate);
        if (this.f_13057328 != null) {
            c_41385595.m_60544671(this.f_13057328);
        }

        if (this.f_23713729 != -1) {
            c_41385595.m_53614948(this.f_23713729);
        }

        C_27571446 c_27571446 = new C_27571446(this.f_13421886, c_41385595);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    public void m_74920274(C_68188649.C_99577639 c_99577639) {
        if (this.f_86778596 == -1) {
            this.m_10979079(c_99577639);
        } else {
            this.f_82921395 = C_68188649.C_47854939.GENERATE;
            this.f_04530704 = c_99577639;
            this.m_57820286();
        }
    }

    private void m_10979079(C_68188649.C_99577639 c_99577639) {
        C_04226737.C_41385595 c_41385595 = new C_04226737.C_41385595(
            this.f_69643062.f_78917313, this.f_12867904, c_99577639.f_44363015, c_99577639.f_88137647, c_99577639.f_56657420
        );
        if (this.f_13057328 != null) {
            c_41385595.m_60544671(this.f_13057328);
        }

        if (this.f_23713729 != -1) {
            c_41385595.m_53614948(this.f_23713729);
        }

        C_27571446 c_27571446 = new C_27571446(this.f_13421886, c_41385595);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    @Environment(EnvType.CLIENT)
    abstract class C_40797366 extends RealmsButton {
        private final long f_89492674;
        private final String f_85161107;
        private final C_68188649.C_47854939 f_16467008;

        public C_40797366(int i, int j, String string, long l, String string2, C_68188649.C_47854939 c_47854939) {
            super(100 + c_47854939.ordinal(), i, j, 60, 72, string);
            this.f_89492674 = l;
            this.f_85161107 = string2;
            this.f_16467008 = c_47854939;
        }

        @Override
        public void m_87132460() {
            super.m_87132460();
        }

        @Override
        public void m_24171260(int i, int j, float f) {
            super.m_24171260(i, j, f);
        }

        @Override
        public void m_53785999(int i, int j, float f) {
            C_68188649.this.m_16023631(
                this.m_30457048(),
                this.m_66208207(),
                this.getProxy().getMessage(),
                this.f_89492674,
                this.f_85161107,
                this.f_16467008,
                this.getProxy().isHovered(),
                this.getProxy().m_74503738(i, j)
            );
        }
    }

    @Environment(EnvType.CLIENT)
    enum C_47854939 {
        NONE,
        GENERATE,
        UPLOAD,
        ADVENTURE,
        SURVIVAL_SPAWN,
        EXPERIENCE,
        INSPIRATION;
    }

    @Environment(EnvType.CLIENT)
    public static class C_99577639 {
        String f_44363015;
        int f_88137647;
        boolean f_56657420;

        public C_99577639(String string, int i, boolean bl) {
            this.f_44363015 = string;
            this.f_88137647 = i;
            this.f_56657420 = bl;
        }
    }
}

