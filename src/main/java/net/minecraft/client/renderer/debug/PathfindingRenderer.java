package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Map<Integer, Path> pathMap = Maps.newHashMap();
    private final Map<Integer, Float> pathMaxDist = Maps.newHashMap();
    private final Map<Integer, Long> creationMap = Maps.newHashMap();
    private static final long TIMEOUT = 5000L;
    private static final float MAX_RENDER_DIST = 80.0F;
    private static final boolean SHOW_OPEN_CLOSED = true;
    private static final boolean SHOW_OPEN_CLOSED_COST_MALUS = false;
    private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_TEXT = false;
    private static final boolean SHOW_OPEN_CLOSED_NODE_TYPE_WITH_BOX = true;
    private static final boolean SHOW_GROUND_LABELS = true;
    private static final float TEXT_SCALE = 0.02F;

    public void addPath(int i, Path path, float f) {
        this.pathMap.put(i, path);
        this.creationMap.put(i, Util.getMillis());
        this.pathMaxDist.put(i, f);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f) {
        if (!this.pathMap.isEmpty()) {
            long l = Util.getMillis();
            Iterator var11 = this.pathMap.keySet().iterator();

            while(var11.hasNext()) {
                Integer integer = (Integer)var11.next();
                Path path = (Path)this.pathMap.get(integer);
                float g = (Float)this.pathMaxDist.get(integer);
                renderPath(path, g, true, true, d, e, f);
            }

            Integer[] var15 = (Integer[])this.creationMap.keySet().toArray(new Integer[0]);
            int var16 = var15.length;

            for(int var17 = 0; var17 < var16; ++var17) {
                Integer integer2 = var15[var17];
                if (l - (Long)this.creationMap.get(integer2) > 5000L) {
                    this.pathMap.remove(integer2);
                    this.creationMap.remove(integer2);
                }
            }

        }
    }

    public static void renderPath(Path path, float f, boolean bl, boolean bl2, double d, double e, double g) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);
        doRenderPath(path, f, bl, bl2, d, e, g);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private static void doRenderPath(Path path, float f, boolean bl, boolean bl2, double d, double e, double g) {
        renderPathLine(path, d, e, g);
        BlockPos blockPos = path.getTarget();
        int k;
        Node node4;
        if (distanceToCamera(blockPos, d, e, g) <= 80.0F) {
            DebugRenderer.renderFilledBox((new AABB((double)((float)blockPos.getX() + 0.25F), (double)((float)blockPos.getY() + 0.25F), (double)blockPos.getZ() + 0.25, (double)((float)blockPos.getX() + 0.75F), (double)((float)blockPos.getY() + 0.75F), (double)((float)blockPos.getZ() + 0.75F))).move(-d, -e, -g), 0.0F, 1.0F, 0.0F, 0.5F);

            for(k = 0; k < path.getNodeCount(); ++k) {
                node4 = path.getNode(k);
                if (distanceToCamera(node4.asBlockPos(), d, e, g) <= 80.0F) {
                    float h = k == path.getNextNodeIndex() ? 1.0F : 0.0F;
                    float j = k == path.getNextNodeIndex() ? 0.0F : 1.0F;
                    DebugRenderer.renderFilledBox((new AABB((double)((float)node4.x + 0.5F - f), (double)((float)node4.y + 0.01F * (float)k), (double)((float)node4.z + 0.5F - f), (double)((float)node4.x + 0.5F + f), (double)((float)node4.y + 0.25F + 0.01F * (float)k), (double)((float)node4.z + 0.5F + f))).move(-d, -e, -g), h, 0.0F, j, 0.5F);
                }
            }
        }

        if (bl) {
            Node[] var15 = path.getClosedSet();
            int var16 = var15.length;

            int var17;
            Node node3;
            for(var17 = 0; var17 < var16; ++var17) {
                node3 = var15[var17];
                if (distanceToCamera(node3.asBlockPos(), d, e, g) <= 80.0F) {
                    DebugRenderer.renderFilledBox((new AABB((double)((float)node3.x + 0.5F - f / 2.0F), (double)((float)node3.y + 0.01F), (double)((float)node3.z + 0.5F - f / 2.0F), (double)((float)node3.x + 0.5F + f / 2.0F), (double)node3.y + 0.1, (double)((float)node3.z + 0.5F + f / 2.0F))).move(-d, -e, -g), 1.0F, 0.8F, 0.8F, 0.5F);
                }
            }

            var15 = path.getOpenSet();
            var16 = var15.length;

            for(var17 = 0; var17 < var16; ++var17) {
                node3 = var15[var17];
                if (distanceToCamera(node3.asBlockPos(), d, e, g) <= 80.0F) {
                    DebugRenderer.renderFilledBox((new AABB((double)((float)node3.x + 0.5F - f / 2.0F), (double)((float)node3.y + 0.01F), (double)((float)node3.z + 0.5F - f / 2.0F), (double)((float)node3.x + 0.5F + f / 2.0F), (double)node3.y + 0.1, (double)((float)node3.z + 0.5F + f / 2.0F))).move(-d, -e, -g), 0.8F, 1.0F, 1.0F, 0.5F);
                }
            }
        }

        if (bl2) {
            for(k = 0; k < path.getNodeCount(); ++k) {
                node4 = path.getNode(k);
                if (distanceToCamera(node4.asBlockPos(), d, e, g) <= 80.0F) {
                    DebugRenderer.renderFloatingText(String.format("%s", node4.type), (double)node4.x + 0.5, (double)node4.y + 0.75, (double)node4.z + 0.5, -1, 0.02F, true, 0.0F, true);
                    DebugRenderer.renderFloatingText(String.format(Locale.ROOT, "%.2f", node4.costMalus), (double)node4.x + 0.5, (double)node4.y + 0.25, (double)node4.z + 0.5, -1, 0.02F, true, 0.0F, true);
                }
            }
        }

    }

    public static void renderPathLine(Path path, double d, double e, double f) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        bufferBuilder.begin(VertexFormat.Mode.LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);

        for(int i = 0; i < path.getNodeCount(); ++i) {
            Node node = path.getNode(i);
            if (!(distanceToCamera(node.asBlockPos(), d, e, f) > 80.0F)) {
                float g = (float)i / (float)path.getNodeCount() * 0.33F;
                int j = i == 0 ? 0 : Mth.hsvToRgb(g, 0.9F, 0.9F);
                int k = j >> 16 & 255;
                int l = j >> 8 & 255;
                int m = j & 255;
                bufferBuilder.vertex((double)node.x - d + 0.5, (double)node.y - e + 0.5, (double)node.z - f + 0.5).color(k, l, m, 255).endVertex();
            }
        }

        tesselator.end();
    }

    private static float distanceToCamera(BlockPos blockPos, double d, double e, double f) {
        return (float)(Math.abs((double)blockPos.getX() - d) + Math.abs((double)blockPos.getY() - e) + Math.abs((double)blockPos.getZ() - f));
    }
}

