package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.WitchRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

@Environment(EnvType.CLIENT)
public class WitchItemInHandLayer implements EntityRenderLayer<WitchEntity> {
    private final WitchRenderer parent;

    public WitchItemInHandLayer(WitchRenderer witchRenderer) {
        this.parent = witchRenderer;
    }

    public void render(WitchEntity witchEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = witchEntity.getItemInMainHand();
        if (!itemStack.isEmpty()) {
            GlStateManager.color3f(1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            if (this.parent.getModel().isBaby) {
                GlStateManager.translatef(0.0F, 0.625F, 0.0F);
                GlStateManager.rotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                float m = 0.5F;
                GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            }

            ((WitchModel)this.parent.getModel()).nose.transform(0.0625F);
            GlStateManager.translatef(-0.0625F, 0.53125F, 0.21875F);
            Item item = itemStack.getItem();
            Minecraft minecraft = Minecraft.getInstance();
            if (item instanceof BlockItem && minecraft.getBlockRenderDispatcher().isItem3d(Block.byItem(item))) {
                GlStateManager.translatef(0.0F, 0.0625F, -0.25F);
                GlStateManager.rotatef(30.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-5.0F, 0.0F, 1.0F, 0.0F);
                float n = 0.375F;
                GlStateManager.scalef(0.375F, -0.375F, 0.375F);
            } else if (item == Items.BOW) {
                GlStateManager.translatef(0.0F, 0.125F, -0.125F);
                GlStateManager.rotatef(-45.0F, 0.0F, 1.0F, 0.0F);
                float o = 0.625F;
                GlStateManager.scalef(0.625F, -0.625F, 0.625F);
                GlStateManager.rotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-20.0F, 0.0F, 1.0F, 0.0F);
            } else if (item.isHandheld()) {
                if (item.shouldRotate()) {
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.translatef(0.0F, -0.0625F, 0.0F);
                }

                this.parent.glTranslate();
                GlStateManager.translatef(0.0625F, -0.125F, 0.0F);
                float p = 0.625F;
                GlStateManager.scalef(0.625F, -0.625F, 0.625F);
                GlStateManager.rotatef(0.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(0.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.translatef(0.1875F, 0.1875F, 0.0F);
                float q = 0.875F;
                GlStateManager.scalef(0.875F, 0.875F, 0.875F);
                GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(-60.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(-30.0F, 0.0F, 0.0F, 1.0F);
            }

            GlStateManager.rotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(40.0F, 0.0F, 0.0F, 1.0F);
            minecraft.getItemInHandRenderer().render(witchEntity, itemStack, ModelTransformations.Type.THIRD_PERSON_RIGHT_HAND);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

