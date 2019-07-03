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
public class C_8069826 extends C_6159058<WorldTemplate> {
    private static final Logger f_0093172 = LogManager.getLogger();
    private final RealmsScreen f_6064214;
    private final RealmsServer f_3368077;
    private final RealmsScreen f_9738024;
    private RealmsLabel f_2667635;
    private RealmsLabel f_5778294;
    private String f_0112656 = getLocalizedString("mco.reset.world.title");
    private String f_5952386 = getLocalizedString("mco.reset.world.warning");
    private String f_9291939 = getLocalizedString("gui.cancel");
    private int f_0066164 = 16711680;
    private final int f_0557765 = 0;
    private final int f_0229074 = 100;
    private WorldTemplatePaginatedList f_7016864 = null;
    private WorldTemplatePaginatedList f_3250063 = null;
    private WorldTemplatePaginatedList f_8297134 = null;
    private WorldTemplatePaginatedList f_6316747 = null;
    public int f_3161164 = -1;
    private C_8069826.C_6837994 f_8210626 = C_8069826.C_6837994.f_4739432;
    private C_8069826.C_0913590 f_2973278 = null;
    private WorldTemplate f_0343639 = null;
    private String f_4959193 = null;
    private int f_4541377 = -1;

    public C_8069826(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2) {
        this.f_6064214 = realmsScreen;
        this.f_3368077 = realmsServer;
        this.f_9738024 = realmsScreen2;
    }

    public C_8069826(RealmsScreen realmsScreen, RealmsServer realmsServer, RealmsScreen realmsScreen2, String string, String string2, int i, String string3) {
        this(realmsScreen, realmsServer, realmsScreen2);
        this.f_0112656 = string;
        this.f_5952386 = string2;
        this.f_0066164 = i;
        this.f_9291939 = string3;
    }

    public void m_3692121(int i) {
        this.f_4541377 = i;
    }

    public void m_6652944(int i) {
        this.f_3161164 = i;
    }

    public void m_2821903(String string) {
        this.f_4959193 = string;
    }

