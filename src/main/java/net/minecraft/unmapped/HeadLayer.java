package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.ShulkerRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.item.DyeColor;

@Environment(EnvType.CLIENT)
public class HeadLayer extends EntityRenderLayer<ShulkerEntity, ShulkerModel<ShulkerEntity>> {
    public HeadLayer(EntityRenderLayerParent<ShulkerEntity, ShulkerModel<ShulkerEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(ShulkerEntity shulkerEntity, float f, float g, float h, float i, float j, float k, float l) {
        GlStateManager.pushMatrix();
        switch (shulkerEntity.getAttachedFace()) {
            case DOWN:
            default:
                break;
            case EAST:
                GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(1.0F, -1.0F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                break;
            case WEST:
                GlStateManager.rotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(-1.0F, -1.0F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                break;
            case NORTH:
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -1.0F, -1.0F);
                break;
            case SOUTH:
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -1.0F, 1.0F);
                break;
            case UP:
                GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translatef(0.0F, -2.0F, 0.0F);
        }

        ModelPart modelPart = this.getModel().getHead();
        modelPart.rotationY = j * (float) (Math.PI / 180.0);
        modelPart.rotationX = k * (float) (Math.PI / 180.0);
        DyeColor dyeColor = shulkerEntity.getColor();
        if (dyeColor == null) {
            this.bindTexture(ShulkerRenderer.DEFAULT_LOCATION);
        } else {
            this.bindTexture(ShulkerRenderer.SHULKER_LOCATIONS[dyeColor.getId()]);
        }

        modelPart.render(l);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

