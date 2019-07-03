package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldTemplate;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_39102669 extends C_53713755<WorldTemplate> implements C_91853942.C_83586337 {
    private static final Logger f_04282546 = LogManager.getLogger();
    private String f_99481158;
    private final C_09149518 f_33077020;
    private RealmsServer f_36415503;
    private final long f_10809340;
    private int f_54507449;
    private int f_71657224;
    private final int f_47579808 = 80;
    private final int f_15845855 = 5;
    private RealmsButton f_88045896;
    private RealmsButton f_14023556;
    private RealmsButton f_31888860;
    private RealmsButton f_77730009;
    private RealmsButton f_87915447;
    private RealmsButton f_23935817;
    private RealmsButton f_36625924;
    private boolean f_53286809;
    private int f_48471724;
    private int f_75444471;

    public C_39102669(C_09149518 c_09149518, long l) {
        this.f_33077020 = c_09149518;
        this.f_10809340 = l;
    }

    @Override
    public void init() {
        if (this.f_36415503 == null) {
            this.m_89876132(this.f_10809340);
        }

        this.f_54507449 = this.getWidth() / 2 - 187;
        this.f_71657224 = this.getWidth() / 2 + 190;
        this.m_32307124(true);
        this.addButton(
            this.f_88045896 = new RealmsButton(2, this.m_25887680(0, 3), C_98027579.m_11231687(0), 100, 20, m_05352511("mco.configure.world.buttons.players")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_81114142(C_39102669.this, C_39102669.this.f_36415503));
                }
            }
        );
        this.addButton(
            this.f_14023556 = new RealmsButton(3, this.m_25887680(1, 3), C_98027579.m_11231687(0), 100, 20, m_05352511("mco.configure.world.buttons.settings")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_64449604(C_39102669.this, C_39102669.this.f_36415503.clone()));
                }
            }
        );
        this.addButton(
            this.f_31888860 = new RealmsButton(
                4, this.m_25887680(2, 3), C_98027579.m_11231687(0), 100, 20, m_05352511("mco.configure.world.buttons.subscription")
            ) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_54935293(C_39102669.this, C_39102669.this.f_36415503.clone(), C_39102669.this.f_33077020));
                }
            }
        );

        for (int i = 1; i < 5; i++) {
            this.m_07766271(i);
        }

        this.addButton(
            this.f_36625924 = new RealmsButton(
                8, this.m_88623772(0), C_98027579.m_11231687(13) - 5, 100, 20, m_05352511("mco.configure.world.buttons.switchminigame")
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957 c_27622957 = new C_27622957(C_39102669.this, RealmsServer.C_50513764.MINIGAME);
                    c_27622957.m_04012259(RealmsScreen.m_05352511("mco.template.title.minigame"));
                    Realms.setScreen(c_27622957);
                }
            }
        );
        this.addButton(
            this.f_77730009 = new RealmsButton(5, this.m_88623772(0), C_98027579.m_11231687(13) - 5, 90, 20, m_05352511("mco.configure.world.buttons.options")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(
                        new C_34562922(
                            C_39102669.this,
                            C_39102669.this.f_36415503.f_79242154.get(C_39102669.this.f_36415503.f_08327869).clone(),
                            C_39102669.this.f_36415503.f_06215524,
                            C_39102669.this.f_36415503.f_08327869
                        )
                    );
                }
            }
        );
        this.addButton(
            this.f_87915447 = new RealmsButton(6, this.m_88623772(1), C_98027579.m_11231687(13) - 5, 90, 20, m_05352511("mco.configure.world.backup")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_26771633(C_39102669.this, C_39102669.this.f_36415503.clone(), C_39102669.this.f_36415503.f_08327869));
                }
            }
        );
        this.addButton(
            this.f_23935817 = new RealmsButton(
                7, this.m_88623772(2), C_98027579.m_11231687(13) - 5, 90, 20, m_05352511("mco.configure.world.buttons.resetworld")
            ) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_68188649(C_39102669.this, C_39102669.this.f_36415503.clone(), C_39102669.this.m_48297607()));
                }
            }
        );
        this.addButton(new RealmsButton(0, this.f_71657224 - 80 + 8, C_98027579.m_11231687(13) - 5, 70, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                C_39102669.this.m_28608124();
            }
        });
        this.f_87915447.m_77707615(true);
        if (this.f_36415503 == null) {
            this.m_48332296();
            this.m_45664482();
            this.f_88045896.m_77707615(false);
            this.f_14023556.m_77707615(false);
            this.f_31888860.m_77707615(false);
        } else {
            this.m_34742555();
            if (this.m_73683246()) {
                this.m_45664482();
            } else {
                this.m_48332296();
            }
        }
    }

    private void m_07766271(int i) {
        int j = this.m_38402406(i);
        int k = C_98027579.m_11231687(5) + 5;
        int l = 100 + i;
        C_91853942 c_91853942 = new C_91853942(j, k, 80, 80, () -> this.f_36415503, string -> this.f_99481158 = string, l, i, this);
        this.getWrapped().m_60002116(c_91853942);
    }

    private int m_88623772(int i) {
        return this.f_54507449 + i * 95;
    }

    private int m_25887680(int i, int j) {
        return this.getWidth() / 2 - (j * 105 - 5) / 2 + i * 105;
    }

    @Override
    public void m_39245299() {
        this.m_77226448();
        this.f_48471724++;
        this.f_75444471--;
        if (this.f_75444471 < 0) {
            this.f_75444471 = 0;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_99481158 = null;
        this.renderBackground();
        this.drawCenteredString(m_05352511("mco.configure.worlds.title"), this.getWidth() / 2, C_98027579.m_11231687(4), 16777215);
        super.render(i, j, f);
        if (this.f_36415503 == null) {
            this.drawCenteredString(m_05352511("mco.configure.world.title"), this.getWidth() / 2, 17, 16777215);
        } else {
            String string = this.f_36415503.m_20517215();
            int k = this.m_60030915(string);
            int l = this.f_36415503.f_79840634 == RealmsServer.C_72251616.CLOSED ? 10526880 : 8388479;
            int m = this.m_60030915(m_05352511("mco.configure.world.title"));
            this.drawCenteredString(m_05352511("mco.configure.world.title"), this.getWidth() / 2, 12, 16777215);
            this.drawCenteredString(string, this.getWidth() / 2, 24, l);
            int n = Math.min(this.m_25887680(2, 3) + 80 - 11, this.getWidth() / 2 + k / 2 + m / 2 + 10);
            this.m_06493598(n, 7, i, j);
            if (this.m_73683246()) {
                this.m_77885516(
                    m_05352511("mco.configure.current.minigame") + ": " + this.f_36415503.m_45262397(),
                    this.f_54507449 + 80 + 20 + 10,
                    C_98027579.m_11231687(13),
                    16777215
                );
            }

            if (this.f_99481158 != null) {
                this.m_84677295(this.f_99481158, i, j);
            }
        }
    }

    private int m_38402406(int i) {
        return this.f_54507449 + (i - 1) * 98;
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.m_28608124();
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_28608124() {
        if (this.f_53286809) {
            this.f_33077020.m_42721168();
        }

        Realms.setScreen(this.f_33077020);
    }

    private void m_89876132(final long l) {
        (new Thread() {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    C_39102669.this.f_36415503 = c_57614091.m_80564572(l);
                    C_39102669.this.m_34742555();
                    if (C_39102669.this.m_73683246()) {
                        C_39102669.this.m_06495009();
                    } else {
                        C_39102669.this.m_02143186();
                    }
                } catch (C_83700169 c_83700169) {
                    C_39102669.f_04282546.error("Couldn't get own world");
                    Realms.setScreen(new C_16896441(c_83700169.getMessage(), C_39102669.this.f_33077020));
                } catch (IOException iOException) {
                    C_39102669.f_04282546.error("Couldn't parse response getting own world");
                }
            }
        }).start();
    }

    private void m_34742555() {
        this.f_88045896.m_77707615(!this.f_36415503.f_69160603);
        this.f_14023556.m_77707615(!this.f_36415503.f_69160603);
        this.f_31888860.m_77707615(true);
        this.f_36625924.m_77707615(!this.f_36415503.f_69160603);
        this.f_77730009.m_77707615(!this.f_36415503.f_69160603);
        this.f_23935817.m_77707615(!this.f_36415503.f_69160603);
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        return super.m_10802945(d, e, i);
    }

    private void m_29362691(RealmsServer realmsServer) {
        if (this.f_36415503.f_79840634 == RealmsServer.C_72251616.OPEN) {
            this.f_33077020.m_65231339(realmsServer, new C_39102669(this.f_33077020.m_77815676(), this.f_10809340));
        } else {
            this.m_81703621(true, new C_39102669(this.f_33077020.m_77815676(), this.f_10809340));
        }
    }

    @Override
    public void m_15816831(int i, @Nonnull C_91853942.C_16362464 c_16362464, boolean bl, boolean bl2) {
        switch (c_16362464) {
            case NOTHING:
                break;
            case JOIN:
                this.m_29362691(this.f_36415503);
                break;
            case SWITCH_SLOT:
                if (bl) {
                    this.m_09614556();
                } else if (bl2) {
                    this.m_21027977(i, this.f_36415503);
                } else {
                    this.m_32687148(i, this.f_36415503);
                }
                break;
            default:
                throw new IllegalStateException("Unknown action " + c_16362464);
        }
    }

    private void m_09614556() {
        C_27622957 c_27622957 = new C_27622957(this, RealmsServer.C_50513764.MINIGAME);
        c_27622957.m_04012259(m_05352511("mco.template.title.minigame"));
        c_27622957.m_01579261(m_05352511("mco.minigame.world.info.line1") + "\\n" + m_05352511("mco.minigame.world.info.line2"));
        Realms.setScreen(c_27622957);
    }

    private void m_32687148(int i, RealmsServer realmsServer) {
        String string = m_05352511("mco.configure.world.slot.switch.question.line1");
        String string2 = m_05352511("mco.configure.world.slot.switch.question.line2");
        Realms.setScreen(new C_45790653((bl, j) -> {
            if (bl) {
                this.m_90571282(realmsServer.f_78917313, i);
            } else {
                Realms.setScreen(this);
            }
        }, C_45790653.C_57785477.INFO, string, string2, true, 9));
    }

    private void m_21027977(int i, RealmsServer realmsServer) {
        String string = m_05352511("mco.configure.world.slot.switch.question.line1");
        String string2 = m_05352511("mco.configure.world.slot.switch.question.line2");
        Realms.setScreen(
            new C_45790653(
                (bl, j) -> {
                    if (bl) {
                        C_68188649 c_68188649 = new C_68188649(
                            this,
                            realmsServer,
                            this.m_48297607(),
                            m_05352511("mco.configure.world.switch.slot"),
                            m_05352511("mco.configure.world.switch.slot.subtitle"),
                            10526880,
                            m_05352511("gui.cancel")
                        );
                        c_68188649.m_08131379(i);
                        c_68188649.m_01911347(m_05352511("mco.create.world.reset.title"));
                        Realms.setScreen(c_68188649);
                    } else {
                        Realms.setScreen(this);
                    }
                },
                C_45790653.C_57785477.INFO,
                string,
                string2,
                true,
                10
            )
        );
    }

    protected void m_84677295(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.m_60030915(string);
            if (k + m + 3 > this.f_71657224) {
                k = k - m - 20;
            }

            this.m_00772877(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, k, l, 16777215);
        }
    }

    private void m_06493598(int i, int j, int k, int l) {
        if (this.f_36415503.f_69160603) {
            this.m_79567430(i, j, k, l);
        } else if (this.f_36415503.f_79840634 == RealmsServer.C_72251616.CLOSED) {
            this.m_02215308(i, j, k, l);
        } else if (this.f_36415503.f_79840634 == RealmsServer.C_72251616.OPEN) {
            if (this.f_36415503.f_38956267 < 7) {
                this.m_82840631(i, j, k, l, this.f_36415503.f_38956267);
            } else {
                this.m_93402237(i, j, k, l);
            }
        }
    }

    private void m_79567430(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/expired_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_99481158 = m_05352511("mco.selectServer.expired");
        }
    }

    private void m_82840631(int i, int j, int k, int l, int m) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/expires_soon_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        if (this.f_48471724 % 20 < 10) {
            RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            RealmsScreen.m_83808953(i, j, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            if (m <= 0) {
                this.f_99481158 = m_05352511("mco.selectServer.expires.soon");
            } else if (m == 1) {
                this.f_99481158 = m_05352511("mco.selectServer.expires.day");
            } else {
                this.f_99481158 = m_87326710("mco.selectServer.expires.days", m);
            }
        }
    }

    private void m_93402237(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/on_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_99481158 = m_05352511("mco.selectServer.open");
        }
    }

    private void m_02215308(int i, int j, int k, int l) {
        RealmsScreen.m_25897787("realms:textures/gui/realms/off_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_99481158 = m_05352511("mco.selectServer.closed");
        }
    }

    private boolean m_73683246() {
        return this.f_36415503 != null && this.f_36415503.f_06215524.equals(RealmsServer.C_50513764.MINIGAME);
    }

    private void m_45664482() {
        this.m_05127374(this.f_77730009);
        this.m_05127374(this.f_87915447);
        this.m_05127374(this.f_23935817);
    }

    private void m_05127374(RealmsButton realmsButton) {
        realmsButton.m_55092175(false);
        this.m_53712534(realmsButton);
    }

    private void m_02143186() {
        this.m_49856970(this.f_77730009);
        this.m_49856970(this.f_87915447);
        this.m_49856970(this.f_23935817);
    }

    private void m_49856970(RealmsButton realmsButton) {
        realmsButton.m_55092175(true);
        this.addButton(realmsButton);
    }

    private void m_48332296() {
        this.m_05127374(this.f_36625924);
    }

    private void m_06495009() {
        this.m_49856970(this.f_36625924);
    }

    public void m_88925154(RealmsWorldOptions realmsWorldOptions) {
        RealmsWorldOptions realmsWorldOptions2 = this.f_36415503.f_79242154.get(this.f_36415503.f_08327869);
        realmsWorldOptions.f_13369411 = realmsWorldOptions2.f_13369411;
        realmsWorldOptions.f_51859826 = realmsWorldOptions2.f_51859826;
        C_57614091 c_57614091 = C_57614091.m_16096503();

        try {
            c_57614091.m_42850953(this.f_36415503.f_78917313, this.f_36415503.f_08327869, realmsWorldOptions);
            this.f_36415503.f_79242154.put(this.f_36415503.f_08327869, realmsWorldOptions);
        } catch (C_83700169 c_83700169) {
            f_04282546.error("Couldn't save slot settings");
            Realms.setScreen(new C_16896441(c_83700169, this));
            return;
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            f_04282546.error("Couldn't save slot settings");
        }

        Realms.setScreen(this);
    }

    public void m_28342755(String string, String string2) {
        String string3 = string2 != null && !string2.trim().isEmpty() ? string2 : null;
        C_57614091 c_57614091 = C_57614091.m_16096503();

        try {
            c_57614091.m_24659711(this.f_36415503.f_78917313, string, string3);
            this.f_36415503.m_06683008(string);
            this.f_36415503.m_97589528(string3);
        } catch (C_83700169 c_83700169) {
            f_04282546.error("Couldn't save settings");
            Realms.setScreen(new C_16896441(c_83700169, this));
            return;
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            f_04282546.error("Couldn't save settings");
        }

        Realms.setScreen(this);
    }

    public void m_81703621(boolean bl, RealmsScreen realmsScreen) {
        C_04226737.C_52360999 c_52360999 = new C_04226737.C_52360999(this.f_36415503, this, this.f_33077020, bl);
        C_27571446 c_27571446 = new C_27571446(realmsScreen, c_52360999);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    public void m_25874106(RealmsScreen realmsScreen) {
        C_04226737.C_41129648 c_41129648 = new C_04226737.C_41129648(this.f_36415503, this);
        C_27571446 c_27571446 = new C_27571446(realmsScreen, c_41129648);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    public void m_67404743() {
        this.f_53286809 = true;
    }

    void m_68854690(WorldTemplate worldTemplate) {
        if (worldTemplate != null) {
            if (WorldTemplate.C_62243261.MINIGAME.equals(worldTemplate.f_11409481)) {
                this.m_39109065(worldTemplate);
            }
        }
    }

    private void m_90571282(long l, int i) {
        C_39102669 c_39102669 = this.m_48297607();
        C_04226737.C_35280324 c_35280324 = new C_04226737.C_35280324(l, i, (bl, ix) -> Realms.setScreen(c_39102669), 11);
        C_27571446 c_27571446 = new C_27571446(this.f_33077020, c_35280324);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    private void m_39109065(WorldTemplate worldTemplate) {
        C_04226737.C_49231795 c_49231795 = new C_04226737.C_49231795(this.f_36415503.f_78917313, worldTemplate, this.m_48297607());
        C_27571446 c_27571446 = new C_27571446(this.f_33077020, c_49231795);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    public C_39102669 m_48297607() {
        return new C_39102669(this.f_33077020, this.f_10809340);
    }
}

