package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.MinecartModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class MinecartRenderer extends EntityRenderer {
    private static final Identifier MINECART_LOCATION = new Identifier("textures/entity/minecart.png");
    protected Model model = new MinecartModel();

    public MinecartRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(MinecartEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        this.bindTexture(var1);
        long var10 = var1.getNetworkId() * 493286711L;
        var10 = var10 * var10 * 4392167121L + var10 * 98761L;
        float var12 = (((float)(var10 >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var13 = (((float)(var10 >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var14 = (((float)(var10 >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        GlStateManager.translatef(var12, var13, var14);
        double var15 = var1.prevX + (var1.x - var1.prevX) * var9;
        double var17 = var1.prevY + (var1.y - var1.prevY) * var9;
        double var19 = var1.prevZ + (var1.z - var1.prevZ) * var9;
        double var21 = 0.3F;
        Vec3d var23 = var1.snapPositionToRail(var15, var17, var19);
        float var24 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var9;
        if (var23 != null) {
            Vec3d var25 = var1.snapPositionToRailWithOffset(var15, var17, var19, var21);
            Vec3d var26 = var1.snapPositionToRailWithOffset(var15, var17, var19, -var21);
            if (var25 == null) {
                var25 = var23;
            }

            if (var26 == null) {
                var26 = var23;
            }

            var2 += var23.x - var15;
            var4 += (var25.y + var26.y) / 2.0 - var17;
            var6 += var23.z - var19;
            Vec3d var27 = var26.add(-var25.x, -var25.y, -var25.z);
            if (var27.length() != 0.0) {
                var27 = var27.normalize();
                var8 = (float)(Math.atan2(var27.z, var27.x) * 180.0 / Math.PI);
                var24 = (float)(Math.atan(var27.y) * 73.0);
            }
        }

        GlStateManager.translatef((float)var2, (float)var4 + 0.375F, (float)var6);
        GlStateManager.rotatef(180.0F - var8, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-var24, 0.0F, 0.0F, 1.0F);
        float var32 = var1.getDamagedTimer() - var9;
        float var33 = var1.getDamage() - var9;
        if (var33 < 0.0F) {
            var33 = 0.0F;
        }

        if (var32 > 0.0F) {
            GlStateManager.rotatef(MathHelper.sin(var32) * var32 * var33 / 10.0F * var1.getDamagedSwingDirection(), 1.0F, 0.0F, 0.0F);
        }

        int var35 = var1.getDisplayBlockOffset();
        Block var28 = var1.getDisplayBlock();
        int var29 = var1.getDisplayBlockMetadata();
        if (var28.getRenderType() != -1) {
            GlStateManager.pushMatrix();
            this.bindTexture(TextureAtlas.BLOCKS_LOCATION);
            float var30 = 0.75F;
            GlStateManager.scalef(var30, var30, var30);
            GlStateManager.translatef(-0.5F, (var35 - 8) / 16.0F, 0.5F);
            this.renderBlockInMinecart(var1, var9, var28, var29);
            GlStateManager.popMatrix();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(var1);
        }

        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        this.model.render(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(MinecartEntity var1) {
        return MINECART_LOCATION;
    }

    protected void renderBlockInMinecart(MinecartEntity var1, float var2, Block var3, int var4) {
        GlStateManager.pushMatrix();
        Minecraft.getInstance().getBlockRenderDispatcher().renderAsItem(var3, var4, var1.getBrightness(var2));
        GlStateManager.popMatrix();
    }
}

