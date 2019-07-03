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
public class C_34562922 extends RealmsScreen {
    private RealmsEditBox f_09575351;
    protected final C_39102669 f_93747742;
    private int f_94820768;
    private int f_30636050;
    private int f_89807494;
    private final RealmsWorldOptions f_60776854;
    private final RealmsServer.C_50513764 f_35794379;
    private final int f_32212179;
    private int f_53165299;
    private int f_25512339;
    private Boolean f_75783329;
    private Boolean f_71069400;
    private Boolean f_45621231;
    private Boolean f_44548625;
    private Integer f_25022974;
    private Boolean f_27311049;
    private Boolean f_82817924;
    private RealmsButton f_83346949;
    private RealmsButton f_71892397;
    private RealmsButton f_84574461;
    private RealmsButton f_89939416;
    private RealmsSliderButton f_68161157;
    private RealmsButton f_95271280;
    private RealmsButton f_80695155;
    String[] f_83587892;
    String[] f_82538126;
    String[][] f_17767040;
    private RealmsLabel f_76106529;
    private RealmsLabel f_88491789 = null;

    public C_34562922(C_39102669 c_39102669, RealmsWorldOptions realmsWorldOptions, RealmsServer.C_50513764 c_50513764, int i) {
        this.f_93747742 = c_39102669;
        this.f_60776854 = realmsWorldOptions;
        this.f_35794379 = c_50513764;
        this.f_32212179 = i;
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public void m_39245299() {
        this.f_09575351.m_17235357();
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                Realms.setScreen(this.f_93747742);
                return true;
            default:
                return super.m_56852870(i, j, k);
        }
    }

