package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PathfindingDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;
    private final Map<Integer, Path> paths = Maps.newHashMap();
    private final Map<Integer, Float> field_4617 = Maps.newHashMap();
    private final Map<Integer, Long> pathTimes = Maps.newHashMap();

    public PathfindingDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    public void addPath(int id, Path path, float f) {
        this.paths.put(id, path);
        this.pathTimes.put(id, Util.getMeasuringTimeMs());
        this.field_4617.put(id, f);
    }

    @Override
    public void render(long limitTime) {
        if (!this.paths.isEmpty()) {
            long l = Util.getMeasuringTimeMs();

            for (Integer integer : this.paths.keySet()) {
                Path path = this.paths.get(integer);
                float f = this.field_4617.get(integer);
                drawPath(this.getCamera(), path, f, true, true);
            }

            for (Integer integer2 : this.pathTimes.keySet().toArray(new Integer[0])) {
                if (l - this.pathTimes.get(integer2) > 20000L) {
                    this.paths.remove(integer2);
                    this.pathTimes.remove(integer2);
                }
            }
        }
    }

    public static void drawPath(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        RenderSystem.pushMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);
        drawPathInternal(camera, path, f, bl, bl2);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.popMatrix();
    }

    private static void drawPathInternal(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        drawPathLines(camera, path);
        double d = camera.getPos().x;
        double e = camera.getPos().y;
        double g = camera.getPos().z;
        BlockPos blockPos = path.getTarget();
        if (getManhattanDistance(camera, blockPos) <= 40.0F) {
            DebugRenderer.drawBox(
                new Box(
                        blockPos.getX() + 0.25F,
                        blockPos.getY() + 0.25F,
                        blockPos.getZ() + 0.25,
                        blockPos.getX() + 0.75F,
                        blockPos.getY() + 0.75F,
                        blockPos.getZ() + 0.75F
                    )
                    .offset(-d, -e, -g),
                0.0F,
                1.0F,
                0.0F,
                0.5F
            );

            for (int i = 0; i < path.getLength(); i++) {
                PathNode pathNode = path.getNode(i);
                if (getManhattanDistance(camera, pathNode.getPos()) <= 40.0F) {
                    float h = i == path.getCurrentNodeIndex() ? 1.0F : 0.0F;
                    float j = i == path.getCurrentNodeIndex() ? 0.0F : 1.0F;
                    DebugRenderer.drawBox(
                        new Box(
                                pathNode.x + 0.5F - f,
                                pathNode.y + 0.01F * i,
                                pathNode.z + 0.5F - f,
                                pathNode.x + 0.5F + f,
                                pathNode.y + 0.25F + 0.01F * i,
                                pathNode.z + 0.5F + f
                            )
                            .offset(-d, -e, -g),
                        h,
                        0.0F,
                        j,
                        0.5F
                    );
                }
            }
        }

        if (bl) {
            for (PathNode pathNode2 : path.method_22881()) {
                if (getManhattanDistance(camera, pathNode2.getPos()) <= 40.0F) {
                    DebugRenderer.drawString(String.format("%s", pathNode2.type), pathNode2.x + 0.5, pathNode2.y + 0.75, pathNode2.z + 0.5, -65536);
                    DebugRenderer.drawString(
                        String.format(Locale.ROOT, "%.2f", pathNode2.penalty), pathNode2.x + 0.5, pathNode2.y + 0.25, pathNode2.z + 0.5, -65536
                    );
                }
            }

            for (PathNode pathNode3 : path.method_22880()) {
                if (getManhattanDistance(camera, pathNode3.getPos()) <= 40.0F) {
                    DebugRenderer.drawString(String.format("%s", pathNode3.type), pathNode3.x + 0.5, pathNode3.y + 0.75, pathNode3.z + 0.5, -16776961);
                    DebugRenderer.drawString(
                        String.format(Locale.ROOT, "%.2f", pathNode3.penalty), pathNode3.x + 0.5, pathNode3.y + 0.25, pathNode3.z + 0.5, -16776961
                    );
                }
            }
        }

        if (bl2) {
            for (int k = 0; k < path.getLength(); k++) {
                PathNode pathNode4 = path.getNode(k);
                if (getManhattanDistance(camera, pathNode4.getPos()) <= 40.0F) {
                    DebugRenderer.drawString(String.format("%s", pathNode4.type), pathNode4.x + 0.5, pathNode4.y + 0.75, pathNode4.z + 0.5, -1);
                    DebugRenderer.drawString(
                        String.format(Locale.ROOT, "%.2f", pathNode4.penalty), pathNode4.x + 0.5, pathNode4.y + 0.25, pathNode4.z + 0.5, -1
                    );
                }
            }
        }
    }

    public static void drawPathLines(Camera camera, Path path) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = camera.getPos().x;
        double e = camera.getPos().y;
        double f = camera.getPos().z;
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < path.getLength(); i++) {
            PathNode pathNode = path.getNode(i);
            if (!(getManhattanDistance(camera, pathNode.getPos()) > 40.0F)) {
                float g = (float)i / path.getLength() * 0.33F;
                int j = i == 0 ? 0 : MathHelper.hsvToRgb(g, 0.9F, 0.9F);
                int k = j >> 16 & 0xFF;
                int l = j >> 8 & 0xFF;
                int m = j & 0xFF;
                bufferBuilder.vertex(pathNode.x - d + 0.5, pathNode.y - e + 0.5, pathNode.z - f + 0.5).color(k, l, m, 255).next();
            }
        }

        tessellator.draw();
    }

    private static float getManhattanDistance(Camera camera, BlockPos pos) {
        return (float)(Math.abs(pos.getX() - camera.getPos().x) + Math.abs(pos.getY() - camera.getPos().y) + Math.abs(pos.getZ() - camera.getPos().z));
    }

    private Camera getCamera() {
        return this.client.gameRenderer.getCamera();
    }
}

