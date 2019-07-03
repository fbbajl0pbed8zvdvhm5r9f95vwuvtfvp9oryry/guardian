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
public class C_26771633 extends RealmsScreen {
    private static final Logger f_80369042 = LogManager.getLogger();
    private static int f_89308684 = -1;
    private final C_39102669 f_39468347;
    private List<Backup> f_03339240 = Collections.emptyList();
    private String f_33017156;
    private C_26771633.C_51128956 f_69272969;
    private int f_21900089 = -1;
    private final int f_04188197;
    private RealmsButton f_21868911;
    private RealmsButton f_56969084;
    private RealmsButton f_41566389;
    private Boolean f_51506560 = false;
    private final RealmsServer f_67210067;
    private RealmsLabel f_64637900;

    public C_26771633(C_39102669 c_39102669, RealmsServer realmsServer, int i) {
        this.f_39468347 = c_39102669;
        this.f_67210067 = realmsServer;
        this.f_04188197 = i;
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_69272969 = new C_26771633.C_51128956();
        if (f_89308684 != -1) {
            this.f_69272969.m_93996641(f_89308684);
        }

        (new Thread("Realms-fetch-backups") {
            @Override
            public void run() {
                C_57614091 c_57614091 = C_57614091.m_16096503();

                try {
                    List<Backup> list = c_57614091.m_04652218(C_26771633.this.f_67210067.f_78917313).f_77092495;
                    Realms.m_20015322(() -> {
                        C_26771633.this.f_03339240 = list;
                        C_26771633.this.f_51506560 = C_26771633.this.f_03339240.isEmpty();
                        C_26771633.this.f_69272969.m_15192806();

                        for (Backup backup : C_26771633.this.f_03339240) {
                            C_26771633.this.f_69272969.m_13791891(backup);
                        }

                        C_26771633.this.m_40501230();
                    });
                } catch (C_83700169 c_83700169) {
                    C_26771633.f_80369042.error("Couldn't request backups", c_83700169);
                }
            }
        }).start();
        this.m_19417022();
    }

    private void m_40501230() {
        if (this.f_03339240.size() > 1) {
            for (int i = 0; i < this.f_03339240.size() - 1; i++) {
                Backup backup = this.f_03339240.get(i);
                Backup backup2 = this.f_03339240.get(i + 1);
                if (!backup.f_49893662.isEmpty() && !backup2.f_49893662.isEmpty()) {
                    for (String string : backup.f_49893662.keySet()) {
                        if (!string.contains("Uploaded") && backup2.f_49893662.containsKey(string)) {
                            if (!backup.f_49893662.get(string).equals(backup2.f_49893662.get(string))) {
                                this.m_09109394(backup, string);
                            }
                        } else {
                            this.m_09109394(backup, string);
                        }
                    }
                }
            }
        }
    }

    private void m_09109394(Backup backup, String string) {
        if (string.contains("Uploaded")) {
            String string2 = DateFormat.getDateTimeInstance(3, 3).format(backup.f_81390288);
            backup.f_33278566.put(string, string2);
            backup.m_93435925(true);
        } else {
            backup.f_33278566.put(string, backup.f_49893662.get(string));
        }
    }

