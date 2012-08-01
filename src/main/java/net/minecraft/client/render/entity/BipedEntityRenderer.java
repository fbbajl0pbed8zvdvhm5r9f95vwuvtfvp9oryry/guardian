package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BipedEntityRenderer extends MobEntityRenderer {
    protected BiPedModel bipedModel;
    protected float field_2122;

    public BipedEntityRenderer(BiPedModel var1, float var2) {
        this(var1, var2, 1.0F);
        this.bipedModel = var1;
    }

    public BipedEntityRenderer(BiPedModel var1, float var2, float var3) {
        super(var1, var2);
        this.bipedModel = var1;
        this.field_2122 = var3;
    }

    @Override
    protected void method_1569(MobEntity var1, float var2) {
        super.method_1569(var1, var2);
        ItemStack var3 = var1.method_2640();
        if (var3 != null) {
            GL11.glPushMatrix();
            this.bipedModel.field_1476.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var3.id < 256 && BlockRenderer.method_1455(Block.BLOCKS[var3.id].getBlockType())) {
                float var7 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var7 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var7, -var7, var7);
            } else if (var3.id == Item.field_4349.id) {
                float var4 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var4, -var4, var4);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.ITEMS[var3.id].isHandheld()) {
                float var5 = 0.625F;
                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var5, -var5, var5);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var6 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var6, var6, var6);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            this.dispatcher.heldItemRenderer.method_1357(var1, var3, 0);
            if (var3.getItem().method_3397()) {
                this.dispatcher.heldItemRenderer.method_1357(var1, var3, 1);
            }

            GL11.glPopMatrix();
        }
    }
}

