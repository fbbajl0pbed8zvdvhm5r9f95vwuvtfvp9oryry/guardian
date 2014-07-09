package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ProjectileRenderer extends EntityRenderer {
    private float speed;

    public ProjectileRenderer(EntityRenderDispatcher var1, float var2) {
        super(var1);
        this.speed = var2;
    }

    public void render(ProjectileEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        this.bindTexture(var1);
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        float var10 = this.speed;
        GlStateManager.scalef(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
        TextureAtlasSprite var11 = Minecraft.getInstance().getItemRenderer().getModelShaper().getParticleIcon(Items.FIRE_CHARGE);
        Tesselator var12 = Tesselator.getInstance();
        BufferBuilder var13 = var12.getBuffer();
        float var14 = var11.getUMin();
        float var15 = var11.getUMax();
        float var16 = var11.getVMin();
        float var17 = var11.getVMax();
        float var18 = 1.0F;
        float var19 = 0.5F;
        float var20 = 0.25F;
        GlStateManager.rotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        var13.begin();
        var13.normal(0.0F, 1.0F, 0.0F);
        var13.vertex(0.0F - var19, 0.0F - var20, 0.0, var14, var17);
        var13.vertex(var18 - var19, 0.0F - var20, 0.0, var15, var17);
        var13.vertex(var18 - var19, 1.0F - var20, 0.0, var15, var16);
        var13.vertex(0.0F - var19, 1.0F - var20, 0.0, var14, var16);
        var12.end();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ProjectileEntity var1) {
        return TextureAtlas.BLOCKS_LOCATION;
    }
}

