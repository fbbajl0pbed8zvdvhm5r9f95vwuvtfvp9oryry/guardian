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

    public void render(EnderChestBlockEntity var1, double var2, double var4, double var6, float var8) {
        int var9 = 0;
        if (var1.hasWorld()) {
            var9 = var1.getBlockMetadata();
        }

        this.bindTexture(ENDER_CHEST_LOCATION);
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.translatef((float)var2, (float)var4 + 1.0F, (float)var6 + 1.0F);
        GlStateManager.scalef(1.0F, -1.0F, -1.0F);
        GlStateManager.translatef(0.5F, 0.5F, 0.5F);
        short var10 = 0;
        if (var9 == 2) {
            var10 = 180;
        }

        if (var9 == 3) {
            var10 = 0;
        }

        if (var9 == 4) {
            var10 = 90;
        }

        if (var9 == 5) {
            var10 = -90;
        }

        GlStateManager.rotatef(var10, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        float var11 = var1.lastAnimationProgress + (var1.animationProgress - var1.lastAnimationProgress) * var8;
        var11 = 1.0F - var11;
        var11 = 1.0F - var11 * var11 * var11;
        this.model.lid.rotationX = -(var11 * (float) Math.PI / 2.0F);
        this.model.renderParts();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}

