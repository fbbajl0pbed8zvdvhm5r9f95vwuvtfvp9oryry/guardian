package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class BreezeDebugRenderer implements DebugRenderer.Renderer {
    private static final int PINK = ColorHelper.getArgb(255, 255, 100, 255);
    private static final int LIGHT_BLUE = ColorHelper.getArgb(255, 100, 255, 255);
    private static final int GREEN = ColorHelper.getArgb(255, 0, 255, 0);
    private static final int ORANGE = ColorHelper.getArgb(255, 255, 165, 0);
    private static final int RED = ColorHelper.getArgb(255, 255, 0, 0);
    private static final int field_47470 = 20;
    private static final float field_47471 = (float) (Math.PI / 10);
    private final MinecraftClient client;

    public BreezeDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        ClientWorld clientWorld = this.client.world;
        store.forEachEntityData(
            DebugSubscriptionTypes.BREEZES,
            (entity, data) -> {
                data.attackTarget()
                    .map(clientWorld::getEntityById)
                    .map(attackTarget -> attackTarget.getLerpedPos(this.client.getRenderTickCounter().getTickProgress(true)))
                    .ifPresent(
                        targetPos -> {
                            drawLine(matrices, vertexConsumers, cameraX, cameraY, cameraZ, entity.getEntityPos(), targetPos, LIGHT_BLUE);
                            Vec3d vec3d = targetPos.add(0.0, 0.01F, 0.0);
                            drawCurve(
                                matrices.peek().getPositionMatrix(),
                                cameraX,
                                cameraY,
                                cameraZ,
                                vertexConsumers.getBuffer(RenderLayer.getDebugLineStrip(2.0)),
                                vec3d,
                                4.0F,
                                GREEN
                            );
                            drawCurve(
                                matrices.peek().getPositionMatrix(),
                                cameraX,
                                cameraY,
                                cameraZ,
                                vertexConsumers.getBuffer(RenderLayer.getDebugLineStrip(2.0)),
                                vec3d,
                                8.0F,
                                ORANGE
                            );
                            drawCurve(
                                matrices.peek().getPositionMatrix(),
                                cameraX,
                                cameraY,
                                cameraZ,
                                vertexConsumers.getBuffer(RenderLayer.getDebugLineStrip(2.0)),
                                vec3d,
                                24.0F,
                                RED
                            );
                        }
                    );
                data.jumpTarget().ifPresent(jumpTarget -> {
                    drawLine(matrices, vertexConsumers, cameraX, cameraY, cameraZ, entity.getEntityPos(), jumpTarget.toCenterPos(), PINK);
                    DebugRenderer.drawBox(
                        matrices, vertexConsumers, Box.from(Vec3d.of(jumpTarget)).offset(-cameraX, -cameraY, -cameraZ), 1.0F, 0.0F, 0.0F, 1.0F
                    );
                });
            }
        );
    }

    private static void drawLine(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        double cameraX,
        double cameraY,
        double cameraZ,
        Vec3d entityPos,
        Vec3d targetPos,
        int color
    ) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getDebugLineStrip(2.0));
        vertexConsumer.vertex(matrices.peek(), (float)(entityPos.x - cameraX), (float)(entityPos.y - cameraY), (float)(entityPos.z - cameraZ)).color(color);
        vertexConsumer.vertex(matrices.peek(), (float)(targetPos.x - cameraX), (float)(targetPos.y - cameraY), (float)(targetPos.z - cameraZ)).color(color);
    }

    private static void drawCurve(
        Matrix4f matrix, double cameraX, double cameraY, double cameraZ, VertexConsumer vertexConsumer, Vec3d targetPos, float multiplier, int color
    ) {
        for (int i = 0; i < 20; i++) {
            drawCurvePart(i, matrix, cameraX, cameraY, cameraZ, vertexConsumer, targetPos, multiplier, color);
        }

        drawCurvePart(0, matrix, cameraX, cameraY, cameraZ, vertexConsumer, targetPos, multiplier, color);
    }

    private static void drawCurvePart(
        int index, Matrix4f matrix, double cameraX, double cameraY, double cameraZ, VertexConsumer vertexConsumer, Vec3d targetPos, float multiplier, int color
    ) {
        float f = index * (float) (Math.PI / 10);
        Vec3d vec3d = targetPos.add(multiplier * Math.cos(f), 0.0, multiplier * Math.sin(f));
        vertexConsumer.vertex(matrix, (float)(vec3d.x - cameraX), (float)(vec3d.y - cameraY), (float)(vec3d.z - cameraZ)).color(color);
    }
}

