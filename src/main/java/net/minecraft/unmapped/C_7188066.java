package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import java.text.DateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsLabel;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_7188066 extends RealmsScreen {
    private static final Logger f_7015376 = LogManager.getLogger();
    private static int f_8371738 = -1;
    private final C_0177623 f_2652292;
    private List<Backup> f_9586135 = Collections.emptyList();
    private String f_0290157;
    private C_7188066.C_7741178 f_8499003;
    private int f_8863972 = -1;
    private final int f_6875224;
    private RealmsButton f_5341386;
    private RealmsButton f_5981726;
    private RealmsButton f_4620154;
    private Boolean f_7212987 = false;
    private final RealmsServer f_7516737;
    private RealmsLabel f_2458648;

    public C_7188066(C_0177623 c_0177623, RealmsServer realmsServer, int i) {
        this.f_2652292 = c_0177623;
        this.f_7516737 = realmsServer;
        this.f_6875224 = i;
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_8499003 = new C_7188066.C_7741178();
        if (f_8371738 != -1) {
            this.f_8499003.scroll(f_8371738);
        }

        (new Thread("Realms-fetch-backups") {
            @Override
            public void run() {
                C_5868496 c_5868496 = C_5868496.m_9436733();

                try {
                    List<Backup> list = c_5868496.m_5969893(C_7188066.this.f_7516737.f_4106262).backups;
                    Realms.execute(() -> {
                        C_7188066.this.f_9586135 = list;
                        C_7188066.this.f_7212987 = C_7188066.this.f_9586135.isEmpty();
                        C_7188066.this.f_8499003.clear();

                        for (Backup backup : C_7188066.this.f_9586135) {
                            C_7188066.this.f_8499003.m_2750956(backup);
                        }

                        C_7188066.this.m_9937982();
                    });
                } catch (C_7267878 c_7267878) {
                    C_7188066.f_7015376.error("Couldn't request backups", c_7267878);
                }
            }
        }).start();
        this.m_2919114();
    }

    private void m_9937982() {
        if (this.f_9586135.size() > 1) {
            for (int i = 0; i < this.f_9586135.size() - 1; i++) {
                Backup backup = this.f_9586135.get(i);
                Backup backup2 = this.f_9586135.get(i + 1);
                if (!backup.metadata.isEmpty() && !backup2.metadata.isEmpty()) {
                    for (String string : backup.metadata.keySet()) {
                        if (!string.contains("Uploaded") && backup2.metadata.containsKey(string)) {
                            if (!backup.metadata.get(string).equals(backup2.metadata.get(string))) {
                                this.m_1771949(backup, string);
                            }
                        } else {
                            this.m_1771949(backup, string);
                        }
                    }
                }
            }
        }
    }

    private void m_1771949(Backup backup, String string) {
        if (string.contains("Uploaded")) {
            String string2 = DateFormat.getDateTimeInstance(3, 3).format(backup.lastModifiedDate);
            backup.changeList.put(string, string2);
            backup.setUploadedVersion(true);
        } else {
            backup.changeList.put(string, backup.metadata.get(string));
        }
    }

    private void m_2919114() {
        this.buttonsAdd(
            this.f_5341386 = new RealmsButton(2, this.width() - 135, C_5477698.m_8811248(1), 120, 20, getLocalizedString("mco.backup.button.download")) {
                @Override
                public void onPress() {
                    C_7188066.this.m_1468317();
                }
            }
        );
        this.buttonsAdd(
            this.f_5981726 = new RealmsButton(3, this.width() - 135, C_5477698.m_8811248(3), 120, 20, getLocalizedString("mco.backup.button.restore")) {
                @Override
                public void onPress() {
                    C_7188066.this.m_8739182(C_7188066.this.f_8863972);
                }
            }
        );
        this.buttonsAdd(
            this.f_4620154 = new RealmsButton(4, this.width() - 135, C_5477698.m_8811248(5), 120, 20, getLocalizedString("mco.backup.changes.tooltip")) {
                @Override
                public void onPress() {
                    Realms.setScreen(new C_4908527(C_7188066.this, C_7188066.this.f_9586135.get(C_7188066.this.f_8863972)));
                    C_7188066.this.f_8863972 = -1;
                }
            }
        );
        this.buttonsAdd(new RealmsButton(0, this.width() - 100, this.height() - 35, 85, 20, getLocalizedString("gui.back")) {
            @Override
            public void onPress() {
                Realms.setScreen(C_7188066.this.f_2652292);
            }
        });
        this.addWidget(this.f_8499003);
        this.addWidget(this.f_2458648 = new RealmsLabel(getLocalizedString("mco.configure.world.backup"), this.width() / 2, 12, 16777215));
        this.focusOn(this.f_8499003);
        this.m_0399926();
        this.narrateLabels();
    }

    private void m_0399926() {
        this.f_5981726.setVisible(this.m_4764367());
        this.f_4620154.setVisible(this.m_7636349());
    }

    private boolean m_7636349() {
        return this.f_8863972 == -1 ? false : !this.f_9586135.get(this.f_8863972).changeList.isEmpty();
    }

    private boolean m_4764367() {
        return this.f_8863972 == -1 ? false : !this.f_7516737.expired;
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_2652292);
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_8739182(int i) {
        if (i >= 0 && i < this.f_9586135.size() && !this.f_7516737.expired) {
            this.f_8863972 = i;
            Date date = this.f_9586135.get(i).lastModifiedDate;
            String string = DateFormat.getDateTimeInstance(3, 3).format(date);
            String string2 = C_1506493.m_5054995(System.currentTimeMillis() - date.getTime());
            String string3 = getLocalizedString("mco.configure.world.restore.question.line1", string, string2);
            String string4 = getLocalizedString("mco.configure.world.restore.question.line2");
            Realms.setScreen(new C_3837996(this, C_3837996.C_5246861.f_5227490, string3, string4, true, 1));
        }
    }

    private void m_1468317() {
        String string = getLocalizedString("mco.configure.world.restore.download.question.line1");
        String string2 = getLocalizedString("mco.configure.world.restore.download.question.line2");
        Realms.setScreen(new C_3837996(this, C_3837996.C_5246861.f_4400093, string, string2, true, 2));
    }

    private void m_0007193() {
        C_2995418.C_2933229 c_2933229 = new C_2995418.C_2933229(
            this.f_7516737.f_4106262,
            this.f_6875224,
            this.f_7516737.name + " (" + this.f_7516737.slots.get(this.f_7516737.activeSlot).getSlotName(this.f_7516737.activeSlot) + ")",
            this
        );
        C_9684604 c_9684604 = new C_9684604(this.f_2652292.m_9685545(), c_2933229);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (bl && i == 1) {
            this.m_9863072();
        } else if (i == 1) {
            this.f_8863972 = -1;
            Realms.setScreen(this);
        } else if (bl && i == 2) {
            this.m_0007193();
        } else {
            Realms.setScreen(this);
        }
    }

    private void m_9863072() {
        Backup backup = this.f_9586135.get(this.f_8863972);
        this.f_8863972 = -1;
        C_2995418.C_9710688 c_9710688 = new C_2995418.C_9710688(backup, this.f_7516737.f_4106262, this.f_2652292);
        C_9684604 c_9684604 = new C_9684604(this.f_2652292.m_9685545(), c_9710688);
        c_9684604.m_6217948();
        Realms.setScreen(c_9684604);
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_0290157 = null;
        this.renderBackground();
        this.f_8499003.render(i, j, f);
        this.f_2458648.render(this);
        this.drawString(getLocalizedString("mco.configure.world.backup"), (this.width() - 150) / 2 - 90, 20, 10526880);
        if (this.f_7212987) {
            this.drawString(getLocalizedString("mco.backup.nobackups"), 20, this.height() / 2 - 10, 16777215);
        }

        this.f_5341386.active(!this.f_7212987);
        super.render(i, j, f);
        if (this.f_0290157 != null) {
            this.m_5443459(this.f_0290157, i, j);
        }
    }

    protected void m_5443459(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.fontWidth(string);
            this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, k, l, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_7741178 extends RealmsObjectSelectionList {
        public C_7741178() {
            super(C_7188066.this.width() - 150, C_7188066.this.height(), 32, C_7188066.this.height() - 15, 36);
        }

        public void m_2750956(Backup backup) {
            this.addEntry(C_7188066.this.new C_8113219(backup));
        }

        @Override
        public int getRowWidth() {
            return (int)(this.width() * 0.93);
        }

        @Override
        public boolean isFocused() {
            return C_7188066.this.isFocused(this);
        }

        @Override
        public int getItemCount() {
            return C_7188066.this.f_9586135.size();
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public void renderBackground() {
            C_7188066.this.renderBackground();
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i != 0) {
                return false;
            }

            if (d < this.getScrollbarPosition() && e >= this.m_8608081() && e <= this.m_0954545()) {
                int j = this.width() / 2 - 92;
                int k = this.width();
                int l = (int)Math.floor(e - this.m_8608081()) - this.headerHeight() + this.getScroll();
                int m = l / this.itemHeight();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.getItemCount()) {
                    this.selectItem(m);
                    this.itemClicked(l, m, d, e, this.width());
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public int getScrollbarPosition() {
            return this.width() - 5;
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            int l = this.width() - 35;
            int m = j * this.itemHeight() + 36 - this.getScroll();
            int n = l + 10;
            int o = m - 3;
            if (d >= l && d <= l + 9 && e >= m && e <= m + 9) {
                if (!C_7188066.this.f_9586135.get(j).changeList.isEmpty()) {
                    C_7188066.this.f_8863972 = -1;
                    C_7188066.f_8371738 = this.getScroll();
                    Realms.setScreen(new C_4908527(C_7188066.this, C_7188066.this.f_9586135.get(j)));
                }
            } else if (d >= n && d < n + 13 && e >= o && e < o + 15) {
                C_7188066.f_8371738 = this.getScroll();
                C_7188066.this.m_8739182(j);
            }
        }

        @Override
        public void selectItem(int i) {
            this.setSelected(i);
            if (i != -1) {
                Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", C_7188066.this.f_9586135.get(i).lastModifiedDate.toString()));
            }

            this.m_0796384(i);
        }

        public void m_0796384(int i) {
            C_7188066.this.f_8863972 = i;
            C_7188066.this.m_0399926();
        }
    }

    @Environment(EnvType.CLIENT)
    class C_8113219 extends RealmListEntry {
        final Backup f_1174690;

        public C_8113219(Backup backup) {
            this.f_1174690 = backup;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_5582529(this.f_1174690, k - 40, j, n, o);
        }

        private void m_5582529(Backup backup, int i, int j, int k, int l) {
            int m = backup.isUploadedVersion() ? -8388737 : 16777215;
            C_7188066.this.drawString("Backup (" + C_1506493.m_5054995(System.currentTimeMillis() - backup.lastModifiedDate.getTime()) + ")", i + 40, j + 1, m);
            C_7188066.this.drawString(this.m_8228339(backup.lastModifiedDate), i + 40, j + 12, 5000268);
            int n = C_7188066.this.width() - 175;
            int o = -3;
            int p = n - 10;
            int q = 0;
            if (!C_7188066.this.f_7516737.expired) {
                this.m_0783233(n, j + -3, k, l);
            }

            if (!backup.changeList.isEmpty()) {
                this.m_9038596(p, j + 0, k, l);
            }
        }

        private String m_8228339(Date date) {
            return DateFormat.getDateTimeInstance(3, 3).format(date);
        }

        private void m_0783233(int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 12 && l >= j && l <= j + 14 && l < C_7188066.this.height() - 15 && l > 32;
            RealmsScreen.bind("realms:textures/gui/realms/restore_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            RealmsScreen.blit(i * 2, j * 2, 0.0F, bl ? 28.0F : 0.0F, 23, 28, 23, 56);
            GlStateManager.popMatrix();
            if (bl) {
                C_7188066.this.f_0290157 = RealmsScreen.getLocalizedString("mco.backup.button.restore");
            }
        }

        private void m_9038596(int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 8 && l >= j && l <= j + 8 && l < C_7188066.this.height() - 15 && l > 32;
            RealmsScreen.bind("realms:textures/gui/realms/plus_icon.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            RealmsScreen.blit(i * 2, j * 2, 0.0F, bl ? 15.0F : 0.0F, 15, 15, 15, 30);
            GlStateManager.popMatrix();
            if (bl) {
                C_7188066.this.f_0290157 = RealmsScreen.getLocalizedString("mco.backup.changes.tooltip");
            }
        }
    }
}

