package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.client.render.block.entity.state.BeaconBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.StructureBlockBlockEntityRenderState;
import net.minecraft.client.render.block.entity.state.TestInstanceBlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TestInstanceBlockEntityRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceBlockEntityRenderState> {
    private final BeaconBlockEntityRenderer<TestInstanceBlockEntity> beaconBlockEntityRenderer = new BeaconBlockEntityRenderer<>();
    private final StructureBlockBlockEntityRenderer<TestInstanceBlockEntity> structureBlockBlockEntityRenderer = new StructureBlockBlockEntityRenderer<>();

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
    }

    public void render(
        TestInstanceBlockEntityRenderState testInstanceBlockEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        this.beaconBlockEntityRenderer.render(testInstanceBlockEntityRenderState.beaconState, matrixStack, orderedRenderCommandQueue);
        this.structureBlockBlockEntityRenderer.render(testInstanceBlockEntityRenderState.structureState, matrixStack, orderedRenderCommandQueue);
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

