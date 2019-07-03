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
public class C_3819872 extends RealmsScreen {
    private static final Logger f_1581033 = LogManager.getLogger();
    private final RealmsScreen f_2544792;
    private String f_8656598;
    private boolean f_6117585;
    private C_3819872.C_1987745 f_3843642;
    private RealmsLabel f_4279739;
    private int f_7715926 = -1;
    private RealmsButton f_4645892;
    private RealmsButton f_9841557;

    public C_3819872(RealmsScreen realmsScreen) {
        this.f_2544792 = realmsScreen;
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_3843642 = new C_3819872.C_1987745();
        (new Thread("Realms-pending-invitations-fetcher") {
                @Override
                public void run() {
                    C_5868496 c_5868496 = C_5868496.m_9436733();

                    try {
                        List<PendingInvite> list = c_5868496.m_9021344().pendingInvites;
                        List<C_3819872.C_0565347> list2 = list.stream()
                            .map(pendingInvite -> C_3819872.this.new C_0565347(pendingInvite))
                            .collect(Collectors.toList());
                        Realms.execute(() -> C_3819872.this.f_3843642.replaceEntries(list2));
                    } catch (C_7267878 c_7267878) {
                        C_3819872.f_1581033.error("Couldn't list invites");
                    } finally {
                        C_3819872.this.f_6117585 = true;
                    }
                }
            })
            .start();
        this.buttonsAdd(
            this.f_4645892 = new RealmsButton(1, this.width() / 2 - 174, this.height() - 32, 100, 20, getLocalizedString("mco.invites.button.accept")) {
                @Override
                public void onPress() {
                    C_3819872.this.m_3006579(C_3819872.this.f_7715926);
                    C_3819872.this.f_7715926 = -1;
                    C_3819872.this.m_8483603();
                }
            }
        );
        this.buttonsAdd(new RealmsButton(0, this.width() / 2 - 50, this.height() - 32, 100, 20, getLocalizedString("gui.done")) {
            @Override
            public void onPress() {
                Realms.setScreen(new C_6161043(C_3819872.this.f_2544792));
            }
        });
        this.buttonsAdd(
            this.f_9841557 = new RealmsButton(2, this.width() / 2 + 74, this.height() - 32, 100, 20, getLocalizedString("mco.invites.button.reject")) {
                @Override
                public void onPress() {
                    C_3819872.this.m_7711327(C_3819872.this.f_7715926);
                    C_3819872.this.f_7715926 = -1;
                    C_3819872.this.m_8483603();
                }
            }
        );
        this.f_4279739 = new RealmsLabel(getLocalizedString("mco.invites.title"), this.width() / 2, 12, 16777215);
        this.addWidget(this.f_4279739);
        this.addWidget(this.f_3843642);
        this.narrateLabels();
        this.m_8483603();
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        if (i == 256) {
            Realms.setScreen(new C_6161043(this.f_2544792));
            return true;
        } else {
            return super.keyPressed(i, j, k);
        }
    }

    private void m_2849324(int i) {
        this.f_3843642.m_4035709(i);
    }

    private void m_7711327(final int i) {
        if (i < this.f_3843642.getItemCount()) {
            (new Thread("Realms-reject-invitation") {
                @Override
                public void run() {
                    try {
                        C_5868496 c_5868496 = C_5868496.m_9436733();
                        c_5868496.m_7017189(C_3819872.this.f_3843642.children().get(i).f_0342645.invitationId);
                        Realms.execute(() -> C_3819872.this.m_2849324(i));
                    } catch (C_7267878 c_7267878) {
                        C_3819872.f_1581033.error("Couldn't reject invite");
                    }
                }
            }).start();
        }
    }

