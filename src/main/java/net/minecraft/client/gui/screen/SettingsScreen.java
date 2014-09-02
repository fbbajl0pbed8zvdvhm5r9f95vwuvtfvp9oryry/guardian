package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4742;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.options.SkinOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.LockButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Difficulty;

@Environment(EnvType.CLIENT)
public class SettingsScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final GameOption[] field_1216 = new GameOption[]{GameOption.FOV};
    private final Screen parent;
    private final GameOptions options;
    private ButtonWidget difficultyButton;
    private LockButtonWidget lockDifficultyButton;
    protected String title = "Options";

    public SettingsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        int var1 = 0;
        this.title = I18n.translate("options.title");

        for (GameOption var5 : field_1216) {
            if (var5.method_879()) {
                this.buttons
                    .add(new OptionSliderWidget(var5.method_882(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5));
            } else {
                OptionButtonWidget var6 = new OptionButtonWidget(
                    var5.method_882(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5, this.options.getStringOption(var5)
                );
                this.buttons.add(var6);
            }

            var1++;
        }

        if (this.client.world != null) {
            Difficulty var7 = this.client.world.getGlobalDifficulty();
            this.difficultyButton = new ButtonWidget(
                108, this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), 150, 20, this.getDifficultyButtonText(var7)
            );
            this.buttons.add(this.difficultyButton);
            if (this.client.isInSingleplayer() && !this.client.world.getLevelProperties().isHardcore()) {
                this.difficultyButton.setWidth(this.difficultyButton.getWidth() - 20);
                this.lockDifficultyButton = new LockButtonWidget(109, this.difficultyButton.x + this.difficultyButton.getWidth(), this.difficultyButton.y);
                this.buttons.add(this.lockDifficultyButton);
                this.lockDifficultyButton.setLocked(this.client.world.getLevelProperties().isDifficultyLocked());
                this.lockDifficultyButton.active = !this.lockDifficultyButton.isLocked();
                this.difficultyButton.active = !this.lockDifficultyButton.isLocked();
            } else {
                this.difficultyButton.active = false;
            }
        }

        this.buttons.add(new ButtonWidget(110, this.width / 2 - 155, this.height / 6 + 48 - 6, 150, 20, I18n.translate("options.skinCustomisation")));
        this.buttons.add(new class_4742(this, 8675309, this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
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

    public String getDifficultyButtonText(Difficulty var1) {
        LiteralText var2 = new LiteralText("");
        var2.append(new TranslatableText("options.difficulty"));
        var2.append(": ");
        var2.append(new TranslatableText(var1.getName()));
        return var2.asFormattedString();
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        this.client.setScreen(this);
        if (var2 == 109 && var1 && this.client.world != null) {
            this.client.world.getLevelProperties().setDifficultyLocked(true);
            this.lockDifficultyButton.setLocked(true);
            this.lockDifficultyButton.active = false;
            this.difficultyButton.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                GameOption var2 = ((OptionButtonWidget)var1).method_1088();
                this.options.setOption(var2, 1);
                var1.message = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 108) {
                this.client.world.getLevelProperties().setDifficulty(Difficulty.byOrdinal(this.client.world.getGlobalDifficulty().getId() + 1));
                this.difficultyButton.message = this.getDifficultyButtonText(this.client.world.getGlobalDifficulty());
            }

            if (var1.id == 109) {
                this.client
                    .setScreen(
                        new ConfirmScreen(
                            this,
                            new TranslatableText("difficulty.lock.title").asFormattedString(),
                            new TranslatableText(
                                    "difficulty.lock.question", new TranslatableText(this.client.world.getLevelProperties().getDifficulty().getName())
                                )
                                .asFormattedString(),
                            109
                        )
                    );
            }

            if (var1.id == 110) {
                this.client.options.save();
                this.client.setScreen(new SkinOptionsScreen(this));
            }

            if (var1.id == 8675309) {
                this.client.gameRenderer.superSecretSettings();
            }

            if (var1.id == 101) {
                this.client.options.save();
                this.client.setScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.client.options.save();
                this.client.setScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.client.options.save();
                this.client.setScreen(new LanguageOptionsScreen(this, this.options, this.client.getLanguageManager()));
            }

            if (var1.id == 103) {
                this.client.options.save();
                this.client.setScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.client.options.save();
                this.client.setScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.client.options.save();
                this.client.setScreen(this.parent);
            }

            if (var1.id == 105) {
                this.client.options.save();
                this.client.setScreen(new ResourcePackScreen(this));
            }

            if (var1.id == 106) {
                this.client.options.save();
                this.client.setScreen(new SoundsScreen(this, this.options));
            }

            if (var1.id == 107) {
                this.client.options.save();
                TwitchStreamProvider var3 = this.client.getTwitchStreamProvider();
                if (var3.isLoginSuccessful() && var3.isRunning()) {
                    this.client.setScreen(new StreamScreen(this, this.options));
                } else {
                    TwitchErrorScreen.openNew(this);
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

