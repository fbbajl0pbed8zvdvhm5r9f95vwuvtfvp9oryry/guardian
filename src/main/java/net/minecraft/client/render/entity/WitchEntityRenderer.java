package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.model.WitchEntityModel;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitchEntityRenderer extends MobEntityRenderer {
    private WitchEntityModel field_5198 = (WitchEntityModel)this.field_2130;
    private int field_5199 = this.field_5198.method_4275();

    public WitchEntityRenderer() {
        super(new WitchEntityModel(0.0F), 0.5F);
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.method_2640();
        if (this.field_5198.method_4275() != this.field_5199) {
            Minecraft.getMinecraft().getLogManager().info("Loaded new witch model");
            this.field_2130 = this.field_5198 = new WitchEntityModel(0.0F);
            this.field_5199 = this.field_5198.method_4275();
        }

        this.field_5198.field_5133 = var10 != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void method_4343(WitchEntity var1, float var2) {
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.method_1569(var1, var2);
        ItemStack var4 = var1.method_2640();
        if (var4 != null) {
            GL11.glPushMatrix();
            if (this.field_2130.child) {
                float var5 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var5, var5, var5);
            }

            this.field_5198.field_5132.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            if (var4.id < 256 && BlockRenderer.method_1455(Block.BLOCKS[var4.id].getBlockType())) {
                float var9 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var9 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var9, -var9, var9);
            } else if (var4.id == Item.BOW.id) {
                float var6 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var6, -var6, var6);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.ITEMS[var4.id].isHandheld()) {
                float var7 = 0.625F;
                if (Item.ITEMS[var4.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.method_4344();
                GL11.glScalef(var7, -var7, var7);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var8 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var8, var8, var8);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
            this.dispatcher.heldItemRenderer.method_1357(var1, var4, 0);
            if (var4.getItem().method_3397()) {
                this.dispatcher.heldItemRenderer.method_1357(var1, var4, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void method_4344() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }

    protected void method_4345(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }
}

