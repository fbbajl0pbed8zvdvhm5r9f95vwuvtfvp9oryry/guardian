package net.minecraft.unmapped;

import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsWorldOptions;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsEditBox;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.RealmsSliderButton;

@Environment(EnvType.CLIENT)
public class C_2802212 extends RealmsScreen {
    private RealmsEditBox f_0540074;
    protected final C_0177623 f_7150792;
    private int f_0626167;
    private int f_9216772;
    private int f_3852049;
    private final RealmsWorldOptions f_9694332;
    private final RealmsServer.c f_5591881;
    private final int f_2000834;
    private int f_9040195;
    private int f_5832931;
    private Boolean f_7090044;
    private Boolean f_1994578;
    private Boolean f_0475430;
    private Boolean f_4817045;
    private Integer f_2851351;
    private Boolean f_2505628;
    private Boolean f_7901878;
    private RealmsButton f_2691260;
    private RealmsButton f_7329200;
    private RealmsButton f_6339340;
    private RealmsButton f_0676986;
    private RealmsSliderButton f_4330430;
    private RealmsButton f_0647147;
    private RealmsButton f_7033054;
    String[] f_1734456;
    String[] f_8411457;
    String[][] f_3823588;
    private RealmsLabel f_3445367;
    private RealmsLabel f_8099512 = null;

