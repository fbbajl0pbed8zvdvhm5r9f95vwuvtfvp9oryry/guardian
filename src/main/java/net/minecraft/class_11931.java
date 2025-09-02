package net.minecraft;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Unit;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

@Environment(EnvType.CLIENT)
public class class_11931 extends class_11938<class_11930> {
    public class_11931(ParticleManager particleManager) {
        super(particleManager);
    }

    @Override
    public class_11942 method_74276(Frustum frustum, Camera camera, float f) {
        return new class_11931.class_11933(this.field_62620.stream().map(particle -> class_11931.class_11932.method_74277(particle, camera, f)).toList());
    }

    @Environment(EnvType.CLIENT)
    record class_11932(Model<Unit> model, MatrixStack poseStack, RenderLayer renderType, int color) {
        public static class_11931.class_11932 method_74277(class_11930 particle, Camera camera, float f) {
            float g = (particle.age + f) / particle.maxAge;
            float h = 0.05F + 0.5F * MathHelper.sin(g * (float) Math.PI);
            int i = ColorHelper.fromFloats(h, 1.0F, 1.0F, 1.0F);
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.push();
            matrixStack.multiply(camera.getRotation());
            matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(60.0F - 150.0F * g));
            float j = 0.42553192F;
            matrixStack.scale(0.42553192F, -0.42553192F, -0.42553192F);
            matrixStack.translate(0.0F, -0.56F, 3.5F);
            return new class_11931.class_11932(particle.field_62614, matrixStack, particle.field_62615, i);
        }
    }

    @Environment(EnvType.CLIENT)
    record class_11933(List<class_11931.class_11932> states) implements class_11942 {
        @Override
        public void submit(OrderedRenderCommandQueue orderedRenderCommandQueue) {
            for (class_11931.class_11932 record : this.states) {
                orderedRenderCommandQueue.submitModel(
                    record.model,
                    Unit.INSTANCE,
                    record.poseStack,
                    record.renderType,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE,
                    OverlayTexture.DEFAULT_UV,
                    record.color,
                    null,
                    0,
                    null
                );
            }
        }
    }
}

