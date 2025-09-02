package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11950;
import net.minecraft.class_11954;
import net.minecraft.class_11955;
import net.minecraft.class_11974;
import net.minecraft.block.entity.TestInstanceBlockEntity;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class TestInstanceBlockEntityRenderer implements BlockEntityRenderer<TestInstanceBlockEntity, class_11974> {
    private final BeaconBlockEntityRenderer<TestInstanceBlockEntity> beaconBlockEntityRenderer = new BeaconBlockEntityRenderer<>();
    private final StructureBlockBlockEntityRenderer<TestInstanceBlockEntity> structureBlockBlockEntityRenderer = new StructureBlockBlockEntityRenderer<>();

    public class_11974 method_74335() {
        return new class_11974();
    }

    public void method_74331(
        TestInstanceBlockEntity testInstanceBlockEntity,
        class_11974 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(testInstanceBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62753 = new class_11950();
        class_11954.method_74399(testInstanceBlockEntity, lvt2.field_62753, crumblingOverlayCommand);
        BeaconBlockEntityRenderer.method_74340(testInstanceBlockEntity, lvt2.field_62753, f, vec3d);
        lvt2.field_62754 = new class_11955();
        class_11954.method_74399(testInstanceBlockEntity, lvt2.field_62754, crumblingOverlayCommand);
        StructureBlockBlockEntityRenderer.method_74357(testInstanceBlockEntity, lvt2.field_62754);
    }

    public void render(class_11974 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        this.beaconBlockEntityRenderer.render(lvt1.field_62753, matrixStack, orderedRenderCommandQueue);
        this.structureBlockBlockEntityRenderer.render(lvt1.field_62754, matrixStack, orderedRenderCommandQueue);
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

