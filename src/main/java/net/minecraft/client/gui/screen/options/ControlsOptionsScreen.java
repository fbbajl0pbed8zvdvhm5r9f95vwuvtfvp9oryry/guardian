package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.locale.Language;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class ControlsOptionsScreen extends Screen {
    private Screen parent;
    protected String title = "Controls";
    private GameOptions options;
    private int selectedKeyBinding = -1;

    public ControlsOptionsScreen(Screen var1, GameOptions var2) {
        this.parent = var1;
        this.options = var2;
    }

    private int getControlsListX() {
        return this.width / 2 - 155;
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        int var2 = this.getControlsListX();

        for (int var3 = 0; var3 < this.options.keyBindings.length; var3++) {
            this.buttons
                .add(new OptionButtonWidget(var3, var2 + var3 % 2 * 160, this.height / 6 + 24 * (var3 >> 1), 70, 20, this.options.getBoundKeyName(var3)));
        }

        this.buttons.add(new ButtonWidget(200, this.width / 2 - 100, this.height / 6 + 168, var1.translate("gui.done")));
        this.title = var1.translate("controls.title");
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        for (int var2 = 0; var2 < this.options.keyBindings.length; var2++) {
            ((ButtonWidget)this.buttons.get(var2)).message = this.options.getBoundKeyName(var2);
        }

        if (var1.id == 200) {
            this.minecraft.openScreen(this.parent);
        } else {
            this.selectedKeyBinding = var1.id;
            var1.message = "> " + this.options.getBoundKeyName(var1.id) + " <";
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        if (this.selectedKeyBinding >= 0) {
            this.options.bindKey(this.selectedKeyBinding, -100 + var3);
            ((ButtonWidget)this.buttons.get(this.selectedKeyBinding)).message = this.options.getBoundKeyName(this.selectedKeyBinding);
            this.selectedKeyBinding = -1;
            KeyBinding.resetMapping();
        } else {
            super.mouseClicked(var1, var2, var3);
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (this.selectedKeyBinding >= 0) {
            this.options.bindKey(this.selectedKeyBinding, var2);
            ((ButtonWidget)this.buttons.get(this.selectedKeyBinding)).message = this.options.getBoundKeyName(this.selectedKeyBinding);
            this.selectedKeyBinding = -1;
            KeyBinding.resetMapping();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        int var4 = this.getControlsListX();

        for (int var5 = 0; var5 < this.options.keyBindings.length; var5++) {
            boolean var6 = false;

            for (int var7 = 0; var7 < this.options.keyBindings.length; var7++) {
                if (var7 != var5 && this.options.keyBindings[var5].keyCode == this.options.keyBindings[var7].keyCode) {
                    var6 = true;
                    break;
                }
            }

            if (this.selectedKeyBinding == var5) {
                ((ButtonWidget)this.buttons.get(var5)).message = "" + Formatting.WHITE + "> " + Formatting.YELLOW + "??? " + Formatting.WHITE + "<";
            } else if (var6) {
                ((ButtonWidget)this.buttons.get(var5)).message = Formatting.RED + this.options.getBoundKeyName(var5);
            } else {
                ((ButtonWidget)this.buttons.get(var5)).message = this.options.getBoundKeyName(var5);
            }

            this.drawString(this.textRenderer, this.options.getKeyBindingName(var5), var4 + var5 % 2 * 160 + 70 + 6, this.height / 6 + 24 * (var5 >> 1) + 7, -1);
        }

        super.render(var1, var2, var3);
    }
}

