package net.minecraft.client.gui.screen.ingame;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.screen.ScreenHandler;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class InventoryScreen extends HandledScreen {
    private boolean offsetGuiForEffects;

    public InventoryScreen(ScreenHandler var1) {
        super(var1);
    }

    @Override
    public void method_21947() {
        super.method_21947();
        if (!this.field_22534.field_3805.getStatusEffectInstances().isEmpty()) {
            this.x = 160 + (this.field_22535 - this.backgroundWidth - 200) / 2;
            this.offsetGuiForEffects = true;
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        super.method_21925(var1, var2, var3);
        if (this.offsetGuiForEffects) {
            this.drawStatusEffects();
        }
    }

    private void drawStatusEffects() {
        int var1 = this.x - 124;
        int var2 = this.y;
        short var3 = 166;
        Collection var4 = this.field_22534.field_3805.getStatusEffectInstances();
        if (!var4.isEmpty()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            int var5 = 33;
            if (var4.size() > 5) {
                var5 = 132 / (var4.size() - 1);
            }

            for (StatusEffectInstance var7 : this.field_22534.field_3805.getStatusEffectInstances()) {
                StatusEffect var8 = StatusEffect.STATUS_EFFECTS[var7.getEffectId()];
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.field_22534.getTextureManager().bindTexture(INVENTORY_TEXTURE);
                this.method_21883(var1, var2, 0, 166, 140, 32);
                if (var8.hasIcon()) {
                    int var9 = var8.getIconLevel();
                    this.method_21883(var1 + 6, var2 + 7, 0 + var9 % 8 * 18, 198 + var9 / 8 * 18, 18, 18);
                }

                String var11 = I18n.translate(var8.getTranslationKey());
                if (var7.getAmplifier() == 1) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.2");
                } else if (var7.getAmplifier() == 2) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.3");
                } else if (var7.getAmplifier() == 3) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.4");
                }

                this.field_22540.method_956(var11, var1 + 10 + 18, var2 + 6, 16777215);
                String var10 = StatusEffect.getFormattedDuration(var7);
                this.field_22540.method_956(var10, var1 + 10 + 18, var2 + 6 + 10, 8355711);
                var2 += var5;
            }
        }
    }
}

