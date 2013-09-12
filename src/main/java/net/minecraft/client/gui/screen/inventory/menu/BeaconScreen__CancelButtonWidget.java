package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class BeaconScreen__CancelButtonWidget extends BeaconScreen__BeaconButtonWidget {
    public BeaconScreen__CancelButtonWidget(BeaconScreen var1, int var2, int var3, int var4) {
        super(var2, var3, var4, BeaconScreen.getTexture(), 112, 220);
        this.beaconScreen = var1;
    }

    @Override
    public void renderTooltip(int var1, int var2) {
        BeaconScreen.renderTooltip3(this.beaconScreen, I18n.translate("gui.cancel"), var1, var2);
    }
}

