package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;

@Environment(EnvType.CLIENT)
class BeaconScreen__EffectButtonWidget extends BeaconScreen__BeaconButtonWidget {
    private final int effectId;
    private final int effectStrength;

    public BeaconScreen__EffectButtonWidget(BeaconScreen var1, int var2, int var3, int var4, int var5, int var6) {
        super(
            var2,
            var3,
            var4,
            InventoryMenuScreen.MENU_LOCATION,
            0 + StatusEffect.BY_ID[var5].getIconIndex() % 8 * 18,
            198 + StatusEffect.BY_ID[var5].getIconIndex() / 8 * 18
        );
        this.beaconScreen = var1;
        this.effectId = var5;
        this.effectStrength = var6;
    }

    @Override
    public void renderTooltip(int var1, int var2) {
        String var3 = I18n.translate(StatusEffect.BY_ID[this.effectId].getTranslationKey());
        if (this.effectStrength >= 3 && this.effectId != StatusEffect.REGENERATION.id) {
            var3 = var3 + " II";
        }

        BeaconScreen.renderTooltip1(this.beaconScreen, var3, var1, var2);
    }
}

