package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SkinCustomizationScreen;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.screen.SoundsScreen;
import net.minecraft.client.gui.screen.StreamUnavailableScreen;
import net.minecraft.client.gui.screen.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LockButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Difficulty;

@Environment(EnvType.CLIENT)
public class OptionsScreen extends Screen implements ConfirmationListener {
    private static final GameOptions__Option[] RENDER_OPTIONS = new GameOptions__Option[]{GameOptions__Option.FOV};
    private final Screen parent;
    private final GameOptions options;
    private ButtonWidget difficultyButton;
    private LockButtonWidget lockButton;
    protected String title = "Options";

    public OptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.title");

        for (GameOptions__Option var5 : RENDER_OPTIONS) {
            if (var5.isFloat()) {
                this.buttons.add(new OptionSliderWidget(var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5));
            } else {
                OptionButtonWidget var6 = new OptionButtonWidget(
                    var5.getId(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5, this.options.getAsString(var5)
                );
                this.buttons.add(var6);
            }

            var1++;
        }

        if (this.minecraft.world != null) {
            Difficulty var7 = this.minecraft.world.getDifficulty();
            this.difficultyButton = new ButtonWidget(
                108, this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), 150, 20, this.getButtonLabel(var7)
            );
            this.buttons.add(this.difficultyButton);
            if (this.minecraft.isSingleplayer() && !this.minecraft.world.getData().isHardcore()) {
                this.difficultyButton.setWidth(this.difficultyButton.getWidth() - 20);
                this.lockButton = new LockButtonWidget(109, this.difficultyButton.x + this.difficultyButton.getWidth(), this.difficultyButton.y);
                this.buttons.add(this.lockButton);
                this.lockButton.setLocked(this.minecraft.world.getData().isDifficultyLocked());
                this.lockButton.active = !this.lockButton.isLocked();
                this.difficultyButton.active = !this.lockButton.isLocked();
            } else {
                this.difficultyButton.active = false;
            }
        }

        this.buttons.add(new ButtonWidget(110, this.width / 2 - 155, this.height / 6 + 48 - 6, 150, 20, I18n.translate("options.skinCustomisation")));
        this.buttons.add(new OptionsScreen__90763435(this, 8675309, this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
        this.buttons.add(new ButtonWidget(106, this.width / 2 - 155, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.sounds")));
        this.buttons.add(new ButtonWidget(107, this.width / 2 + 5, this.height / 6 + 72 - 6, 150, 20, I18n.translate("options.stream")));
        this.buttons.add(new ButtonWidget(101, this.width / 2 - 155, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.video")));
        this.buttons.add(new ButtonWidget(100, this.width / 2 + 5, this.height / 6 + 96 - 6, 150, 20, I18n.translate("options.controls")));
        this.buttons.add(new ButtonWidget(102, this.width / 2 - 155, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.language")));
        this.buttons.add(new ButtonWidget(103, this.width / 2 + 5, this.height / 6 + 120 - 6, 150, 20, I18n.translate("options.multiplayer.title")));
        this.buttons.add(new ButtonWidget(105, this.width / 2 - 155, this.height / 6 + 144 - 6, 150, 20, I18n.translate("options.resourcepack")));
        this.buttons.add(new ButtonWidget(104, this.width / 2 + 5, this.height / 6 + 144 - 6, 150, 20, I18n.translate("options.snooper.view")));
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.translate("gui.done")));
    }

    public String getButtonLabel(Difficulty var1) {
        LiteralText var2 = new LiteralText("");
        var2.append(new TranslatableText("options.difficulty"));
        var2.append(": ");
        var2.append(new TranslatableText(var1.getKey()));
        return var2.getFormattedString();
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.minecraft.openScreen(this);
        if (var2 == 109 && var1 && this.minecraft.world != null) {
            this.minecraft.world.getData().setDifficultyLocked(true);
            this.lockButton.setLocked(true);
            this.lockButton.active = false;
            this.difficultyButton.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                GameOptions__Option var2 = ((OptionButtonWidget)var1).getOption();
                this.options.set(var2, 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
            }

            if (var1.id == 108) {
                this.minecraft.world.getData().setDifficulty(Difficulty.byId(this.minecraft.world.getDifficulty().getId() + 1));
                this.difficultyButton.message = this.getButtonLabel(this.minecraft.world.getDifficulty());
            }

            if (var1.id == 109) {
                this.minecraft
                    .openScreen(
                        new ConfirmScreen(
                            this,
                            new TranslatableText("difficulty.lock.title").getFormattedString(),
                            new TranslatableText("difficulty.lock.question", new TranslatableText(this.minecraft.world.getData().getDifficulty().getKey()))
                                .getFormattedString(),
                            109
                        )
                    );
            }

            if (var1.id == 110) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new SkinCustomizationScreen(this));
            }

            if (var1.id == 8675309) {
                this.minecraft.gameRenderer.nextShader();
            }

            if (var1.id == 101) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new LanguageOptionsScreen(this, this.options, this.minecraft.getLanguageManager()));
            }

            if (var1.id == 103) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.openScreen(this.parent);
            }

            if (var1.id == 105) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new ResourcePacksScreen(this));
            }

            if (var1.id == 106) {
                this.minecraft.options.save();
                this.minecraft.openScreen(new SoundsScreen(this, this.options));
            }

            if (var1.id == 107) {
                this.minecraft.options.save();
                TwitchStream var3 = this.minecraft.getTwitchStream();
                if (var3.canBroadcast() && var3.m_47846141()) {
                    this.minecraft.openScreen(new TwitchOptionsScreen(this, this.options));
                } else {
                    StreamUnavailableScreen.m_90754652(this);
                }
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 15, 16777215);
        super.render(var1, var2, var3);
    }
}

