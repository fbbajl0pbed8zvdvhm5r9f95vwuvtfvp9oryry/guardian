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
public class C_16357732 extends RealmsScreen {
    private static final Logger f_28604811 = LogManager.getLogger();
    private final RealmsScreen f_04704368;
    private final C_09149518 f_30655793;
    private RealmsServer f_95734122;
    private final long f_08028892;
    private String f_63554905 = m_05352511("mco.brokenworld.title");
    private final String f_66632412 = m_05352511("mco.brokenworld.message.line1") + "\\n" + m_05352511("mco.brokenworld.message.line2");
    private int f_31331336;
    private int f_92066049;
    private final int f_66152808 = 80;
    private final int f_08287720 = 5;
    private static final List<Integer> f_97202628 = Arrays.asList(1, 2, 3);
    private static final List<Integer> f_21465690 = Arrays.asList(4, 5, 6);
    private static final List<Integer> f_45581083 = Arrays.asList(7, 8, 9);
    private static final List<Integer> f_92833370 = Arrays.asList(10, 11, 12);
    private final List<Integer> f_48466981 = new ArrayList<>();
    private int f_31023596;

    public C_16357732(RealmsScreen realmsScreen, C_09149518 c_09149518, long l) {
        this.f_04704368 = realmsScreen;
        this.f_30655793 = c_09149518;
        this.f_08028892 = l;
    }

    public void m_01033431(String string) {
        this.f_63554905 = string;
    }

    @Override
    public void init() {
        this.f_31331336 = this.getWidth() / 2 - 150;
        this.f_92066049 = this.getWidth() / 2 + 190;
        this.addButton(new RealmsButton(0, this.f_92066049 - 80 + 8, C_98027579.m_11231687(13) - 5, 70, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                C_16357732.this.m_05068531();
            }
        });
        if (this.f_95734122 == null) {
            this.m_05462684(this.f_08028892);
        } else {
            this.m_23871665();
        }

