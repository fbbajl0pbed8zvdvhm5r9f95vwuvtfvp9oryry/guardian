package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.StandingBannerBlock;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.BannerTextures;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.block.entity.BannerModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends BlockEntityRenderer<BannerBlockEntity> {
    private final BannerModel model = new BannerModel();

    public void render(BannerBlockEntity bannerBlockEntity, double d, double e, double f, float g, int i) {
        float h = 0.6666667F;
        boolean bl = bannerBlockEntity.getWorld() == null;
        GlStateManager.pushMatrix();
        ModelPart modelPart = this.model.getPole();
        long l;
        if (bl) {
            l = 0L;
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            modelPart.visible = true;
        } else {
            l = bannerBlockEntity.getWorld().getTime();
            BlockState blockState = bannerBlockEntity.getBlockState();
            if (blockState.getBlock() instanceof StandingBannerBlock) {
                GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                GlStateManager.rotatef(-blockState.get(StandingBannerBlock.ROTATION) * 360 / 16.0F, 0.0F, 1.0F, 0.0F);
                modelPart.visible = true;
            } else {
                GlStateManager.translatef((float)d + 0.5F, (float)e - 0.16666667F, (float)f + 0.5F);
                GlStateManager.rotatef(-blockState.get(WallBannerBlock.FACING).getRotation(), 0.0F, 1.0F, 0.0F);
                GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
                modelPart.visible = false;
            }
        }

        BlockPos blockPos = bannerBlockEntity.getPos();
        float j = (float)(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l) + g;
        this.model.getFlag().rotationX = (-0.0125F + 0.01F * MathHelper.cos(j * (float) Math.PI * 0.02F)) * (float) Math.PI;
        GlStateManager.enableRescaleNormal();
        Identifier identifier = this.getTexture(bannerBlockEntity);
        if (identifier != null) {
            this.bindTexture(identifier);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(0.6666667F, -0.6666667F, -0.6666667F);
            this.model.render();
            GlStateManager.popMatrix();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    @Nullable
    private Identifier getTexture(BannerBlockEntity bannerBlockEntity) {
        return BannerTextures.BANNER_CACHE.get(bannerBlockEntity.getTexture(), bannerBlockEntity.getPatterns(), bannerBlockEntity.getColors());
    }
}

