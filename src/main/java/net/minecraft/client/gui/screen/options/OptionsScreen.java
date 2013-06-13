package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ResourcePacksScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SnooperScreen;
import net.minecraft.client.gui.screen.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;

@Environment(EnvType.CLIENT)
public class OptionsScreen extends Screen {
    private static final GameOptions__Option[] RENDER_OPTIONS = new GameOptions__Option[]{
        GameOptions__Option.MUSIC,
        GameOptions__Option.SOUND,
        GameOptions__Option.INVERT_MOUSE,
        GameOptions__Option.SENSITIVITY,
        GameOptions__Option.FOV,
        GameOptions__Option.DIFFICULTY,
        GameOptions__Option.TOUCHSCREEN
    };
    private final Screen parent;
    private final GameOptions options;
    protected String title = "Options";

    public OptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        int var2 = 0;
        this.title = var1.translate("options.title");

        for (GameOptions__Option var6 : RENDER_OPTIONS) {
            if (var6.isFloat()) {
                this.buttons
                    .add(
                        new OptionSliderWidget(
                            var6.getId(),
                            this.width / 2 - 155 + var2 % 2 * 160,
                            this.height / 6 - 12 + 24 * (var2 >> 1),
                            var6,
                            this.options.getAsString(var6),
                            this.options.getFloat(var6)
                        )
                    );
            } else {
                OptionButtonWidget var7 = new OptionButtonWidget(
                    var6.getId(), this.width / 2 - 155 + var2 % 2 * 160, this.height / 6 - 12 + 24 * (var2 >> 1), var6, this.options.getAsString(var6)
                );
                if (var6 == GameOptions__Option.DIFFICULTY && this.minecraft.world != null && this.minecraft.world.getData().isHardcore()) {
                    var7.active = false;
                    var7.message = I18n.translate("options.difficulty") + ": " + I18n.translate("options.difficulty.hardcore");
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
                this.options.set(((OptionButtonWidget)var1).getOption(), 1);
                var1.message = this.options.getAsString(GameOptions__Option.byId(var1.id));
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
                this.minecraft.openScreen(new LanguageOptionsScreen(this, this.options));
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
                this.minecraft.openScreen(new ResourcePacksScreen(this, this.options));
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