    @Override
    public void init() {
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 40, C_5477698.m_8811248(14) - 10, 80, 20, this.f_9291939) {
            @Override
            public void onPress() {
                Realms.setScreen(C_8069826.this.f_6064214);
            }
        });
        (new Thread("Realms-reset-world-fetcher") {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    WorldTemplatePaginatedList worldTemplatePaginatedList = c_5868496.m_3769637(1, 10, RealmsServer.c.f_2456746);
                    WorldTemplatePaginatedList worldTemplatePaginatedList2 = c_5868496.m_3769637(1, 10, RealmsServer.c.f_5237250);
                    WorldTemplatePaginatedList worldTemplatePaginatedList3 = c_5868496.m_3769637(1, 10, RealmsServer.c.f_6226539);
                    WorldTemplatePaginatedList worldTemplatePaginatedList4 = c_5868496.m_3769637(1, 10, RealmsServer.c.f_1493424);
                    Realms.execute(() -> {
                        C_8069826.this.f_7016864 = worldTemplatePaginatedList;
                        C_8069826.this.f_3250063 = worldTemplatePaginatedList2;
                        C_8069826.this.f_8297134 = worldTemplatePaginatedList3;
                        C_8069826.this.f_6316747 = worldTemplatePaginatedList4;
                    });
                } catch (C_7267878 c_7267878) {
                    C_8069826.f_0093172.error("Couldn't fetch templates in reset world", c_7267878);
                }
            }
        }).start();
        this.addWidget(this.f_2667635 = new RealmsLabel(this.f_0112656, this.width() / 2, 7, 16777215));
        this.addWidget(this.f_5778294 = new RealmsLabel(this.f_5952386, this.width() / 2, 22, this.f_0066164));
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(1),
                C_5477698.m_8811248(0) + 10,
                getLocalizedString("mco.reset.world.generate"),
                -1L,
                "realms:textures/gui/realms/new_world.png",
                C_8069826.C_6837994.f_5598983
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_1116334(C_8069826.this, C_8069826.this.f_0112656));
                }
            }
        );
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(2),
                C_5477698.m_8811248(0) + 10,
                getLocalizedString("mco.reset.world.upload"),
                -1L,
                "realms:textures/gui/realms/upload.png",
                C_8069826.C_6837994.f_3469962
            ) {
                @Override
                public void onPress() {
                    int var10003 = C_8069826.this.f_3161164 != -1 ? C_8069826.this.f_3161164 : C_8069826.this.f_3368077.activeSlot;
                    Realms.setScreen(new C_3860552(C_8069826.this.f_3368077.f_4106262, var10003, C_8069826.this));
                }
            }
        );
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(3),
                C_5477698.m_8811248(0) + 10,
                getLocalizedString("mco.reset.world.template"),
                -1L,
                "realms:textures/gui/realms/survival_spawn.png",
                C_8069826.C_6837994.f_8061177
            ) {
                @Override
                public void onPress() {
                    C_9292018 c_9292018 = new C_9292018(C_8069826.this, RealmsServer.c.f_2456746, C_8069826.this.f_7016864);
                    c_9292018.m_3730688(RealmsScreen.getLocalizedString("mco.reset.world.template"));
                    Realms.setScreen(c_9292018);
                }
            }
        );
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(1),
                C_5477698.m_8811248(6) + 20,
                getLocalizedString("mco.reset.world.adventure"),
                -1L,
                "realms:textures/gui/realms/adventure.png",
                C_8069826.C_6837994.f_9271163
            ) {
                @Override
                public void onPress() {
                    C_9292018 c_9292018 = new C_9292018(C_8069826.this, RealmsServer.c.f_5237250, C_8069826.this.f_3250063);
                    c_9292018.m_3730688(RealmsScreen.getLocalizedString("mco.reset.world.adventure"));
                    Realms.setScreen(c_9292018);
                }
            }
        );
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(2),
                C_5477698.m_8811248(6) + 20,
                getLocalizedString("mco.reset.world.experience"),
                -1L,
                "realms:textures/gui/realms/experience.png",
                C_8069826.C_6837994.f_3305454
            ) {
                @Override
                public void onPress() {
                    C_9292018 c_9292018 = new C_9292018(C_8069826.this, RealmsServer.c.f_6226539, C_8069826.this.f_8297134);
                    c_9292018.m_3730688(RealmsScreen.getLocalizedString("mco.reset.world.experience"));
                    Realms.setScreen(c_9292018);
                }
            }
        );
        this.buttonsAdd(
            new C_8069826.C_3189143(
                this.m_2652500(3),
                C_5477698.m_8811248(6) + 20,
                getLocalizedString("mco.reset.world.inspiration"),
                -1L,
                "realms:textures/gui/realms/inspiration.png",
                C_8069826.C_6837994.f_0047766
            ) {
                @Override
                public void onPress() {
                    C_9292018 c_9292018 = new C_9292018(C_8069826.this, RealmsServer.c.f_1493424, C_8069826.this.f_6316747);
                    c_9292018.m_3730688(RealmsScreen.getLocalizedString("mco.reset.world.inspiration"));
                    Realms.setScreen(c_9292018);
                }
            }
        );
        this.narrateLabels();
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_6064214);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return super.mouseClicked(d, e, i);
    }

    private int m_2652500(int i) {
        return this.width() / 2 - 130 + (i - 1) * 100;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.f_2667635.render(this);
        this.f_5778294.render(this);
        super.render(i, j, f);
    }

    private void m_9884288(int i, int j, String string, long l, String string2, C_8069826.C_6837994 c_6837994, boolean bl, boolean bl2) {
        if (l == -1L) {
            bind(string2);
        } else {
            C_0637276.m_1570859(String.valueOf(l), string2);
        }

        if (bl) {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        } else {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        RealmsScreen.blit(i + 2, j + 14, 0.0F, 0.0F, 56, 56, 56, 56);
        bind("realms:textures/gui/realms/slot_frame.png");
        if (bl) {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        } else {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        RealmsScreen.blit(i, j + 12, 0.0F, 0.0F, 60, 60, 60, 60);
        this.drawCenteredString(string, i + 30, j, bl ? 10526880 : 16777215);
    }

    void m_1720648(WorldTemplate worldTemplate) {
        if (worldTemplate != null) {
            if (this.f_3161164 == -1) {
                this.m_1570546(worldTemplate);
            } else {
                switch (worldTemplate.type) {
                    case f_3050222:
                        this.f_8210626 = C_8069826.C_6837994.f_8061177;
                        break;
                    case f_7720362:
                        this.f_8210626 = C_8069826.C_6837994.f_9271163;
                        break;
                    case f_2329066:
                        this.f_8210626 = C_8069826.C_6837994.f_3305454;
                        break;
                    case f_5687560:
                        this.f_8210626 = C_8069826.C_6837994.f_0047766;
                }

                this.f_0343639 = worldTemplate;
                this.m_9337205();
            }
        }
    }

    private void m_9337205() {
        this.m_1642615(this);
    }

    public void m_1642615(RealmsScreen realmsScreen) {
        C_2995418.C_4949514 c_4949514 = new C_2995418.C_4949514(this.f_3368077.f_4106262, this.f_3161164, realmsScreen, 100);
        C_9684604 c_9684604 = new C_9684604(this.f_6064214, c_4949514);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 100 && bl) {
            switch (this.f_8210626) {
                case f_9271163:
                case f_8061177:
                case f_3305454:
                case f_0047766:
                    if (this.f_0343639 != null) {
                        this.m_1570546(this.f_0343639);
                    }
                    break;
                case f_5598983:
                    if (this.f_2973278 != null) {
                        this.m_2430132(this.f_2973278);
                    }
                    break;
                default:
                    return;
            }
        } else {
            if (bl) {
                Realms.setScreen(this.f_9738024);
                if (this.f_4541377 != -1) {
                    this.f_9738024.confirmResult(true, this.f_4541377);
                }
            }
        }
    }

    public void m_1570546(WorldTemplate worldTemplate) {
        C_2995418.C_3984402 c_3984402 = new C_2995418.C_3984402(this.f_3368077.f_4106262, this.f_9738024, worldTemplate);
        if (this.f_4959193 != null) {
            c_3984402.m_9855134(this.f_4959193);
        }

        if (this.f_4541377 != -1) {
            c_3984402.m_7032246(this.f_4541377);
        }

        C_9684604 c_9684604 = new C_9684604(this.f_6064214, c_3984402);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    public void m_2382308(C_8069826.C_0913590 c_0913590) {
        if (this.f_3161164 == -1) {
            this.m_2430132(c_0913590);
        } else {
            this.f_8210626 = C_8069826.C_6837994.f_5598983;
            this.f_2973278 = c_0913590;
            this.m_9337205();
        }
    }

    private void m_2430132(C_8069826.C_0913590 c_0913590) {
        C_2995418.C_3984402 c_3984402 = new C_2995418.C_3984402(
            this.f_3368077.f_4106262, this.f_9738024, c_0913590.f_5853060, c_0913590.f_2516677, c_0913590.f_5497287
        );
        if (this.f_4959193 != null) {
            c_3984402.m_9855134(this.f_4959193);
        }

        if (this.f_4541377 != -1) {
            c_3984402.m_7032246(this.f_4541377);
        }

        C_9684604 c_9684604 = new C_9684604(this.f_6064214, c_3984402);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    @Environment(EnvType.CLIENT)
    public static class C_0913590 {
        String f_5853060;
        int f_2516677;
        boolean f_5497287;

        public C_0913590(String string, int i, boolean bl) {
            this.f_5853060 = string;
            this.f_2516677 = i;
            this.f_5497287 = bl;
        }
    }

    @Environment(EnvType.CLIENT)
    abstract class C_3189143 extends RealmsButton {
        private final long f_3499873;
        private final String f_8385954;
        private final C_8069826.C_6837994 f_9673549;

        public C_3189143(int i, int j, String string, long l, String string2, C_8069826.C_6837994 c_6837994) {
            super(100 + c_6837994.ordinal(), i, j, 60, 72, string);
            this.f_3499873 = l;
            this.f_8385954 = string2;
            this.f_9673549 = c_6837994;
        }

        @Override
        public void tick() {
            super.tick();
        }

        @Override
        public void render(int i, int j, float f) {
            super.render(i, j, f);
        }

        @Override
        public void renderButton(int i, int j, float f) {
            C_8069826.this.m_9884288(
                this.m_3143610(),
                this.m_7400977(),
                this.getProxy().getMessage(),
                this.f_3499873,
                this.f_8385954,
                this.f_9673549,
                this.getProxy().isHovered(),
                this.getProxy().isMouseOver(i, j)
            );
        }
    }

    @Environment(EnvType.CLIENT)
    enum C_6837994 {
        f_4739432,
        f_5598983,
        f_3469962,
        f_9271163,
        f_8061177,
        f_3305454,
        f_0047766;
    }
}

