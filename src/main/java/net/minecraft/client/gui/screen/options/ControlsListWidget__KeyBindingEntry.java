package net.minecraft.client.gui.screen.options;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget__Entry;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class ControlsListWidget__KeyBindingEntry implements EntryListWidget__Entry {
    private final KeyBinding keyBinding;
    private final String name;
    private final ButtonWidget keyBindingButton;
    private final ButtonWidget resetButton;

    private ControlsListWidget__KeyBindingEntry(ControlsListWidget var1, KeyBinding var2) {
        this.controlListWidget = var1;
        this.keyBinding = var2;
        this.name = I18n.translate(var2.getName());
        this.keyBindingButton = new ButtonWidget(0, 0, 0, 75, 18, I18n.translate(var2.getName()));
        this.resetButton = new ButtonWidget(0, 0, 0, 50, 18, I18n.translate("controls.reset"));
    }

    @Override
    public void render(int var1, int var2, int var3, int var4, int var5, Tesselator var6, int var7, int var8, boolean var9) {
        boolean var10 = ControlsListWidget.getParent(this.controlListWidget).selectedKeyBinding == this.keyBinding;
        ControlsListWidget.getMinecraftClient(this.controlListWidget)
            .textRenderer
            .draw(
                this.name,
                var2 + 90 - ControlsListWidget.getMaxKeyNameLength(this.controlListWidget),
                var3 + var5 / 2 - ControlsListWidget.getMinecraftClient(this.controlListWidget).textRenderer.fontHeight / 2,
                16777215
            );
        this.resetButton.x = var2 + 190;
        this.resetButton.y = var3;
        this.resetButton.active = this.keyBinding.getKeyCode() != this.keyBinding.getDefaultKeyCode();
        this.resetButton.render(ControlsListWidget.getMinecraftClient(this.controlListWidget), var7, var8);
        this.keyBindingButton.x = var2 + 105;
        this.keyBindingButton.y = var3;
        this.keyBindingButton.message = GameOptions.getKeyName(this.keyBinding.getKeyCode());
        boolean var11 = false;
        if (this.keyBinding.getKeyCode() != 0) {
            for (KeyBinding var15 : ControlsListWidget.getMinecraftClient(this.controlListWidget).options.keyBindings) {
                if (var15 != this.keyBinding && var15.getKeyCode() == this.keyBinding.getKeyCode()) {
                    var11 = true;
                    break;
                }
            }
        }

        if (var10) {
            this.keyBindingButton.message = Formatting.WHITE + "> " + Formatting.YELLOW + this.keyBindingButton.message + Formatting.WHITE + " <";
        } else if (var11) {
            this.keyBindingButton.message = Formatting.RED + this.keyBindingButton.message;
        }

        this.keyBindingButton.render(ControlsListWidget.getMinecraftClient(this.controlListWidget), var7, var8);
    }

    @Override
    public boolean mouseClicked(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (this.keyBindingButton.mouseClicked(ControlsListWidget.getMinecraftClient(this.controlListWidget), var2, var3)) {
            ControlsListWidget.getParent(this.controlListWidget).selectedKeyBinding = this.keyBinding;
            return true;
        } else if (this.resetButton.mouseClicked(ControlsListWidget.getMinecraftClient(this.controlListWidget), var2, var3)) {
            ControlsListWidget.getMinecraftClient(this.controlListWidget).options.setKeyCode(this.keyBinding, this.keyBinding.getDefaultKeyCode());
            KeyBinding.resetMapping();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.keyBindingButton.mouseReleased(var2, var3);
        this.resetButton.mouseReleased(var2, var3);
    }

    @Override
    public void renderOutOfBounds(int var1, int var2, int var3) {
    }
}

