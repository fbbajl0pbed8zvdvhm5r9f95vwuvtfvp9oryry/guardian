package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class PathfindingRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Integer, Path> pathMap = Maps.newHashMap();
    private final Map<Integer, Float> pathMaxDist = Maps.newHashMap();
    private final Map<Integer, Long> creationMap = Maps.newHashMap();

    public PathfindingRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addPath(int i, Path path, float f) {
        this.pathMap.put(i, path);
        this.creationMap.put(i, Util.getMillis());
        this.pathMaxDist.put(i, f);
    }

    public void render(long l) {
        if (!this.pathMap.isEmpty()) {
            long m = Util.getMillis();
            Iterator var5 = this.pathMap.keySet().iterator();

            while(var5.hasNext()) {
                Integer integer = (Integer)var5.next();
                Path path = (Path)this.pathMap.get(integer);
                float f = (Float)this.pathMaxDist.get(integer);
                renderPath(this.getCamera(), path, f, true, true);
            }

            Integer[] var9 = (Integer[])this.creationMap.keySet().toArray(new Integer[0]);
            int var10 = var9.length;

            for(int var11 = 0; var11 < var10; ++var11) {
                Integer integer2 = var9[var11];
                if (m - (Long)this.creationMap.get(integer2) > 20000L) {
                    this.pathMap.remove(integer2);
                    this.creationMap.remove(integer2);
                }
            }

        }
    }

    public static void renderPath(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        RenderSystem.pushMatrix();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.color4f(0.0F, 1.0F, 0.0F, 0.75F);
        RenderSystem.disableTexture();
        RenderSystem.lineWidth(6.0F);
        doRenderPath(camera, path, f, bl, bl2);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.popMatrix();
    }

    private static void doRenderPath(Camera camera, Path path, float f, boolean bl, boolean bl2) {
        renderPathLine(camera, path);
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double g = camera.getPosition().z;
        BlockPos blockPos = path.getTarget();
        int k;
        Node node4;
        if (distanceToCamera(camera, blockPos) <= 40.0F) {
            DebugRenderer.renderFilledBox((new AABB((double)((float)blockPos.getX() + 0.25F), (double)((float)blockPos.getY() + 0.25F), (double)blockPos.getZ() + 0.25, (double)((float)blockPos.getX() + 0.75F), (double)((float)blockPos.getY() + 0.75F), (double)((float)blockPos.getZ() + 0.75F))).move(-d, -e, -g), 0.0F, 1.0F, 0.0F, 0.5F);

            for(k = 0; k < path.getSize(); ++k) {
                node4 = path.get(k);
                if (distanceToCamera(camera, node4.asBlockPos()) <= 40.0F) {
                    float h = k == path.getIndex() ? 1.0F : 0.0F;
                    float j = k == path.getIndex() ? 0.0F : 1.0F;
                    DebugRenderer.renderFilledBox((new AABB((double)((float)node4.x + 0.5F - f), (double)((float)node4.y + 0.01F * (float)k), (double)((float)node4.z + 0.5F - f), (double)((float)node4.x + 0.5F + f), (double)((float)node4.y + 0.25F + 0.01F * (float)k), (double)((float)node4.z + 0.5F + f))).move(-d, -e, -g), h, 0.0F, j, 0.5F);
                }
            }
        }

        if (bl) {
            Node[] var16 = path.getClosedSet();
            int var17 = var16.length;

            int var18;
            Node node3;
            for(var18 = 0; var18 < var17; ++var18) {
                node3 = var16[var18];
                if (distanceToCamera(camera, node3.asBlockPos()) <= 40.0F) {
                    DebugRenderer.renderFloatingText(String.format("%s", node3.type), (double)node3.x + 0.5, (double)node3.y + 0.75, (double)node3.z + 0.5, -65536);
                    DebugRenderer.renderFloatingText(String.format(Locale.ROOT, "%.2f", node3.costMalus), (double)node3.x + 0.5, (double)node3.y + 0.25, (double)node3.z + 0.5, -65536);
                }
            }

            var16 = path.getOpenSet();
            var17 = var16.length;

            for(var18 = 0; var18 < var17; ++var18) {
                node3 = var16[var18];
                if (distanceToCamera(camera, node3.asBlockPos()) <= 40.0F) {
                    DebugRenderer.renderFloatingText(String.format("%s", node3.type), (double)node3.x + 0.5, (double)node3.y + 0.75, (double)node3.z + 0.5, -16776961);
                    DebugRenderer.renderFloatingText(String.format(Locale.ROOT, "%.2f", node3.costMalus), (double)node3.x + 0.5, (double)node3.y + 0.25, (double)node3.z + 0.5, -16776961);
                }
            }
        }

        if (bl2) {
            for(k = 0; k < path.getSize(); ++k) {
                node4 = path.get(k);
                if (distanceToCamera(camera, node4.asBlockPos()) <= 40.0F) {
                    DebugRenderer.renderFloatingText(String.format("%s", node4.type), (double)node4.x + 0.5, (double)node4.y + 0.75, (double)node4.z + 0.5, -1);
                    DebugRenderer.renderFloatingText(String.format(Locale.ROOT, "%.2f", node4.costMalus), (double)node4.x + 0.5, (double)node4.y + 0.25, (double)node4.z + 0.5, -1);
                }
            }
        }

    }

    public static void renderPathLine(Camera camera, Path path) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double f = camera.getPosition().z;
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);

        for(int i = 0; i < path.getSize(); ++i) {
            Node node = path.get(i);
            if (!(distanceToCamera(camera, node.asBlockPos()) > 40.0F)) {
                float g = (float)i / (float)path.getSize() * 0.33F;
                int j = i == 0 ? 0 : Mth.hsvToRgb(g, 0.9F, 0.9F);
                int k = j >> 16 & 255;
                int l = j >> 8 & 255;
                int m = j & 255;
                bufferBuilder.vertex((double)node.x - d + 0.5, (double)node.y - e + 0.5, (double)node.z - f + 0.5).color(k, l, m, 255).endVertex();
            }
        }

        tesselator.end();
    }

    private static float distanceToCamera(Camera camera, BlockPos blockPos) {
        return (float)(Math.abs((double)blockPos.getX() - camera.getPosition().x) + Math.abs((double)blockPos.getY() - camera.getPosition().y) + Math.abs((double)blockPos.getZ() - camera.getPosition().z));
    }

    private Camera getCamera() {
        return this.minecraft.gameRenderer.getMainCamera();
    }
}

