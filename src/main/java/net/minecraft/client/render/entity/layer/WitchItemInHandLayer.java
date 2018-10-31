package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.entity.WitchRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.entity.living.mob.monster.WitchEntity;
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
            GlStateManager.color(1.0F, 1.0F, 1.0F);
            GlStateManager.pushMatrix();
            if (this.parent.getModel().isBaby) {
                GlStateManager.translate(0.0F, 0.625F, 0.0F);
                GlStateManager.rotate(-20.0F, -1.0F, 0.0F, 0.0F);
                float m = 0.5F;
                GlStateManager.scale(0.5F, 0.5F, 0.5F);
            }

            this.parent.getModel().getNose().transform(0.0625F);
            GlStateManager.translate(-0.0625F, 0.53125F, 0.21875F);
            Item item = itemStack.getItem();
            Minecraft minecraft = Minecraft.getInstance();
            if (Block.byItem(item).defaultState().getRenderType() == RenderType.ENTITYBLOCK_ANIMATED) {
                GlStateManager.translate(0.0F, 0.0625F, -0.25F);
                GlStateManager.rotate(30.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-5.0F, 0.0F, 1.0F, 0.0F);
                float n = 0.375F;
                GlStateManager.scale(0.375F, -0.375F, 0.375F);
            } else if (item == Items.BOW) {
                GlStateManager.translate(0.0F, 0.125F, -0.125F);
                GlStateManager.rotate(-45.0F, 0.0F, 1.0F, 0.0F);
                float o = 0.625F;
                GlStateManager.scale(0.625F, -0.625F, 0.625F);
                GlStateManager.rotate(-100.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-20.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.translate(0.1875F, 0.1875F, 0.0F);
                float p = 0.875F;
                GlStateManager.scale(0.875F, 0.875F, 0.875F);
                GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(-60.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(-30.0F, 0.0F, 0.0F, 1.0F);
            }

            GlStateManager.rotate(-15.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(40.0F, 0.0F, 0.0F, 1.0F);
            minecraft.getItemInHandRenderer().render(witchEntity, itemStack, ModelTransformations.Type.THIRD_PERSON_RIGHT_HAND);
            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

