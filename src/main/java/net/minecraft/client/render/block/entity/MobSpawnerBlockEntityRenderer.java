package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawnerLogic;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class MobSpawnerBlockEntityRenderer implements BlockEntityRenderer<MobSpawnerBlockEntity> {
    private final EntityRenderManager entityRenderDispatcher;

    public MobSpawnerBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.entityRenderDispatcher = ctx.entityRenderDispatcher();
    }

    public void render(
        MobSpawnerBlockEntity mobSpawnerBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        World world = mobSpawnerBlockEntity.getWorld();
        if (world != null) {
            MobSpawnerLogic mobSpawnerLogic = mobSpawnerBlockEntity.getLogic();
            Entity entity = mobSpawnerLogic.getRenderedEntity(world, mobSpawnerBlockEntity.getPos());
            if (entity != null) {
                render(
                    f,
                    matrixStack,
                    orderedRenderCommandQueue,
                    entity,
                    this.entityRenderDispatcher,
                    mobSpawnerLogic.getLastRotation(),
                    mobSpawnerLogic.getRotation(),
                    i
                );
            }
        }
    }

    public static void render(
        float tickProgress,
        MatrixStack matrices,
        OrderedRenderCommandQueue orderedRenderCommandQueue,
        Entity entity,
        EntityRenderManager entityRenderManager,
        double d,
        double e,
        int i
    ) {
        matrices.push();
        matrices.translate(0.5F, 0.0F, 0.5F);
        float f = 0.53125F;
        float g = Math.max(entity.getWidth(), entity.getHeight());
        if (g > 1.0) {
            f /= g;
        }

        matrices.translate(0.0F, 0.4F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)MathHelper.lerp(tickProgress, d, e) * 10.0F));
        matrices.translate(0.0F, -0.2F, 0.0F);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-30.0F));
        matrices.scale(f, f, f);
        EntityRenderState entityRenderState = entityRenderManager.getAndUpdateRenderState(entity, tickProgress);
        entityRenderState.light = i;
        entityRenderManager.render(entityRenderState, 0.0, 0.0, 0.0, matrices, orderedRenderCommandQueue);
        matrices.pop();
    }
}

