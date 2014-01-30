package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.model.entity.WitchModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitchRenderer extends MobRenderer {
    private static final Identifier WITCH_LOCATION = new Identifier("textures/entity/witch.png");
    private final WitchModel model = (WitchModel)this.model;

    public WitchRenderer(EntityRenderDispatcher var1) {
        super(var1, new WitchModel(0.0F), 0.5F);
    }

    public void render(WitchEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getDisplayItemInHand();
        this.model.itemInHand = var10 != null;
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(WitchEntity var1) {
        return WITCH_LOCATION;
    }

    protected void renderLayers(WitchEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        ItemStack var9 = var1.getDisplayItemInHand();
        if (var9 != null) {
            GL11.glPushMatrix();
            if (this.model.isBaby) {
                float var10 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var10, var10, var10);
            }

            this.model.nose.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.53125F, 0.21875F);
            if (var9.getItem() instanceof BlockItem && BlockRenderDispatcher.isItem3d(Block.byItem(var9.getItem()).getRenderType())) {
                float var14 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var14 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var14, -var14, var14);
            } else if (var9.getItem() == Items.BOW) {
                float var11 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var11, -var11, var11);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var9.getItem().isHandheld()) {
                float var12 = 0.625F;
                if (var9.getItem().shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.glTranslate();
                GL11.glScalef(var12, -var12, var12);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var13 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var13, var13, var13);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            GL11.glRotatef(-15.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(40.0F, 0.0F, 0.0F, 1.0F);
            this.dispatcher.itemInHandRenderer.render(var1, var9, 0);
            if (var9.getItem().isLayered()) {
                this.dispatcher.itemInHandRenderer.render(var1, var9, 1);
            }

            GL11.glPopMatrix();
        }
    }

    @Override
    public void glTranslate() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }

    protected void applyScale(WitchEntity var1, float var2) {
        float var3 = 0.9375F;
        GL11.glScalef(var3, var3, var3);
    }
}

