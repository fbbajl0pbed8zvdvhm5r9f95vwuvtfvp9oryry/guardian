package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.entity.mob.monster.WitchEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitchRenderer extends MobRenderer<WitchEntity> {
    private WitchModel model = (WitchModel)this.model;
    private int version = this.model.getVersion();

    public WitchRenderer() {
        super(new WitchModel(0.0F), 0.5F);
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getDisplayItemInHand();
        if (this.model.getVersion() != this.version) {
            Minecraft.getInstance().getLogger().info("Loaded new witch model");
            this.model = this.model = new WitchModel(0.0F);
            this.version = this.model.getVersion();
        }

        this.model.itemInHand = var10 != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void renderMore(WitchEntity var1, float var2) {
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.renderMore(var1, var2);
        ItemStack var4 = var1.getDisplayItemInHand();
        if (var4 != null) {
            GL11.glPushMatrix();
            if (this.model.isBaby) {
                float var5 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var5, var5, var5);
            }

            this.model.nose.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            if (var4.id < 256 && BlockRenderer.isItem3d(Block.BY_ID[var4.id].getRenderType())) {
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
            } else if (Item.BY_ID[var4.id].isHandheld()) {
                float var7 = 0.625F;
                if (Item.BY_ID[var4.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.translate();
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
            this.dispatcher.itemInHandRenderer.render(var1, var4, 0);
            if (var4.getItem().isLayered()) {
                this.dispatcher.itemInHandRenderer.render(var1, var4, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void translate() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }
}

