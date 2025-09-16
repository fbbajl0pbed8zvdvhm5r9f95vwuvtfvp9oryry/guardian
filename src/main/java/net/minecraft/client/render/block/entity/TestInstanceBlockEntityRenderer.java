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
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.OrderedText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TestInstanceBlockEntityRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceBlockEntityRenderState> {
    private static final float field_62965 = 0.02F;
    private final BeaconBlockEntityRenderer<TestInstanceBlockEntity> beaconBlockEntityRenderer = new BeaconBlockEntityRenderer<>();
    private final StructureBlockBlockEntityRenderer<TestInstanceBlockEntity> structureBlockBlockEntityRenderer = new StructureBlockBlockEntityRenderer<>();
    private final TextRenderer textRenderer;
    private final EntityRenderManager entityRenderDispatcher;

    public TestInstanceBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.textRenderer = context.textRenderer();
        this.entityRenderDispatcher = context.entityRenderDispatcher();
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
        testInstanceBlockEntityRenderState.errors.clear();

        for (TestInstanceBlockEntity.Error error : testInstanceBlockEntity.getErrors()) {
            testInstanceBlockEntityRenderState.errors
                .add(new TestInstanceBlockEntity.Error(error.pos().subtract(testInstanceBlockEntity.getPos()), error.text()));
        }
    }

    public void render(
        TestInstanceBlockEntityRenderState testInstanceBlockEntityRenderState,
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        CameraRenderState cameraRenderState
    ) {
        this.beaconBlockEntityRenderer.render(testInstanceBlockEntityRenderState.beaconState, matrixStack, orderedRenderCommandQueue, cameraRenderState);
        this.structureBlockBlockEntityRenderer
            .render(testInstanceBlockEntityRenderState.structureState, matrixStack, orderedRenderCommandQueue, cameraRenderState);

        for (TestInstanceBlockEntity.Error error : testInstanceBlockEntityRenderState.errors) {
            this.renderError(matrixStack, orderedRenderCommandQueue, error, cameraRenderState);
        }
    }

    private void renderError(MatrixStack matrices, OrderedRenderCommandQueue queue, TestInstanceBlockEntity.Error error, CameraRenderState cameraRenderState) {
        BlockPos blockPos = error.pos();
        queue.getBatchingQueue(1).submitCustom(matrices, RenderLayer.getDebugFilledBox(), (matricesEntry, vertexConsumer) -> {
            float fx = blockPos.getX() - 0.02F;
            float g = blockPos.getY() - 0.02F;
            float h = blockPos.getZ() - 0.02F;
            float ix = blockPos.getX() + 1.0F + 0.02F;
            float j = blockPos.getY() + 1.0F + 0.02F;
            float k = blockPos.getZ() + 1.0F + 0.02F;
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.peek().copy(matricesEntry);
            VertexRendering.drawFilledBox(matrixStack, vertexConsumer, fx, g, h, ix, j, k, 1.0F, 0.0F, 0.0F, 0.375F);
        });
        OrderedText orderedText = error.text().asOrderedText();
        int i = this.textRenderer.getWidth(orderedText);
        float f = 0.01F;
        matrices.push();
        matrices.translate(blockPos.getX() + 0.5F, blockPos.getY() + 1.2F, blockPos.getZ() + 0.5F);
        matrices.multiply(cameraRenderState.orientation);
        matrices.scale(0.01F, -0.01F, 0.01F);
        queue.getBatchingQueue(2)
            .submitText(
                matrices, -i / 2.0F, 0.0F, orderedText, false, TextRenderer.TextLayerType.SEE_THROUGH, LightmapTextureManager.MAX_LIGHT_COORDINATE, -1, 0, 0
            );
        matrices.pop();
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

