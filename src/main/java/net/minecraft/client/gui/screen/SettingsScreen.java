package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1813;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.TwitchStreamProvider;

@Environment(EnvType.CLIENT)
public class SettingsScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final GameOption[] field_1216 = new GameOption[]{GameOption.FOV, GameOption.DIFFICULTY};
    private final Screen parent;
    private final GameOptions options;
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
                if (var5 == GameOption.DIFFICULTY && this.minecraft.world != null && this.minecraft.world.getLevelProperties().isHardcore()) {
                    var6.active = false;
                    var6.msg = I18n.translate("options.difficulty") + ": " + I18n.translate("options.difficulty.hardcore");
                }

                this.buttons.add(var6);
            }

            var1++;
        }

        this.buttons.add(new class_1813(this, 8675309, this.width / 2 + 5, this.height / 6 + 48 - 6, 150, 20, "Super Secret Settings..."));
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

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.msg = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 8675309) {
                this.minecraft.gameRenderer.superSecretSettings();
            }

            if (var1.id == 101) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new LanguageOptionsScreen(this, this.options, this.minecraft.getLanguageManager()));
            }

            if (var1.id == 103) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.minecraft.options.save();
                this.minecraft.setScreen(this.parent);
            }

            if (var1.id == 105) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new ResourcePackScreen(this));
            }

            if (var1.id == 106) {
                this.minecraft.options.save();
                this.minecraft.setScreen(new SoundsScreen(this, this.options));
            }

            if (var1.id == 107) {
                this.minecraft.options.save();
                TwitchStreamProvider var2 = this.minecraft.getTwitchStreamProvider();
                if (var2.isLoginSuccessful() && var2.isRunning()) {
                    this.minecraft.setScreen(new StreamScreen(this, this.options));
                } else {
                    TwitchErrorScreen.openNew(this);
                }
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215);
        super.render(var1, var2, var3);
    }
}

