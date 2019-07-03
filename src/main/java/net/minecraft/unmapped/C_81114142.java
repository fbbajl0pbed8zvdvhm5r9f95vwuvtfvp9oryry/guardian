package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.Ops;
import com.mojang.realmsclient.dto.PlayerInfo;
import com.mojang.realmsclient.dto.RealmsServer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsDefaultVertexFormat;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.realms.Tezzelator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_81114142 extends RealmsScreen {
    private static final Logger f_52763728 = LogManager.getLogger();
    private String f_77808812;
    private final C_39102669 f_56790064;
    private final RealmsServer f_62902253;
    private C_81114142.C_49880581 f_64881244;
    private int f_84155158;
    private int f_55292477;
    private int f_61411522;
    private RealmsButton f_93296631;
    private RealmsButton f_34326780;
    private int f_99381983 = -1;
    private String f_74999142;
    private int f_81291766 = -1;
    private boolean f_20420828;
    private RealmsLabel f_56745487;

    public C_81114142(C_39102669 c_39102669, RealmsServer realmsServer) {
        this.f_56790064 = c_39102669;
        this.f_62902253 = realmsServer;
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public void init() {
        this.f_84155158 = this.getWidth() / 2 - 160;
        this.f_55292477 = 150;
        this.f_61411522 = this.getWidth() / 2 + 12;
        this.m_32307124(true);
        this.addButton(
            new RealmsButton(1, this.f_61411522, C_98027579.m_11231687(1), this.f_55292477 + 10, 20, m_05352511("mco.configure.world.buttons.invite")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_03518962(C_81114142.this.f_56790064, C_81114142.this, C_81114142.this.f_62902253));
                }
            }
        );
        RealmsButton realmsButton = new RealmsButton(
            3, this.f_61411522, C_98027579.m_11231687(3), this.f_55292477 + 10, 20, m_05352511("mco.configure.world.buttons.activity")
        ) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(new C_80885335(C_81114142.this, C_81114142.this.f_62902253));
            }
        };
        realmsButton.m_77707615(false);
        this.addButton(realmsButton);
        this.addButton(
            this.f_93296631 = new RealmsButton(
                4, this.f_61411522, C_98027579.m_11231687(7), this.f_55292477 + 10, 20, m_05352511("mco.configure.world.invites.remove.tooltip")
            ) {
                @Override
                public void mouseClicked() {
                    C_81114142.this.m_37362707(C_81114142.this.f_81291766);
                }
            }
        );
        this.addButton(
            this.f_34326780 = new RealmsButton(
                5, this.f_61411522, C_98027579.m_11231687(9), this.f_55292477 + 10, 20, m_05352511("mco.configure.world.invites.ops.tooltip")
            ) {
                @Override
                public void mouseClicked() {
                    if (C_81114142.this.f_62902253.f_93419705.get(C_81114142.this.f_81291766).m_32897637()) {
                        C_81114142.this.m_66928643(C_81114142.this.f_81291766);
                    } else {
                        C_81114142.this.m_70227140(C_81114142.this.f_81291766);
                    }
                }
            }
        );
        this.addButton(
            new RealmsButton(0, this.f_61411522 + this.f_55292477 / 2 + 2, C_98027579.m_11231687(12), this.f_55292477 / 2 + 10 - 2, 20, m_05352511("gui.back")) {
                @Override
                public void mouseClicked() {
                    C_81114142.this.m_26187308();
                }
            }
        );
        this.f_64881244 = new C_81114142.C_49880581();
        this.f_64881244.m_96370295(this.f_84155158);
        this.m_74837724(this.f_64881244);

        for (PlayerInfo playerInfo : this.f_62902253.f_93419705) {
            this.f_64881244.m_57774519(playerInfo);
        }

        this.m_74837724(this.f_56745487 = new RealmsLabel(m_05352511("mco.configure.world.players.title"), this.getWidth() / 2, 17, 16777215));
        this.m_45729157();
        this.m_89904176();
    }

    private void m_89904176() {
        this.f_93296631.m_55092175(this.m_11053637(this.f_81291766));
        this.f_34326780.m_55092175(this.m_11053637(this.f_81291766));
    }

    private boolean m_11053637(int i) {
        return i != -1;
    }

    @Override
    public void removed() {
        this.m_32307124(false);
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            this.m_26187308();
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_26187308() {
        if (this.f_20420828) {
            Realms.setScreen(this.f_56790064.m_48297607());
        } else {
            Realms.setScreen(this.f_56790064);
        }
    }

    private void m_70227140(int i) {
        this.m_89904176();
        C_57614091 c_57614091 = C_57614091.m_16096503();
        String string = this.f_62902253.f_93419705.get(i).m_02185453();

        try {
            this.m_68248800(c_57614091.m_35199463(this.f_62902253.f_78917313, string));
        } catch (C_83700169 c_83700169) {
            f_52763728.error("Couldn't op the user");
        }
    }

    private void m_66928643(int i) {
        this.m_89904176();
        C_57614091 c_57614091 = C_57614091.m_16096503();
        String string = this.f_62902253.f_93419705.get(i).m_02185453();

        try {
            this.m_68248800(c_57614091.m_47780800(this.f_62902253.f_78917313, string));
        } catch (C_83700169 c_83700169) {
            f_52763728.error("Couldn't deop the user");
        }
    }

    private void m_68248800(Ops ops) {
        for (PlayerInfo playerInfo : this.f_62902253.f_93419705) {
            playerInfo.m_73277335(ops.f_33746858.contains(playerInfo.m_72043454()));
        }
    }

    private void m_37362707(int i) {
        this.m_89904176();
        if (i >= 0 && i < this.f_62902253.f_93419705.size()) {
            PlayerInfo playerInfo = this.f_62902253.f_93419705.get(i);
            this.f_74999142 = playerInfo.m_02185453();
            this.f_99381983 = i;
            C_83821680 c_83821680 = new C_83821680(
                this, "Question", m_05352511("mco.configure.world.uninvite.question") + " '" + playerInfo.m_72043454() + "' ?", 2
            );
            Realms.setScreen(c_83821680);
        }
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (i == 2) {
            if (bl) {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    c_57614091.m_17210903(this.f_62902253.f_78917313, this.f_74999142);
                } catch (C_83700169 c_83700169) {
                    f_52763728.error("Couldn't uninvite user");
                }

                this.m_19887833(this.f_99381983);
                this.f_81291766 = -1;
                this.m_89904176();
            }

            this.f_20420828 = true;
            Realms.setScreen(this);
        }
    }

    private void m_19887833(int i) {
        this.f_62902253.f_93419705.remove(i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_77808812 = null;
        this.renderBackground();
        if (this.f_64881244 != null) {
            this.f_64881244.m_16436240(i, j, f);
        }

        int k = C_98027579.m_11231687(12) + 20;
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tezzelator tezzelator = Tezzelator.INSTANCE;
        m_25897787("textures/gui/options_background.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        float g = 32.0F;
        tezzelator.m_79053454(7, RealmsDefaultVertexFormat.POSITION_TEX_COLOR);
        tezzelator.m_74800724(0.0, this.getHeight(), 0.0).m_26401576(0.0, (this.getHeight() - k) / 32.0F + 0.0F).m_88702480(64, 64, 64, 255).m_34013104();
        tezzelator.m_74800724(this.getWidth(), this.getHeight(), 0.0)
            .m_26401576(this.getWidth() / 32.0F, (this.getHeight() - k) / 32.0F + 0.0F)
            .m_88702480(64, 64, 64, 255)
            .m_34013104();
        tezzelator.m_74800724(this.getWidth(), k, 0.0).m_26401576(this.getWidth() / 32.0F, 0.0).m_88702480(64, 64, 64, 255).m_34013104();
        tezzelator.m_74800724(0.0, k, 0.0).m_26401576(0.0, 0.0).m_88702480(64, 64, 64, 255).m_34013104();
        tezzelator.m_58652306();
        this.f_56745487.m_75175693(this);
        if (this.f_62902253 != null && this.f_62902253.f_93419705 != null) {
            this.m_77885516(
                m_05352511("mco.configure.world.invited") + " (" + this.f_62902253.f_93419705.size() + ")", this.f_84155158, C_98027579.m_11231687(0), 10526880
            );
        } else {
            this.m_77885516(m_05352511("mco.configure.world.invited"), this.f_84155158, C_98027579.m_11231687(0), 10526880);
        }

        super.render(i, j, f);
        if (this.f_62902253 != null) {
            if (this.f_77808812 != null) {
                this.m_59305040(this.f_77808812, i, j);
            }
        }
    }

    protected void m_59305040(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.m_60030915(string);
            this.m_00772877(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, k, l, 16777215);
        }
    }

    private void m_49048629(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_98027579.m_11231687(12) + 20 && l > C_98027579.m_11231687(1);
        m_25897787("realms:textures/gui/realms/cross_player_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, bl ? 7.0F : 0.0F, 8, 7, 8, 14);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_77808812 = m_05352511("mco.configure.world.invites.remove.tooltip");
        }
    }

    private void m_34393436(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_98027579.m_11231687(12) + 20 && l > C_98027579.m_11231687(1);
        m_25897787("realms:textures/gui/realms/op_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, bl ? 8.0F : 0.0F, 8, 8, 8, 16);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_77808812 = m_05352511("mco.configure.world.invites.ops.tooltip");
        }
    }

    private void m_72335752(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_98027579.m_11231687(12) + 20 && l > C_98027579.m_11231687(1);
        m_25897787("realms:textures/gui/realms/user_icon.png");
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.m_83808953(i, j, 0.0F, bl ? 8.0F : 0.0F, 8, 8, 8, 16);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_77808812 = m_05352511("mco.configure.world.invites.normal.tooltip");
        }
    }

    @Environment(EnvType.CLIENT)
    class C_49880581 extends RealmsObjectSelectionList {
        public C_49880581() {
            super(C_81114142.this.f_55292477 + 10, C_98027579.m_11231687(12) + 20, C_98027579.m_11231687(1), C_98027579.m_11231687(12) + 20, 13);
        }

        public void m_57774519(PlayerInfo playerInfo) {
            this.m_33958347(C_81114142.this.new C_77767697(playerInfo));
        }

        @Override
        public int m_34484173() {
            return (int)(this.m_01007253() * 1.0);
        }

        @Override
        public boolean m_41267172() {
            return C_81114142.this.m_03346955(this);
        }

        @Override
        public boolean m_10802945(double d, double e, int i) {
            if (i == 0 && d < this.m_58016945() && e >= this.m_42306112() && e <= this.m_62043102()) {
                int j = C_81114142.this.f_84155158;
                int k = C_81114142.this.f_84155158 + C_81114142.this.f_55292477;
                int l = (int)Math.floor(e - this.m_42306112()) - this.m_28572404() + this.m_81971655() - 4;
                int m = l / this.m_26910585();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.m_94345432()) {
                    this.m_14799550(m);
                    this.m_46177587(l, m, d, e, this.m_01007253());
                }

                return true;
            } else {
                return super.m_10802945(d, e, i);
            }
        }

        @Override
        public void m_46177587(int i, int j, double d, double e, int k) {
            if (j >= 0 && j <= C_81114142.this.f_62902253.f_93419705.size() && C_81114142.this.f_77808812 != null) {
                if (!C_81114142.this.f_77808812.equals(RealmsScreen.m_05352511("mco.configure.world.invites.ops.tooltip"))
                    && !C_81114142.this.f_77808812.equals(RealmsScreen.m_05352511("mco.configure.world.invites.normal.tooltip"))) {
                    if (C_81114142.this.f_77808812.equals(RealmsScreen.m_05352511("mco.configure.world.invites.remove.tooltip"))) {
                        C_81114142.this.m_37362707(j);
                    }
                } else if (C_81114142.this.f_62902253.f_93419705.get(j).m_32897637()) {
                    C_81114142.this.m_66928643(j);
                } else {
                    C_81114142.this.m_70227140(j);
                }
            }
        }

        @Override
        public void m_14799550(int i) {
            this.m_39866239(i);
            if (i != -1) {
                Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", C_81114142.this.f_62902253.f_93419705.get(i).m_72043454()));
            }

            this.m_83163967(i);
        }

        public void m_83163967(int i) {
            C_81114142.this.f_81291766 = i;
            C_81114142.this.m_89904176();
        }

        @Override
        public void m_82604020() {
            C_81114142.this.renderBackground();
        }

        @Override
        public int m_58016945() {
            return C_81114142.this.f_84155158 + this.m_01007253() - 5;
        }

        @Override
        public int m_94345432() {
            return C_81114142.this.f_62902253 == null ? 1 : C_81114142.this.f_62902253.f_93419705.size();
        }

        @Override
        public int m_73253971() {
            return this.m_94345432() * 13;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_77767697 extends RealmListEntry {
        final PlayerInfo f_12678775;

        public C_77767697(PlayerInfo playerInfo) {
            this.f_12678775 = playerInfo;
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_59870744(this.f_12678775, k, j, n, o);
        }

        private void m_59870744(PlayerInfo playerInfo, int i, int j, int k, int l) {
            int m;
            if (!playerInfo.m_28815843()) {
                m = 10526880;
            } else if (playerInfo.m_62127490()) {
                m = 8388479;
            } else {
                m = 16777215;
            }

            C_81114142.this.m_77885516(playerInfo.m_72043454(), C_81114142.this.f_84155158 + 3 + 12, j + 1, m);
            if (playerInfo.m_32897637()) {
                C_81114142.this.m_34393436(C_81114142.this.f_84155158 + C_81114142.this.f_55292477 - 10, j + 1, k, l);
            } else {
                C_81114142.this.m_72335752(C_81114142.this.f_84155158 + C_81114142.this.f_55292477 - 10, j + 1, k, l);
            }

            C_81114142.this.m_49048629(C_81114142.this.f_84155158 + C_81114142.this.f_55292477 - 22, j + 2, k, l);
            C_81114142.this.m_77885516(
                RealmsScreen.m_05352511("mco.configure.world.activityfeed.disabled"), C_81114142.this.f_61411522, C_98027579.m_11231687(5), 10526880
            );
            C_92564577.m_79902059(playerInfo.m_02185453(), () -> {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                RealmsScreen.m_33853223(C_81114142.this.f_84155158 + 2 + 2, j + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                RealmsScreen.m_33853223(C_81114142.this.f_84155158 + 2 + 2, j + 1, 40.0F, 8.0F, 8, 8, 8, 8, 64, 64);
            });
        }
    }
}

