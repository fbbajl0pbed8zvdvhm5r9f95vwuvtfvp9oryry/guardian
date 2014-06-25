package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Items;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ProjectileRenderer extends EntityRenderer {
    private float speed;

    public ProjectileRenderer(EntityRenderDispatcher var1, float var2) {
        super(var1);
        this.speed = var2;
    }

    public void render(ProjectileEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        this.bindTexture(var1);
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        float var10 = this.speed;
        GL11.glScalef(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
        TextureAtlasSprite var11 = Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(Items.FIRE_CHARGE, 0);
        Tesselator var12 = Tesselator.INSTANCE;
        float var13 = var11.getUMin();
        float var14 = var11.getUMax();
        float var15 = var11.getVMin();
        float var16 = var11.getVMax();
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.25F;
        GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        var12.begin();
        var12.normal(0.0F, 1.0F, 0.0F);
        var12.vertex(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var12.vertex(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var12.vertex(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var12.vertex(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var12.end();
        GlStateManager.disableRescaleNormal();
        GL11.glPopMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ProjectileEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

