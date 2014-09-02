package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.entity.model.ChestBlockEntityModel;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class EnderChestBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/chest/ender.png");
    private ChestBlockEntityModel model = new ChestBlockEntityModel();

    public void render(EnderChestBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        int var10 = 0;
        if (var1.hasWorld()) {
            var10 = var1.getDataValue();
        }

        if (var9 >= 0) {
            this.bindTexture(DESTROY_STAGE_TEXTURE[var9]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 4.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(TEXTURE);
        }

        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.translate((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
        GlStateManager.scale(1.0F, -1.0F, -1.0F);
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        short var11 = 0;
        if (var10 == 2) {
            var11 = 180;
        }

        if (var10 == 3) {
            var11 = 0;
        }

        if (var10 == 4) {
            var11 = 90;
        }

        if (var10 == 5) {
            var11 = -90;
        }

        GlStateManager.rotate(var11, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.5F, -0.5F, -0.5F);
        float var12 = var1.lastAnimationProgress + (var1.animationProgress - var1.lastAnimationProgress) * var8;
        var12 = 1.0F - var12;
        var12 = 1.0F - var12 * var12 * var12;
        this.model.lid.posX = -(var12 * (float) Math.PI / 2.0F);
        this.model.renderParts();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        if (var9 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

