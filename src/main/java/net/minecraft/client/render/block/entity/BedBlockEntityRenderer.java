package net.minecraft.client.render.block.entity;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoubleBlockProperties;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelPartNames;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Unit;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class BedBlockEntityRenderer implements BlockEntityRenderer<BedBlockEntity> {
    private final SpriteHolder field_61780;
    private final Model.SinglePartModel bedHead;
    private final Model.SinglePartModel bedFoot;

    public BedBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this(ctx.materials(), ctx.loadedEntityModels());
    }

    public BedBlockEntityRenderer(SpecialModelRenderer.BakeContext bakeContext) {
        this(bakeContext.materials(), bakeContext.entityModelSet());
    }

    public BedBlockEntityRenderer(SpriteHolder spriteHolder, LoadedEntityModels loadedEntityModels) {
        this.field_61780 = spriteHolder;
        this.bedHead = new Model.SinglePartModel(loadedEntityModels.getModelPart(EntityModelLayers.BED_HEAD), RenderLayer::getEntitySolid);
        this.bedFoot = new Model.SinglePartModel(loadedEntityModels.getModelPart(EntityModelLayers.BED_FOOT), RenderLayer::getEntitySolid);
    }

    public static TexturedModelData getHeadTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("main", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), ModelTransform.NONE);
        modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG,
            ModelPartBuilder.create().uv(50, 6).cuboid(0.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
            ModelTransform.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI / 2))
        );
        modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG,
            ModelPartBuilder.create().uv(50, 18).cuboid(-16.0F, 6.0F, 0.0F, 3.0F, 3.0F, 3.0F),
            ModelTransform.rotation((float) (Math.PI / 2), 0.0F, (float) Math.PI)
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public static TexturedModelData getFootTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("main", ModelPartBuilder.create().uv(0, 22).cuboid(0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 6.0F), ModelTransform.NONE);
        modelPartData.addChild(
            EntityModelPartNames.LEFT_LEG,
            ModelPartBuilder.create().uv(50, 0).cuboid(0.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F),
            ModelTransform.rotation((float) (Math.PI / 2), 0.0F, 0.0F)
        );
        modelPartData.addChild(
            EntityModelPartNames.RIGHT_LEG,
            ModelPartBuilder.create().uv(50, 12).cuboid(-16.0F, 6.0F, -16.0F, 3.0F, 3.0F, 3.0F),
            ModelTransform.rotation((float) (Math.PI / 2), 0.0F, (float) (Math.PI * 3.0 / 2.0))
        );
        return TexturedModelData.of(modelData, 64, 64);
    }

    public void render(
        BedBlockEntity bedBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        World world = bedBlockEntity.getWorld();
        if (world != null) {
            SpriteIdentifier spriteIdentifier = TexturedRenderLayers.getBedTextureId(bedBlockEntity.getColor());
            BlockState blockState = bedBlockEntity.getCachedState();
            DoubleBlockProperties.PropertySource<? extends BedBlockEntity> propertySource = DoubleBlockProperties.toPropertySource(
                BlockEntityType.BED,
                BedBlock::getBedPart,
                BedBlock::getOppositePartDirection,
                ChestBlock.FACING,
                blockState,
                world,
                bedBlockEntity.getPos(),
                (worldx, pos) -> false
            );
            int k = propertySource.apply(new LightmapCoordinatesRetriever<>()).get(i);
            this.renderPart(
                matrixStack,
                orderedRenderCommandQueue,
                blockState.get(BedBlock.PART) == BedPart.HEAD ? this.bedHead : this.bedFoot,
                blockState.get(BedBlock.FACING),
                spriteIdentifier,
                k,
                j,
                false,
                crumblingOverlayCommand
            );
        }
    }

    public void renderAsItem(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, int overlay, SpriteIdentifier textureId) {
        this.renderPart(matrices, orderedRenderCommandQueue, this.bedHead, Direction.SOUTH, textureId, light, overlay, false, null);
        this.renderPart(matrices, orderedRenderCommandQueue, this.bedFoot, Direction.SOUTH, textureId, light, overlay, true, null);
    }

    private void renderPart(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        Model.SinglePartModel singlePartModel,
        Direction direction,
        SpriteIdentifier spriteIdentifier,
        int light,
        int overlay,
        boolean isFoot,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        matrixStack.push();
        setTransforms(matrixStack, isFoot, direction);
        orderedRenderCommandQueue.submitModel(
            singlePartModel,
            Unit.INSTANCE,
            matrixStack,
            spriteIdentifier.getRenderLayer(RenderLayer::getEntitySolid),
            light,
            overlay,
            -1,
            this.field_61780.getSprite(spriteIdentifier),
            0,
            crumblingOverlayCommand
        );
        matrixStack.pop();
    }

    private static void setTransforms(MatrixStack matrices, boolean isFoot, Direction direction) {
        matrices.translate(0.0F, 0.5625F, isFoot ? -1.0F : 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
        matrices.translate(0.5F, 0.5F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + direction.getPositiveHorizontalDegrees()));
        matrices.translate(-0.5F, -0.5F, -0.5F);
    }

    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        setTransforms(matrixStack, false, Direction.SOUTH);
        this.bedHead.getRootPart().collectVertices(matrixStack, vertices);
        matrixStack.loadIdentity();
        setTransforms(matrixStack, true, Direction.SOUTH);
        this.bedFoot.getRootPart().collectVertices(matrixStack, vertices);
    }
}

