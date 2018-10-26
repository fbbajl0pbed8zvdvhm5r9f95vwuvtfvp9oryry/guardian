package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Integer, Path> paths = Maps.newHashMap();
    private final Map<Integer, Float> maxDistances = Maps.newHashMap();
    private final Map<Integer, Long> startTimes = Maps.newHashMap();
    private PlayerEntity player;
    private double x;
    private double y;
    private double z;

    public PathfindingRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addPath(int i, Path path, float f) {
        this.paths.put(i, path);
        this.startTimes.put(i, Utils.getTimeMillis());
        this.maxDistances.put(i, f);
    }

    @Override
    public void render(float f, long l) {
        if (!this.paths.isEmpty()) {
            long m = Utils.getTimeMillis();
            this.player = this.minecraft.player;
            this.x = this.player.prevX + (this.player.x - this.player.prevX) * f;
            this.y = this.player.prevY + (this.player.y - this.player.prevY) * f;
            this.z = this.player.prevZ + (this.player.z - this.player.prevZ) * f;
            GlStateManager.m_55305366();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.m_64365553(0.0F, 1.0F, 0.0F, 0.75F);
            GlStateManager.disableTexture();
            GlStateManager.m_16290917(6.0F);

            for (Integer integer : this.paths.keySet()) {
                Path path = this.paths.get(integer);
                float g = this.maxDistances.get(integer);
                this.renderPath(f, path);
                PathNode pathNode = path.getDebugTarget();
                if (!(this.distanceToCamera(pathNode) > 40.0F)) {
                    WorldRenderer.renderShape(
                        new Box(pathNode.x + 0.25F, pathNode.y + 0.25F, pathNode.z + 0.25, pathNode.x + 0.75F, pathNode.y + 0.75F, pathNode.z + 0.75F)
                            .moved(-this.x, -this.y, -this.z),
                        0.0F,
                        1.0F,
                        0.0F,
                        0.5F
                    );

                    for (int i = 0; i < path.length(); i++) {
                        PathNode pathNode2 = path.getNode(i);
                        if (!(this.distanceToCamera(pathNode2) > 40.0F)) {
                            float h = i == path.getCurrentIndex() ? 1.0F : 0.0F;
                            float j = i == path.getCurrentIndex() ? 0.0F : 1.0F;
                            WorldRenderer.renderShape(
                                new Box(
                                        pathNode2.x + 0.5F - g,
                                        pathNode2.y + 0.01F * i,
                                        pathNode2.z + 0.5F - g,
                                        pathNode2.x + 0.5F + g,
                                        pathNode2.y + 0.25F + 0.01F * i,
                                        pathNode2.z + 0.5F + g
                                    )
                                    .moved(-this.x, -this.y, -this.z),
                                h,
                                0.0F,
                                j,
                                0.5F
                            );
                        }
                    }
                }
            }

            for (Integer integer2 : this.paths.keySet()) {
                Path path2 = this.paths.get(integer2);

                for (PathNode pathNode3 : path2.getClosed()) {
                    if (!(this.distanceToCamera(pathNode3) > 40.0F)) {
                        DebugRenderer.m_47639228(String.format("%s", pathNode3.type), pathNode3.x + 0.5, pathNode3.y + 0.75, pathNode3.z + 0.5, f, -65536);
                        DebugRenderer.m_47639228(
                            String.format(Locale.ROOT, "%.2f", pathNode3.f_34525936), pathNode3.x + 0.5, pathNode3.y + 0.25, pathNode3.z + 0.5, f, -65536
                        );
                    }
                }

                for (PathNode pathNode4 : path2.getOpen()) {
                    if (!(this.distanceToCamera(pathNode4) > 40.0F)) {
                        DebugRenderer.m_47639228(String.format("%s", pathNode4.type), pathNode4.x + 0.5, pathNode4.y + 0.75, pathNode4.z + 0.5, f, -16776961);
                        DebugRenderer.m_47639228(
                            String.format(Locale.ROOT, "%.2f", pathNode4.f_34525936), pathNode4.x + 0.5, pathNode4.y + 0.25, pathNode4.z + 0.5, f, -16776961
                        );
                    }
                }

                for (int k = 0; k < path2.length(); k++) {
                    PathNode pathNode5 = path2.getNode(k);
                    if (!(this.distanceToCamera(pathNode5) > 40.0F)) {
                        DebugRenderer.m_47639228(String.format("%s", pathNode5.type), pathNode5.x + 0.5, pathNode5.y + 0.75, pathNode5.z + 0.5, f, -1);
                        DebugRenderer.m_47639228(
                            String.format(Locale.ROOT, "%.2f", pathNode5.f_34525936), pathNode5.x + 0.5, pathNode5.y + 0.25, pathNode5.z + 0.5, f, -1
                        );
                    }
                }
            }

            for (Integer integer3 : this.startTimes.keySet().toArray(new Integer[0])) {
                if (m - this.startTimes.get(integer3) > 20000L) {
                    this.paths.remove(integer3);
                    this.startTimes.remove(integer3);
                }
            }

            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.m_23590488();
        }
    }

    public void renderPath(float f, Path path) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for (int i = 0; i < path.length(); i++) {
            PathNode pathNode = path.getNode(i);
            if (!(this.distanceToCamera(pathNode) > 40.0F)) {
                float g = (float)i / path.length() * 0.33F;
                int j = i == 0 ? 0 : MathHelper.toRgb(g, 0.9F, 0.9F);
                int k = j >> 16 & 0xFF;
                int l = j >> 8 & 0xFF;
                int m = j & 0xFF;
                bufferBuilder.vertex(pathNode.x - this.x + 0.5, pathNode.y - this.y + 0.5, pathNode.z - this.z + 0.5).color(k, l, m, 255).nextVertex();
            }
        }

        tesselator.end();
    }

    private float distanceToCamera(PathNode pathNode) {
        return (float)(Math.abs(pathNode.x - this.player.x) + Math.abs(pathNode.y - this.player.y) + Math.abs(pathNode.z - this.player.z));
    }
}

