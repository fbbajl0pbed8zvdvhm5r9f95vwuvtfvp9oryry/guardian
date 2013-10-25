package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.entity.model.WitchEntityModel;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitchEntityRenderer extends MobEntityRenderer {
    private static final Identifier WITCH_TEX = new Identifier("textures/entity/witch.png");
    private final WitchEntityModel field_5198 = (WitchEntityModel)this.model;

    public WitchEntityRenderer() {
        super(new WitchEntityModel(0.0F), 0.5F);
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getStackInHand();
        this.field_5198.field_5133 = var10 != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(WitchEntity var1) {
        return WITCH_TEX;
    }

    protected void method_4343(WitchEntity var1, float var2) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.method_5785(var1, var2);
        ItemStack var3 = var1.getStackInHand();
        if (var3 != null) {
            GL11.glPushMatrix();
            if (this.model.child) {
                float var4 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var4, var4, var4);
            }

            this.field_5198.field_5132.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            if (var3.getItem() instanceof BlockItem && BlockRenderer.method_1455(Block.getBlockFromItem(var3.getItem()).getBlockType())) {
                float var8 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var8 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var8, -var8, var8);
            } else if (var3.getItem() == Items.BOW) {
                float var5 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var5, -var5, var5);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var3.getItem().isHandheld()) {
                float var6 = 0.625F;
                if (var3.getItem().shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.method_4344();
                GL11.glScalef(var6, -var6, var6);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var7 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var7, var7, var7);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
            this.dispatcher.heldItemRenderer.method_5731(var1, var3, 0);
            if (var3.getItem().method_3397()) {
                this.dispatcher.heldItemRenderer.method_5731(var1, var3, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void method_4344() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }

    protected void scale(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }
}

