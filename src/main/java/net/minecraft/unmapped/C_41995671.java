package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.realmsclient.dto.PendingInvite;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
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
public class C_41995671 extends RealmsScreen {
    private static final Logger f_45573765 = LogManager.getLogger();
    private final RealmsScreen f_01111442;
    private String f_99140844;
    private boolean f_88250258;
    private C_41995671.C_68097712 f_41431757;
    private RealmsLabel f_86950565;
    private int f_20791834 = -1;
    private RealmsButton f_65972391;
    private RealmsButton f_96658408;

    public C_41995671(RealmsScreen realmsScreen) {
        this.f_01111442 = realmsScreen;
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_41431757 = new C_41995671.C_68097712();
        (new Thread("Realms-pending-invitations-fetcher") {
                @Override
                public void run() {
                    C_57614091 c_57614091 = C_57614091.m_16096503();

                    try {
                        List<PendingInvite> list = c_57614091.m_00892144().f_82597699;
                        List<C_41995671.C_51156731> list2 = list.stream()
                            .map(pendingInvite -> C_41995671.this.new C_51156731(pendingInvite))
                            .collect(Collectors.toList());
                        Realms.m_20015322(() -> C_41995671.this.f_41431757.m_06796118(list2));
                    } catch (C_83700169 c_83700169) {
                        C_41995671.f_45573765.error("Couldn't list invites");
                    } finally {
                        C_41995671.this.f_88250258 = true;
                    }
                }
            })
            .start();
        this.addButton(
            this.f_65972391 = new RealmsButton(1, this.getWidth() / 2 - 174, this.getHeight() - 32, 100, 20, m_05352511("mco.invites.button.accept")) {
                @Override
                public void mouseClicked() {
                    C_41995671.this.m_45457694(C_41995671.this.f_20791834);
                    C_41995671.this.f_20791834 = -1;
                    C_41995671.this.m_55807601();
                }
            }
        );
        this.addButton(new RealmsButton(0, this.getWidth() / 2 - 50, this.getHeight() - 32, 100, 20, m_05352511("gui.done")) {
            @Override
            public void mouseClicked() {
                Realms.setScreen(new C_09149518(C_41995671.this.f_01111442));
            }
        });
        this.addButton(
            this.f_96658408 = new RealmsButton(2, this.getWidth() / 2 + 74, this.getHeight() - 32, 100, 20, m_05352511("mco.invites.button.reject")) {
                @Override
                public void mouseClicked() {
                    C_41995671.this.m_61285820(C_41995671.this.f_20791834);
                    C_41995671.this.f_20791834 = -1;
                    C_41995671.this.m_55807601();
                }
            }
        );
        this.f_86950565 = new RealmsLabel(m_05352511("mco.invites.title"), this.getWidth() / 2, 12, 16777215);
        this.m_74837724(this.f_86950565);
        this.m_74837724(this.f_41431757);
        this.m_45729157();
        this.m_55807601();
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(new C_09149518(this.f_01111442));
            return true;
        } else {
            return super.m_56852870(i, j, k);
        }
    }

    private void m_36652653(int i) {
        this.f_41431757.m_14944902(i);
    }

    private void m_61285820(final int i) {
        if (i < this.f_41431757.m_94345432()) {
            (new Thread("Realms-reject-invitation") {
                @Override
                public void run() {
                    try {
                        C_57614091 c_57614091 = C_57614091.m_16096503();
                        c_57614091.m_21948637(C_41995671.this.f_41431757.m_13646062().get(i).f_42707333.f_51094444);
                        Realms.m_20015322(() -> C_41995671.this.m_36652653(i));
                    } catch (C_83700169 c_83700169) {
                        C_41995671.f_45573765.error("Couldn't reject invite");
                    }
                }
            }).start();
        }
    }

    private void m_45457694(final int i) {
        if (i < this.f_41431757.m_94345432()) {
            (new Thread("Realms-accept-invitation") {
                @Override
                public void run() {
                    try {
                        C_57614091 c_57614091 = C_57614091.m_16096503();
                        c_57614091.m_69036031(C_41995671.this.f_41431757.m_13646062().get(i).f_42707333.f_51094444);
                        Realms.m_20015322(() -> C_41995671.this.m_36652653(i));
                    } catch (C_83700169 c_83700169) {
                        C_41995671.f_45573765.error("Couldn't accept invite");
                    }
                }
            }).start();
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_99140844 = null;
        this.renderBackground();
        this.f_41431757.m_16436240(i, j, f);
        this.f_86950565.m_75175693(this);
        if (this.f_99140844 != null) {
            this.m_87204917(this.f_99140844, i, j);
        }

        if (this.f_41431757.m_94345432() == 0 && this.f_88250258) {
            this.drawCenteredString(m_05352511("mco.invites.nopending"), this.getWidth() / 2, this.getHeight() / 2 - 20, 16777215);
        }

        super.render(i, j, f);
    }

    protected void m_87204917(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.m_60030915(string);
            this.m_00772877(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, k, l, 16777215);
        }
    }

    private void m_55807601() {
        this.f_65972391.m_55092175(this.m_82086174(this.f_20791834));
        this.f_96658408.m_55092175(this.m_82086174(this.f_20791834));
    }

    private boolean m_82086174(int i) {
        return i != -1;
    }

    public static String m_16680913(PendingInvite pendingInvite) {
        return C_87704077.m_73338056(System.currentTimeMillis() - pendingInvite.f_10808106.getTime());
    }

    @Environment(EnvType.CLIENT)
    class C_51156731 extends RealmListEntry {
        final PendingInvite f_42707333;
        private final List<C_45083856> f_78864902;

        C_51156731(PendingInvite pendingInvite) {
            this.f_42707333 = pendingInvite;
            this.f_78864902 = Arrays.asList(new C_41995671.C_51156731.C_46165634(), new C_41995671.C_51156731.C_05241425());
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_33370299(this.f_42707333, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_45083856.m_67728536(C_41995671.this.f_41431757, this, this.f_78864902, i, d, e);
            return true;
        }

        private void m_33370299(PendingInvite pendingInvite, int i, int j, int k, int l) {
            C_41995671.this.m_77885516(pendingInvite.f_71072937, i + 38, j + 1, 16777215);
            C_41995671.this.m_77885516(pendingInvite.f_28731862, i + 38, j + 12, 7105644);
            C_41995671.this.m_77885516(C_41995671.m_16680913(pendingInvite), i + 38, j + 24, 7105644);
            C_45083856.m_38525418(this.f_78864902, C_41995671.this.f_41431757, i, j, k, l);
            C_92564577.m_79902059(pendingInvite.f_01126133, () -> {
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                RealmsScreen.m_33853223(i, j, 8.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                RealmsScreen.m_33853223(i, j, 40.0F, 8.0F, 8, 8, 32, 32, 64, 64);
            });
        }

        @Environment(EnvType.CLIENT)
        class C_05241425 extends C_45083856 {
            C_05241425() {
                super(15, 15, 235, 5);
            }

            @Override
            protected void m_24473056(int i, int j, boolean bl) {
                RealmsScreen.m_25897787("realms:textures/gui/realms/reject_icon.png");
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                RealmsScreen.m_83808953(i, j, bl ? 19.0F : 0.0F, 0.0F, 18, 18, 37, 18);
                GlStateManager.popMatrix();
                if (bl) {
                    C_41995671.this.f_99140844 = RealmsScreen.m_05352511("mco.invites.button.reject");
                }
            }

            @Override
            public void m_08566410(int i) {
                C_41995671.this.m_61285820(i);
            }
        }

        @Environment(EnvType.CLIENT)
        class C_46165634 extends C_45083856 {
            C_46165634() {
                super(15, 15, 215, 5);
            }

            @Override
            protected void m_24473056(int i, int j, boolean bl) {
                RealmsScreen.m_25897787("realms:textures/gui/realms/accept_icon.png");
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                RealmsScreen.m_83808953(i, j, bl ? 19.0F : 0.0F, 0.0F, 18, 18, 37, 18);
                GlStateManager.popMatrix();
                if (bl) {
                    C_41995671.this.f_99140844 = RealmsScreen.m_05352511("mco.invites.button.accept");
                }
            }

            @Override
            public void m_08566410(int i) {
                C_41995671.this.m_45457694(i);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_68097712 extends RealmsObjectSelectionList<C_41995671.C_51156731> {
        public C_68097712() {
            super(C_41995671.this.getWidth(), C_41995671.this.getHeight(), 32, C_41995671.this.getHeight() - 40, 36);
        }

        public void m_14944902(int i) {
            this.m_07886666(i);
        }

        @Override
        public int m_73253971() {
            return this.m_94345432() * 36;
        }

        @Override
        public int m_34484173() {
            return 260;
        }

        @Override
        public boolean m_41267172() {
            return C_41995671.this.m_03346955(this);
        }

        @Override
        public void m_82604020() {
            C_41995671.this.renderBackground();
        }

        @Override
        public void m_14799550(int i) {
            this.m_39866239(i);
            if (i != -1) {
                List<C_41995671.C_51156731> list = C_41995671.this.f_41431757.m_13646062();
                PendingInvite pendingInvite = list.get(i).f_42707333;
                String string = RealmsScreen.m_87326710("narrator.select.list.position", i + 1, list.size());
                String string2 = Realms.m_40604236(
                    Arrays.asList(pendingInvite.f_71072937, pendingInvite.f_28731862, C_41995671.m_16680913(pendingInvite), string)
                );
                Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", string2));
            }

            this.m_80441686(i);
        }

        public void m_80441686(int i) {
            C_41995671.this.f_20791834 = i;
            C_41995671.this.m_55807601();
        }
    }
}

