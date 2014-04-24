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
    private final OverworldGeneratorOptionsWidget__Controller controller;

    public GeneratorOptionToggle(OverworldGeneratorOptionsWidget__Controller var1, int var2, int var3, int var4, String var5, boolean var6) {
        super(var2, var3, var4, 150, 20, "");
        this.key = var5;
        this.value = var6;
        this.message = this.updateMessage();
        this.controller = var1;
    }

    private String updateMessage() {
        return I18n.translate(this.key) + ": " + (this.value ? I18n.translate("gui.yes") : I18n.translate("gui.no"));
    }

    public void setValue(boolean var1) {
        this.value = var1;
        this.message = this.updateMessage();
        this.controller.setValue(this.id, var1);
    }

    @Override
    public boolean mouseClicked(Minecraft var1, int var2, int var3) {
        if (super.mouseClicked(var1, var2, var3)) {
            this.value = !this.value;
            this.message = this.updateMessage();
            this.controller.setValue(this.id, this.value);
            return true;
        } else {
            return false;
        }
    }
}