        this.m_32307124(true);
    }

    public void m_23871665() {
        for (Entry<Integer, RealmsWorldOptions> entry : this.f_95734122.f_79242154.entrySet()) {
            RealmsWorldOptions realmsWorldOptions = entry.getValue();
            boolean bl = entry.getKey() != this.f_95734122.f_08327869 || this.f_95734122.f_06215524.equals(RealmsServer.C_50513764.MINIGAME);
            RealmsButton realmsButton;
            if (bl) {
                realmsButton = new C_16357732.C_95139302(
                    f_97202628.get(entry.getKey() - 1), this.m_98240418(entry.getKey()), m_05352511("mco.brokenworld.play")
                );
            } else {
                realmsButton = new C_16357732.C_26894785(
                    f_45581083.get(entry.getKey() - 1), this.m_98240418(entry.getKey()), m_05352511("mco.brokenworld.download")
                );
            }

            if (this.f_48466981.contains(entry.getKey())) {
                realmsButton.m_77707615(false);
                realmsButton.m_81866445(m_05352511("mco.brokenworld.downloaded"));
            }

            this.addButton(realmsButton);
            this.addButton(
                new RealmsButton(
                    f_21465690.get(entry.getKey() - 1), this.m_98240418(entry.getKey()), C_98027579.m_11231687(10), 80, 20, m_05352511("mco.brokenworld.reset")
                ) {
                    @Override
                    public void mouseClicked() {
                        int i = C_16357732.f_21465690.indexOf(this.m_62117189()) + 1;
                        C_68188649 c_68188649 = new C_68188649(C_16357732.this, C_16357732.this.f_95734122, C_16357732.this);
                        if (i != C_16357732.this.f_95734122.f_08327869 || C_16357732.this.f_95734122.f_06215524.equals(RealmsServer.C_50513764.MINIGAME)) {
                            c_68188649.m_08131379(i);
                        }

                        c_68188649.m_05333031(14);
                        Realms.setScreen(c_68188649);
                    }
                }
            );
        }
    }

    @Override
    public void m_39245299() {
        this.f_31023596++;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.drawCenteredString(this.f_63554905, this.getWidth() / 2, 17, 16777215);
        String[] strings = this.f_66632412.split("\\\\n");

        for (int k = 0; k < strings.length; k++) {
            this.drawCenteredString(strings[k], this.getWidth() / 2, C_98027579.m_11231687(-1) + 3 + k * 12, 10526880);
        }

        if (this.f_95734122 != null) {
            for (Entry<Integer, RealmsWorldOptions> entry : this.f_95734122.f_79242154.entrySet()) {
                if (entry.getValue().f_51859826 != null && entry.getValue().f_13369411 != -1L) {
                    this.m_68871693(
                        this.m_98240418(entry.getKey()),
                        C_98027579.m_11231687(1) + 5,
                        i,
                        j,
                        this.f_95734122.f_08327869 == entry.getKey() && !this.m_99920600(),
                        entry.getValue().m_87784982(entry.getKey()),
                        entry.getKey(),
                        entry.getValue().f_13369411,
                        entry.getValue().f_51859826,
                        entry.getValue().f_35634139
                    );
                } else {
                    this.m_68871693(
                        this.m_98240418(entry.getKey()),
                        C_98027579.m_11231687(1) + 5,
                        i,
                        j,
                        this.f_95734122.f_08327869 == entry.getKey() && !this.m_99920600(),
                        entry.getValue().m_87784982(entry.getKey()),
                        entry.getKey(),
                        -1L,
                        null,
                        entry.getValue().f_35634139
                    );
                }
            }
        }
    }

    private int m_98240418(int i) {
        return this.f_31331336 + (i - 1) * 110;
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.m_05068531();
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_05068531() {
        Realms.setScreen(this.f_04704368);
    }

    private void m_05462684(final long l) {
        (new Thread() {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    C_16357732.this.f_95734122 = c_57614091.m_80564572(l);
                    C_16357732.this.m_23871665();
                } catch (C_83700169 c_83700169) {
                    C_16357732.f_28604811.error("Couldn't get own world");
                    Realms.setScreen(new C_16896441(c_83700169.getMessage(), C_16357732.this.f_04704368));
                } catch (IOException iOException) {
                    C_16357732.f_28604811.error("Couldn't parse response getting own world");
                }
            }
        }).start();
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (!bl) {
            Realms.setScreen(this);
        } else {
            if (i != 13 && i != 14) {
                if (f_45581083.contains(i)) {
                    this.m_20202333(f_45581083.indexOf(i) + 1);
                } else if (f_92833370.contains(i)) {
                    this.f_48466981.add(f_92833370.indexOf(i) + 1);
                    this.m_75989416();
                    this.m_23871665();
                }
            } else {
                (new Thread() {
                        @Override
                        public void run() {
                            C_57614091 c_57614091 = C_57614091.m_16096503();
                            if (C_16357732.this.f_95734122.f_79840634.equals(RealmsServer.C_72251616.CLOSED)) {
                                C_04226737.C_52360999 c_52360999 = new C_04226737.C_52360999(
                                    C_16357732.this.f_95734122, C_16357732.this, C_16357732.this.f_04704368, true
                                );
                                C_27571446 c_27571446 = new C_27571446(C_16357732.this, c_52360999);
                                c_27571446.m_62318470();
                                Realms.setScreen(c_27571446);
                            } else {
                                try {
                                    C_16357732.this.f_30655793.m_77815676().m_65231339(c_57614091.m_80564572(C_16357732.this.f_08028892), C_16357732.this);
                                } catch (C_83700169 c_83700169) {
                                    C_16357732.f_28604811.error("Couldn't get own world");
                                    Realms.setScreen(C_16357732.this.f_04704368);
                                } catch (IOException iOException) {
                                    C_16357732.f_28604811.error("Couldn't parse response getting own world");
                                    Realms.setScreen(C_16357732.this.f_04704368);
                                }
                            }
                        }
                    })
                    .start();
            }
        }
    }

    private void m_20202333(int i) {
        C_57614091 c_57614091 = C_57614091.m_16096503();

        try {
            WorldDownload worldDownload = c_57614091.m_82583010(this.f_95734122.f_78917313, i);
            C_66271541 c_66271541 = new C_66271541(
                this, worldDownload, this.f_95734122.f_35696117 + " (" + this.f_95734122.f_79242154.get(i).m_87784982(i) + ")"
            );
            c_66271541.m_94441636(f_92833370.get(i - 1));
            Realms.setScreen(c_66271541);
        } catch (C_83700169 c_83700169) {
            f_28604811.error("Couldn't download world data");
            Realms.setScreen(new C_16896441(c_83700169, this));
        }
    }

    private boolean m_99920600() {
        return this.f_95734122 != null && this.f_95734122.f_06215524.equals(RealmsServer.C_50513764.MINIGAME);
    }

    private void m_68871693(int i, int j, int k, int l, boolean bl, String string, int m, long n, String string2, boolean bl2) {
        if (bl2) {
            m_25897787("realms:textures/gui/realms/empty_frame.png");
        } else if (string2 != null && n != -1L) {
            C_92564577.m_29223869(String.valueOf(n), string2);
        } else if (m == 1) {
            m_25897787("textures/gui/title/background/panorama_0.png");
        } else if (m == 2) {
            m_25897787("textures/gui/title/background/panorama_2.png");
        } else if (m == 3) {
            m_25897787("textures/gui/title/background/panorama_3.png");
        } else {
            C_92564577.m_29223869(String.valueOf(this.f_95734122.f_15939296), this.f_95734122.f_31718061);
        }

        if (!bl) {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        } else if (bl) {
            float f = 0.9F + 0.1F * RealmsMth.m_97628228(this.f_31023596 * 0.2F);
            GlStateManager.color(f, f, f, 1.0F);
        }

        RealmsScreen.m_83808953(i + 3, j + 3, 0.0F, 0.0F, 74, 74, 74, 74);
        m_25897787("realms:textures/gui/realms/slot_frame.png");
        if (bl) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            GlStateManager.color(0.56F, 0.56F, 0.56F, 1.0F);
        }

        RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 80, 80, 80, 80);
        this.drawCenteredString(string, i + 40, j + 66, 16777215);
    }

    private void m_83760895(int i) {
        C_04226737.C_35280324 c_35280324 = new C_04226737.C_35280324(this.f_95734122.f_78917313, i, this, 13);
        C_27571446 c_27571446 = new C_27571446(this.f_04704368, c_35280324);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    @Environment(EnvType.CLIENT)
    class C_26894785 extends RealmsButton {
        public C_26894785(int i, int j, String string) {
            super(i, j, C_98027579.m_11231687(8), 80, 20, string);
        }

        @Override
        public void mouseClicked() {
            String string = RealmsScreen.m_05352511("mco.configure.world.restore.download.question.line1");
            String string2 = RealmsScreen.m_05352511("mco.configure.world.restore.download.question.line2");
            Realms.setScreen(new C_45790653(C_16357732.this, C_45790653.C_57785477.INFO, string, string2, true, this.m_62117189()));
        }
    }

    @Environment(EnvType.CLIENT)
    class C_95139302 extends RealmsButton {
        public C_95139302(int i, int j, String string) {
            super(i, j, C_98027579.m_11231687(8), 80, 20, string);
        }

        @Override
        public void mouseClicked() {
            int i = C_16357732.f_97202628.indexOf(this.m_62117189()) + 1;
            if (C_16357732.this.f_95734122.f_79242154.get(i).f_35634139) {
                C_68188649 c_68188649 = new C_68188649(
                    C_16357732.this,
                    C_16357732.this.f_95734122,
                    C_16357732.this,
                    RealmsScreen.m_05352511("mco.configure.world.switch.slot"),
                    RealmsScreen.m_05352511("mco.configure.world.switch.slot.subtitle"),
                    10526880,
                    RealmsScreen.m_05352511("gui.cancel")
                );
                c_68188649.m_08131379(i);
                c_68188649.m_01911347(RealmsScreen.m_05352511("mco.create.world.reset.title"));
                c_68188649.m_05333031(14);
                Realms.setScreen(c_68188649);
            } else {
                C_16357732.this.m_83760895(i);
            }
        }
    }
}

