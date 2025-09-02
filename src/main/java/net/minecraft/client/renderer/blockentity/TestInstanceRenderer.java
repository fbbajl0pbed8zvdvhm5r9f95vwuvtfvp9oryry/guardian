package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityWithBoundingBoxRenderState;
import net.minecraft.client.renderer.blockentity.state.TestInstanceRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.level.block.entity.TestInstanceBlockEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class TestInstanceRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, TestInstanceRenderState> {
    private final BeaconRenderer<TestInstanceBlockEntity> beacon = new BeaconRenderer<>();
    private final BlockEntityWithBoundingBoxRenderer<TestInstanceBlockEntity> box = new BlockEntityWithBoundingBoxRenderer<>();

    public TestInstanceRenderState createRenderState() {
        return new TestInstanceRenderState();
    }

    public void extractRenderState(
        TestInstanceBlockEntity testInstanceBlockEntity,
        TestInstanceRenderState testInstanceRenderState,
        float f,
        Vec3 vec3,
        @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay
    ) {
        BlockEntityRenderer.super.extractRenderState(testInstanceBlockEntity, testInstanceRenderState, f, vec3, crumblingOverlay);
        testInstanceRenderState.beaconRenderState = new BeaconRenderState();
        BlockEntityRenderState.extractBase(testInstanceBlockEntity, testInstanceRenderState.beaconRenderState, crumblingOverlay);
        BeaconRenderer.extract(testInstanceBlockEntity, testInstanceRenderState.beaconRenderState, f, vec3);
        testInstanceRenderState.blockEntityWithBoundingBoxRenderState = new BlockEntityWithBoundingBoxRenderState();
        BlockEntityRenderState.extractBase(testInstanceBlockEntity, testInstanceRenderState.blockEntityWithBoundingBoxRenderState, crumblingOverlay);
        BlockEntityWithBoundingBoxRenderer.extract(testInstanceBlockEntity, testInstanceRenderState.blockEntityWithBoundingBoxRenderState);
    }

    public void submit(TestInstanceRenderState testInstanceRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
        this.beacon.submit(testInstanceRenderState.beaconRenderState, poseStack, submitNodeCollector);
        this.box.submit(testInstanceRenderState.blockEntityWithBoundingBoxRenderState, poseStack, submitNodeCollector);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return this.beacon.shouldRenderOffScreen() || this.box.shouldRenderOffScreen();
    }

    @Override
    public int getViewDistance() {
        return Math.max(this.beacon.getViewDistance(), this.box.getViewDistance());
    }

    public boolean shouldRender(TestInstanceBlockEntity testInstanceBlockEntity, Vec3 vec3) {
        return this.beacon.shouldRender(testInstanceBlockEntity, vec3) || this.box.shouldRender(testInstanceBlockEntity, vec3);
    }
}

