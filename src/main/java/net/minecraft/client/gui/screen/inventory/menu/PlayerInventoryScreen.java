package net.minecraft.client.gui.screen.inventory.menu;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.inventory.menu.InventoryMenu;

@Environment(EnvType.CLIENT)
public abstract class PlayerInventoryScreen extends InventoryMenuScreen {
    private boolean hasStatusEffect;

    public PlayerInventoryScreen(InventoryMenu var1) {
        super(var1);
    }

    @Override
    public void init() {
        super.init();
        this.checkStatusEffects();
    }

    protected void checkStatusEffects() {
        if (!this.minecraft.player.getStatusEffects().isEmpty()) {
            this.x = 160 + (this.width - this.backgroundWidth - 200) / 2;
            this.hasStatusEffect = true;
        } else {
            this.x = (this.width - this.backgroundWidth) / 2;
            this.hasStatusEffect = false;
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        if (this.hasStatusEffect) {
            this.drawStatusEffects();
        }
    }

    private void drawStatusEffects() {
        int var1 = this.x - 124;
        int var2 = this.y;
        short var3 = 166;
        Collection var4 = this.minecraft.player.getStatusEffects();
        if (!var4.isEmpty()) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            int var5 = 33;
            if (var4.size() > 5) {
                var5 = 132 / (var4.size() - 1);
            }

            for (StatusEffectInstance var7 : this.minecraft.player.getStatusEffects()) {
                StatusEffect var8 = StatusEffect.BY_ID[var7.getId()];
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                this.drawTexture(var1, var2, 0, 166, 140, 32);
                if (var8.hasIcon()) {
                    int var9 = var8.getIconIndex();
                    this.drawTexture(var1 + 6, var2 + 7, 0 + var9 % 8 * 18, 198 + var9 / 8 * 18, 18, 18);
                }

                String var11 = I18n.translate(var8.getTranslationKey());
                if (var7.getAmplifier() == 1) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.2");
                } else if (var7.getAmplifier() == 2) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.3");
                } else if (var7.getAmplifier() == 3) {
                    var11 = var11 + " " + I18n.translate("enchantment.level.4");
                }

                this.textRenderer.drawWithShadow(var11, var1 + 10 + 18, var2 + 6, 16777215);
                String var10 = StatusEffect.getDurationString(var7);
                this.textRenderer.drawWithShadow(var10, var1 + 10 + 18, var2 + 6 + 10, 8355711);
                var2 += var5;
            }
        }
    }
}

