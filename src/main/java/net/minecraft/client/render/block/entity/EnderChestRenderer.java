package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.model.block.entity.ChestModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EnderChestRenderer extends BlockEntityRenderer {
    private static final Identifier ENDER_CHEST_LOCATION = new Identifier("textures/entity/chest/ender.png");
    private ChestModel model = new ChestModel();

    public void render(EnderChestBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        int var10 = 0;
        if (var1.hasWorld()) {
            var10 = var1.getBlockMetadata();
        }

        if (var9 >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[var9]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 4.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(ENDER_CHEST_LOCATION);
        }

        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.translatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
        GlStateManager.scalef(1.0F, -1.0F, -1.0F);
        GlStateManager.translatef(0.5F, 0.5F, 0.5F);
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

        GlStateManager.rotatef(var11, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        float var12 = var1.lastAnimationProgress + (var1.animationProgress - var1.lastAnimationProgress) * var8;
        var12 = 1.0F - var12;
        var12 = 1.0F - var12 * var12 * var12;
        this.model.lid.rotationX = -(var12 * (float) Math.PI / 2.0F);
        this.model.renderParts();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (var9 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