    private void m_19417022() {
        this.addButton(
            this.f_21868911 = new RealmsButton(2, this.getWidth() - 135, C_98027579.m_11231687(1), 120, 20, m_05352511("mco.backup.button.download")) {
                @Override
                public void mouseClicked() {
                    C_26771633.this.m_09244525();
                }
            }
        );
        this.addButton(
            this.f_56969084 = new RealmsButton(3, this.getWidth() - 135, C_98027579.m_11231687(3), 120, 20, m_05352511("mco.backup.button.restore")) {
                @Override
                public void mouseClicked() {
                    C_26771633.this.m_91699434(C_26771633.this.f_21900089);
                }
            }
        );
        this.addButton(
            this.f_41566389 = new RealmsButton(4, this.getWidth() - 135, C_98027579.m_11231687(5), 120, 20, m_05352511("mco.backup.changes.tooltip")) {
                @Override
                public void mouseClicked() {
                    Realms.setScreen(new C_89684386(C_26771633.this, C_26771633.this.f_03339240.get(C_26771633.this.f_21900089)));
                    C_26771633.this.f_21900089 = -1;
                }
            }
        );
        this.addButton(new RealmsButton(0, this.getWidth() - 100, this.getHeight() - 35, 85, 20, m_05352511("gui.back")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(C_26771633.this.f_39468347);
            }
        });
        this.m_74837724(this.f_69272969);
        this.m_74837724(this.f_64637900 = new RealmsLabel(m_05352511("mco.configure.world.backup"), this.getWidth() / 2, 12, 16777215));
        this.m_00099044(this.f_69272969);
        this.m_49938872();
        this.m_45729157();
    }

    private void m_49938872() {
        this.f_56969084.m_55092175(this.m_50602538());
        this.f_41566389.m_55092175(this.m_38102554());
    }

    private boolean m_38102554() {
        return this.f_21900089 == -1 ? false : !this.f_03339240.get(this.f_21900089).f_33278566.isEmpty();
    }

    private boolean m_50602538() {
        return this.f_21900089 == -1 ? false : !this.f_67210067.f_69160603;
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(this.f_39468347);
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_91699434(int i) {
        if (i >= 0 && i < this.f_03339240.size() && !this.f_67210067.f_69160603) {
            this.f_21900089 = i;
            Date date = this.f_03339240.get(i).f_81390288;
            String string = DateFormat.getDateTimeInstance(3, 3).format(date);
            String string2 = C_87704077.m_73338056(System.currentTimeMillis() - date.getTime());
            String string3 = m_87326710("mco.configure.world.restore.question.line1", string, string2);
            String string4 = m_05352511("mco.configure.world.restore.question.line2");
            Realms.setScreen(new C_45790653(this, C_45790653.C_57785477.WARNING, string3, string4, true, 1));
        }
    }

    private void m_09244525() {
        String string = m_05352511("mco.configure.world.restore.download.question.line1");
        String string2 = m_05352511("mco.configure.world.restore.download.question.line2");
        Realms.setScreen(new C_45790653(this, C_45790653.C_57785477.INFO, string, string2, true, 2));
    }

    private void m_11541602() {
        C_04226737.C_76428306 c_76428306 = new C_04226737.C_76428306(
            this.f_67210067.f_78917313,
            this.f_04188197,
            this.f_67210067.f_35696117 + " (" + this.f_67210067.f_79242154.get(this.f_67210067.f_08327869).m_87784982(this.f_67210067.f_08327869) + ")",
            this
        );
        C_27571446 c_27571446 = new C_27571446(this.f_39468347.m_48297607(), c_76428306);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    @Override
    public void m_81123431(boolean bl, int i) {
        if (bl && i == 1) {
            this.m_61296397();
        } else if (i == 1) {
            this.f_21900089 = -1;
            Realms.setScreen(this);
        } else if (bl && i == 2) {
            this.m_11541602();
        } else {
            Realms.setScreen(this);
        }
    }

    private void m_61296397() {
        Backup backup = this.f_03339240.get(this.f_21900089);
        this.f_21900089 = -1;
        C_04226737.C_33016499 c_33016499 = new C_04226737.C_33016499(backup, this.f_67210067.f_78917313, this.f_39468347);
        C_27571446 c_27571446 = new C_27571446(this.f_39468347.m_48297607(), c_33016499);
        c_27571446.m_62318470();
        Realms.setScreen(c_27571446);
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_33017156 = null;
        this.renderBackground();
        this.f_69272969.m_16436240(i, j, f);
        this.f_64637900.m_75175693(this);
        this.m_77885516(m_05352511("mco.configure.world.backup"), (this.getWidth() - 150) / 2 - 90, 20, 10526880);
        if (this.f_51506560) {
            this.m_77885516(m_05352511("mco.backup.nobackups"), 20, this.getHeight() / 2 - 10, 16777215);
        }

        this.f_21868911.m_77707615(!this.f_51506560);
        super.render(i, j, f);
        if (this.f_33017156 != null) {
            this.m_16109290(this.f_33017156, i, j);
        }
    }

    protected void m_16109290(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.m_60030915(string);
            this.m_00772877(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, k, l, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_08406247 extends RealmListEntry {
        final Backup f_86499364;

        public C_08406247(Backup backup) {
            this.f_86499364 = backup;
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_74953789(this.f_86499364, k - 40, j, n, o);
        }

        private void m_74953789(Backup backup, int i, int j, int k, int l) {
            int m = backup.m_33239512() ? -8388737 : 16777215;
            C_26771633.this.m_77885516("Backup (" + C_87704077.m_73338056(System.currentTimeMillis() - backup.f_81390288.getTime()) + ")", i + 40, j + 1, m);
            C_26771633.this.m_77885516(this.m_45617198(backup.f_81390288), i + 40, j + 12, 5000268);
            int n = C_26771633.this.getWidth() - 175;
            int o = -3;
            int p = n - 10;
            int q = 0;
            if (!C_26771633.this.f_67210067.f_69160603) {
                this.m_81974586(n, j + -3, k, l);
            }

            if (!backup.f_33278566.isEmpty()) {
                this.m_13188658(p, j + 0, k, l);
            }
        }

        private String m_45617198(Date date) {
            return DateFormat.getDateTimeInstance(3, 3).format(date);
        }

        private void m_81974586(int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 12 && l >= j && l <= j + 14 && l < C_26771633.this.getHeight() - 15 && l > 32;
            RealmsScreen.m_25897787("realms:textures/gui/realms/restore_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            RealmsScreen.m_83808953(i * 2, j * 2, 0.0F, bl ? 28.0F : 0.0F, 23, 28, 23, 56);
            GlStateManager.popMatrix();
            if (bl) {
                C_26771633.this.f_33017156 = RealmsScreen.m_05352511("mco.backup.button.restore");
            }
        }

        private void m_13188658(int i, int j, int k, int l) {
            boolean bl = k >= i && k <= i + 8 && l >= j && l <= j + 8 && l < C_26771633.this.getHeight() - 15 && l > 32;
            RealmsScreen.m_25897787("realms:textures/gui/realms/plus_icon.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            RealmsScreen.m_83808953(i * 2, j * 2, 0.0F, bl ? 15.0F : 0.0F, 15, 15, 15, 30);
            GlStateManager.popMatrix();
            if (bl) {
                C_26771633.this.f_33017156 = RealmsScreen.m_05352511("mco.backup.changes.tooltip");
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_51128956 extends RealmsObjectSelectionList {
        public C_51128956() {
            super(C_26771633.this.getWidth() - 150, C_26771633.this.getHeight(), 32, C_26771633.this.getHeight() - 15, 36);
        }

        public void m_13791891(Backup backup) {
            this.m_33958347(C_26771633.this.new C_08406247(backup));
        }

        @Override
        public int m_34484173() {
            return (int)(this.m_01007253() * 0.93);
        }

        @Override
        public boolean m_41267172() {
            return C_26771633.this.m_03346955(this);
        }

        @Override
        public int m_94345432() {
            return C_26771633.this.f_03339240.size();
        }

        @Override
        public int m_73253971() {
            return this.m_94345432() * 36;
        }

        @Override
        public void m_82604020() {
            C_26771633.this.renderBackground();
        }

        @Override
        public boolean m_10802945(double d, double e, int i) {
            if (i != 0) {
                return false;
            }

            if (d < this.m_58016945() && e >= this.m_42306112() && e <= this.m_62043102()) {
                int j = this.m_01007253() / 2 - 92;
                int k = this.m_01007253();
                int l = (int)Math.floor(e - this.m_42306112()) - this.m_28572404() + this.m_81971655();
                int m = l / this.m_26910585();
                if (d >= j && d <= k && m >= 0 && l >= 0 && m < this.m_94345432()) {
                    this.m_14799550(m);
                    this.m_46177587(l, m, d, e, this.m_01007253());
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public int m_58016945() {
            return this.m_01007253() - 5;
        }

        @Override
        public void m_46177587(int i, int j, double d, double e, int k) {
            int l = this.m_01007253() - 35;
            int m = j * this.m_26910585() + 36 - this.m_81971655();
            int n = l + 10;
            int o = m - 3;
            if (d >= l && d <= l + 9 && e >= m && e <= m + 9) {
                if (!C_26771633.this.f_03339240.get(j).f_33278566.isEmpty()) {
                    C_26771633.this.f_21900089 = -1;
                    C_26771633.f_89308684 = this.m_81971655();
                    Realms.setScreen(new C_89684386(C_26771633.this, C_26771633.this.f_03339240.get(j)));
                }
            } else if (d >= n && d < n + 13 && e >= o && e < o + 15) {
                C_26771633.f_89308684 = this.m_81971655();
                C_26771633.this.m_91699434(j);
            }
        }

        @Override
        public void m_14799550(int i) {
            this.m_39866239(i);
            if (i != -1) {
                Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", C_26771633.this.f_03339240.get(i).f_81390288.toString()));
            }

            this.m_93576297(i);
        }

        public void m_93576297(int i) {
            C_26771633.this.f_21900089 = i;
            C_26771633.this.m_49938872();
        }
    }
}

