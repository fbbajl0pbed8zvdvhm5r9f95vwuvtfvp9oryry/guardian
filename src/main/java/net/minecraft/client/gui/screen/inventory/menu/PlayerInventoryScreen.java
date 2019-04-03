package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffectUtils;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_09408996;

@Environment(EnvType.CLIENT)
public abstract class PlayerInventoryScreen<T extends InventoryMenu> extends InventoryMenuScreen<T> {
    protected boolean hasStatusEffect;

    public PlayerInventoryScreen(T inventoryMenu, PlayerInventory playerInventory, Text text) {
        super(inventoryMenu, playerInventory, text);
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
        Collection<StatusEffectInstance> collection = this.minecraft.player.getStatusEffects();
        if (!collection.isEmpty()) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableLighting();
            int j = 33;
            if (collection.size() > 5) {
                j = 132 / (collection.size() - 1);
            }

            Iterable<StatusEffectInstance> iterable = Ordering.natural().sortedCopy(collection);
            this.m_18608574(i, j, iterable);
            this.m_47336946(i, j, iterable);
            this.m_77236751(i, j, iterable);
        }
    }

    private void m_18608574(int i, int j, Iterable<StatusEffectInstance> iterable) {
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = this.y;

        for (StatusEffectInstance statusEffectInstance : iterable) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.drawTexture(i, k, 0, 166, 140, 32);
            k += j;
        }
    }

    private void m_47336946(int i, int j, Iterable<StatusEffectInstance> iterable) {
        this.minecraft.getTextureManager().bind(TextureAtlas.f_90616538);
        C_09408996 c_09408996 = this.minecraft.m_02092862();
        int k = this.y;

        for (StatusEffectInstance statusEffectInstance : iterable) {
            StatusEffect statusEffect = statusEffectInstance.getEffect();
            drawSprite(i + 6, k + 7, this.drawOffset, 18, 18, c_09408996.m_16495231(statusEffect));
            k += j;
        }
    }

    private void m_77236751(int i, int j, Iterable<StatusEffectInstance> iterable) {
        int k = this.y;

        for (StatusEffectInstance statusEffectInstance : iterable) {
            String string = I18n.translate(statusEffectInstance.getEffect().getTranslationKey());
            if (statusEffectInstance.getAmplifier() >= 1 && statusEffectInstance.getAmplifier() <= 9) {
                string = string + ' ' + I18n.translate("enchantment.level." + (statusEffectInstance.getAmplifier() + 1));
            }

            this.textRenderer.drawWithShadow(string, i + 10 + 18, k + 6, 16777215);
            String string2 = StatusEffectUtils.getDurationText(statusEffectInstance, 1.0F);
            this.textRenderer.drawWithShadow(string2, i + 10 + 18, k + 6 + 10, 8355711);
            k += j;
        }
    }
}

