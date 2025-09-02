package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11954;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public interface BlockEntityRenderer<T extends BlockEntity, S extends class_11954> {
    S method_74335();

    default void method_74331(T blockEntity, S lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand) {
        class_11954.method_74399(blockEntity, lvt2, crumblingOverlayCommand);
    }

    void render(S var1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue);

    default boolean rendersOutsideBoundingBox() {
        return false;
    }

    default int getRenderDistance() {
        return 64;
    }

    default boolean isInRenderDistance(T blockEntity, Vec3d pos) {
        return Vec3d.ofCenter(blockEntity.getPos()).isInRange(pos, this.getRenderDistance());
    }
}

