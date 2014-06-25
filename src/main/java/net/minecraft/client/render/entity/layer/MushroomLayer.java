package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.MooshroomRenderer;
import net.minecraft.client.render.model.entity.QuadrupedModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MushroomLayer implements EntityRenderLayer {
    private final MooshroomRenderer parent;

    public MushroomLayer(MooshroomRenderer var1) {
        this.parent = var1;
    }

    public void render(MooshroomEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isBaby() && !var1.isInvisible()) {
            BlockRenderDispatcher var9 = Minecraft.getInstance().getBlockRenderDispatcher();
            this.parent.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            GlStateManager.enableCull();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.2F, 0.35F, 0.5F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
            var9.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslatef(0.1F, 0.0F, -0.6F);
            GL11.glRotatef(42.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
            var9.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            ((QuadrupedModel)this.parent.getModel()).head.transform(0.0625F);
            GL11.glScalef(1.0F, -1.0F, 1.0F);
            GL11.glTranslatef(0.0F, 0.7F, -0.2F);
            GL11.glRotatef(12.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, 0.5F);
            var9.renderAsItem(Blocks.RED_MUSHROOM, 0, 1.0F);
            GL11.glPopMatrix();
            GlStateManager.disableCull();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

