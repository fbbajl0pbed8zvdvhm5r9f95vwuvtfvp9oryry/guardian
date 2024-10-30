package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.BannerFlagModel;
import net.minecraft.client.model.BannerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RotationSegment;

@Environment(EnvType.CLIENT)
public class BannerRenderer implements BlockEntityRenderer<BannerBlockEntity> {
    private static final int MAX_PATTERNS = 16;
    private final BannerModel standingModel;
    private final BannerModel wallModel;
    private final BannerFlagModel standingFlagModel;
    private final BannerFlagModel wallFlagModel;

    public BannerRenderer(BlockEntityRendererProvider.Context context) {
        this.standingModel = new BannerModel(context.bakeLayer(ModelLayers.STANDING_BANNER));
        this.wallModel = new BannerModel(context.bakeLayer(ModelLayers.WALL_BANNER));
        this.standingFlagModel = new BannerFlagModel(context.bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
        this.wallFlagModel = new BannerFlagModel(context.bakeLayer(ModelLayers.WALL_BANNER_FLAG));
    }

    public void render(BannerBlockEntity bannerBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        float g = 0.6666667F;
        boolean bl = bannerBlockEntity.getLevel() == null;
        long l;
        BannerModel bannerModel;
        BannerFlagModel bannerFlagModel;
        float h;
        if (bl) {
            l = 0L;
            h = 0.0F;
            bannerModel = this.standingModel;
            bannerFlagModel = this.standingFlagModel;
        } else {
            l = bannerBlockEntity.getLevel().getGameTime();
            BlockState blockState = bannerBlockEntity.getBlockState();
            if (blockState.getBlock() instanceof BannerBlock) {
                h = -RotationSegment.convertToDegrees(blockState.getValue(BannerBlock.ROTATION));
                bannerModel = this.standingModel;
                bannerFlagModel = this.standingFlagModel;
            } else {
                h = -blockState.getValue(WallBannerBlock.FACING).toYRot();
                bannerModel = this.wallModel;
                bannerFlagModel = this.wallFlagModel;
            }
        }

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(h));
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        bannerModel.renderToBuffer(poseStack, ModelBakery.BANNER_BASE.buffer(multiBufferSource, RenderType::entitySolid), i, j);
        BlockPos blockPos = bannerBlockEntity.getBlockPos();
        float o = ((float)Math.floorMod(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l, 100L) + f) / 100.0F;
        bannerFlagModel.setupAnim(o);
        renderPatterns(
            poseStack,
            multiBufferSource,
            i,
            j,
            bannerFlagModel.root(),
            ModelBakery.BANNER_BASE,
            true,
            bannerBlockEntity.getBaseColor(),
            bannerBlockEntity.getPatterns()
        );
        poseStack.popPose();
    }

    public static void renderPatterns(
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        ModelPart modelPart,
        Material material,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternLayers bannerPatternLayers
    ) {
        renderPatterns(poseStack, multiBufferSource, i, j, modelPart, material, bl, dyeColor, bannerPatternLayers, false, true);
    }

    public static void renderPatterns(
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        ModelPart modelPart,
        Material material,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternLayers bannerPatternLayers,
        boolean bl2,
        boolean bl3
    ) {
        modelPart.render(poseStack, material.buffer(multiBufferSource, RenderType::entitySolid, bl3, bl2), i, j);
        renderPatternLayer(poseStack, multiBufferSource, i, j, modelPart, bl ? Sheets.BANNER_BASE : Sheets.SHIELD_BASE, dyeColor);

        for (int k = 0; k < 16 && k < bannerPatternLayers.layers().size(); k++) {
            BannerPatternLayers.Layer layer = bannerPatternLayers.layers().get(k);
            Material material2 = bl ? Sheets.getBannerMaterial(layer.pattern()) : Sheets.getShieldMaterial(layer.pattern());
            renderPatternLayer(poseStack, multiBufferSource, i, j, modelPart, material2, layer.color());
        }
    }

    private static void renderPatternLayer(
        PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, ModelPart modelPart, Material material, DyeColor dyeColor
    ) {
        int k = dyeColor.getTextureDiffuseColor();
        modelPart.render(poseStack, material.buffer(multiBufferSource, RenderType::entityNoOutline), i, j, k);
    }
}

