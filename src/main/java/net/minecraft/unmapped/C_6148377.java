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
public class C_6148377 extends RealmsScreen {
    private static final Logger f_6621262 = LogManager.getLogger();
    private String f_5459255;
    private final C_0177623 f_2937986;
    private final RealmsServer f_0666783;
    private C_6148377.C_5119142 f_5213563;
    private int f_4852629;
    private int f_4106529;
    private int f_4853160;
    private RealmsButton f_8762699;
    private RealmsButton f_0984078;
    private int f_3159030 = -1;
    private String f_6454740;
    private int f_8960529 = -1;
    private boolean f_9862296;
    private RealmsLabel f_4934346;

    public C_6148377(C_0177623 c_0177623, RealmsServer realmsServer) {
        this.f_2937986 = c_0177623;
        this.f_0666783 = realmsServer;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void init() {
        this.f_4852629 = this.width() / 2 - 160;
        this.f_4106529 = 150;
        this.f_4853160 = this.width() / 2 + 12;
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.buttonsAdd(
            new RealmsButton(1, this.f_4853160, C_5477698.m_8811248(1), this.f_4106529 + 10, 20, getLocalizedString("mco.configure.world.buttons.invite")) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_6553490(C_6148377.this.f_2937986, C_6148377.this, C_6148377.this.f_0666783));
                }
            }
        );
        RealmsButton realmsButton = new RealmsButton(
            3, this.f_4853160, C_5477698.m_8811248(3), this.f_4106529 + 10, 20, getLocalizedString("mco.configure.world.buttons.activity")
        ) {
            @Override
            public void onPress() {
                Realms.setScreen(new C_7150973(C_6148377.this, C_6148377.this.f_0666783));
            }
        };
        realmsButton.active(false);
        this.buttonsAdd(realmsButton);
        this.buttonsAdd(
            this.f_8762699 = new RealmsButton(
                4, this.f_4853160, C_5477698.m_8811248(7), this.f_4106529 + 10, 20, getLocalizedString("mco.configure.world.invites.remove.tooltip")
            ) {
                @Override
                public void onPress() {
                    C_6148377.this.m_3913519(C_6148377.this.f_8960529);
                }
            }
        );
        this.buttonsAdd(
            this.f_0984078 = new RealmsButton(
                5, this.f_4853160, C_5477698.m_8811248(9), this.f_4106529 + 10, 20, getLocalizedString("mco.configure.world.invites.ops.tooltip")
            ) {
                @Override
                public void onPress() {
                    if (C_6148377.this.f_0666783.players.get(C_6148377.this.f_8960529).isOperator()) {
                        C_6148377.this.m_9562053(C_6148377.this.f_8960529);
                    } else {
                        C_6148377.this.m_8348218(C_6148377.this.f_8960529);
                    }
                }
            }
        );
        this.buttonsAdd(
            new RealmsButton(
                0, this.f_4853160 + this.f_4106529 / 2 + 2, C_5477698.m_8811248(12), this.f_4106529 / 2 + 10 - 2, 20, getLocalizedString("gui.back")
            ) {
                @Override
                public void onPress() {
                    C_6148377.this.m_0988877();
                }
            }
        );
        this.f_5213563 = new C_6148377.C_5119142();
        this.f_5213563.setLeftPos(this.f_4852629);
        this.addWidget(this.f_5213563);

        for (PlayerInfo playerInfo : this.f_0666783.players) {
            this.f_5213563.m_4397021(playerInfo);
        }

        this.addWidget(this.f_4934346 = new RealmsLabel(getLocalizedString("mco.configure.world.players.title"), this.width() / 2, 17, 16777215));
        this.narrateLabels();
        this.m_7886761();
    }

    private void m_7886761() {
        this.f_8762699.setVisible(this.m_8632329(this.f_8960529));
        this.f_0984078.setVisible(this.m_8632329(this.f_8960529));
    }

    private boolean m_8632329(int i) {
        return i != -1;
    }

    @Override
    public void removed() {
        this.setKeyboardHandlerSendRepeatsToGui(false);
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            this.m_0988877();
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_0988877() {
        if (this.f_9862296) {
            Realms.setScreen(this.f_2937986.m_9685545());
        } else {
            Realms.setScreen(this.f_2937986);
        }
    }

    private void m_8348218(int i) {
        this.m_7886761();
        C_5868496 c_5868496 = C_5868496.m_9436733();
        String string = this.f_0666783.players.get(i).getUuid();

        try {
            this.m_2493342(c_5868496.m_2080761(this.f_0666783.f_4106262, string));
        } catch (C_7267878 c_7267878) {
            f_6621262.error("Couldn't op the user");
        }
    }

    private void m_9562053(int i) {
        this.m_7886761();
        C_5868496 c_5868496 = C_5868496.m_9436733();
        String string = this.f_0666783.players.get(i).getUuid();

        try {
            this.m_2493342(c_5868496.m_6425972(this.f_0666783.f_4106262, string));
        } catch (C_7267878 c_7267878) {
            f_6621262.error("Couldn't deop the user");
        }
    }

    private void m_2493342(Ops ops) {
        for (PlayerInfo playerInfo : this.f_0666783.players) {
            playerInfo.setOperator(ops.ops.contains(playerInfo.getName()));
        }
    }

    private void m_3913519(int i) {
        this.m_7886761();
        if (i >= 0 && i < this.f_0666783.players.size()) {
            PlayerInfo playerInfo = this.f_0666783.players.get(i);
            this.f_6454740 = playerInfo.getUuid();
            this.f_3159030 = i;
            C_7761184 c_7761184 = new C_7761184(
                this, "Question", getLocalizedString("mco.configure.world.uninvite.question") + " '" + playerInfo.getName() + "' ?", 2
            );
            Realms.setScreen(c_7761184);
        }
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (i == 2) {
            if (bl) {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    c_5868496.m_7243561(this.f_0666783.f_4106262, this.f_6454740);
                } catch (C_7267878 c_7267878) {
                    f_6621262.error("Couldn't uninvite user");
                }

                this.m_7051080(this.f_3159030);
                this.f_8960529 = -1;
                this.m_7886761();
            }

            this.f_9862296 = true;
            Realms.setScreen(this);
        }
    }

    private void m_7051080(int i) {
        this.f_0666783.players.remove(i);
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_5459255 = null;
        this.renderBackground();
        if (this.f_5213563 != null) {
            this.f_5213563.render(i, j, f);
        }

        int k = C_5477698.m_8811248(12) + 20;
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        Tezzelator tezzelator = Tezzelator.instance;
        bind("textures/gui/options_background.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        float g = 32.0F;
        tezzelator.begin(7, RealmsDefaultVertexFormat.POSITION_TEX_COLOR);
        tezzelator.vertex(0.0, this.height(), 0.0).tex(0.0, (this.height() - k) / 32.0F + 0.0F).color(64, 64, 64, 255).endVertex();
        tezzelator.vertex(this.width(), this.height(), 0.0).tex(this.width() / 32.0F, (this.height() - k) / 32.0F + 0.0F).color(64, 64, 64, 255).endVertex();
        tezzelator.vertex(this.width(), k, 0.0).tex(this.width() / 32.0F, 0.0).color(64, 64, 64, 255).endVertex();
        tezzelator.vertex(0.0, k, 0.0).tex(0.0, 0.0).color(64, 64, 64, 255).endVertex();
        tezzelator.end();
        this.f_4934346.render(this);
        if (this.f_0666783 != null && this.f_0666783.players != null) {
            this.drawString(
                getLocalizedString("mco.configure.world.invited") + " (" + this.f_0666783.players.size() + ")",
                this.f_4852629,
                C_5477698.m_8811248(0),
                10526880
            );
        } else {
            this.drawString(getLocalizedString("mco.configure.world.invited"), this.f_4852629, C_5477698.m_8811248(0), 10526880);
        }

        super.render(i, j, f);
        if (this.f_0666783 != null) {
            if (this.f_5459255 != null) {
                this.m_5179583(this.f_5459255, i, j);
            }
        }
    }

    protected void m_5179583(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.fontWidth(string);
            this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, k, l, 16777215);
        }
    }

    private void m_0729596(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_5477698.m_8811248(12) + 20 && l > C_5477698.m_8811248(1);
        bind("realms:textures/gui/realms/cross_player_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, bl ? 7.0F : 0.0F, 8, 7, 8, 14);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_5459255 = getLocalizedString("mco.configure.world.invites.remove.tooltip");
        }
    }

    private void m_4184895(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_5477698.m_8811248(12) + 20 && l > C_5477698.m_8811248(1);
        bind("realms:textures/gui/realms/op_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, bl ? 8.0F : 0.0F, 8, 8, 8, 16);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_5459255 = getLocalizedString("mco.configure.world.invites.ops.tooltip");
        }
    }

    private void m_0796481(int i, int j, int k, int l) {
        boolean bl = k >= i && k <= i + 9 && l >= j && l <= j + 9 && l < C_5477698.m_8811248(12) + 20 && l > C_5477698.m_8811248(1);
        bind("realms:textures/gui/realms/user_icon.png");
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        RealmsScreen.blit(i, j, 0.0F, bl ? 8.0F : 0.0F, 8, 8, 8, 16);
        GlStateManager.popMatrix();
        if (bl) {
            this.f_5459255 = getLocalizedString("mco.configure.world.invites.normal.tooltip");
        }
    }

    @Environment(EnvType.CLIENT)
    class C_5119142 extends RealmsObjectSelectionList {
        public C_5119142() {
            super(C_6148377.this.f_4106529 + 10, C_5477698.m_8811248(12) + 20, C_5477698.m_8811248(1), C_5477698.m_8811248(12) + 20, 13);
        }

        public void m_4397021(PlayerInfo playerInfo) {
            this.addEntry(C_6148377.this.new C_9022224(playerInfo));
        }

        @Override
        public int getRowWidth() {
            return (int)(this.width() * 1.0);
        }

        @Override
        public boolean isFocused() {
            return C_6148377.this.isFocused(this);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0 && d < this.getScrollbarPosition() && e >= this.m_8608081() && e <= this.m_0954545()) {
                int j = C_6148377.this.f_4852629;
                int k = C_6148377.this.f_4852629 + C_6148377.this.f_4106529;
                int l = (int)Math.floor(e - this.m_8608081()) - this.headerHeight() + this.getScroll() - 4;
                int m = l / this.itemHeight();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.getItemCount()) {
                    this.selectItem(m);
                    this.itemClicked(l, m, d, e, this.width());
                }

                return true;
            } else {
                return super.mouseClicked(d, e, i);
            }
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            if (j >= 0 && j <= C_6148377.this.f_0666783.players.size() && C_6148377.this.f_5459255 != null) {
                if (!C_6148377.this.f_5459255.equals(RealmsScreen.getLocalizedString("mco.configure.world.invites.ops.tooltip"))
                    && !C_6148377.this.f_5459255.equals(RealmsScreen.getLocalizedString("mco.configure.world.invites.normal.tooltip"))) {
                    if (C_6148377.this.f_5459255.equals(RealmsScreen.getLocalizedString("mco.configure.world.invites.remove.tooltip"))) {
                        C_6148377.this.m_3913519(j);
                    }
                } else if (C_6148377.this.f_0666783.players.get(j).isOperator()) {
                    C_6148377.this.m_9562053(j);
                } else {
                    C_6148377.this.m_8348218(j);
                }
            }
        }

        @Override
        public void selectItem(int i) {
            this.setSelected(i);
            if (i != -1) {
                Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", C_6148377.this.f_0666783.players.get(i).getName()));
            }

            this.m_9820122(i);
        }

        public void m_9820122(int i) {
            C_6148377.this.f_8960529 = i;
            C_6148377.this.m_7886761();
        }

        @Override
        public void renderBackground() {
            C_6148377.this.renderBackground();
        }

        @Override
        public int getScrollbarPosition() {
            return C_6148377.this.f_4852629 + this.width() - 5;
        }

        @Override
        public int getItemCount() {
            return C_6148377.this.f_0666783 == null ? 1 : C_6148377.this.f_0666783.players.size();
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 13;
        }
    }

    @Environment(EnvType.CLIENT)
    class C_9022224 extends RealmListEntry {
        final PlayerInfo f_6066908;

        public C_9022224(PlayerInfo playerInfo) {
            this.f_6066908 = playerInfo;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_0968911(this.f_6066908, k, j, n, o);
        }

        private void m_0968911(PlayerInfo playerInfo, int i, int j, int k, int l) {
            int m;
            if (!playerInfo.getAccepted()) {
                m = 10526880;
            } else if (playerInfo.getOnline()) {
                m = 8388479;
            } else {
                m = 16777215;
            }

            C_6148377.this.drawString(playerInfo.getName(), C_6148377.this.f_4852629 + 3 + 12, j + 1, m);
            if (playerInfo.isOperator()) {
                C_6148377.this.m_4184895(C_6148377.this.f_4852629 + C_6148377.this.f_4106529 - 10, j + 1, k, l);
            } else {
                C_6148377.this.m_0796481(C_6148377.this.f_4852629 + C_6148377.this.f_4106529 - 10, j + 1, k, l);
            }

            C_6148377.this.m_0729596(C_6148377.this.f_4852629 + C_6148377.this.f_4106529 - 22, j + 2, k, l);
            C_6148377.this.drawString(
                RealmsScreen.getLocalizedString("mco.configure.world.activityfeed.disabled"), C_6148377.this.f_4853160, C_5477698.m_8811248(5), 10526880
            );
            C_0637276.m_9842454(playerInfo.getUuid(), () -> {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                RealmsScreen.blit(C_6148377.this.f_4852629 + 2 + 2, j + 1, 8.0F, 8.0F, 8, 8, 8, 8, 64, 64);
                RealmsScreen.blit(C_6148377.this.f_4852629 + 2 + 2, j + 1, 40.0F, 8.0F, 8, 8, 8, 8, 64, 64);
            });
        }
    }
}

