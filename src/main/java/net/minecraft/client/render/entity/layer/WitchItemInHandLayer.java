package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.WitchRenderer;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitchItemInHandLayer implements EntityRenderLayer {
    private final WitchRenderer parent;

    public WitchItemInHandLayer(WitchRenderer var1) {
        this.parent = var1;
    }

    public void render(WitchEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getDisplayItemInHand();
        if (var9 != null) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            GL11.glPushMatrix();
            if (this.parent.getModel().isBaby) {
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                float var10 = 0.5F;
                GL11.glScalef(var10, var10, var10);
            }

            ((WitchModel)this.parent.getModel()).nose.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            Item var12 = var9.getItem();
            if (var12 instanceof BlockItem && BlockRenderDispatcher.INSTANCE.isItem3d(Block.byItem(var12), var9.getMetadata())) {
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                float var15 = 0.375F;
                GL11.glScalef(var15, -var15, var15);
            } else if (var12 == Items.BOW) {
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                float var11 = 0.625F;
                GL11.glScalef(var11, -var11, var11);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var12.isHandheld()) {
                if (var12.shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.parent.glTranslate();
                float var13 = 0.625F;
                GL11.glScalef(var13, -var13, var13);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                float var14 = 0.375F;
                GL11.glScalef(var14, var14, var14);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
            EntityRenderDispatcher var16 = this.parent.getDispatcher();
            var16.itemInHandRenderer.render(var1, var9, 0);
            if (var12.isLayered()) {
                var16.itemInHandRenderer.render(var1, var9, 1);
            }

            GL11.glPopMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

