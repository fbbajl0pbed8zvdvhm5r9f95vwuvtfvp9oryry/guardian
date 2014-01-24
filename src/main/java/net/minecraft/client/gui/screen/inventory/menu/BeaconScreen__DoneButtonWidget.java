package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;

@Environment(EnvType.CLIENT)
class BeaconScreen__DoneButtonWidget extends BeaconScreen__BeaconButtonWidget {
    public BeaconScreen__DoneButtonWidget(BeaconScreen var1, int var2, int var3, int var4) {
        super(var2, var3, var4, BeaconScreen.getTexture(), 90, 220);
        this.beaconScreen = var1;
    }

    @Override
    public void renderTooltip(int var1, int var2) {
        BeaconScreen.renderTooltip2(this.beaconScreen, I18n.translate("gui.done"), var1, var2);
    }
}

