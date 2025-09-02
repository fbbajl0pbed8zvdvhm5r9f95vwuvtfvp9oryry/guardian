package net.minecraft.client.render.block.entity;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WallBannerBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.block.entity.model.BannerBlockModel;
import net.minecraft.client.render.block.entity.model.BannerFlagBlockModel;
import net.minecraft.client.render.block.entity.state.BannerBlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.BannerPatternsComponent;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Unit;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BannerBlockEntityRenderer implements BlockEntityRenderer<BannerBlockEntity, BannerBlockEntityRenderState> {
    private static final int ROTATIONS = 16;
    private static final float field_55282 = 0.6666667F;
    private final SpriteHolder materials;
    private final BannerBlockModel standingModel;
    private final BannerBlockModel wallModel;
    private final BannerFlagBlockModel standingFlagModel;
    private final BannerFlagBlockModel wallFlagModel;

    public BannerBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this(context.loadedEntityModels(), context.spriteHolder());
    }

    public BannerBlockEntityRenderer(SpecialModelRenderer.BakeContext context) {
        this(context.entityModelSet(), context.spriteHolder());
    }

    public BannerBlockEntityRenderer(LoadedEntityModels models, SpriteHolder materials) {
        this.materials = materials;
        this.standingModel = new BannerBlockModel(models.getModelPart(EntityModelLayers.STANDING_BANNER));
        this.wallModel = new BannerBlockModel(models.getModelPart(EntityModelLayers.WALL_BANNER));
        this.standingFlagModel = new BannerFlagBlockModel(models.getModelPart(EntityModelLayers.STANDING_BANNER_FLAG));
        this.wallFlagModel = new BannerFlagBlockModel(models.getModelPart(EntityModelLayers.WALL_BANNER_FLAG));
    }

    public BannerBlockEntityRenderState createRenderState() {
        return new BannerBlockEntityRenderState();
    }

    public void updateRenderState(
        BannerBlockEntity bannerBlockEntity,
        BannerBlockEntityRenderState bannerBlockEntityRenderState,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.updateRenderState(bannerBlockEntity, bannerBlockEntityRenderState, f, vec3d, crumblingOverlayCommand);
        bannerBlockEntityRenderState.dyeColor = bannerBlockEntity.getColorForState();
        bannerBlockEntityRenderState.bannerPatterns = bannerBlockEntity.getPatterns();
        BlockState blockState = bannerBlockEntity.getCachedState();
        if (blockState.getBlock() instanceof BannerBlock) {
            bannerBlockEntityRenderState.yaw = -RotationPropertyHelper.toDegrees(blockState.get(BannerBlock.ROTATION));
            bannerBlockEntityRenderState.standing = true;
        } else {
            bannerBlockEntityRenderState.yaw = -blockState.get(WallBannerBlock.FACING).getPositiveHorizontalDegrees();
            bannerBlockEntityRenderState.standing = false;
        }

        long l = bannerBlockEntity.getWorld() != null ? bannerBlockEntity.getWorld().getTime() : 0L;
        BlockPos blockPos = bannerBlockEntity.getPos();
        bannerBlockEntityRenderState.pitch = ((float)Math.floorMod(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l, 100L) + f) / 100.0F;
    }

    public void render(BannerBlockEntityRenderState bannerBlockEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        BannerBlockModel bannerBlockModel;
        BannerFlagBlockModel bannerFlagBlockModel;
        if (bannerBlockEntityRenderState.standing) {
            bannerBlockModel = this.standingModel;
            bannerFlagBlockModel = this.standingFlagModel;
        } else {
            bannerBlockModel = this.wallModel;
            bannerFlagBlockModel = this.wallFlagModel;
        }

        render(
            this.materials,
            matrixStack,
            orderedRenderCommandQueue,
            bannerBlockEntityRenderState.lightmapCoordinates,
            OverlayTexture.DEFAULT_UV,
            bannerBlockEntityRenderState.yaw,
            bannerBlockModel,
            bannerFlagBlockModel,
            bannerBlockEntityRenderState.pitch,
            bannerBlockEntityRenderState.dyeColor,
            bannerBlockEntityRenderState.bannerPatterns,
            bannerBlockEntityRenderState.crumblingOverlay
        );
    }

    public void renderAsItem(
        MatrixStack matrices, OrderedRenderCommandQueue queue, int light, int overlay, DyeColor baseColor, BannerPatternsComponent patterns
    ) {
        render(this.materials, matrices, queue, light, overlay, 0.0F, this.standingModel, this.standingFlagModel, 0.0F, baseColor, patterns, null);
    }

    private static void render(
        SpriteHolder materials,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int light,
        int overlay,
        float yaw,
        BannerBlockModel model,
        BannerFlagBlockModel flagModel,
        float pitch,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatterns,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        matrices.push();
        matrices.translate(0.5F, 0.0F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.scale(0.6666667F, -0.6666667F, -0.6666667F);
        SpriteIdentifier spriteIdentifier = ModelBaker.BANNER_BASE;
        queue.submitModel(
            model,
            Unit.INSTANCE,
            matrices,
            spriteIdentifier.getRenderLayer(RenderLayer::getEntitySolid),
            light,
            overlay,
            -1,
            materials.getSprite(spriteIdentifier),
            0,
            crumblingOverlay
        );
        flagModel.setAngles(pitch);
        renderCanvas(materials, matrices, queue, light, overlay, flagModel.getRootPart(), spriteIdentifier, true, dyeColor, bannerPatterns, crumblingOverlay);
        matrices.pop();
    }

    public static void renderCanvas(
        SpriteHolder materials,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int light,
        int overlay,
        ModelPart part,
        SpriteIdentifier spriteId,
        boolean useBannerLayer,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatterns,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        renderCanvas(materials, matrices, queue, light, overlay, part, spriteId, useBannerLayer, dyeColor, bannerPatterns, false, true, crumblingOverlay);
    }

    public static void renderCanvas(
        SpriteHolder materials,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int light,
        int overlay,
        ModelPart part,
        SpriteIdentifier spriteId,
        boolean useBannerLayer,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatterns,
        boolean sheeted,
        boolean hasGlint,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        queue.submitModelPart(
            part, matrices, spriteId.getRenderLayer(RenderLayer::getEntitySolid), light, overlay, materials.getSprite(spriteId), hasGlint, sheeted
        );
        renderLayer(
            materials,
            matrices,
            queue,
            light,
            overlay,
            part,
            useBannerLayer ? TexturedRenderLayers.BANNER_BASE : TexturedRenderLayers.SHIELD_BASE,
            dyeColor,
            crumblingOverlay
        );

        for (int i = 0; i < 16 && i < bannerPatterns.layers().size(); i++) {
            BannerPatternsComponent.Layer layer = bannerPatterns.layers().get(i);
            SpriteIdentifier spriteIdentifier = useBannerLayer
                ? TexturedRenderLayers.getBannerPatternTextureId(layer.pattern())
                : TexturedRenderLayers.getShieldPatternTextureId(layer.pattern());
            renderLayer(materials, matrices, queue, light, overlay, part, spriteIdentifier, layer.color(), null);
        }
    }

    private static void renderLayer(
        SpriteHolder materials,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int light,
        int overlay,
        ModelPart part,
        SpriteIdentifier spriteId,
        DyeColor dyeColor,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        int i = dyeColor.getEntityColor();
        queue.submitModelPart(
            part, matrices, spriteId.getRenderLayer(RenderLayer::getEntityNoOutline), light, overlay, materials.getSprite(spriteId), i, crumblingOverlay
        );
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

