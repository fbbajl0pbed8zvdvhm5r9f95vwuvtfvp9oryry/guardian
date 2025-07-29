package net.minecraft.client.render.block.entity;

import java.util.Set;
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
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BannerBlockEntityRenderer implements BlockEntityRenderer<BannerBlockEntity> {
    private static final int ROTATIONS = 16;
    private static final float field_55282 = 0.6666667F;
    private final SpriteHolder field_61779;
    private final BannerBlockModel standingModel;
    private final BannerBlockModel wallModel;
    private final BannerFlagBlockModel standingFlagModel;
    private final BannerFlagBlockModel wallFlagModel;

    public BannerBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this(context.loadedEntityModels(), context.materials());
    }

    public BannerBlockEntityRenderer(SpecialModelRenderer.BakeContext bakeContext) {
        this(bakeContext.entityModelSet(), bakeContext.materials());
    }

    public BannerBlockEntityRenderer(LoadedEntityModels models, SpriteHolder spriteHolder) {
        this.field_61779 = spriteHolder;
        this.standingModel = new BannerBlockModel(models.getModelPart(EntityModelLayers.STANDING_BANNER));
        this.wallModel = new BannerBlockModel(models.getModelPart(EntityModelLayers.WALL_BANNER));
        this.standingFlagModel = new BannerFlagBlockModel(models.getModelPart(EntityModelLayers.STANDING_BANNER_FLAG));
        this.wallFlagModel = new BannerFlagBlockModel(models.getModelPart(EntityModelLayers.WALL_BANNER_FLAG));
    }

    public void render(
        BannerBlockEntity bannerBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j, Vec3d vec3d
    ) {
        BlockState blockState = bannerBlockEntity.getCachedState();
        BannerBlockModel bannerBlockModel;
        BannerFlagBlockModel bannerFlagBlockModel;
        float g;
        if (blockState.getBlock() instanceof BannerBlock) {
            g = -RotationPropertyHelper.toDegrees(blockState.get(BannerBlock.ROTATION));
            bannerBlockModel = this.standingModel;
            bannerFlagBlockModel = this.standingFlagModel;
        } else {
            g = -blockState.get(WallBannerBlock.FACING).getPositiveHorizontalDegrees();
            bannerBlockModel = this.wallModel;
            bannerFlagBlockModel = this.wallFlagModel;
        }

        long l = bannerBlockEntity.getWorld().getTime();
        BlockPos blockPos = bannerBlockEntity.getPos();
        float k = ((float)Math.floorMod(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l, 100L) + f) / 100.0F;
        render(
            this.field_61779,
            matrixStack,
            vertexConsumerProvider,
            i,
            j,
            g,
            bannerBlockModel,
            bannerFlagBlockModel,
            k,
            bannerBlockEntity.getColorForState(),
            bannerBlockEntity.getPatterns()
        );
    }

    public void renderAsItem(
        MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int light, int overlay, DyeColor baseColor, BannerPatternsComponent patterns
    ) {
        render(
            this.field_61779, matrixStack, vertexConsumerProvider, light, overlay, 0.0F, this.standingModel, this.standingFlagModel, 0.0F, baseColor, patterns
        );
    }

    private static void render(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        int j,
        float f,
        BannerBlockModel bannerBlockModel,
        BannerFlagBlockModel bannerFlagBlockModel,
        float g,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent
    ) {
        matrixStack.push();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        bannerBlockModel.render(matrixStack, ModelBaker.BANNER_BASE.getVertexConsumer(spriteHolder, vertexConsumerProvider, RenderLayer::getEntitySolid), i, j);
        bannerFlagBlockModel.setAngles(g);
        renderCanvas(
            spriteHolder,
            matrixStack,
            vertexConsumerProvider,
            i,
            j,
            bannerFlagBlockModel.getRootPart(),
            ModelBaker.BANNER_BASE,
            true,
            dyeColor,
            bannerPatternsComponent
        );
        matrixStack.pop();
    }

    public static void renderCanvas(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent
    ) {
        renderCanvas(spriteHolder, matrixStack, vertexConsumerProvider, i, j, modelPart, spriteIdentifier, bl, dyeColor, bannerPatternsComponent, false, true);
    }

    public static void renderCanvas(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent,
        boolean bl2,
        boolean bl3
    ) {
        modelPart.render(matrixStack, spriteIdentifier.getVertexConsumer(spriteHolder, vertexConsumerProvider, RenderLayer::getEntitySolid, bl3, bl2), i, j);
        renderLayer(
            spriteHolder,
            matrixStack,
            vertexConsumerProvider,
            i,
            j,
            modelPart,
            bl ? TexturedRenderLayers.BANNER_BASE : TexturedRenderLayers.SHIELD_BASE,
            dyeColor
        );

        for (int k = 0; k < 16 && k < bannerPatternsComponent.layers().size(); k++) {
            BannerPatternsComponent.Layer layer = bannerPatternsComponent.layers().get(k);
            SpriteIdentifier spriteIdentifier2 = bl
                ? TexturedRenderLayers.getBannerPatternTextureId(layer.pattern())
                : TexturedRenderLayers.getShieldPatternTextureId(layer.pattern());
            renderLayer(spriteHolder, matrixStack, vertexConsumerProvider, i, j, modelPart, spriteIdentifier2, layer.color());
        }
    }

    private static void renderLayer(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        DyeColor dyeColor
    ) {
        int k = dyeColor.getEntityColor();
        modelPart.render(matrixStack, spriteIdentifier.getVertexConsumer(spriteHolder, vertexConsumerProvider, RenderLayer::getEntityNoOutline), i, j, k);
    }

    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        this.standingModel.getRootPart().collectVertices(matrixStack, vertices);
        this.standingFlagModel.setAngles(0.0F);
        this.standingFlagModel.getRootPart().collectVertices(matrixStack, vertices);
    }
}

