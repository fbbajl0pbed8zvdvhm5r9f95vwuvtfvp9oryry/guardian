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
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;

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
        Language var1 = Language.getInstance();
        int var2 = 0;
        this.title = var1.translate("options.title");

        for (GameOption var6 : field_1216) {
            if (var6.method_879()) {
                this.buttons
                    .add(
                        new class_394(
                            var6.method_882(),
                            this.width / 2 - 155 + var2 % 2 * 160,
                            this.height / 6 - 12 + 24 * (var2 >> 1),
                            var6,
                            this.options.getStringOption(var6),
                            this.options.getFLoatOption(var6)
                        )
                    );
            } else {
                OptionButtonWidget var7 = new OptionButtonWidget(
                    var6.method_882(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6, this.options.getStringOption(var6)
                );
                if (var6 == GameOption.DIFFICULTY && this.mc.world != null && this.mc.world.getLevelProperties().isHardcore()) {
                    var7.active = false;
                    var7.message = CommonI18n.translate("options.difficulty") + ": " + CommonI18n.translate("options.difficulty.hardcore");
                }

                this.buttons.add(var7);
            }

            var2++;
        }

        this.buttons.add(new ButtonWidget(101, this.width / 2 - 152, this.height / 6 + 96 - 6, 150, 20, var1.translate("options.video")));
        this.buttons.add(new ButtonWidget(100, this.width / 2 + 2, this.height / 6 + 96 - 6, 150, 20, var1.translate("options.controls")));
        this.buttons.add(new ButtonWidget(102, this.width / 2 - 152, this.height / 6 + 120 - 6, 150, 20, var1.translate("options.language")));
        this.buttons.add(new ButtonWidget(103, this.width / 2 + 2, this.height / 6 + 120 - 6, 150, 20, var1.translate("options.multiplayer.title")));
        this.buttons.add(new ButtonWidget(105, this.width / 2 - 152, this.height / 6 + 144 - 6, 150, 20, var1.translate("options.texture.pack")));
        this.buttons.add(new ButtonWidget(104, this.width / 2 + 2, this.height / 6 + 144 - 6, 150, 20, var1.translate("options.snooper.view")));
        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, var1.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
                this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
                var1.message = this.options.getStringOption(GameOption.method_880(var1.id));
            }

            if (var1.id == 101) {
                this.mc.options.save();
                this.mc.openScreen(new VideoOptionsScreen(this, this.options));
            }

            if (var1.id == 100) {
                this.mc.options.save();
                this.mc.openScreen(new ControlsOptionsScreen(this, this.options));
            }

            if (var1.id == 102) {
                this.mc.options.save();
                this.mc.openScreen(new LanguageOptionsScreen(this, this.options));
            }

            if (var1.id == 103) {
                this.mc.options.save();
                this.mc.openScreen(new ChatOptionsScreen(this, this.options));
            }

            if (var1.id == 104) {
                this.mc.options.save();
                this.mc.openScreen(new SnooperScreen(this, this.options));
            }

            if (var1.id == 200) {
                this.mc.options.save();
                this.mc.openScreen(this.parent);
            }

            if (var1.id == 105) {
                this.mc.options.save();
                this.mc.openScreen(new ResourcePackScreen(this, this.options));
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

