package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.MinecartEntityModel;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class MinecartEntityRenderer extends EntityRenderer {
    private static final Identifier field_6505 = new Identifier("textures/entity/minecart.png");
    protected EntityModel field_2129 = new MinecartEntityModel();

    public MinecartEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(AbstractMinecartEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        this.bindTexture(var1);
        long var10 = var1.getEntityId() * 493286711L;
        var10 = var10 * var10 * 4392167121L + var10 * 98761L;
        float var12 = (((float)(var10 >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var13 = (((float)(var10 >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float var14 = (((float)(var10 >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        GlStateManager.translate(var12, var13, var14);
        double var15 = var1.prevTickX + (var1.x - var1.prevTickX) * var9;
        double var17 = var1.prevTickY + (var1.y - var1.prevTickY) * var9;
        double var19 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var9;
        double var21 = 0.3F;
        Vec3d var23 = var1.snapPositionToRail(var15, var17, var19);
        float var24 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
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

        GlStateManager.translate((float)var2, (float)var4 + 0.375F, (float)var6);
        GlStateManager.rotate(180.0F - var8, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-var24, 0.0F, 0.0F, 1.0F);
        float var31 = var1.getDamageWobbleTicks() - var9;
        float var32 = var1.getDamageWobbleStrength() - var9;
        if (var32 < 0.0F) {
            var32 = 0.0F;
        }

        if (var31 > 0.0F) {
            GlStateManager.rotate(MathHelper.sin(var31) * var31 * var32 / 10.0F * var1.getDamageWobbleSide(), 1.0F, 0.0F, 0.0F);
        }

        int var34 = var1.getBlockOffset();
        BlockState var28 = var1.getContainedBlock();
        if (var28.getBlock().getBlockType() != -1) {
            GlStateManager.pushMatrix();
            this.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            float var29 = 0.75F;
            GlStateManager.scale(var29, var29, var29);
            GlStateManager.translate(-0.5F, (var34 - 8) / 16.0F, 0.5F);
            this.method_5180(var1, var9, var28);
            GlStateManager.popMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(var1);
        }

        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        this.field_2129.render(var1, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(AbstractMinecartEntity var1) {
        return field_6505;
    }

    protected void method_5180(AbstractMinecartEntity var1, float var2, BlockState var3) {
        GlStateManager.pushMatrix();
        MinecraftClient.getInstance().getBlockRenderManager().renderBlockEntity(var3, var1.getBrightnessAtEyes(var2));
        GlStateManager.popMatrix();
    }
}

