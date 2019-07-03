package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import com.mojang.realmsclient.dto.WorldDownload;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsMth;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_9597133 extends RealmsScreen {
    private static final Logger f_6143496 = LogManager.getLogger();
    private final RealmsScreen f_1224870;
    private final C_6161043 f_2638341;
    private RealmsServer f_7110087;
    private final long f_2708463;
    private String f_3593335 = getLocalizedString("mco.brokenworld.title");
    private final String f_4911872 = getLocalizedString("mco.brokenworld.message.line1") + "\\n" + getLocalizedString("mco.brokenworld.message.line2");
    private int f_9010741;
    private int f_9629466;
    private final int f_4988031 = 80;
    private final int f_9041084 = 5;
    private static final List<Integer> f_2700627 = Arrays.asList(1, 2, 3);
    private static final List<Integer> f_5236016 = Arrays.asList(4, 5, 6);
    private static final List<Integer> f_3812578 = Arrays.asList(7, 8, 9);
    private static final List<Integer> f_9021463 = Arrays.asList(10, 11, 12);
    private final List<Integer> f_4451298 = new ArrayList<>();
    private int f_8428771;

    public C_9597133(RealmsScreen realmsScreen, C_6161043 c_6161043, long l) {
        this.f_1224870 = realmsScreen;
        this.f_2638341 = c_6161043;
        this.f_2708463 = l;
    }

    public void m_4162671(String string) {
        this.f_3593335 = string;
    }

    @Override
    public void init() {
        this.f_9010741 = this.width() / 2 - 150;
        this.f_9629466 = this.width() / 2 + 190;
        this.buttonsAdd(new RealmsButton(0, this.f_9629466 - 80 + 8, C_5477698.m_8811248(13) - 5, 70, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                C_9597133.this.m_4469188();
            }
        });
        if (this.f_7110087 == null) {
            this.m_1429791(this.f_2708463);
        } else {
            this.m_3034103();
        }

        this.setKeyboardHandlerSendRepeatsToGui(true);
    }

    public void m_3034103() {
        for (Entry<Integer, RealmsWorldOptions> entry : this.f_7110087.slots.entrySet()) {
            RealmsWorldOptions realmsWorldOptions = entry.getValue();
            boolean bl = entry.getKey() != this.f_7110087.activeSlot || this.f_7110087.worldType.equals(RealmsServer.c.f_8018306);
            RealmsButton realmsButton;
            if (bl) {
                realmsButton = new C_9597133.C_6388317(
                    f_2700627.get(entry.getKey() - 1), this.m_0861047(entry.getKey()), getLocalizedString("mco.brokenworld.play")
                );
            } else {
                realmsButton = new C_9597133.C_3401381(
                    f_3812578.get(entry.getKey() - 1), this.m_0861047(entry.getKey()), getLocalizedString("mco.brokenworld.download")
                );
            }

            if (this.f_4451298.contains(entry.getKey())) {
                realmsButton.active(false);
                realmsButton.setMessage(getLocalizedString("mco.brokenworld.downloaded"));
            }

            this.buttonsAdd(realmsButton);
            this.buttonsAdd(
                new RealmsButton(
                    f_5236016.get(entry.getKey() - 1),
                    this.m_0861047(entry.getKey()),
                    C_5477698.m_8811248(10),
                    80,
                    20,
                    getLocalizedString("mco.brokenworld.reset")
                ) {
                    @Override
                    public void onPress() {
                        int i = C_9597133.f_5236016.indexOf(this.m_0992267()) + 1;
                        C_8069826 c_8069826 = new C_8069826(C_9597133.this, C_9597133.this.f_7110087, C_9597133.this);
                        if (i != C_9597133.this.f_7110087.activeSlot || C_9597133.this.f_7110087.worldType.equals(RealmsServer.c.f_8018306)) {
                            c_8069826.m_6652944(i);
                        }

                        c_8069826.m_3692121(14);
                        Realms.setScreen(c_8069826);
                    }
                }
            );
        }
    }

    @Override
    public void tick() {
        this.f_8428771++;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.drawCenteredString(this.f_3593335, this.width() / 2, 17, 16777215);
        String[] strings = this.f_4911872.split("\\\\n");

        for (int k = 0; k < strings.length; k++) {
            this.drawCenteredString(strings[k], this.width() / 2, C_5477698.m_8811248(-1) + 3 + k * 12, 10526880);
        }

        if (this.f_7110087 != null) {
            for (Entry<Integer, RealmsWorldOptions> entry : this.f_7110087.slots.entrySet()) {
                if (entry.getValue().templateImage != null && entry.getValue().templateId != -1L) {
                    this.m_0180362(
                        this.m_0861047(entry.getKey()),
                        C_5477698.m_8811248(1) + 5,
                        i,
                        j,
                        this.f_7110087.activeSlot == entry.getKey() && !this.m_5940611(),
                        entry.getValue().getSlotName(entry.getKey()),
                        entry.getKey(),
                        entry.getValue().templateId,
                        entry.getValue().templateImage,
                        entry.getValue().empty
                    );
                } else {
                    this.m_0180362(
                        this.m_0861047(entry.getKey()),
                        C_5477698.m_8811248(1) + 5,
                        i,
                        j,
                        this.f_7110087.activeSlot == entry.getKey() && !this.m_5940611(),
                        entry.getValue().getSlotName(entry.getKey()),
                        entry.getKey(),
                        -1L,
                        null,
                        entry.getValue().empty
                    );
                }
            }
        }
    }

    private int m_0861047(int i) {
        return this.f_9010741 + (i - 1) * 110;
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.m_4469188();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_4469188() {
        Realms.setScreen(this.f_1224870);
    }

    private void m_1429791(final long l) {
        (new Thread() {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    C_9597133.this.f_7110087 = c_5868496.m_8395432(l);
                    C_9597133.this.m_3034103();
                } catch (C_7267878 c_7267878) {
                    C_9597133.f_6143496.error("Couldn't get own world");
                    Realms.setScreen(new C_2567058(c_7267878.getMessage(), C_9597133.this.f_1224870));
                } catch (IOException iOException) {
                    C_9597133.f_6143496.error("Couldn't parse response getting own world");
                }
            }
        }).start();
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (!bl) {
            Realms.setScreen(this);
        } else {
            if (i != 13 && i != 14) {
                if (f_3812578.contains(i)) {
                    this.m_8197642(f_3812578.indexOf(i) + 1);
                } else if (f_9021463.contains(i)) {
                    this.f_4451298.add(f_9021463.indexOf(i) + 1);
                    this.childrenClear();
                    this.m_3034103();
                }
            } else {
                (new Thread() {
                    @Override
                    public void run() {
                        C_5868496 c_5868496 = C_5868496.m_9436733();
                        if (C_9597133.this.f_7110087.state.equals(RealmsServer.b.f_0240671)) {
                            C_2995418.C_2897596 c_2897596 = new C_2995418.C_2897596(C_9597133.this.f_7110087, C_9597133.this, C_9597133.this.f_1224870, true);
                            C_9684604 c_9684604 = new C_9684604(C_9597133.this, c_2897596);
                            c_9684604.m_6217948();
                            Realms.setScreen(c_9684604);
                        } else {
                            try {
                                C_9597133.this.f_2638341.m_6127474().m_2946318(c_5868496.m_8395432(C_9597133.this.f_2708463), C_9597133.this);
                            } catch (C_7267878 c_7267878) {
                                C_9597133.f_6143496.error("Couldn't get own world");
                                Realms.setScreen(C_9597133.this.f_1224870);
                            } catch (IOException iOException) {
                                C_9597133.f_6143496.error("Couldn't parse response getting own world");
                                Realms.setScreen(C_9597133.this.f_1224870);
                            }
                        }
                    }
                }).start();
            }
        }
    }

    private void m_8197642(int i) {
        C_5868496 c_5868496 = C_5868496.m_9436733();

        try {
            WorldDownload worldDownload = c_5868496.m_6795326(this.f_7110087.f_4106262, i);
            C_3090157 c_3090157 = new C_3090157(this, worldDownload, this.f_7110087.name + " (" + this.f_7110087.slots.get(i).getSlotName(i) + ")");
            c_3090157.m_9310548(f_9021463.get(i - 1));
            Realms.setScreen(c_3090157);
        } catch (C_7267878 c_7267878) {
            f_6143496.error("Couldn't download world data");
            Realms.setScreen(new C_2567058(c_7267878, this));
        }
    }

    private boolean m_5940611() {
        return this.f_7110087 != null && this.f_7110087.worldType.equals(RealmsServer.c.f_8018306);
    }

    private void m_0180362(int i, int j, int k, int l, boolean bl, String string, int m, long n, String string2, boolean bl2) {
        if (bl2) {
            bind("realms:textures/gui/realms/empty_frame.png");
        } else if (string2 != null && n != -1L) {
            C_0637276.m_1570859(String.valueOf(n), string2);
        } else if (m == 1) {
            bind("textures/gui/title/background/panorama_0.png");
        } else if (m == 2) {
            bind("textures/gui/title/background/panorama_2.png");
        } else if (m == 3) {
            bind("textures/gui/title/background/panorama_3.png");
        } else {
            C_0637276.m_1570859(String.valueOf(this.f_7110087.minigameId), this.f_7110087.minigameImage);
        }

        if (!bl) {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        } else if (bl) {
            float f = 0.9F + 0.1F * RealmsMth.cos(this.f_8428771 * 0.2F);
            GlStateManager.color4f(f, f, f, 1.0F);
        }

        RealmsScreen.blit(i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        bind("realms:textures/gui/realms/slot_frame.png");
        if (bl) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            GlStateManager.color4f(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.blit(i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        this.drawCenteredString(string, i + 40, j + 66, 16777215);
    }

    private void m_6872239(int i) {
        C_2995418.C_4949514 c_4949514 = new C_2995418.C_4949514(this.f_7110087.f_4106262, i, this, 13);
        C_9684604 c_9684604 = new C_9684604(this.f_1224870, c_4949514);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    @Environment(EnvType.CLIENT)
    class C_3401381 extends RealmsButton {
        public C_3401381(int i, int j, String string) {
            super(i, j, C_5477698.m_8811248(8), 80, 20, string);
        }

        @Override
        public void onPress() {
            String string = RealmsScreen.getLocalizedString("mco.configure.world.restore.download.question.line1");
            String string2 = RealmsScreen.getLocalizedString("mco.configure.world.restore.download.question.line2");
            Realms.setScreen(new C_3837996(C_9597133.this, C_3837996.C_5246861.f_4400093, string, string2, true, this.m_0992267()));
        }
    }

    @Environment(EnvType.CLIENT)
    class C_6388317 extends RealmsButton {
        public C_6388317(int i, int j, String string) {
            super(i, j, C_5477698.m_8811248(8), 80, 20, string);
        }

        @Override
        public void onPress() {
            int i = C_9597133.f_2700627.indexOf(this.m_0992267()) + 1;
            if (C_9597133.this.f_7110087.slots.get(i).empty) {
                C_8069826 c_8069826 = new C_8069826(
                    C_9597133.this,
                    C_9597133.this.f_7110087,
                    C_9597133.this,
                    RealmsScreen.getLocalizedString("mco.configure.world.switch.slot"),
                    RealmsScreen.getLocalizedString("mco.configure.world.switch.slot.subtitle"),
                    10526880,
                    RealmsScreen.getLocalizedString("gui.cancel")
                );
                c_8069826.m_6652944(i);
                c_8069826.m_2821903(RealmsScreen.getLocalizedString("mco.create.world.reset.title"));
                c_8069826.m_3692121(14);
                Realms.setScreen(c_8069826);
            } else {
                C_9597133.this.m_6872239(i);
            }
        }
    }
}

