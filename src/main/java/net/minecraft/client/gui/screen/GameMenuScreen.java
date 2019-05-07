package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class GameMenuScreen extends Screen {
    private final boolean f_0110758;

    public GameMenuScreen(boolean bl) {
        super(bl ? new TranslatableText("menu.game") : new TranslatableText("menu.paused"));
        this.f_0110758 = bl;
    }

    @Override
    protected void init() {
        if (this.f_0110758) {
            this.m_3953737();
        }
    }

    private void m_3953737() {
        int i = -16;
        int j = 98;
        this.addButton(new C_0818095(this.width / 2 - 102, this.height / 4 + 24 + -16, 204, 20, I18n.translate("menu.returnToGame"), c_0818095x -> {
            this.minecraft.openScreen(null);
            this.minecraft.mouseHandler.grabMouse();
        }));
        this.addButton(
            new C_0818095(
                this.width / 2 - 102,
                this.height / 4 + 48 + -16,
                98,
                20,
                I18n.translate("gui.advancements"),
                c_0818095x -> this.minecraft.openScreen(new AdvancementsScreen(this.minecraft.player.networkHandler.getAdvancements()))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 4,
                this.height / 4 + 48 + -16,
                98,
                20,
                I18n.translate("gui.stats"),
                c_0818095x -> this.minecraft.openScreen(new StatsScreen(this, this.minecraft.player.getStats()))
            )
        );
        String string = SharedConstants.m_0171173().isStable() ? "https://aka.ms/javafeedback?ref=game" : "https://aka.ms/snapshotfeedback?ref=game";
        this.addButton(
            new C_0818095(
                this.width / 2 - 102,
                this.height / 4 + 72 + -16,
                98,
                20,
                I18n.translate("menu.sendFeedback"),
                c_0818095x -> this.minecraft.openScreen(new ConfirmChatLinkScreen(bl -> {
                    if (bl) {
                        Utils.getOS().openUri(string);
                    }

                    this.minecraft.openScreen(this);
                }, string, true))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 + 4,
                this.height / 4 + 72 + -16,
                98,
                20,
                I18n.translate("menu.reportBugs"),
                c_0818095x -> this.minecraft.openScreen(new ConfirmChatLinkScreen(bl -> {
                    if (bl) {
                        Utils.getOS().openUri("https://aka.ms/snapshotbugs?ref=game");
                    }

                    this.minecraft.openScreen(this);
                }, "https://aka.ms/snapshotbugs?ref=game", true))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 102,
                this.height / 4 + 96 + -16,
                98,
                20,
                I18n.translate("menu.options"),
                c_0818095x -> this.minecraft.openScreen(new OptionsScreen(this, this.minecraft.options))
            )
        );
        C_0818095 c_0818095 = this.addButton(
            new C_0818095(
                this.width / 2 + 4,
                this.height / 4 + 96 + -16,
                98,
                20,
                I18n.translate("menu.shareToLan"),
                c_0818095x -> this.minecraft.openScreen(new OpenToLanScreen(this))
            )
        );
        c_0818095.active = this.minecraft.isSingleplayer() && !this.minecraft.getServer().isPublished();
        C_0818095 c_08180952 = this.addButton(
            new C_0818095(this.width / 2 - 102, this.height / 4 + 120 + -16, 204, 20, I18n.translate("menu.returnToMenu"), c_0818095x -> {
                boolean bl = this.minecraft.isIntegratedServerRunning();
                boolean bl2 = this.minecraft.isConnectedToRealms();
                c_0818095x.active = false;
                this.minecraft.world.disconnect();
                if (bl) {
                    this.minecraft.m_5835499(new GenericDirtMessageScreen(new TranslatableText("menu.savingLevel")));
                } else {
                    this.minecraft.m_7845933();
                }

                if (bl) {
                    this.minecraft.openScreen(new TitleScreen());
                } else if (bl2) {
                    RealmsBridge realmsBridge = new RealmsBridge();
                    realmsBridge.switchToRealms(new TitleScreen());
                } else {
                    this.minecraft.openScreen(new MultiplayerScreen(new TitleScreen()));
                }
            })
        );
        if (!this.minecraft.isIntegratedServerRunning()) {
            c_08180952.setMessage(I18n.translate("menu.disconnect"));
        }
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.f_0110758) {
            this.renderBackground();
            this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 40, 16777215);
        } else {
            this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 10, 16777215);
        }

        super.render(i, j, f);
    }
}