    private void m_3006579(final int i) {
        if (i < this.f_3843642.getItemCount()) {
            (new Thread("Realms-accept-invitation") {
                @Override
                public void run() {
                    try {
                        C_5868496 c_5868496 = C_5868496.m_9436733();
                        c_5868496.m_0485633(C_3819872.this.f_3843642.children().get(i).f_0342645.invitationId);
                        Realms.execute(() -> C_3819872.this.m_2849324(i));
                    } catch (C_7267878 c_7267878) {
                        C_3819872.f_1581033.error("Couldn't accept invite");
                    }
                }
            }).start();
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_8656598 = null;
        this.renderBackground();
        this.f_3843642.render(i, j, f);
        this.f_4279739.render(this);
        if (this.f_8656598 != null) {
            this.m_0492576(this.f_8656598, i, j);
        }

        if (this.f_3843642.getItemCount() == 0 && this.f_6117585) {
            this.drawCenteredString(getLocalizedString("mco.invites.nopending"), this.width() / 2, this.height() / 2 - 20, 16777215);
        }

        super.render(i, j, f);
    }

    protected void m_0492576(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.fontWidth(string);
            this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, k, l, 16777215);
        }
    }

    private void m_8483603() {
        this.f_4645892.setVisible(this.m_2054327(this.f_7715926));
        this.f_9841557.setVisible(this.m_2054327(this.f_7715926));
    }

    private boolean m_2054327(int i) {
        return i != -1;
    }

    public static String m_1701686(PendingInvite pendingInvite) {
        return C_1506493.m_5054995(System.currentTimeMillis() - pendingInvite.date.getTime());
    }

    @Environment(EnvType.CLIENT)
    class C_0565347 extends RealmListEntry {
        final PendingInvite f_0342645;
        private final List<C_0324866> f_1920687;

        C_0565347(PendingInvite pendingInvite) {
            this.f_0342645 = pendingInvite;
            this.f_1920687 = Arrays.asList(new C_3819872.C_0565347.C_9315493(), new C_3819872.C_0565347.C_6515359());
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_8448876(this.f_0342645, k, j, n, o);
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            C_0324866.m_8603943(C_3819872.this.f_3843642, this, this.f_1920687, i, d, e);
            return true;
        }

        private void m_8448876(PendingInvite pendingInvite, int i, int j, int k, int l) {
            C_3819872.this.drawString(pendingInvite.worldName, i + 38, j + 1, 16777215);
            C_3819872.this.drawString(pendingInvite.worldOwnerName, i + 38, j + 12, 7105644);
            C_3819872.this.drawString(C_3819872.m_1701686(pendingInvite), i + 38, j + 24, 7105644);
            C_0324866.m_7059368(this.f_1920687, C_3819872.this.f_3843642, i, j, k, l);
            C_0637276.m_9842454(pendingInvite.worldOwnerUuid, () -> {
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                RealmsScreen.blit(i, j, 8.0F, 8.0F, 8, 8, 32, 32, 64, 64);
                RealmsScreen.blit(i, j, 40.0F, 8.0F, 8, 8, 32, 32, 64, 64);
            });
        }

        @Environment(EnvType.CLIENT)
        class C_6515359 extends C_0324866 {
            C_6515359() {
                super(15, 15, 235, 5);
            }

            @Override
            protected void m_8353294(int i, int j, boolean bl) {
                RealmsScreen.bind("realms:textures/gui/realms/reject_icon.png");
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                RealmsScreen.blit(i, j, bl ? 19.0F : 0.0F, 0.0F, 18, 18, 37, 18);
                GlStateManager.popMatrix();
                if (bl) {
                    C_3819872.this.f_8656598 = RealmsScreen.getLocalizedString("mco.invites.button.reject");
                }
            }

            @Override
            public void m_8221381(int i) {
                C_3819872.this.m_7711327(i);
            }
        }

        @Environment(EnvType.CLIENT)
        class C_9315493 extends C_0324866 {
            C_9315493() {
                super(15, 15, 215, 5);
            }

            @Override
            protected void m_8353294(int i, int j, boolean bl) {
                RealmsScreen.bind("realms:textures/gui/realms/accept_icon.png");
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                RealmsScreen.blit(i, j, bl ? 19.0F : 0.0F, 0.0F, 18, 18, 37, 18);
                GlStateManager.popMatrix();
                if (bl) {
                    C_3819872.this.f_8656598 = RealmsScreen.getLocalizedString("mco.invites.button.accept");
                }
            }

            @Override
            public void m_8221381(int i) {
                C_3819872.this.m_3006579(i);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_1987745 extends RealmsObjectSelectionList<C_3819872.C_0565347> {
        public C_1987745() {
            super(C_3819872.this.width(), C_3819872.this.height(), 32, C_3819872.this.height() - 40, 36);
        }

        public void m_4035709(int i) {
            this.remove(i);
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 36;
        }

        @Override
        public int getRowWidth() {
            return 260;
        }

        @Override
        public boolean isFocused() {
            return C_3819872.this.isFocused(this);
        }

        @Override
        public void renderBackground() {
            C_3819872.this.renderBackground();
        }

        @Override
        public void selectItem(int i) {
            this.setSelected(i);
            if (i != -1) {
                List<C_3819872.C_0565347> list = C_3819872.this.f_3843642.children();
                PendingInvite pendingInvite = list.get(i).f_0342645;
                String string = RealmsScreen.getLocalizedString("narrator.select.list.position", i + 1, list.size());
                String string2 = Realms.joinNarrations(
                    Arrays.asList(pendingInvite.worldName, pendingInvite.worldOwnerName, C_3819872.m_1701686(pendingInvite), string)
                );
                Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", string2));
            }

            this.m_8735121(i);
        }

        public void m_8735121(int i) {
            C_3819872.this.f_7715926 = i;
            C_3819872.this.m_8483603();
        }
    }
}

