package net.minecraft.client.render.entity.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11788;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.entity.state.EntityDebugInfo;
import net.minecraft.client.render.entity.state.EntityHitbox;
import net.minecraft.client.render.entity.state.EntityHitboxAndView;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Colors;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class DebugHitboxCommandRenderer {
    public void render(class_11788 queue, VertexConsumerProvider.Immediate vertexConsumers) {
        for (BatchingEntityRenderCommandQueue.DebugHitboxCommand debugHitboxCommand : queue.method_73515()) {
            VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());
            MatrixStack matrixStack = new MatrixStack();
            matrixStack.multiplyPositionMatrix(debugHitboxCommand.pose());
            renderHitboxesAndEyeLevel(matrixStack, debugHitboxCommand.hitboxAndView(), vertexConsumer, debugHitboxCommand.renderState().standingEyeHeight);
            EntityDebugInfo entityDebugInfo = debugHitboxCommand.renderState().debugInfo;
            if (entityDebugInfo != null) {
                if (entityDebugInfo.missing()) {
                    EntityHitbox entityHitbox = debugHitboxCommand.hitboxAndView().hitboxes().getFirst();
                    DebugRenderer.drawString(
                        matrixStack,
                        vertexConsumers,
                        "Missing",
                        debugHitboxCommand.renderState().x,
                        entityHitbox.y1() + 1.5,
                        debugHitboxCommand.renderState().z,
                        Colors.RED
                    );
                } else if (entityDebugInfo.hitboxes() != null) {
                    matrixStack.translate(
                        entityDebugInfo.serverEntityX() - debugHitboxCommand.renderState().x,
                        entityDebugInfo.serverEntityY() - debugHitboxCommand.renderState().y,
                        entityDebugInfo.serverEntityZ() - debugHitboxCommand.renderState().z
                    );
                    renderHitboxesAndEyeLevel(matrixStack, entityDebugInfo.hitboxes(), vertexConsumer, entityDebugInfo.eyeHeight());
                    Vec3d vec3d = new Vec3d(entityDebugInfo.deltaMovementX(), entityDebugInfo.deltaMovementY(), entityDebugInfo.deltaMovementZ());
                    VertexRendering.drawVector(matrixStack, vertexConsumer, new Vector3f(), vec3d, -256);
                }
            }
        }
    }

    private static void renderHitboxesAndEyeLevel(
        MatrixStack matrices, EntityHitboxAndView hitboxAndView, VertexConsumer vertexConsumer, float standingEyeHeight
    ) {
        for (EntityHitbox entityHitbox : hitboxAndView.hitboxes()) {
            renderHitbox(matrices, vertexConsumer, entityHitbox);
        }

        Vec3d vec3d = new Vec3d(hitboxAndView.viewX(), hitboxAndView.viewY(), hitboxAndView.viewZ());
        VertexRendering.drawVector(matrices, vertexConsumer, new Vector3f(0.0F, standingEyeHeight, 0.0F), vec3d.multiply(2.0), -16776961);
    }

    private static void renderHitbox(MatrixStack matrices, VertexConsumer vertexConsumer, EntityHitbox hitbox) {
        matrices.push();
        matrices.translate(hitbox.offsetX(), hitbox.offsetY(), hitbox.offsetZ());
        VertexRendering.drawBox(
            matrices.peek(),
            vertexConsumer,
            hitbox.x0(),
            hitbox.y0(),
            hitbox.z0(),
            hitbox.x1(),
            hitbox.y1(),
            hitbox.z1(),
            hitbox.red(),
            hitbox.green(),
            hitbox.blue(),
            1.0F
        );
        matrices.pop();
    }
}

