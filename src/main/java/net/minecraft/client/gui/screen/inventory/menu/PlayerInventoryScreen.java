package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Ordering;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffectUtils;
import net.minecraft.inventory.menu.InventoryMenu;

@Environment(EnvType.CLIENT)
public abstract class PlayerInventoryScreen extends InventoryMenuScreen {
    protected boolean hasStatusEffect;

    public PlayerInventoryScreen(InventoryMenu inventoryMenu) {
        super(inventoryMenu);
    }

    @Override
    protected void init() {
        super.init();
        this.checkStatusEffects();
    }

    protected void checkStatusEffects() {
        if (this.minecraft.player.getStatusEffects().isEmpty()) {
            this.x = (this.width - this.backgroundWidth) / 2;
            this.hasStatusEffect = false;
        } else {
            this.x = 160 + (this.width - this.backgroundWidth - 200) / 2;
            this.hasStatusEffect = true;
        }
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        if (this.hasStatusEffect) {
            this.drawStatusEffects();
        }
    }

    private void drawStatusEffects() {
        int i = this.x - 124;
        int j = this.y;
        int k = 166;
        Collection<StatusEffectInstance> collection = this.minecraft.player.getStatusEffects();
        if (!collection.isEmpty()) {
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            int l = 33;
            if (collection.size() > 5) {
                l = 132 / (collection.size() - 1);
            }

            for (StatusEffectInstance statusEffectInstance : Ordering.natural().sortedCopy(collection)) {
                StatusEffect statusEffect = statusEffectInstance.getEffect();
                GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
                this.minecraft.getTextureManager().bind(MENU_LOCATION);
                this.drawTexture(i, j, 0, 166, 140, 32);
                if (statusEffect.hasIcon()) {
                    int m = statusEffect.getIconIndex();
                    this.drawTexture(i + 6, j + 7, m % 12 * 18, 198 + m / 12 * 18, 18, 18);
                }

                String string = I18n.translate(statusEffect.getTranslationKey());
                if (statusEffectInstance.getAmplifier() == 1) {
                    string = string + ' ' + I18n.translate("enchantment.level.2");
                } else if (statusEffectInstance.getAmplifier() == 2) {
                    string = string + ' ' + I18n.translate("enchantment.level.3");
                } else if (statusEffectInstance.getAmplifier() == 3) {
                    string = string + ' ' + I18n.translate("enchantment.level.4");
                }

                this.textRenderer.drawWithShadow(string, i + 10 + 18, j + 6, 16777215);
                String string2 = StatusEffectUtils.getDurationText(statusEffectInstance, 1.0F);
                this.textRenderer.drawWithShadow(string2, i + 10 + 18, j + 6 + 10, 8355711);
                j += l;
            }
        }
    }
}

