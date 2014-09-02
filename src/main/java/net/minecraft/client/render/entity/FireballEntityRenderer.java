package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.projectile.ExplosiveProjectileEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class FireballEntityRenderer extends EntityRenderer {
    private float speed;

    public FireballEntityRenderer(EntityRenderDispatcher var1, float var2) {
        super(var1);
        this.speed = var2;
    }

    public void render(ExplosiveProjectileEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        this.bindTexture(var1);
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        float var10 = this.speed;
        GlStateManager.scale(var10 / 1.0F, var10 / 1.0F, var10 / 1.0F);
        Sprite var11 = MinecraftClient.getInstance().getItemRenderer().getModels().getSprite(Items.FIRE_CHARGE);
        Tessellator var12 = Tessellator.getInstance();
        BufferBuilder var13 = var12.getBuffer();
        float var14 = var11.getMinU();
        float var15 = var11.getMaxU();
        float var16 = var11.getMinV();
        float var17 = var11.getMaxV();
        float var18 = 1.0F;
        float var19 = 0.5F;
        float var20 = 0.25F;
        GlStateManager.rotate(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        var13.method_21806();
        var13.method_21808(0.0F, 1.0F, 0.0F);
        var13.method_9728(0.0F - var19, 0.0F - var20, 0.0, var14, var17);
        var13.method_9728(var18 - var19, 0.0F - var20, 0.0, var15, var17);
        var13.method_9728(var18 - var19, 1.0F - var20, 0.0, var15, var16);
        var13.method_9728(0.0F - var19, 1.0F - var20, 0.0, var14, var16);
        var12.method_9927();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(ExplosiveProjectileEntity var1) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }
}

