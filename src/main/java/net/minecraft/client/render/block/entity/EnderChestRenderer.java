package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.render.model.block.entity.ChestModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EnderChestRenderer extends BlockEntityRenderer<EnderChestBlockEntity> {
    private static final Identifier ENDER_CHEST_LOCATION = new Identifier("textures/entity/chest/ender.png");
    private final ChestModel model = new ChestModel();

    public void render(EnderChestBlockEntity enderChestBlockEntity, double d, double e, double f, float g, int i, float h) {
        int j = 0;
        if (enderChestBlockEntity.hasWorld()) {
            j = enderChestBlockEntity.getBlockMetadata();
        }

        if (i >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[i]);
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, h);
        GlStateManager.translatef((float)d, (float)e + 1.0F, (float)f + 1.0F);
        GlStateManager.scalef(1.0F, -1.0F, -1.0F);
        GlStateManager.translatef(0.5F, 0.5F, 0.5F);
        int k = 0;
        if (j == 2) {
            k = 180;
        }

        if (j == 3) {
            k = 0;
        }

        if (j == 4) {
            k = 90;
        }

        if (j == 5) {
            k = -90;
        }

        GlStateManager.rotatef(k, 0.0F, 1.0F, 0.0F);
        GlStateManager.translatef(-0.5F, -0.5F, -0.5F);
        float l = enderChestBlockEntity.lastAnimationProgress + (enderChestBlockEntity.animationProgress - enderChestBlockEntity.lastAnimationProgress) * g;
        l = 1.0F - l;
        l = 1.0F - l * l * l;
        this.model.lid.rotationX = -(l * (float) (Math.PI / 2));
        this.model.renderParts();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (i >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

