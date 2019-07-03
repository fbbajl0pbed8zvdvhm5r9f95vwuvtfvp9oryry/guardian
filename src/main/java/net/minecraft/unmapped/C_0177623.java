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
public class C_0177623 extends C_6159058<WorldTemplate> implements C_4993264.C_2268500 {
    private static final Logger f_9581497 = LogManager.getLogger();
    private String f_8020631;
    private final C_6161043 f_5327018;
    private RealmsServer f_2919214;
    private final long f_4179326;
    private int f_6448124;
    private int f_6717415;
    private final int f_9742498 = 80;
    private final int f_5805833 = 5;
    private RealmsButton f_6504585;
    private RealmsButton f_3125344;
    private RealmsButton f_8914052;
    private RealmsButton f_3145349;
    private RealmsButton f_9628093;
    private RealmsButton f_4668074;
    private RealmsButton f_6493448;
    private boolean f_2561824;
    private int f_9697532;
    private int f_5756724;

    public C_0177623(C_6161043 c_6161043, long l) {
        this.f_5327018 = c_6161043;
        this.f_4179326 = l;
    }

    @Override
    public void init() {
        if (this.f_2919214 == null) {
            this.m_3685868(this.f_4179326);
        }

        this.f_6448124 = this.width() / 2 - 187;
        this.f_6717415 = this.width() / 2 + 190;
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(
            this.f_6504585 = new RealmsButton(
                2, this.m_4986896(0, 3), C_5477698.m_8811248(0), 100, 20, getLocalizedString("mco.configure.world.buttons.players")
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_6148377(C_0177623.this, C_0177623.this.f_2919214));
                }
            }
        );
        this.buttonsAdd(
            this.f_3125344 = new RealmsButton(
                3, this.m_4986896(1, 3), C_5477698.m_8811248(0), 100, 20, getLocalizedString("mco.configure.world.buttons.settings")
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_8465661(C_0177623.this, C_0177623.this.f_2919214.clone()));
                }
            }
        );
        this.buttonsAdd(
            this.f_8914052 = new RealmsButton(
                4, this.m_4986896(2, 3), C_5477698.m_8811248(0), 100, 20, getLocalizedString("mco.configure.world.buttons.subscription")
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_9298617(C_0177623.this, C_0177623.this.f_2919214.clone(), C_0177623.this.f_5327018));
                }
            }
        );

        for (int i = 1; i < 5; i++) {
            this.m_8592294(i);
        }

        this.buttonsAdd(
            this.f_6493448 = new RealmsButton(
                8, this.m_6100620(0), C_5477698.m_8811248(13) - 5, 100, 20, getLocalizedString("mco.configure.world.buttons.switchminigame")
            ) {
                @Override
                public void onPress() {
                    C_9292018 c_9292018 = new C_9292018(C_0177623.this, RealmsServer.c.f_8018306);
                    c_9292018.m_3730688(RealmsScreen.getLocalizedString("mco.template.title.minigame"));
                    Realms.setScreen(c_9292018);
                }
            }
        );
        this.buttonsAdd(
            this.f_3145349 = new RealmsButton(
                5, this.m_6100620(0), C_5477698.m_8811248(13) - 5, 90, 20, getLocalizedString("mco.configure.world.buttons.options")
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(
                        new C_2802212(
                            C_0177623.this,
                            C_0177623.this.f_2919214.slots.get(C_0177623.this.f_2919214.activeSlot).clone(),
                            C_0177623.this.f_2919214.worldType,
                            C_0177623.this.f_2919214.activeSlot
                        )
                    );
                }
            }
        );
        this.buttonsAdd(
            this.f_9628093 = new RealmsButton(6, this.m_6100620(1), C_5477698.m_8811248(13) - 5, 90, 20, getLocalizedString("mco.configure.world.backup")) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_7188066(C_0177623.this, C_0177623.this.f_2919214.clone(), C_0177623.this.f_2919214.activeSlot));
                }
            }
        );
        this.buttonsAdd(
            this.f_4668074 = new RealmsButton(
                7, this.m_6100620(2), C_5477698.m_8811248(13) - 5, 90, 20, getLocalizedString("mco.configure.world.buttons.resetworld")
            ) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_8069826(C_0177623.this, C_0177623.this.f_2919214.clone(), C_0177623.this.m_9685545()));
                }
            }
        );
        this.buttonsAdd(new RealmsButton(0, this.f_6717415 - 80 + 8, C_5477698.m_8811248(13) - 5, 70, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                C_0177623.this.m_2516431();
            }
        });
        this.f_9628093.active(true);
        if (this.f_2919214 == null) {
            this.m_1119435();
            this.m_1443892();
            this.f_6504585.active(false);
            this.f_3125344.active(false);
            this.f_8914052.active(false);
        } else {
            this.m_4642279();
            if (this.m_1096192()) {
                this.m_1443892();
            } else {
                this.m_1119435();
            }
        }
    }

    private void m_8592294(int i) {
        int j = this.m_3301558(i);
        int k = C_5477698.m_8811248(5) + 5;
        int l = 100 + i;
        C_4993264 c_4993264 = new C_4993264(j, k, 80, 80, () -> this.f_2919214, string -> this.f_8020631 = string, l, i, this);
        this.getProxy().buttonsAdd(c_4993264);
    }

    private int m_6100620(int i) {
        return this.f_6448124 + i * 95;
    }

    private int m_4986896(int i, int j) {
        return this.width() / 2 - (j * 105 - 5) / 2 + i * 105;
    }

    @Override
    public void tick() {
        this.tickButtons();
        this.f_9697532++;
        this.f_5756724--;
        if (this.f_5756724 < 0) {
            this.f_5756724 = 0;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_8020631 = null;
        this.renderBackground();
        this.drawCenteredString(getLocalizedString("mco.configure.worlds.title"), this.width() / 2, C_5477698.m_8811248(4), 16777215);
        super.render(i, j, f);
        if (this.f_2919214 == null) {
            this.drawCenteredString(getLocalizedString("mco.configure.world.title"), this.width() / 2, 17, 16777215);
        } else {
            String string = this.f_2919214.getName();
            int k = this.fontWidth(string);
            int l = this.f_2919214.state == RealmsServer.b.f_0240671 ? 10526880 : 8388479;
            int m = this.fontWidth(getLocalizedString("mco.configure.world.title"));
            this.drawCenteredString(getLocalizedString("mco.configure.world.title"), this.width() / 2, 12, 16777215);
            this.drawCenteredString(string, this.width() / 2, 24, l);
            int n = Math.min(this.m_4986896(2, 3) + 80 - 11, this.width() / 2 + k / 2 + m / 2 + 10);
            this.m_9843738(n, 7, i, j);
            if (this.m_1096192()) {
                this.drawString(
                    getLocalizedString("mco.configure.current.minigame") + ": " + this.f_2919214.getMinigameName(),
                    this.f_6448124 + 80 + 20 + 10,
                    C_5477698.m_8811248(13),
                    16777215
                );
            }

            if (this.f_8020631 != null) {
                this.m_1130560(this.f_8020631, i, j);
            }
        }
    }

    private int m_3301558(int i) {
        return this.f_6448124 + (i - 1) * 98;
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.m_2516431();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_2516431() {
        if (this.f_2561824) {
            this.f_5327018.m_2246118();
        }

        Realms.setScreen(this.f_5327018);
    }

    private void m_3685868(final long l) {
        (new Thread() {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    C_0177623.this.f_2919214 = c_5868496.m_8395432(l);
                    C_0177623.this.m_4642279();
                    if (C_0177623.this.m_1096192()) {
                        C_0177623.this.m_5219442();
                    } else {
                        C_0177623.this.m_7275664();
                    }
                } catch (C_7267878 c_7267878) {
                    C_0177623.f_9581497.error("Couldn't get own world");
                    Realms.setScreen(new C_2567058(c_7267878.getMessage(), C_0177623.this.f_5327018));
                } catch (IOException iOException) {
                    C_0177623.f_9581497.error("Couldn't parse response getting own world");
                }
            }
        }).start();
    }

    private void m_4642279() {
        this.f_6504585.active(!this.f_2919214.expired);
        this.f_3125344.active(!this.f_2919214.expired);
        this.f_8914052.active(true);
        this.f_6493448.active(!this.f_2919214.expired);
        this.f_3145349.active(!this.f_2919214.expired);
        this.f_4668074.active(!this.f_2919214.expired);
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return super.mouseClicked(d, e, i);
    }

    private void m_3063662(RealmsServer realmsServer) {
        if (this.f_2919214.state == RealmsServer.b.f_1078129) {
            this.f_5327018.m_2946318(realmsServer, new C_0177623(this.f_5327018.m_6127474(), this.f_4179326));
        } else {
            this.m_6739000(true, new C_0177623(this.f_5327018.m_6127474(), this.f_4179326));
        }
    }

    @Override
    public void m_4340783(int i, @Nonnull C_4993264.C_7097918 c_7097918, boolean bl, boolean bl2) {
        switch (c_7097918) {
            case f_4920845:
                break;
            case f_6649399:
                this.m_3063662(this.f_2919214);
                break;
            case f_5479368:
                if (bl) {
                    this.m_0117443();
                } else if (bl2) {
                    this.m_2489028(i, this.f_2919214);
                } else {
                    this.m_8009201(i, this.f_2919214);
                }
                break;
            default:
                throw new IllegalStateException("Unknown action " + c_7097918);
        }
    }

    private void m_0117443() {
        C_9292018 c_9292018 = new C_9292018(this, RealmsServer.c.f_8018306);
        c_9292018.m_3730688(getLocalizedString("mco.template.title.minigame"));
        c_9292018.m_2867004(getLocalizedString("mco.minigame.world.info.line1") + "\\n" + getLocalizedString("mco.minigame.world.info.line2"));
        Realms.setScreen(c_9292018);
    }

    private void m_8009201(int i, RealmsServer realmsServer) {
        String string = getLocalizedString("mco.configure.world.slot.switch.question.line1");
        String string2 = getLocalizedString("mco.configure.world.slot.switch.question.line2");
        Realms.setScreen(new C_3837996((bl, j) -> {
            if (bl) {
                this.m_1742866(realmsServer.f_4106262, i);
            } else {
                Realms.setScreen(this);
            }
        }, C_3837996.C_5246861.f_4400093, string, string2, true, 9));
    }

    private void m_2489028(int i, RealmsServer realmsServer) {
        String string = getLocalizedString("mco.configure.world.slot.switch.question.line1");
        String string2 = getLocalizedString("mco.configure.world.slot.switch.question.line2");
        Realms.setScreen(
            new C_3837996(
                (bl, j) -> {
                    if (bl) {
                        C_8069826 c_8069826 = new C_8069826(
                            this,
                            realmsServer,
                            this.m_9685545(),
                            getLocalizedString("mco.configure.world.switch.slot"),
                            getLocalizedString("mco.configure.world.switch.slot.subtitle"),
                            10526880,
                            getLocalizedString("gui.cancel")
                        );
                        c_8069826.m_6652944(i);
                        c_8069826.m_2821903(getLocalizedString("mco.create.world.reset.title"));
                        Realms.setScreen(c_8069826);
                    } else {
                        Realms.setScreen(this);
                    }
                },
                C_3837996.C_5246861.f_4400093,
                string,
                string2,
                true,
                10
            )
        );
    }

    protected void m_1130560(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.fontWidth(string);
            if (k + m + 3 > this.f_6717415) {
                k = k - m - 20;
            }

            this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, k, l, 16777215);
        }
    }

    private void m_9843738(int i, int j, int k, int l) {
        if (this.f_2919214.expired) {
            this.m_6117900(i, j, k, l);
        } else if (this.f_2919214.state == RealmsServer.b.f_0240671) {
            this.m_3862006(i, j, k, l);
        } else if (this.f_2919214.state == RealmsServer.b.f_1078129) {
            if (this.f_2919214.daysLeft < 7) {
                this.m_1295970(i, j, k, l, this.f_2919214.daysLeft);
            } else {
                this.m_4749110(i, j, k, l);
            }
        }
    }

    private void m_6117900(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/expired_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_8020631 = getLocalizedString("mco.selectServer.expired");
        }
    }

    private void m_1295970(int i, int j, int k, int l, int m) {
        RealmsScreen.bind("realms:textures/gui/realms/expires_soon_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        if (this.f_9697532 % 20 < 10) {
            RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 20, 28);
        } else {
            RealmsScreen.blit(i, j, 10.0F, 0.0F, 10, 28, 20, 28);
        }

        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            if (m <= 0) {
                this.f_8020631 = getLocalizedString("mco.selectServer.expires.soon");
            } else if (m == 1) {
                this.f_8020631 = getLocalizedString("mco.selectServer.expires.day");
            } else {
                this.f_8020631 = getLocalizedString("mco.selectServer.expires.days", m);
            }
        }
    }

    private void m_4749110(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/on_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_8020631 = getLocalizedString("mco.selectServer.open");
        }
    }

    private void m_3862006(int i, int j, int k, int l) {
        RealmsScreen.bind("realms:textures/gui/realms/off_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, 0.0F, 10, 28, 10, 28);
        GlStateManager.popMatrix();
        if (k >= i && k <= i + 9 && l >= j && l <= j + 27) {
            this.f_8020631 = getLocalizedString("mco.selectServer.closed");
        }
    }

    private boolean m_1096192() {
        return this.f_2919214 != null && this.f_2919214.worldType.equals(RealmsServer.c.f_8018306);
    }

    private void m_1443892() {
        this.m_1192344(this.f_3145349);
        this.m_1192344(this.f_9628093);
        this.m_1192344(this.f_4668074);
    }

    private void m_1192344(RealmsButton realmsButton) {
        realmsButton.setVisible(false);
        this.removeButton(realmsButton);
    }

    private void m_7275664() {
        this.m_6971108(this.f_3145349);
        this.m_6971108(this.f_9628093);
        this.m_6971108(this.f_4668074);
    }

    private void m_6971108(RealmsButton realmsButton) {
        realmsButton.setVisible(true);
        this.buttonsAdd(realmsButton);
    }

    private void m_1119435() {
        this.m_1192344(this.f_6493448);
    }

    private void m_5219442() {
        this.m_6971108(this.f_6493448);
    }

    public void m_3631498(RealmsWorldOptions realmsWorldOptions) {
        RealmsWorldOptions realmsWorldOptions2 = this.f_2919214.slots.get(this.f_2919214.activeSlot);
        realmsWorldOptions.templateId = realmsWorldOptions2.templateId;
        realmsWorldOptions.templateImage = realmsWorldOptions2.templateImage;
        C_5868496 c_5868496 = C_5868496.m_9436733();

        try {
            c_5868496.m_3291026(this.f_2919214.f_4106262, this.f_2919214.activeSlot, realmsWorldOptions);
            this.f_2919214.slots.put(this.f_2919214.activeSlot, realmsWorldOptions);
        } catch (C_7267878 c_7267878) {
            f_9581497.error("Couldn't save slot settings");
            Realms.setScreen(new C_2567058(c_7267878, this));
            return;
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            f_9581497.error("Couldn't save slot settings");
        }

        Realms.setScreen(this);
    }

    public void m_4372961(String string, String string2) {
        String string3 = string2 != null && !string2.trim().isEmpty() ? string2 : null;
        C_5868496 c_5868496 = C_5868496.m_9436733();

        try {
            c_5868496.m_4702303(this.f_2919214.f_4106262, string, string3);
            this.f_2919214.setName(string);
            this.f_2919214.setDescription(string3);
        } catch (C_7267878 c_7267878) {
            f_9581497.error("Couldn't save settings");
            Realms.setScreen(new C_2567058(c_7267878, this));
            return;
        } catch (UnsupportedEncodingException unsupportedEncodingException) {
            f_9581497.error("Couldn't save settings");
        }

        Realms.setScreen(this);
    }

    public void m_6739000(boolean bl, RealmsScreen realmsScreen) {
        C_2995418.C_2897596 c_2897596 = new C_2995418.C_2897596(this.f_2919214, this, this.f_5327018, bl);
        C_9684604 c_9684604 = new C_9684604(realmsScreen, c_2897596);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    public void m_7083068(RealmsScreen realmsScreen) {
        C_2995418.C_1476684 c_1476684 = new C_2995418.C_1476684(this.f_2919214, this);
        C_9684604 c_9684604 = new C_9684604(realmsScreen, c_1476684);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    public void m_1248409() {
        this.f_2561824 = true;
    }

    void m_1720648(WorldTemplate worldTemplate) {
        if (worldTemplate != null) {
            if (WorldTemplate.a.f_2355898.equals(worldTemplate.type)) {
                this.m_2647368(worldTemplate);
            }
        }
    }

    private void m_1742866(long l, int i) {
        C_0177623 c_0177623 = this.m_9685545();
        C_2995418.C_4949514 c_4949514 = new C_2995418.C_4949514(l, i, (bl, ix) -> Realms.setScreen(c_0177623), 11);
        C_9684604 c_9684604 = new C_9684604(this.f_5327018, c_4949514);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    private void m_2647368(WorldTemplate worldTemplate) {
        C_2995418.C_3288819 c_3288819 = new C_2995418.C_3288819(this.f_2919214.f_4106262, worldTemplate, this.m_9685545());
        C_9684604 c_9684604 = new C_9684604(this.f_5327018, c_3288819);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    public C_0177623 m_9685545() {
        return new C_0177623(this.f_5327018, this.f_4179326);
    }
}

