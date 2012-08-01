package net.minecraft.client.gui.screen.inventory.menu;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.effect.StatusEffectInstance;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.locale.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class PlayerInventoryScreen extends InventoryMenuScreen {
    private boolean hasStatusEffect;

    public PlayerInventoryScreen(InventoryMenu var1) {
        super(var1);
    }

    @Override
    public void init() {
        super.init();
        if (!this.minecraft.player.getStatusEffects().isEmpty()) {
            this.x = 160 + (this.width - this.backgroundWidth - 200) / 2;
            this.hasStatusEffect = true;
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
        Collection var4 = this.minecraft.player.getStatusEffects();
        if (!var4.isEmpty()) {
            int var5 = this.minecraft.textureManager.load("/gui/inventory.png");
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            int var6 = 33;
            if (var4.size() > 5) {
                var6 = 132 / (var4.size() - 1);
            }

            for (StatusEffectInstance var8 : this.minecraft.player.getStatusEffects()) {
                StatusEffect var9 = StatusEffect.BY_ID[var8.getId()];
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.minecraft.textureManager.bind(var5);
                this.drawTexture(var1, var2, 0, 166, 140, 32);
                if (var9.hasIcon()) {
                    int var10 = var9.getIconIndex();
                    this.drawTexture(var1 + 6, var2 + 7, 0 + var10 % 8 * 18, 198 + var10 / 8 * 18, 18, 18);
                }

                String var12 = I18n.translate(var9.getTranslationKey());
                if (var8.getAmplifier() == 1) {
                    var12 = var12 + " II";
                } else if (var8.getAmplifier() == 2) {
                    var12 = var12 + " III";
                } else if (var8.getAmplifier() == 3) {
                    var12 = var12 + " IV";
                }

                this.textRenderer.drawWithShadow(var12, var1 + 10 + 18, var2 + 6, 16777215);
                String var11 = StatusEffect.getDurationString(var8);
                this.textRenderer.drawWithShadow(var11, var1 + 10 + 18, var2 + 6 + 10, 8355711);
                var2 += var6;
            }
        }
    }
}

