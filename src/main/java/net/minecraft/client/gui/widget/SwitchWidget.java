package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2302;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
public class SwitchWidget extends ButtonWidget {
    private boolean value;
    private String label;
    private final class_2302 field_10369;

    public SwitchWidget(class_2302 var1, int var2, int var3, int var4, String var5, boolean var6) {
        super(var2, var3, var4, 150, 20, "");
        this.label = var5;
        this.value = var6;
        this.message = this.getMessage();
        this.field_10369 = var1;
    }

    private String getMessage() {
        return I18n.translate(this.label) + ": " + (this.value ? I18n.translate("gui.yes") : I18n.translate("gui.no"));
    }

    public void setValue(boolean var1) {
        this.value = var1;
        this.message = this.getMessage();
        this.field_10369.method_9496(this.id, var1);
    }

    @Override
    public boolean isMouseOver(MinecraftClient var1, int var2, int var3) {
        if (super.isMouseOver(var1, var2, var3)) {
            this.value = !this.value;
            this.message = this.getMessage();
            this.field_10369.method_9496(this.id, this.value);
            return true;
        } else {
            return false;
        }
    }
}

