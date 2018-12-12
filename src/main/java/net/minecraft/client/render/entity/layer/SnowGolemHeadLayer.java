package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.SnowGolemModel;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SnowGolemHeadLayer extends EntityRenderLayer<SnowGolemEntity, SnowGolemModel<SnowGolemEntity>> {
    public SnowGolemHeadLayer(EntityRenderLayerParent<SnowGolemEntity, SnowGolemModel<SnowGolemEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(SnowGolemEntity snowGolemEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!snowGolemEntity.isInvisible() && snowGolemEntity.isSheared()) {
            GlStateManager.pushMatrix();
            this.getModel().getHead().transform(0.0625F);
            float m = 0.625F;
            GlStateManager.translatef(0.0F, -0.34375F, 0.0F);
            GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scalef(0.625F, -0.625F, -0.625F);
            Minecraft.getInstance().getItemInHandRenderer().render(snowGolemEntity, new ItemStack(Blocks.CARVED_PUMPKIN), ModelTransformations.Type.HEAD);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

