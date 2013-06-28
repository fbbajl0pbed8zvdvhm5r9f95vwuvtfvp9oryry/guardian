package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_394;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SettingsScreen extends Screen {
    private static final GameOption[] field_1216 = new GameOption[]{
        GameOption.MUSIC, GameOption.SOUND, GameOption.INVERT_MOUSE, GameOption.SENSITIVITY, GameOption.FOV, GameOption.DIFFICULTY, GameOption.TOUCHSCREEN
    };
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
        this.title = I18n.method_5933("options.title");

        for (GameOption var5 : field_1216) {
            if (var5.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var5.method_882(),
                            this.width / 2 - 155 + var1 % 2 * 160,
                            this.height / 6 - 12 + 24 * (var1 >> 1),
                            var5,
                            this.options.getStringOption(var5),
                            this.options.getFLoatOption(var5)
                        )
                    );
            } else {
                OptionButtonWidget var6 = new OptionButtonWidget(
                    var5.method_882(), this.width / 2 - 155 + var1 % 2 * 160, this.height / 6 - 12 + 24 * (var1 >> 1), var5, this.options.getStringOption(var5)
                );
                if (var5 == GameOption.DIFFICULTY && this.client.world != null && this.client.world.getLevelProperties().isHardcore()) {
                    var6.active = false;
                    var6.message = I18n.method_5933("options.difficulty") + ": " + I18n.method_5933("options.difficulty.hardcore");
                }

                this.buttons.add(var6);
            }

            var1++;
        }

        this.buttons.add(new ButtonWidget(101, this.width / 2 - 152, this.height / 6 + 96 - 6, 150, 20, I18n.method_5933("options.video")));
        this.buttons.add(new ButtonWidget(100, this.width / 2 + 2, this.height / 6 + 96 - 6, 150, 20, I18n.method_5933("options.controls")));
        this.buttons.add(new ButtonWidget(102, this.width / 2 - 152, this.height / 6 + 120 - 6, 150, 20, I18n.method_5933("options.language")));
        this.buttons.add(new ButtonWidget(103, this.width / 2 + 2, this.height / 6 + 120 - 6, 150, 20, I18n.method_5933("options.multiplayer.title")));
        this.buttons.add(new ButtonWidget(105, this.width / 2 - 152, this.height / 6 + 144 - 6, 150, 20, I18n.method_5933("options.resourcepack")));
        this.buttons.add(new ButtonWidget(104, this.width / 2 + 2, this.height / 6 + 144 - 6, 150, 20, I18n.method_5933("options.snooper.view")));
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, I18n.method_5933("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.message = this.options.getStringOption(GameOption.method_880(var1.id));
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
                this.client.setScreen(new ResourcePackScreen(this, this.options));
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

