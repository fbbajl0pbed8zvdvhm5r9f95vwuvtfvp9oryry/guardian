package net.minecraft;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.particle.ItemPickupParticle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class class_11934 extends class_11938<ItemPickupParticle> {
    public class_11934(ParticleManager particleManager) {
        super(particleManager);
    }

    @Override
    public class_11942 method_74276(Frustum frustum, Camera camera, float f) {
        return new class_11934.class_11936(
            this.field_62620.stream().map(itemPickupParticle -> class_11934.class_11935.method_74279(itemPickupParticle, camera, f)).toList()
        );
    }

    @Environment(EnvType.CLIENT)
    record class_11935(EntityRenderState itemRenderState, double xOffset, double yOffset, double zOffset) {
        public static class_11934.class_11935 method_74279(ItemPickupParticle itemPickupParticle, Camera camera, float f) {
            float g = (itemPickupParticle.ticksExisted + f) / 3.0F;
            g *= g;
            double d = MathHelper.lerp(f, itemPickupParticle.lastTargetX, itemPickupParticle.targetX);
            double e = MathHelper.lerp(f, itemPickupParticle.lastTargetY, itemPickupParticle.targetY);
            double h = MathHelper.lerp(f, itemPickupParticle.lastTargetZ, itemPickupParticle.targetZ);
            double i = MathHelper.lerp(g, itemPickupParticle.field_62616.x, d);
            double j = MathHelper.lerp(g, itemPickupParticle.field_62616.y, e);
            double k = MathHelper.lerp(g, itemPickupParticle.field_62616.z, h);
            Vec3d vec3d = camera.getPos();
            return new class_11934.class_11935(itemPickupParticle.field_62616, i - vec3d.getX(), j - vec3d.getY(), k - vec3d.getZ());
        }
    }

    @Environment(EnvType.CLIENT)
    record class_11936(List<class_11934.class_11935> instances) implements class_11942 {
        @Override
        public void submit(OrderedRenderCommandQueue orderedRenderCommandQueue) {
            MatrixStack matrixStack = new MatrixStack();
            EntityRenderManager entityRenderManager = MinecraftClient.getInstance().getEntityRenderDispatcher();

            for (class_11934.class_11935 record : this.instances) {
                entityRenderManager.render(record.itemRenderState, record.xOffset, record.yOffset, record.zOffset, matrixStack, orderedRenderCommandQueue);
            }
        }
    }
}

