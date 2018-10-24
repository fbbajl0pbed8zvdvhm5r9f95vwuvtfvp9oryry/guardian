package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.util.Utils;

@Environment(EnvType.CLIENT)
public class GameMenuScreen extends Screen {
    @Override
    protected void init() {
        int i = -16;
        int j = 98;
        ButtonWidget buttonWidget = this.addButton(
            new ButtonWidget(1, this.width / 2 - 102, this.height / 4 + 120 + -16, 204, 20, I18n.translate("menu.returnToMenu")) {
                @Override
                public void click(double d, double e) {
                    boolean bl = GameMenuScreen.this.minecraft.isIntegratedServerRunning();
                    boolean bl2 = GameMenuScreen.this.minecraft.isConnectedToRealms();
                    this.active = false;
                    GameMenuScreen.this.minecraft.world.disconnect();
                    if (bl) {
                        GameMenuScreen.this.minecraft.setWorld(null, new GenericDirtMessageScreen(I18n.translate("menu.savingLevel")));
                    } else {
                        GameMenuScreen.this.minecraft.setWorld(null);
                    }

                    if (bl) {
                        GameMenuScreen.this.minecraft.openScreen(new TitleScreen());
                    } else if (bl2) {
                        RealmsBridge realmsBridge = new RealmsBridge();
                        realmsBridge.createMainMenuScreen(new TitleScreen());
                    } else {
                        GameMenuScreen.this.minecraft.openScreen(new MultiplayerScreen(new TitleScreen()));
                    }
                }
            }
        );
        if (!this.minecraft.isIntegratedServerRunning()) {
            buttonWidget.message = I18n.translate("menu.disconnect");
        }

        this.addButton(new ButtonWidget(4, this.width / 2 - 102, this.height / 4 + 24 + -16, 204, 20, I18n.translate("menu.returnToGame")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(null);
                GameMenuScreen.this.minecraft.mouseHandler.grabMouse();
            }
        });
        this.addButton(new ButtonWidget(0, this.width / 2 - 102, this.height / 4 + 96 + -16, 98, 20, I18n.translate("menu.options")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(new OptionsScreen(GameMenuScreen.this, GameMenuScreen.this.minecraft.options));
            }
        });
        ButtonWidget buttonWidget2 = this.addButton(
            new ButtonWidget(7, this.width / 2 + 4, this.height / 4 + 96 + -16, 98, 20, I18n.translate("menu.shareToLan")) {
                @Override
                public void click(double d, double e) {
                    GameMenuScreen.this.minecraft.openScreen(new OpenToLanScreen(GameMenuScreen.this));
                }
            }
        );
        buttonWidget2.active = this.minecraft.isSingleplayer() && !this.minecraft.getServer().isPublished();
        this.addButton(new ButtonWidget(5, this.width / 2 - 102, this.height / 4 + 48 + -16, 98, 20, I18n.translate("gui.advancements")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(new AdvancementsScreen(GameMenuScreen.this.minecraft.player.networkHandler.getAdvancements()));
            }
        });
        this.addButton(new ButtonWidget(6, this.width / 2 + 4, this.height / 4 + 48 + -16, 98, 20, I18n.translate("gui.stats")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(new StatsScreen(GameMenuScreen.this, GameMenuScreen.this.minecraft.player.getStats()));
            }
        });
        this.addButton(new ButtonWidget(8, this.width / 2 - 102, this.height / 4 + 72 + -16, 98, 20, I18n.translate("menu.sendFeedback")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(new ConfirmChatLinkScreen((bl, i) -> {
                    if (bl) {
                        Utils.getOS().openUri("https://aka.ms/snapshotfeedback?ref=game");
                    }

                    GameMenuScreen.this.minecraft.openScreen(GameMenuScreen.this);
                }, "https://aka.ms/snapshotfeedback?ref=game", 0, true));
            }
        });
        this.addButton(new ButtonWidget(9, this.width / 2 + 4, this.height / 4 + 72 + -16, 98, 20, I18n.translate("menu.reportBugs")) {
            @Override
            public void click(double d, double e) {
                GameMenuScreen.this.minecraft.openScreen(new ConfirmChatLinkScreen((bl, i) -> {
                    if (bl) {
                        Utils.getOS().openUri("https://aka.ms/snapshotbugs?ref=game");
                    }

                    GameMenuScreen.this.minecraft.openScreen(GameMenuScreen.this);
                }, "https://aka.ms/snapshotbugs?ref=game", 0, true));
            }
        });
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("menu.game"), this.width / 2, 40, 16777215);
        super.render(i, j, f);
    }
}

