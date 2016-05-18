package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.render.BannerTextures;
import net.minecraft.client.render.model.block.entity.BannerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends BlockEntityRenderer<BannerBlockEntity> {
    private final BannerModel model = new BannerModel();

    public void render(BannerBlockEntity bannerBlockEntity, double d, double e, double f, float g, int i) {
        boolean bl = bannerBlockEntity.getWorld() != null;
        boolean bl2 = !bl || bannerBlockEntity.getBlock() == Blocks.STANDING_BANNER;
        int j = bl ? bannerBlockEntity.getBlockMetadata() : 0;
        long l = bl ? bannerBlockEntity.getWorld().getTime() : 0L;
        GlStateManager.pushMatrix();
        float h = 0.6666667F;
        if (bl2) {
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            float k = j * 360 / 16.0F;
            GlStateManager.rotatef(-k, 0.0F, 1.0F, 0.0F);
            this.model.pole.visible = true;
        } else {
            int m = j;
            float n = 0.0F;
            if (m == 2) {
                n = 180.0F;
            }

            if (m == 4) {
                n = 90.0F;
            }

            if (m == 5) {
                n = -90.0F;
            }

            GlStateManager.translatef((float)d + 0.5F, (float)e - 0.16666667F, (float)f + 0.5F);
            GlStateManager.rotatef(-n, 0.0F, 1.0F, 0.0F);
            GlStateManager.translatef(0.0F, -0.3125F, -0.4375F);
            this.model.pole.visible = false;
        }

        BlockPos blockPos = bannerBlockEntity.getPos();
        float o = blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + (float)l + g;
        this.model.flag.rotationX = (-0.0125F + 0.01F * MathHelper.cos(o * (float) Math.PI * 0.02F)) * (float) Math.PI;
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

