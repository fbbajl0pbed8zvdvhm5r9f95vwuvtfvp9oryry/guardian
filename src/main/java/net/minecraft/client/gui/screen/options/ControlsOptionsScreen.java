package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.gui.widget.OptionSliderWidget;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class ControlsOptionsScreen extends Screen {
    private static final GameOption[] field_7812 = new GameOption[]{GameOption.INVERT_MOUSE, GameOption.SENSITIVITY, GameOption.TOUCHSCREEN};
    private Screen parent;
    protected String title = "Controls";
    private GameOptions options;
    public KeyBinding selectedKeyBinding = null;
    public long time;
    private ControlsListWidget keyBindingListWidget;
    private ButtonWidget resetButton;

    public ControlsOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    @Override
    public void method_21947() {
        this.keyBindingListWidget = new ControlsListWidget(this, this.field_22534);
        this.field_22537.add(new ButtonWidget(200, this.field_22535 / 2 - 155, this.field_22536 - 29, 150, 20, I18n.translate("gui.done")));
        this.field_22537
            .add(
                this.resetButton = new ButtonWidget(201, this.field_22535 / 2 - 155 + 160, this.field_22536 - 29, 150, 20, I18n.translate("controls.resetAll"))
            );
        this.title = I18n.translate("controls.title");
        int var1 = 0;

        for (GameOption var5 : field_7812) {
            if (var5.method_879()) {
                this.field_22537.add(new OptionSliderWidget(var5.method_882(), this.field_22535 / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5));
            } else {
                this.field_22537
                    .add(
                        new OptionButtonWidget(
                            var5.method_882(), this.field_22535 / 2 - 155 + var1 % 2 * 160, 18 + 24 * (var1 >> 1), var5, this.options.getStringOption(var5)
                        )
                    );
            }

            var1++;
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 200) {
            this.field_22534.setScreen(this.parent);
        } else if (var1.id == 201) {
            for (KeyBinding var5 : this.field_22534.options.allKeys) {
                var5.setCode(var5.getDefaultCode());
            }

            KeyBinding.updateKeysByCode();
        } else if (var1.id < 100 && var1 instanceof OptionButtonWidget) {
            this.options.setOption(((OptionButtonWidget)var1).method_1088(), 1);
            var1.field_22510 = this.options.getStringOption(GameOption.method_880(var1.id));
        }
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        if (this.selectedKeyBinding != null) {
            this.options.setKeyBindingCode(this.selectedKeyBinding, -100 + var3);
            this.selectedKeyBinding = null;
            KeyBinding.updateKeysByCode();
        } else if (var3 != 0 || !this.keyBindingListWidget.mouseClicked(var1, var2, var3)) {
            super.method_21926(var1, var2, var3);
        }
    }

    @Override
    protected void method_21935(int var1, int var2, int var3) {
        if (var3 != 0 || !this.keyBindingListWidget.mouseReleased(var1, var2, var3)) {
            super.method_21935(var1, var2, var3);
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (this.selectedKeyBinding != null) {
            if (var2 == 1) {
                this.options.setKeyBindingCode(this.selectedKeyBinding, 0);
            } else {
                this.options.setKeyBindingCode(this.selectedKeyBinding, var2);
            }

            this.selectedKeyBinding = null;
            this.time = MinecraftClient.getTime();
            KeyBinding.updateKeysByCode();
        } else {
            super.method_21924(var1, var2);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.keyBindingListWidget.method_21897(var1, var2, var3);
        this.method_21881(this.field_22540, this.title, this.field_22535 / 2, 8, 16777215);
        boolean var4 = true;

        for (KeyBinding var8 : this.options.allKeys) {
            if (var8.getCode() != var8.getDefaultCode()) {
                var4 = false;
                break;
            }
        }

        this.resetButton.field_22511 = !var4;
        super.method_21925(var1, var2, var3);
    }
}

