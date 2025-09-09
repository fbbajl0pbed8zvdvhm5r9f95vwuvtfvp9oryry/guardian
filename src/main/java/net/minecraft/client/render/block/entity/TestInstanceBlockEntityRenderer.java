package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.block.entity.state.BeaconBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.StructureBlockBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.TestInstanceBlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TestInstanceBlockEntityRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceBlockEntityRenderState> {
    private static final float field_62965 = 0.02F;
    private final BeaconBlockEntityRenderer<TestInstanceBlockEntity> beaconBlockEntityRenderer = new BeaconBlockEntityRenderer<>();
    private final StructureBlockBlockEntityRenderer<TestInstanceBlockEntity> structureBlockBlockEntityRenderer = new StructureBlockBlockEntityRenderer<>();
    private final TextRenderer field_62966;
    private final EntityRenderManager field_62967;

    public TestInstanceBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_62966 = context.textRenderer();
        this.field_62967 = context.entityRenderDispatcher();
    }

    public TestInstanceBlockEntityRenderState createRenderState() {
        return new TestInstanceBlockEntityRenderState();
    }

    public void updateRenderState(
        TestInstanceBlockEntity testInstanceBlockEntity,
        TestInstanceBlockEntityRenderState testInstanceBlockEntityRenderState,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.updateRenderState(testInstanceBlockEntity, testInstanceBlockEntityRenderState, f, vec3d, crumblingOverlayCommand);
        testInstanceBlockEntityRenderState.beaconState = new BeaconBlockEntityRenderState();
        BlockEntityRenderState.updateBlockEntityRenderState(testInstanceBlockEntity, testInstanceBlockEntityRenderState.beaconState, crumblingOverlayCommand);
        BeaconBlockEntityRenderer.updateBeaconRenderState(testInstanceBlockEntity, testInstanceBlockEntityRenderState.beaconState, f, vec3d);
        testInstanceBlockEntityRenderState.structureState = new StructureBlockBlockEntityRenderState();
        BlockEntityRenderState.updateBlockEntityRenderState(testInstanceBlockEntity, testInstanceBlockEntityRenderState.structureState, crumblingOverlayCommand);
        StructureBlockBlockEntityRenderer.updateStructureBoxRenderState(testInstanceBlockEntity, testInstanceBlockEntityRenderState.structureState);
        testInstanceBlockEntityRenderState.field_62968.clear();

        for (TestInstanceBlockEntity.Error error : testInstanceBlockEntity.getErrors()) {
            testInstanceBlockEntityRenderState.field_62968
                .add(new TestInstanceBlockEntity.Error(error.pos().subtract(testInstanceBlockEntity.getPos()), error.text()));
        }
    }

    public void render(
        TestInstanceBlockEntityRenderState testInstanceBlockEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        this.beaconBlockEntityRenderer.render(testInstanceBlockEntityRenderState.beaconState, matrixStack, orderedRenderCommandQueue);
        this.structureBlockBlockEntityRenderer.render(testInstanceBlockEntityRenderState.structureState, matrixStack, orderedRenderCommandQueue);

        for (TestInstanceBlockEntity.Error error : testInstanceBlockEntityRenderState.field_62968) {
            this.method_74772(matrixStack, orderedRenderCommandQueue, error);
        }
    }

    private void method_74772(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, TestInstanceBlockEntity.Error error) {
        BlockPos blockPos = error.pos();
        orderedRenderCommandQueue.getBatchingQueue(1).submitCustom(matrixStack, RenderLayer.getDebugFilledBox(), (entry, vertexConsumer) -> {
            float fx = blockPos.getX() - 0.02F;
            float g = blockPos.getY() - 0.02F;
            float h = blockPos.getZ() - 0.02F;
            float ix = blockPos.getX() + 1.0F + 0.02F;
            float j = blockPos.getY() + 1.0F + 0.02F;
            float k = blockPos.getZ() + 1.0F + 0.02F;
            MatrixStack matrixStackx = new MatrixStack();
            matrixStackx.peek().copy(entry);
            VertexRendering.drawFilledBox(matrixStackx, vertexConsumer, fx, g, h, ix, j, k, 1.0F, 0.0F, 0.0F, 0.375F);
        });
        OrderedText orderedText = error.text().asOrderedText();
        int i = this.field_62966.getWidth(orderedText);
        float f = 0.01F;
        matrixStack.push();
        matrixStack.translate(blockPos.getX() + 0.5F, blockPos.getY() + 1.2F, blockPos.getZ() + 0.5F);
        matrixStack.multiply(this.field_62967.getRotation());
        matrixStack.scale(0.01F, -0.01F, 0.01F);
        orderedRenderCommandQueue.getBatchingQueue(2)
            .submitText(
                matrixStack, -i / 2.0F, 0.0F, orderedText, false, TextRenderer.TextLayerType.SEE_THROUGH, LightmapTextureManager.MAX_LIGHT_COORDINATE, -1, 0, 0
            );
        matrixStack.pop();
    }

    @Override
    public boolean rendersOutsideBoundingBox() {
        return this.beaconBlockEntityRenderer.rendersOutsideBoundingBox() || this.structureBlockBlockEntityRenderer.rendersOutsideBoundingBox();
    }

    @Override
    public int getRenderDistance() {
        return Math.max(this.beaconBlockEntityRenderer.getRenderDistance(), this.structureBlockBlockEntityRenderer.getRenderDistance());
    }

    public boolean isInRenderDistance(TestInstanceBlockEntity testInstanceBlockEntity, Vec3d vec3d) {
        return this.beaconBlockEntityRenderer.isInRenderDistance(testInstanceBlockEntity, vec3d)
            || this.structureBlockBlockEntityRenderer.isInRenderDistance(testInstanceBlockEntity, vec3d);
    }
}

