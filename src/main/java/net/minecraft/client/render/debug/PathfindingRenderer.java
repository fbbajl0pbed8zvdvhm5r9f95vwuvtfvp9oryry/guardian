package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Integer, Path> paths = Maps.newHashMap();
    private final Map<Integer, Float> maxDistances = Maps.newHashMap();
    private final Map<Integer, Long> startTimes = Maps.newHashMap();

    public PathfindingRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addPath(int i, Path path, float f) {
        this.paths.put(i, path);
        this.startTimes.put(i, Utils.getTimeMillis());
        this.maxDistances.put(i, f);
    }

    @Override
    public void render(long l) {
        if (!this.paths.isEmpty()) {
            long m = Utils.getTimeMillis();

            for (Integer integer : this.paths.keySet()) {
                Path path = this.paths.get(integer);
                float f = this.maxDistances.get(integer);
                m_89295541(this.m_93441569(), path, f, true, true);
            }

            for (Integer integer2 : this.startTimes.keySet().toArray(new Integer[0])) {
                if (m - this.startTimes.get(integer2) > 20000L) {
                    this.paths.remove(integer2);
                    this.startTimes.remove(integer2);
                }
            }
        }
    }

    public static void m_89295541(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color(0.0F, 1.0F, 0.0F, 0.75F);
        GlStateManager.disableBoundTexture();
        GlStateManager.lineWidth(6.0F);
        m_27151302(camera, path, f, bl, bl2);
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private static void m_27151302(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        m_45795645(camera, path);
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double g = camera.m_10610650().z;
        BlockPos blockPos = path.getDebugTarget();
        if (m_14277097(camera, blockPos) <= 40.0F) {
            DebugRenderer.m_99961285(
                new Box(
                        blockPos.getX() + 0.25F,
                        blockPos.getY() + 0.25F,
                        blockPos.getZ() + 0.25,
                        blockPos.getX() + 0.75F,
                        blockPos.getY() + 0.75F,
                        blockPos.getZ() + 0.75F
                    )
                    .moved(-d, -e, -g),
                0.0F,
                1.0F,
                0.0F,
                0.5F
            );

            for (int i = 0; i < path.length(); i++) {
                PathNode pathNode = path.getNode(i);
                if (m_14277097(camera, pathNode.m_54481919()) <= 40.0F) {
                    float h = i == path.getCurrentIndex() ? 1.0F : 0.0F;
                    float j = i == path.getCurrentIndex() ? 0.0F : 1.0F;
                    DebugRenderer.m_99961285(
                        new Box(
                                pathNode.x + 0.5F - f,
                                pathNode.y + 0.01F * i,
                                pathNode.z + 0.5F - f,
                                pathNode.x + 0.5F + f,
                                pathNode.y + 0.25F + 0.01F * i,
                                pathNode.z + 0.5F + f
                            )
                            .moved(-d, -e, -g),
                        h,
                        0.0F,
                        j,
                        0.5F
                    );
                }
            }
        }

        if (bl) {
            for (PathNode pathNode2 : path.getClosed()) {
                if (m_14277097(camera, pathNode2.m_54481919()) <= 40.0F) {
                    DebugRenderer.m_47639228(String.format("%s", pathNode2.type), pathNode2.x + 0.5, pathNode2.y + 0.75, pathNode2.z + 0.5, -65536);
                    DebugRenderer.m_47639228(
                        String.format(Locale.ROOT, "%.2f", pathNode2.f_34525936), pathNode2.x + 0.5, pathNode2.y + 0.25, pathNode2.z + 0.5, -65536
                    );
                }
            }

            for (PathNode pathNode3 : path.getOpen()) {
                if (m_14277097(camera, pathNode3.m_54481919()) <= 40.0F) {
                    DebugRenderer.m_47639228(String.format("%s", pathNode3.type), pathNode3.x + 0.5, pathNode3.y + 0.75, pathNode3.z + 0.5, -16776961);
                    DebugRenderer.m_47639228(
                        String.format(Locale.ROOT, "%.2f", pathNode3.f_34525936), pathNode3.x + 0.5, pathNode3.y + 0.25, pathNode3.z + 0.5, -16776961
                    );
                }
            }
        }

        if (bl2) {
            for (int k = 0; k < path.length(); k++) {
                PathNode pathNode4 = path.getNode(k);
                if (m_14277097(camera, pathNode4.m_54481919()) <= 40.0F) {
                    DebugRenderer.m_47639228(String.format("%s", pathNode4.type), pathNode4.x + 0.5, pathNode4.y + 0.75, pathNode4.z + 0.5, -1);
                    DebugRenderer.m_47639228(
                        String.format(Locale.ROOT, "%.2f", pathNode4.f_34525936), pathNode4.x + 0.5, pathNode4.y + 0.25, pathNode4.z + 0.5, -1
                    );
                }
            }
        }
    }

    public static void m_45795645(Camera camera, Path path) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < path.length(); i++) {
            PathNode pathNode = path.getNode(i);
            if (!(m_14277097(camera, pathNode.m_54481919()) > 40.0F)) {
                float g = (float)i / path.length() * 0.33F;
                int j = i == 0 ? 0 : MathHelper.toRgb(g, 0.9F, 0.9F);
                int k = j >> 16 & 0xFF;
                int l = j >> 8 & 0xFF;
                int m = j & 0xFF;
                bufferBuilder.vertex(pathNode.x - d + 0.5, pathNode.y - e + 0.5, pathNode.z - f + 0.5).color(k, l, m, 255).nextVertex();
            }
        }

        tessellator.end();
    }

    private static float m_14277097(Camera camera, BlockPos blockPos) {
        return (float)(
            Math.abs(blockPos.getX() - camera.m_10610650().x)
                + Math.abs(blockPos.getY() - camera.m_10610650().y)
                + Math.abs(blockPos.getZ() - camera.m_10610650().z)
        );
    }

    private Camera m_93441569() {
        return this.minecraft.gameRenderer.m_96156592();
    }
}

