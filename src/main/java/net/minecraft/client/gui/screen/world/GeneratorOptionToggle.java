package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class GeneratorOptionToggle extends ButtonWidget {
    private boolean value;
    private String key;
    private final OverworldGeneratorOptionsWidget.Controller controller;

    public GeneratorOptionToggle(OverworldGeneratorOptionsWidget.Controller controller, int i, int j, int k, String string, boolean bl) {
        super(i, j, k, 150, 20, "");
        this.key = string;
        this.value = bl;
        this.message = this.updateMessage();
        this.controller = controller;
    }

    private String updateMessage() {
        return I18n.translate(this.key) + ": " + (this.value ? I18n.translate("gui.yes") : I18n.translate("gui.no"));
    }

    public void setValue(boolean bl) {
        this.value = bl;
        this.message = this.updateMessage();
        this.controller.setValue(this.id, bl);
    }

    @Override
    public boolean mouseClicked(Minecraft minecraft, int i, int j) {
        if (super.mouseClicked(minecraft, i, j)) {
            this.value = !this.value;
            this.message = this.updateMessage();
            this.controller.setValue(this.id, this.value);
            return true;
        } else {
            return false;
        }
    }
}

