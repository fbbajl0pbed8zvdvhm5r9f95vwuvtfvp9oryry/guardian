package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class class_1324 extends class_1327 {
    public class_1324(BeaconScreen var1, int var2, int var3, int var4) {
        super(var2, var3, var4, BeaconScreen.method_5593(), 112, 220);
        this.field_5109 = var1;
    }

    @Override
    public void renderToolTip(int var1, int var2) {
        this.field_5109.method_1128(I18n.method_5933("gui.cancel"), var1, var2);
    }
}

