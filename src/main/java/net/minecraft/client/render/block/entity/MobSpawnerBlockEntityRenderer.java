package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11973;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawnerLogic;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderer implements BlockEntityRenderer<MobSpawnerBlockEntity, class_11973> {
    private final EntityRenderManager entityRenderDispatcher;

    public MobSpawnerBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.entityRenderDispatcher = ctx.entityRenderDispatcher();
    }

    public class_11973 method_74335() {
        return new class_11973();
    }

    public void method_74331(
        MobSpawnerBlockEntity mobSpawnerBlockEntity,
        class_11973 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(mobSpawnerBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        if (mobSpawnerBlockEntity.getWorld() != null) {
            MobSpawnerLogic mobSpawnerLogic = mobSpawnerBlockEntity.getLogic();
            Entity entity = mobSpawnerLogic.getRenderedEntity(mobSpawnerBlockEntity.getWorld(), mobSpawnerBlockEntity.getPos());
            TrialSpawnerBlockEntityRenderer.method_74396(
                lvt2, f, entity, this.entityRenderDispatcher, mobSpawnerLogic.getLastRotation(), mobSpawnerLogic.getRotation()
            );
        }
    }

    public void render(class_11973 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        if (lvt1.field_62750 != null) {
            render(matrixStack, orderedRenderCommandQueue, lvt1.field_62750, this.entityRenderDispatcher, lvt1.field_62751, lvt1.field_62752);
        }
    }

    public static void render(
        MatrixStack matrixStack,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        EntityRenderState entityRenderState,
        EntityRenderManager entityRenderManager,
        float f,
        float g
    ) {
        matrixStack.push();
        matrixStack.translate(0.5F, 0.4F, 0.5F);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f));
        matrixStack.translate(0.0F, -0.2F, 0.0F);
        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-30.0F));
        matrixStack.scale(g, g, g);
        entityRenderManager.render(entityRenderState, 0.0, 0.0, 0.0, matrixStack, orderedRenderCommandQueue);
        matrixStack.pop();
    }
}

