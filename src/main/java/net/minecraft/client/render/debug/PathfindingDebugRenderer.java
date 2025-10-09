package net.minecraft.client.render.debug;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.TextGizmo;

@Environment(EnvType.CLIENT)
public class PathfindingDebugRenderer implements DebugRenderer.Renderer {
    private static final float RANGE = 80.0F;
    private static final int field_62974 = 8;
    private static final boolean field_62975 = false;
    private static final boolean field_32908 = true;
    private static final boolean field_32909 = false;
    private static final boolean field_32910 = false;
    private static final boolean field_32911 = true;
    private static final boolean field_32912 = true;
    private static final float DRAWN_STRING_SIZE = 0.32F;

    @Override
    public void render(double d, double cameraX, double cameraY, DebugDataStore store, Frustum frustum, float tickDelta) {
        store.forEachEntityData(
            DebugSubscriptionTypes.ENTITY_PATHS,
            (entity, entityPathDebugData) -> render(d, cameraX, cameraY, entityPathDebugData.path(), entityPathDebugData.maxNodeDistance())
        );
    }

    private static void render(double d, double e, double f, Path path, float g) {
        drawPath(path, g, true, true, d, e, f);
    }

    public static void drawPath(Path path, float f, boolean bl, boolean bl2, double d, double e, double g) {
        drawPathLines(path, d, e, g);
        BlockPos blockPos = path.getTarget();
        if (getManhattanDistance(blockPos, d, e, g) <= 80.0F) {
            GizmoDrawing.box(
                new Box(
                    blockPos.getX() + 0.25F,
                    blockPos.getY() + 0.25F,
                    blockPos.getZ() + 0.25,
                    blockPos.getX() + 0.75F,
                    blockPos.getY() + 0.75F,
                    blockPos.getZ() + 0.75F
                ),
                DrawStyle.filled(ColorHelper.fromFloats(0.5F, 0.0F, 1.0F, 0.0F))
            );

            for (int i = 0; i < path.getLength(); i++) {
                PathNode pathNode = path.getNode(i);
                if (getManhattanDistance(pathNode.getBlockPos(), d, e, g) <= 80.0F) {
                    float h = i == path.getCurrentNodeIndex() ? 1.0F : 0.0F;
                    float j = i == path.getCurrentNodeIndex() ? 0.0F : 1.0F;
                    Box box = new Box(
                        pathNode.x + 0.5F - f,
                        pathNode.y + 0.01F * i,
                        pathNode.z + 0.5F - f,
                        pathNode.x + 0.5F + f,
                        pathNode.y + 0.25F + 0.01F * i,
                        pathNode.z + 0.5F + f
                    );
                    GizmoDrawing.box(box, DrawStyle.filled(ColorHelper.fromFloats(0.5F, h, 0.0F, j)));
                }
            }
        }

        Path.DebugNodeInfo debugNodeInfo = path.getDebugNodeInfos();
        if (bl && debugNodeInfo != null) {
            for (PathNode pathNode2 : debugNodeInfo.closedSet()) {
                if (getManhattanDistance(pathNode2.getBlockPos(), d, e, g) <= 80.0F) {
                    GizmoDrawing.box(
                        new Box(
                            pathNode2.x + 0.5F - f / 2.0F,
                            pathNode2.y + 0.01F,
                            pathNode2.z + 0.5F - f / 2.0F,
                            pathNode2.x + 0.5F + f / 2.0F,
                            pathNode2.y + 0.1,
                            pathNode2.z + 0.5F + f / 2.0F
                        ),
                        DrawStyle.filled(ColorHelper.fromFloats(0.5F, 1.0F, 0.8F, 0.8F))
                    );
                }
            }

            for (PathNode pathNode3 : debugNodeInfo.openSet()) {
                if (getManhattanDistance(pathNode3.getBlockPos(), d, e, g) <= 80.0F) {
                    GizmoDrawing.box(
                        new Box(
                            pathNode3.x + 0.5F - f / 2.0F,
                            pathNode3.y + 0.01F,
                            pathNode3.z + 0.5F - f / 2.0F,
                            pathNode3.x + 0.5F + f / 2.0F,
                            pathNode3.y + 0.1,
                            pathNode3.z + 0.5F + f / 2.0F
                        ),
                        DrawStyle.filled(ColorHelper.fromFloats(0.5F, 0.8F, 1.0F, 1.0F))
                    );
                }
            }
        }

        if (bl2) {
            for (int k = 0; k < path.getLength(); k++) {
                PathNode pathNode4 = path.getNode(k);
                if (getManhattanDistance(pathNode4.getBlockPos(), d, e, g) <= 80.0F) {
                    GizmoDrawing.text(
                            String.valueOf(pathNode4.type),
                            new Vec3d(pathNode4.x + 0.5, pathNode4.y + 0.75, pathNode4.z + 0.5),
                            TextGizmo.Style.left().scaled(0.32F)
                        )
                        .ignoreOcclusion();
                    GizmoDrawing.text(
                            String.format(Locale.ROOT, "%.2f", pathNode4.penalty),
                            new Vec3d(pathNode4.x + 0.5, pathNode4.y + 0.25, pathNode4.z + 0.5),
                            TextGizmo.Style.left().scaled(0.32F)
                        )
                        .ignoreOcclusion();
                }
            }
        }
    }

    public static void drawPathLines(Path path, double d, double e, double f) {
        if (path.getLength() >= 2) {
            Vec3d vec3d = path.getNode(0).getPos();

            for (int i = 1; i < path.getLength(); i++) {
                PathNode pathNode = path.getNode(i);
                if (getManhattanDistance(pathNode.getBlockPos(), d, e, f) > 80.0F) {
                    vec3d = pathNode.getPos();
                } else {
                    float g = (float)i / path.getLength() * 0.33F;
                    int j = ColorHelper.fullAlpha(MathHelper.hsvToRgb(g, 0.9F, 0.9F));
                    GizmoDrawing.arrow(vec3d.add(0.5, 0.5, 0.5), pathNode.getPos().add(0.5, 0.5, 0.5), j);
                    vec3d = pathNode.getPos();
                }
            }
        }
    }

    private static float getManhattanDistance(BlockPos pos, double x, double y, double z) {
        return (float)(Math.abs(pos.getX() - x) + Math.abs(pos.getY() - y) + Math.abs(pos.getZ() - z));
    }
}

