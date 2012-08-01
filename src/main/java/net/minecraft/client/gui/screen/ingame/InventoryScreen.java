package net.minecraft.client.gui.screen.ingame;

import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class InventoryScreen extends HandledScreen {
    private boolean offsetGuiForEffects;

    public InventoryScreen(ScreenHandler var1) {
        super(var1);
    }

    @Override
    public void init() {
        super.init();
        if (!this.mc.playerEntity.getEffects().isEmpty()) {
            this.x = 160 + (this.width - this.backgroundWidth - 200) / 2;
            this.offsetGuiForEffects = true;
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        if (this.offsetGuiForEffects) {
            this.drawStatusEffects();
        }
    }

    private void drawStatusEffects() {
        int var1 = this.x - 124;
        int var2 = this.y;
        Collection var4 = this.mc.playerEntity.getEffects();
        if (!var4.isEmpty()) {
            int var5 = this.mc.textureManager.getTextureFromPath("/gui/inventory.png");
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(2896);
            int var6 = 33;
            if (var4.size() > 5) {
                var6 = 132 / (var4.size() - 1);
            }

            for (StatusEffectInstance var8 : this.mc.playerEntity.getEffects()) {
                StatusEffect var9 = StatusEffect.STATUS_EFFECTS[var8.getEffectId()];
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                this.mc.textureManager.bindTexture(var5);
                this.drawTexture(var1, var2, 0, 166, 140, 32);
                if (var9.hasIcon()) {
                    int var10 = var9.getIconLevel();
                    this.drawTexture(var1 + 6, var2 + 7, 0 + var10 % 8 * 18, 198 + var10 / 8 * 18, 18, 18);
                }

                String var12 = CommonI18n.translate(var9.getTranslationKey());
                if (var8.getAmplifier() == 1) {
                    var12 = var12 + " II";
                } else if (var8.getAmplifier() == 2) {
                    var12 = var12 + " III";
                } else if (var8.getAmplifier() == 3) {
                    var12 = var12 + " IV";
                }

                this.textRenderer.method_956(var12, var1 + 10 + 18, var2 + 6, 16777215);
                String var11 = StatusEffect.getFormattedDuration(var8);
                this.textRenderer.method_956(var11, var1 + 10 + 18, var2 + 6 + 10, 8355711);
                var2 += var6;
            }
        }
    }
}

