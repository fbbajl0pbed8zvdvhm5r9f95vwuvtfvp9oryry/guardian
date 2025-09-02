package net.minecraft.client.render.block.entity;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11949;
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
public class BannerBlockEntityRenderer implements BlockEntityRenderer<BannerBlockEntity, class_11949> {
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

    public class_11949 method_74335() {
        return new class_11949();
    }

    public void method_74331(
        BannerBlockEntity bannerBlockEntity,
        class_11949 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(bannerBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62660 = bannerBlockEntity.getColorForState();
        lvt2.field_62661 = bannerBlockEntity.getPatterns();
        BlockState blockState = bannerBlockEntity.getCachedState();
        if (blockState.getBlock() instanceof BannerBlock) {
            lvt2.field_62663 = -RotationPropertyHelper.toDegrees(blockState.get(BannerBlock.ROTATION));
            lvt2.field_62664 = true;
        } else {
            lvt2.field_62663 = -blockState.get(WallBannerBlock.FACING).getPositiveHorizontalDegrees();
            lvt2.field_62664 = false;
        }

        long l = bannerBlockEntity.getWorld() != null ? bannerBlockEntity.getWorld().getTime() : 0L;
        BlockPos blockPos = bannerBlockEntity.getPos();
        lvt2.field_62662 = ((float)Math.floorMod(blockPos.getX() * 7 + blockPos.getY() * 9 + blockPos.getZ() * 13 + l, 100L) + f) / 100.0F;
    }

    public void render(class_11949 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        BannerBlockModel bannerBlockModel;
        BannerFlagBlockModel bannerFlagBlockModel;
        if (lvt1.field_62664) {
            bannerBlockModel = this.standingModel;
            bannerFlagBlockModel = this.standingFlagModel;
        } else {
            bannerBlockModel = this.wallModel;
            bannerFlagBlockModel = this.wallFlagModel;
        }

        render(
            this.field_61779,
            matrixStack,
            orderedRenderCommandQueue,
            lvt1.field_62676,
            OverlayTexture.DEFAULT_UV,
            lvt1.field_62663,
            bannerBlockModel,
            bannerFlagBlockModel,
            lvt1.field_62662,
            lvt1.field_62660,
            lvt1.field_62661,
            lvt1.field_62677
        );
    }

    public void renderAsItem(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int light,
        int overlay,
        DyeColor baseColor,
        BannerPatternsComponent patterns
    ) {
        render(
            this.field_61779,
            matrixStack,
            orderedRenderCommandQueue,
            light,
            overlay,
            0.0F,
            this.standingModel,
            this.standingFlagModel,
            0.0F,
            baseColor,
            patterns,
            null
        );
    }

    private static void render(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int i,
        int j,
        float f,
        BannerBlockModel bannerBlockModel,
        BannerFlagBlockModel bannerFlagBlockModel,
        float g,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        matrixStack.push();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        matrixStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        SpriteIdentifier spriteIdentifier = ModelBaker.BANNER_BASE;
        orderedRenderCommandQueue.submitModel(
            bannerBlockModel,
            Unit.INSTANCE,
            matrixStack,
            spriteIdentifier.getRenderLayer(RenderLayer::getEntitySolid),
            i,
            j,
            -1,
            spriteHolder.getSprite(spriteIdentifier),
            0,
            crumblingOverlayCommand
        );
        bannerFlagBlockModel.setAngles(g);
        renderCanvas(
            spriteHolder,
            matrixStack,
            orderedRenderCommandQueue,
            i,
            j,
            bannerFlagBlockModel.getRootPart(),
            spriteIdentifier,
            true,
            dyeColor,
            bannerPatternsComponent,
            crumblingOverlayCommand
        );
        matrixStack.pop();
    }

    public static void renderCanvas(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        renderCanvas(
            spriteHolder,
            matrixStack,
            orderedRenderCommandQueue,
            i,
            j,
            modelPart,
            spriteIdentifier,
            bl,
            dyeColor,
            bannerPatternsComponent,
            false,
            true,
            crumblingOverlayCommand
        );
    }

    public static void renderCanvas(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        boolean bl,
        DyeColor dyeColor,
        BannerPatternsComponent bannerPatternsComponent,
        boolean bl2,
        boolean bl3,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        orderedRenderCommandQueue.submitModelPart(
            modelPart, matrixStack, spriteIdentifier.getRenderLayer(RenderLayer::getEntitySolid), i, j, spriteHolder.getSprite(spriteIdentifier), bl3, bl2
        );
        renderLayer(
            spriteHolder,
            matrixStack,
            orderedRenderCommandQueue,
            i,
            j,
            modelPart,
            bl ? TexturedRenderLayers.BANNER_BASE : TexturedRenderLayers.SHIELD_BASE,
            dyeColor,
            crumblingOverlayCommand
        );

        for (int k = 0; k < 16 && k < bannerPatternsComponent.layers().size(); k++) {
            BannerPatternsComponent.Layer layer = bannerPatternsComponent.layers().get(k);
            SpriteIdentifier spriteIdentifier2 = bl
                ? TexturedRenderLayers.getBannerPatternTextureId(layer.pattern())
                : TexturedRenderLayers.getShieldPatternTextureId(layer.pattern());
            renderLayer(spriteHolder, matrixStack, orderedRenderCommandQueue, i, j, modelPart, spriteIdentifier2, layer.color(), null);
        }
    }

    private static void renderLayer(
        SpriteHolder spriteHolder,
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        int i,
        int j,
        ModelPart modelPart,
        SpriteIdentifier spriteIdentifier,
        DyeColor dyeColor,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        int k = dyeColor.getEntityColor();
        orderedRenderCommandQueue.submitModelPart(
            modelPart,
            matrixStack,
            spriteIdentifier.getRenderLayer(RenderLayer::getEntityNoOutline),
            i,
            j,
            spriteHolder.getSprite(spriteIdentifier),
            k,
            crumblingOverlayCommand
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

