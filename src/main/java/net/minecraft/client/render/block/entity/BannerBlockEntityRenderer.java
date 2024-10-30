package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.model.BannerBlockModel;
import net.minecraft.client.render.block.entity.model.BannerFlagBlockModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.RotationPropertyHelper;

@Environment(EnvType.CLIENT)
public class BannerBlockEntityRenderer implements BlockEntityRenderer<BannerBlockEntity> {
    private static final int ROTATIONS = 16;
    private final BannerBlockModel standingModel;
    private final BannerBlockModel wallModel;
    private final BannerFlagBlockModel standingFlagModel;
    private final BannerFlagBlockModel wallFlagModel;

    public BannerBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.standingModel = new BannerBlockModel(context.getLayerModelPart(EntityModelLayers.STANDING_BANNER));
        this.wallModel = new BannerBlockModel(context.getLayerModelPart(EntityModelLayers.WALL_BANNER));
        this.standingFlagModel = new BannerFlagBlockModel(context.getLayerModelPart(EntityModelLayers.STANDING_BANNER_FLAG));
        this.wallFlagModel = new BannerFlagBlockModel(context.getLayerModelPart(EntityModelLayers.WALL_BANNER_FLAG));
    }

    public void render(BannerBlockEntity bannerBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j) {
        float g = 0.6666667F;
        boolean bl = bannerBlockEntity.getWorld() == null;
        long l;
        BannerBlockModel bannerBlockModel;
        BannerFlagBlockModel bannerFlagBlockModel;
        float h;
        if (bl) {
            l = 0L;
            h = 0.0F;
            bannerBlockModel = this.standingModel;
            bannerFlagBlockModel = this.standingFlagModel;
        } else {
            l = bannerBlockEntity.getWorld().getTime();
            BlockState blockState = bannerBlockEntity.getCachedState();
            if (blockState.getBlock() instanceof BannerBlock) {
                h = -RotationPropertyHelper.toDegrees(blockState.get(BannerBlock.ROTATION));
                bannerBlockModel = this.standingModel;
                bannerFlagBlockModel = this.standingFlagModel;
            } else {
                h = -blockState.get(WallBannerBlock.FACING).asRotation();
                bannerBlockModel = this.wallModel;
                bannerFlagBlockModel = this.wallFlagModel;
            }
        }

        matrixStack.push();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(h));
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        bannerBlockModel.render(matrixStack, ModelBaker.BANNER_BASE.getVertexConsumer(vertexConsumerProvider, RenderLayer::getEntitySolid), i, j);
        BlockPos blockPos = bannerBlockEntity.getPos();
        float o = ((float)Math.floorMod(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l, 100L) + f) / 100.0F;
        bannerFlagBlockModel.sway(o);
        renderCanvas(
            matrixStack,
            vertexConsumerProvider,
            i,
            j,
            bannerFlagBlockModel.getRootPart(),
            ModelBaker.BANNER_BASE,
            true,
            bannerBlockEntity.getColorForState(),
            bannerBlockEntity.getPatterns()
        );
        matrixStack.pop();
    }

    public static void renderCanvas(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        int overlay,
        ModelPart canvas,
        SpriteIdentifier baseSprite,
        boolean isBanner,
        DyeColor color,
        BannerPatternsComponent patterns
    ) {
        renderCanvas(matrices, vertexConsumers, light, overlay, canvas, baseSprite, isBanner, color, patterns, false, true);
    }

    public static void renderCanvas(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        int light,
        int overlay,
        ModelPart canvas,
        SpriteIdentifier baseSprite,
        boolean isBanner,
        DyeColor color,
        BannerPatternsComponent patterns,
        boolean glint,
        boolean solid
    ) {
        canvas.render(matrices, baseSprite.getVertexConsumer(vertexConsumers, RenderLayer::getEntitySolid, solid, glint), light, overlay);
        renderLayer(matrices, vertexConsumers, light, overlay, canvas, isBanner ? TexturedRenderLayers.BANNER_BASE : TexturedRenderLayers.SHIELD_BASE, color);

        for (int i = 0; i < 16 && i < patterns.layers().size(); i++) {
            BannerPatternsComponent.Layer layer = patterns.layers().get(i);
            SpriteIdentifier spriteIdentifier = isBanner
                ? TexturedRenderLayers.getBannerPatternTextureId(layer.pattern())
                : TexturedRenderLayers.getShieldPatternTextureId(layer.pattern());
            renderLayer(matrices, vertexConsumers, light, overlay, canvas, spriteIdentifier, layer.color());
        }
    }

    private static void renderLayer(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, ModelPart canvas, SpriteIdentifier textureId, DyeColor color
    ) {
        int i = color.getEntityColor();
        canvas.render(matrices, textureId.getVertexConsumer(vertexConsumers, RenderLayer::getEntityNoOutline), light, overlay, i);
    }
}

