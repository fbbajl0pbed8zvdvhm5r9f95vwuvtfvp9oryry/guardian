package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_1325 extends class_1327 {
    public class_1325(BeaconScreen var1, int var2, int var3, int var4) {
        super(var2, var3, var4, BeaconScreen.method_5593(), 90, 220);
        this.field_5110 = var1;
    }

    @Override
    public void renderToolTip(int var1, int var2) {
        BeaconScreen.method_6777(this.field_5110, I18n.translate("gui.done"), var1, var2);
    }
}