    @Override
    public void init() {
        this.f_30636050 = 170;
        this.f_94820768 = this.getWidth() / 2 - this.f_30636050 * 2 / 2;
        this.f_89807494 = this.getWidth() / 2 + 10;
        this.m_63260708();
        this.f_53165299 = this.f_60776854.f_62537724;
        this.f_25512339 = this.f_60776854.f_63509047;
        if (this.f_35794379.equals(RealmsServer.C_50513764.NORMAL)) {
            this.f_75783329 = this.f_60776854.f_41968616;
            this.f_25022974 = this.f_60776854.f_75113970;
            this.f_82817924 = this.f_60776854.f_02666335;
            this.f_45621231 = this.f_60776854.f_00508634;
            this.f_44548625 = this.f_60776854.f_96480589;
            this.f_71069400 = this.f_60776854.f_12538117;
            this.f_27311049 = this.f_60776854.f_28776069;
        } else {
            String string;
            if (this.f_35794379.equals(RealmsServer.C_50513764.ADVENTUREMAP)) {
                string = m_05352511("mco.configure.world.edit.subscreen.adventuremap");
            } else if (this.f_35794379.equals(RealmsServer.C_50513764.INSPIRATION)) {
                string = m_05352511("mco.configure.world.edit.subscreen.inspiration");
            } else {
                string = m_05352511("mco.configure.world.edit.subscreen.experience");
            }

            this.f_88491789 = new RealmsLabel(string, this.getWidth() / 2, 26, 16711680);
            this.f_75783329 = true;
            this.f_25022974 = 0;
            this.f_82817924 = false;
            this.f_45621231 = true;
            this.f_44548625 = true;
            this.f_71069400 = true;
            this.f_27311049 = true;
        }

        this.f_09575351 = this.m_25568068(
            11, this.f_94820768 + 2, C_98027579.m_11231687(1), this.f_30636050 - 4, 20, m_05352511("mco.configure.world.edit.slot.name")
        );
        this.f_09575351.m_70711619(10);
        this.f_09575351.m_37067744(this.f_60776854.m_87784982(this.f_32212179));
        this.m_00099044(this.f_09575351);
        this.addButton(this.f_83346949 = new RealmsButton(4, this.f_89807494, C_98027579.m_11231687(1), this.f_30636050, 20, this.m_35164038()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_75783329 = !C_34562922.this.f_75783329;
                this.m_81866445(C_34562922.this.m_35164038());
            }
        });
        this.addButton(new RealmsButton(3, this.f_94820768, C_98027579.m_11231687(3), this.f_30636050, 20, this.m_72614296()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_25512339 = (C_34562922.this.f_25512339 + 1) % C_34562922.this.f_82538126.length;
                this.m_81866445(C_34562922.this.m_72614296());
            }
        });
        this.addButton(this.f_71892397 = new RealmsButton(5, this.f_89807494, C_98027579.m_11231687(3), this.f_30636050, 20, this.m_68310711()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_45621231 = !C_34562922.this.f_45621231;
                this.m_81866445(C_34562922.this.m_68310711());
            }
        });
        this.addButton(new RealmsButton(2, this.f_94820768, C_98027579.m_11231687(5), this.f_30636050, 20, this.m_03664485()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_53165299 = (C_34562922.this.f_53165299 + 1) % C_34562922.this.f_83587892.length;
                this.m_81866445(C_34562922.this.m_03664485());
                if (C_34562922.this.f_35794379.equals(RealmsServer.C_50513764.NORMAL)) {
                    C_34562922.this.f_84574461.m_77707615(C_34562922.this.f_53165299 != 0);
                    C_34562922.this.f_84574461.m_81866445(C_34562922.this.m_49310936());
                }
            }
        });
        this.addButton(this.f_84574461 = new RealmsButton(6, this.f_89807494, C_98027579.m_11231687(5), this.f_30636050, 20, this.m_49310936()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_44548625 = !C_34562922.this.f_44548625;
                this.m_81866445(C_34562922.this.m_49310936());
            }
        });
        this.addButton(this.f_68161157 = new C_34562922.C_46107415(8, this.f_94820768, C_98027579.m_11231687(7), this.f_30636050, this.f_25022974, 0.0F, 16.0F));
        this.addButton(this.f_89939416 = new RealmsButton(7, this.f_89807494, C_98027579.m_11231687(7), this.f_30636050, 20, this.m_26580798()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_71069400 = !C_34562922.this.f_71069400;
                this.m_81866445(C_34562922.this.m_26580798());
            }
        });
        this.addButton(this.f_80695155 = new RealmsButton(10, this.f_94820768, C_98027579.m_11231687(9), this.f_30636050, 20, this.m_16712038()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_82817924 = !C_34562922.this.f_82817924;
                this.m_81866445(C_34562922.this.m_16712038());
            }
        });
        this.addButton(this.f_95271280 = new RealmsButton(9, this.f_89807494, C_98027579.m_11231687(9), this.f_30636050, 20, this.m_81413887()) {
            @Override
            public void mouseClicked() {
                C_34562922.this.f_27311049 = !C_34562922.this.f_27311049;
                this.m_81866445(C_34562922.this.m_81413887());
            }
        });
        if (!this.f_35794379.equals(RealmsServer.C_50513764.NORMAL)) {
            this.f_83346949.m_77707615(false);
            this.f_71892397.m_77707615(false);
            this.f_89939416.m_77707615(false);
            this.f_84574461.m_77707615(false);
            this.f_68161157.m_77707615(false);
            this.f_95271280.m_77707615(false);
            this.f_68161157.m_77707615(false);
            this.f_80695155.m_77707615(false);
        }

        if (this.f_53165299 == 0) {
            this.f_84574461.m_77707615(false);
        }

        this.addButton(new RealmsButton(1, this.f_94820768, C_98027579.m_11231687(13), this.f_30636050, 20, m_05352511("mco.configure.world.buttons.done")) {
            @Override
            public void mouseClicked() {
                C_34562922.this.m_43082207();
            }
        });
        this.addButton(new RealmsButton(0, this.f_89807494, C_98027579.m_11231687(13), this.f_30636050, 20, m_05352511("gui.cancel")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_34562922.this.f_93747742);
            }
        });
        this.m_74837724(this.f_09575351);
        this.m_74837724(this.f_76106529 = new RealmsLabel(m_05352511("mco.configure.world.buttons.options"), this.getWidth() / 2, 17, 16777215));
        if (this.f_88491789 != null) {
            this.m_74837724(this.f_88491789);
        }

        this.m_45729157();
    }

    private void m_63260708() {
        this.f_83587892 = new String[]{
            m_05352511("options.difficulty.peaceful"),
            m_05352511("options.difficulty.easy"),
            m_05352511("options.difficulty.normal"),
            m_05352511("options.difficulty.hard")
        };
        this.f_82538126 = new String[]{
            m_05352511("selectWorld.gameMode.survival"), m_05352511("selectWorld.gameMode.creative"), m_05352511("selectWorld.gameMode.adventure")
        };
        this.f_17767040 = new String[][]{
            {m_05352511("selectWorld.gameMode.survival.line1"), m_05352511("selectWorld.gameMode.survival.line2")},
            {m_05352511("selectWorld.gameMode.creative.line1"), m_05352511("selectWorld.gameMode.creative.line2")},
            {m_05352511("selectWorld.gameMode.adventure.line1"), m_05352511("selectWorld.gameMode.adventure.line2")}
        };
    }

    private String m_03664485() {
        String string = m_05352511("options.difficulty");
        return string + ": " + this.f_83587892[this.f_53165299];
    }

    private String m_72614296() {
        String string = m_05352511("selectWorld.gameMode");
        return string + ": " + this.f_82538126[this.f_25512339];
    }

    private String m_35164038() {
        return m_05352511("mco.configure.world.pvp") + ": " + m_05352511(this.f_75783329 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_68310711() {
        return m_05352511("mco.configure.world.spawnAnimals") + ": " + m_05352511(this.f_45621231 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_49310936() {
        return this.f_53165299 == 0
            ? m_05352511("mco.configure.world.spawnMonsters") + ": " + m_05352511("mco.configure.world.off")
            : m_05352511("mco.configure.world.spawnMonsters") + ": " + m_05352511(this.f_44548625 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_26580798() {
        return m_05352511("mco.configure.world.spawnNPCs") + ": " + m_05352511(this.f_71069400 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_81413887() {
        return m_05352511("mco.configure.world.commandBlocks") + ": " + m_05352511(this.f_27311049 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    private String m_16712038() {
        return m_05352511("mco.configure.world.forceGameMode") + ": " + m_05352511(this.f_82817924 ? "mco.configure.world.on" : "mco.configure.world.off");
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = m_05352511("mco.configure.world.edit.slot.name");
        this.m_77885516(string, this.f_94820768 + this.f_30636050 / 2 - this.m_60030915(string) / 2, C_98027579.m_11231687(0) - 5, 16777215);
        this.f_76106529.m_75175693(this);
        if (this.f_88491789 != null) {
            this.f_88491789.m_75175693(this);
        }

        this.f_09575351.m_87648692(i, j, f);
        super.render(i, j, f);
    }

    private String m_60456549() {
        return this.f_09575351.m_22283783().equals(this.f_60776854.m_58983745(this.f_32212179)) ? "" : this.f_09575351.m_22283783();
    }

    private void m_43082207() {
        if (!this.f_35794379.equals(RealmsServer.C_50513764.ADVENTUREMAP)
            && !this.f_35794379.equals(RealmsServer.C_50513764.EXPERIENCE)
            && !this.f_35794379.equals(RealmsServer.C_50513764.INSPIRATION)) {
            this.f_93747742
                .m_88925154(
                    new RealmsWorldOptions(
                        this.f_75783329,
                        this.f_45621231,
                        this.f_44548625,
                        this.f_71069400,
                        this.f_25022974,
                        this.f_27311049,
                        this.f_53165299,
                        this.f_25512339,
                        this.f_82817924,
                        this.m_60456549()
                    )
                );
        } else {
            this.f_93747742
                .m_88925154(
                    new RealmsWorldOptions(
                        this.f_60776854.f_41968616,
                        this.f_60776854.f_00508634,
                        this.f_60776854.f_96480589,
                        this.f_60776854.f_12538117,
                        this.f_60776854.f_75113970,
                        this.f_60776854.f_28776069,
                        this.f_53165299,
                        this.f_25512339,
                        this.f_60776854.f_02666335,
                        this.m_60456549()
                    )
                );
        }
    }

    @Environment(EnvType.CLIENT)
    class C_46107415 extends RealmsSliderButton {
        public C_46107415(int i, int j, int k, int l, int m, float f, float g) {
            super(i, j, k, l, m, f, g);
        }

        @Override
        public void m_63154378() {
            if (C_34562922.this.f_68161157.m_65274438()) {
                C_34562922.this.f_25022974 = (int)this.m_09888365(this.m_77507446());
            }
        }

        @Override
        public String m_80001556() {
            return RealmsScreen.m_05352511("mco.configure.world.spawnProtection")
                + ": "
                + (C_34562922.this.f_25022974 == 0 ? RealmsScreen.m_05352511("mco.configure.world.off") : C_34562922.this.f_25022974);
        }
    }
}

