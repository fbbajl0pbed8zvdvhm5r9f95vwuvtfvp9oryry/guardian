package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ingame.BeaconScreen;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.util.CommonI18n;

@Environment(EnvType.CLIENT)
class class_1326 extends class_1327 {
    private final int field_5112;
    private final int field_5113;

    public class_1326(BeaconScreen var1, int var2, int var3, int var4, int var5, int var6) {
        super(
            var2,
            var3,
            var4,
            "/gui/inventory.png",
            0 + StatusEffect.STATUS_EFFECTS[var5].getIconLevel() % 8 * 18,
            198 + StatusEffect.STATUS_EFFECTS[var5].getIconLevel() / 8 * 18
        );
        this.field_5111 = var1;
        this.field_5112 = var5;
        this.field_5113 = var6;
    }

    @Override
    public void renderToolTip(int var1, int var2) {
        String var3 = CommonI18n.translate(StatusEffect.STATUS_EFFECTS[this.field_5112].getTranslationKey());
        if (this.field_5113 >= 3 && this.field_5112 != StatusEffect.REGENERATION.id) {
            var3 = var3 + " II";
        }

        this.field_5111.method_1128(var3, var1, var2);
    }
}

