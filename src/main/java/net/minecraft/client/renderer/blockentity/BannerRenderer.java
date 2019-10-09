package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BannerRenderer extends BlockEntityRenderer<BannerBlockEntity> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ModelPart flag = new ModelPart(64, 64, 0, 0);
    private final ModelPart pole;
    private final ModelPart bar;

    public BannerRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
        this.flag.addBox(-10.0F, 0.0F, -2.0F, 20.0F, 40.0F, 1.0F, 0.0F);
        this.pole = new ModelPart(64, 64, 44, 0);
        this.pole.addBox(-1.0F, -30.0F, -1.0F, 2.0F, 42.0F, 2.0F, 0.0F);
        this.bar = new ModelPart(64, 64, 0, 42);
        this.bar.addBox(-10.0F, -32.0F, -1.0F, 20.0F, 2.0F, 2.0F, 0.0F);
    }

    public void render(BannerBlockEntity bannerBlockEntity, double d, double e, double f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        float h = 0.6666667F;
        boolean bl = bannerBlockEntity.getLevel() == null;
        poseStack.pushPose();
        long m;
        float k;
        if (bl) {
            m = 0L;
            poseStack.translate(0.5, 0.5, f + 0.5);
            this.pole.visible = !bannerBlockEntity.onlyRenderPattern();
        } else {
            m = bannerBlockEntity.getLevel().getGameTime();
            BlockState blockState = bannerBlockEntity.getBlockState();
            if (blockState.getBlock() instanceof BannerBlock) {
                poseStack.translate(0.5, 0.5, 0.5);
                k = (float)(-(Integer)blockState.getValue(BannerBlock.ROTATION) * 360) / 16.0F;
                poseStack.mulPose(Vector3f.YP.rotationDegrees(k));
                this.pole.visible = true;
            } else {
                poseStack.translate(0.5, -0.1666666716337204, 0.5);
                k = -((Direction)blockState.getValue(WallBannerBlock.FACING)).toYRot();
                poseStack.mulPose(Vector3f.YP.rotationDegrees(k));
                poseStack.translate(0.0, -0.3125, -0.4375);
                this.pole.visible = false;
            }
        }

        TextureAtlasSprite textureAtlasSprite = this.getSprite(ModelBakery.BANNER_BASE);
        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        k = 0.0625F;
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        this.pole.render(poseStack, vertexConsumer, 0.0625F, i, j, textureAtlasSprite);
        this.bar.render(poseStack, vertexConsumer, 0.0625F, i, j, textureAtlasSprite);
        if (bannerBlockEntity.onlyRenderPattern()) {
            this.flag.xRot = 0.0F;
        } else {
            BlockPos blockPos = bannerBlockEntity.getBlockPos();
            float p = (float)((long)(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13) + m) + g;
            this.flag.xRot = (-0.0125F + 0.01F * Mth.cos(p * 3.1415927F * 0.02F)) * 3.1415927F;
        }

        this.flag.y = -32.0F;
        this.flag.render(poseStack, vertexConsumer, 0.0625F, i, j, textureAtlasSprite);
        List<BannerPattern> list = bannerBlockEntity.getPatterns();
        List<DyeColor> list2 = bannerBlockEntity.getColors();
        VertexConsumer vertexConsumer2 = multiBufferSource.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS));
        if (list == null) {
            LOGGER.error("patterns are null");
        } else if (list2 == null) {
            LOGGER.error("colors are null");
        } else {
            for(int q = 0; q < 17 && q < list.size() && q < list2.size(); ++q) {
                BannerPattern bannerPattern = (BannerPattern)list.get(q);
                DyeColor dyeColor = (DyeColor)list2.get(q);
                float[] fs = dyeColor.getTextureDiffuseColors();
                this.flag.render(poseStack, vertexConsumer2, 0.0625F, i, j, this.getSprite(bannerPattern.location()), fs[0], fs[1], fs[2]);
            }
        }

        poseStack.popPose();
        poseStack.popPose();
    }
}