    public C_2802212(C_0177623 c_0177623, RealmsWorldOptions realmsWorldOptions, RealmsServer.c enum_, int i) {
        this.f_7150792 = c_0177623;
        this.f_9694332 = realmsWorldOptions;
        this.f_5591881 = enum_;
        this.f_2000834 = i;
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public void tick() {
        this.f_0540074.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_7150792);
                return true;
            default:
                return super.keyPressed(i, j, k);
        }
    }

    @Override
    public void init() {
        this.f_9216772 = 170;
        this.f_0626167 = this.width() / 2 - this.f_9216772 * 2 / 2;
        this.f_3852049 = this.width() / 2 + 10;
        this.m_1057781();
        this.f_9040195 = this.f_9694332.difficulty;
        this.f_5832931 = this.f_9694332.gameMode;
        if (this.f_5591881.equals(RealmsServer.c.f_2456746)) {
            this.f_7090044 = this.f_9694332.pvp;
            this.f_2851351 = this.f_9694332.spawnProtection;
            this.f_7901878 = this.f_9694332.forceGameMode;
            this.f_0475430 = this.f_9694332.spawnAnimals;
            this.f_4817045 = this.f_9694332.spawnMonsters;
            this.f_1994578 = this.f_9694332.spawnNPCs;
            this.f_2505628 = this.f_9694332.commandBlocks;
        } else {
            String string;
            if (this.f_5591881.equals(RealmsServer.c.f_5237250)) {
                string = getLocalizedString("mco.configure.world.edit.subscreen.adventuremap");
            } else if (this.f_5591881.equals(RealmsServer.c.f_1493424)) {
                string = getLocalizedString("mco.configure.world.edit.subscreen.inspiration");
            } else {
                string = getLocalizedString("mco.configure.world.edit.subscreen.experience");
            }

            this.f_8099512 = new RealmsLabel(string, this.width() / 2, 26, 16711680);
            this.f_7090044 = true;
            this.f_2851351 = 0;
            this.f_7901878 = false;
            this.f_0475430 = true;
            this.f_4817045 = true;
            this.f_1994578 = true;
            this.f_2505628 = true;
        }

        this.f_0540074 = this.newEditBox(
            11, this.f_0626167 + 2, C_5477698.m_8811248(1), this.f_9216772 - 4, 20, getLocalizedString("mco.configure.world.edit.slot.name")
        );
        this.f_0540074.setMaxLength(10);
        this.f_0540074.setValue(this.f_9694332.getSlotName(this.f_2000834));
        this.focusOn(this.f_0540074);
        this.buttonsAdd(this.f_2691260 = new RealmsButton(4, this.f_3852049, C_5477698.m_8811248(1), this.f_9216772, 20, this.m_7590083()) {
            @Override
            public void onPress() {
                C_2802212.this.f_7090044 = !C_2802212.this.f_7090044;
                this.setMessage(C_2802212.this.m_7590083());
            }
        });
        this.buttonsAdd(new RealmsButton(3, this.f_0626167, C_5477698.m_8811248(3), this.f_9216772, 20, this.m_4323053()) {
            @Override
            public void onPress() {
                C_2802212.this.f_5832931 = (C_2802212.this.f_5832931 + 1) % C_2802212.this.f_8411457.length;
                this.setMessage(C_2802212.this.m_4323053());
            }
        });
        this.buttonsAdd(this.f_7329200 = new RealmsButton(5, this.f_3852049, C_5477698.m_8811248(3), this.f_9216772, 20, this.m_5199061()) {
            @Override
            public void onPress() {
                C_2802212.this.f_0475430 = !C_2802212.this.f_0475430;
                this.setMessage(C_2802212.this.m_5199061());
            }
        });
        this.buttonsAdd(new RealmsButton(2, this.f_0626167, C_5477698.m_8811248(5), this.f_9216772, 20, this.m_2727831()) {
            @Override
            public void onPress() {
                C_2802212.this.f_9040195 = (C_2802212.this.f_9040195 + 1) % C_2802212.this.f_1734456.length;
                this.setMessage(C_2802212.this.m_2727831());
                if (C_2802212.this.f_5591881.equals(RealmsServer.c.f_2456746)) {
                    C_2802212.this.f_6339340.active(C_2802212.this.f_9040195 != 0);
                    C_2802212.this.f_6339340.setMessage(C_2802212.this.m_2949713());
                }
            }
        });
        this.buttonsAdd(this.f_6339340 = new RealmsButton(6, this.f_3852049, C_5477698.m_8811248(5), this.f_9216772, 20, this.m_2949713()) {
            @Override
            public void onPress() {
                C_2802212.this.f_4817045 = !C_2802212.this.f_4817045;
                this.setMessage(C_2802212.this.m_2949713());
            }
        });
        this.buttonsAdd(this.f_4330430 = new C_2802212.C_0122072(8, this.f_0626167, C_5477698.m_8811248(7), this.f_9216772, this.f_2851351, 0.0F, 16.0F));
        this.buttonsAdd(this.f_0676986 = new RealmsButton(7, this.f_3852049, C_5477698.m_8811248(7), this.f_9216772, 20, this.m_5974627()) {
            @Override
            public void onPress() {
                C_2802212.this.f_1994578 = !C_2802212.this.f_1994578;
                this.setMessage(C_2802212.this.m_5974627());
            }
        });
        this.buttonsAdd(this.f_7033054 = new RealmsButton(10, this.f_0626167, C_5477698.m_8811248(9), this.f_9216772, 20, this.m_8777564()) {
            @Override
            public void onPress() {
                C_2802212.this.f_7901878 = !C_2802212.this.f_7901878;
                this.setMessage(C_2802212.this.m_8777564());
            }
        });
        this.buttonsAdd(this.f_0647147 = new RealmsButton(9, this.f_3852049, C_5477698.m_8811248(9), this.f_9216772, 20, this.m_1701775()) {
            @Override
            public void onPress() {
                C_2802212.this.f_2505628 = !C_2802212.this.f_2505628;
                this.setMessage(C_2802212.this.m_1701775());
            }
        });
        if (!this.f_5591881.equals(RealmsServer.c.f_2456746)) {
            this.f_2691260.active(false);
            this.f_7329200.active(false);
            this.f_0676986.active(false);
            this.f_6339340.active(false);
            this.f_4330430.active(false);
            this.f_0647147.active(false);
            this.f_4330430.active(false);
            this.f_7033054.active(false);
        }

        if (this.f_9040195 == 0) {
            this.f_6339340.active(false);
        }

        this.buttonsAdd(
            new RealmsButton(1, this.f_0626167, C_5477698.m_8811248(13), this.f_9216772, 20, getLocalizedString("mco.configure.world.buttons.done")) {
                @Override
                public void onPress() {
                    C_2802212.this.m_6193288();
                }
            }
        );
        this.buttonsAdd(new RealmsButton(0, this.f_3852049, C_5477698.m_8811248(13), this.f_9216772, 20, getLocalizedString("gui.cancel")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_2802212.this.f_7150792);
            }
        });
        this.addWidget(this.f_0540074);
        this.addWidget(this.f_3445367 = new RealmsLabel(getLocalizedString("mco.configure.world.buttons.options"), this.width() / 2, 17, 16777215));
        if (this.f_8099512 != null) {
            this.addWidget(this.f_8099512);
        }

        this.narrateLabels();
    }

    private void m_1057781() {
        this.f_1734456 = new String[]{
            getLocalizedString("options.difficulty.peaceful"),
            getLocalizedString("options.difficulty.easy"),
            getLocalizedString("options.difficulty.normal"),
            getLocalizedString("options.difficulty.hard")
        };
        this.f_8411457 = new String[]{
            getLocalizedString("selectWorld.gameMode.survival"),
            getLocalizedString("selectWorld.gameMode.creative"),
            getLocalizedString("selectWorld.gameMode.adventure")
        };
        this.f_3823588 = new String[][]{
            {getLocalizedString("selectWorld.gameMode.survival.line1"), getLocalizedString("selectWorld.gameMode.survival.line2")},
            {getLocalizedString("selectWorld.gameMode.creative.line1"), getLocalizedString("selectWorld.gameMode.creative.line2")},
            {getLocalizedString("selectWorld.gameMode.adventure.line1"), getLocalizedString("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String m_2727831() {
        String string = getLocalizedString("options.difficulty");
        return string + ": " + this.f_1734456[this.f_9040195];
    }

    private String m_4323053() {
        String string = getLocalizedString("selectWorld.gameMode");
        return string + ": " + this.f_8411457[this.f_5832931];
    }

    private String m_7590083() {
        return getLocalizedString("mco.configure.world.pvp") + ": " + getLocalizedString(this.f_7090044 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_5199061() {
        return getLocalizedString("mco.configure.world.spawnAnimals")
            + ": "
            + getLocalizedString(this.f_0475430 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_2949713() {
        return this.f_9040195 == 0
            ? getLocalizedString("mco.configure.world.spawnMonsters") + ": " + getLocalizedString("mco.configure.world.off")
            : getLocalizedString("mco.configure.world.spawnMonsters")
                + ": "
                + getLocalizedString(this.f_4817045 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_5974627() {
        return getLocalizedString("mco.configure.world.spawnNPCs")
            + ": "
            + getLocalizedString(this.f_1994578 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_1701775() {
        return getLocalizedString("mco.configure.world.commandBlocks")
            + ": "
            + getLocalizedString(this.f_2505628 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_8777564() {
        return getLocalizedString("mco.configure.world.forceGameMode")
            + ": "
            + getLocalizedString(this.f_7901878 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = getLocalizedString("mco.configure.world.edit.slot.name");
        this.drawString(string, this.f_0626167 + this.f_9216772 / 2 - this.fontWidth(string) / 2, C_5477698.m_8811248(0) - 5, 16777215);
        this.f_3445367.render(this);
        if (this.f_8099512 != null) {
            this.f_8099512.render(this);
        }

        this.f_0540074.render(i, j, f);
        super.render(i, j, f);
    }

    private String m_2715995() {
        return this.f_0540074.getValue().equals(this.f_9694332.getDefaultSlotName(this.f_2000834)) ? "" : this.f_0540074.getValue();
    }

    private void m_6193288() {
        if (!this.f_5591881.equals(RealmsServer.c.f_5237250)
            && !this.f_5591881.equals(RealmsServer.c.f_6226539)
            && !this.f_5591881.equals(RealmsServer.c.f_1493424)) {
            this.f_7150792
                .m_3631498(
                    new RealmsWorldOptions(
                        this.f_7090044,
                        this.f_0475430,
                        this.f_4817045,
                        this.f_1994578,
                        this.f_2851351,
                        this.f_2505628,
                        this.f_9040195,
                        this.f_5832931,
                        this.f_7901878,
                        this.m_2715995()
                    )
                );
        } else {
            this.f_7150792
                .m_3631498(
                    new RealmsWorldOptions(
                        this.f_9694332.pvp,
                        this.f_9694332.spawnAnimals,
                        this.f_9694332.spawnMonsters,
                        this.f_9694332.spawnNPCs,
                        this.f_9694332.spawnProtection,
                        this.f_9694332.commandBlocks,
                        this.f_9040195,
                        this.f_5832931,
                        this.f_9694332.forceGameMode,
                        this.m_2715995()
                    )
                );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_0122072 extends RealmsSliderButton {
        public C_0122072(int i, int j, int k, int l, int m, float f, float g) {
            super(i, j, k, l, m, f, g);
        }

        @Override
        public void applyValue() {
            if (C_2802212.this.f_4330430.active()) {
                C_2802212.this.f_2851351 = (int)this.toValue(this.getValue());
            }
        }

        @Override
        public String getMessage() {
            return RealmsScreen.getLocalizedString("mco.configure.world.spawnProtection")
                + ": "
                + (C_2802212.this.f_2851351 == 0 ? RealmsScreen.getLocalizedString("mco.configure.world.off") : C_2802212.this.f_2851351);
        }
    }
}

