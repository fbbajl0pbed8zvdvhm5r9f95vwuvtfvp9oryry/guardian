package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.util.SystemUtil;
import net.minecraft.util.math.BoundingBox;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PathfindingDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;
    private final Map<Integer, Path> paths = Maps.newHashMap();
    private final Map<Integer, Float> field_4617 = Maps.newHashMap();
    private final Map<Integer, Long> pathTimes = Maps.newHashMap();
    private Camera camera;
    private double field_4621;
    private double field_4620;
    private double field_4619;

    public PathfindingDebugRenderer(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
    }

    public void addPath(int i, Path path, float f) {
        this.paths.put(i, path);
        this.pathTimes.put(i, SystemUtil.getMeasuringTimeMs());
        this.field_4617.put(i, f);
    }

    @Override
    public void render(long l) {
        if (!this.paths.isEmpty()) {
            this.camera = this.client.gameRenderer.getCamera();
            this.field_4621 = this.camera.getPos().x;
            this.field_4620 = this.camera.getPos().y;
            this.field_4619 = this.camera.getPos().z;
            GlStateManager.pushMatrix();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.color4f(0.0F, 1.0F, 0.0F, 0.75F);
            GlStateManager.disableTexture();
            GlStateManager.lineWidth(6.0F);
            this.method_19698();
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
        }
    }

    private void method_19698() {
        long l = SystemUtil.getMeasuringTimeMs();

        for (Integer integer : this.paths.keySet()) {
            Path path = this.paths.get(integer);
            float f = this.field_4617.get(integer);
            this.method_3868(path);
            PathNode pathNode = path.method_48();
            if (!(this.method_3867(pathNode) > 40.0F)) {
                DebugRenderer.method_19695(
                    new BoundingBox(pathNode.x + 0.25F, pathNode.y + 0.25F, pathNode.z + 0.25, pathNode.x + 0.75F, pathNode.y + 0.75F, pathNode.z + 0.75F)
                        .offset(-this.field_4621, -this.field_4620, -this.field_4619),
                    0.0F,
                    1.0F,
                    0.0F,
                    0.5F
                );

                for (int i = 0; i < path.getLength(); i++) {
                    PathNode pathNode2 = path.getNode(i);
                    if (!(this.method_3867(pathNode2) > 40.0F)) {
                        float g = i == path.getCurrentNodeIndex() ? 1.0F : 0.0F;
                        float h = i == path.getCurrentNodeIndex() ? 0.0F : 1.0F;
                        DebugRenderer.method_19695(
                            new BoundingBox(
                                    pathNode2.x + 0.5F - f,
                                    pathNode2.y + 0.01F * i,
                                    pathNode2.z + 0.5F - f,
                                    pathNode2.x + 0.5F + f,
                                    pathNode2.y + 0.25F + 0.01F * i,
                                    pathNode2.z + 0.5F + f
                                )
                                .offset(-this.field_4621, -this.field_4620, -this.field_4619),
                            g,
                            0.0F,
                            h,
                            0.5F
                        );
                    }
                }
            }
        }

        for (Integer integer2 : this.paths.keySet()) {
            Path path2 = this.paths.get(integer2);

            for (PathNode pathNode3 : path2.method_37()) {
                if (!(this.method_3867(pathNode3) > 40.0F)) {
                    DebugRenderer.method_3714(String.format("%s", pathNode3.type), pathNode3.x + 0.5, pathNode3.y + 0.75, pathNode3.z + 0.5, -65536);
                    DebugRenderer.method_3714(
                        String.format(Locale.ROOT, "%.2f", pathNode3.field_43), pathNode3.x + 0.5, pathNode3.y + 0.25, pathNode3.z + 0.5, -65536
                    );
                }
            }

            for (PathNode pathNode4 : path2.method_43()) {
                if (!(this.method_3867(pathNode4) > 40.0F)) {
                    DebugRenderer.method_3714(String.format("%s", pathNode4.type), pathNode4.x + 0.5, pathNode4.y + 0.75, pathNode4.z + 0.5, -16776961);
                    DebugRenderer.method_3714(
                        String.format(Locale.ROOT, "%.2f", pathNode4.field_43), pathNode4.x + 0.5, pathNode4.y + 0.25, pathNode4.z + 0.5, -16776961
                    );
                }
            }

            for (int j = 0; j < path2.getLength(); j++) {
                PathNode pathNode5 = path2.getNode(j);
                if (!(this.method_3867(pathNode5) > 40.0F)) {
                    DebugRenderer.method_3714(String.format("%s", pathNode5.type), pathNode5.x + 0.5, pathNode5.y + 0.75, pathNode5.z + 0.5, -1);
                    DebugRenderer.method_3714(
                        String.format(Locale.ROOT, "%.2f", pathNode5.field_43), pathNode5.x + 0.5, pathNode5.y + 0.25, pathNode5.z + 0.5, -1
                    );
                }
            }
        }

        for (Integer integer3 : this.pathTimes.keySet().toArray(new Integer[0])) {
            if (l - this.pathTimes.get(integer3) > 20000L) {
                this.paths.remove(integer3);
                this.pathTimes.remove(integer3);
            }
        }
    }

    public void method_3868(Path path) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < path.getLength(); i++) {
            PathNode pathNode = path.getNode(i);
            if (!(this.method_3867(pathNode) > 40.0F)) {
                float f = (float)i / path.getLength() * 0.33F;
                int j = i == 0 ? 0 : MathHelper.hsvToRgb(f, 0.9F, 0.9F);
                int k = j >> 16 & 0xFF;
                int l = j >> 8 & 0xFF;
                int m = j & 0xFF;
                bufferBuilder.vertex(pathNode.x - this.field_4621 + 0.5, pathNode.y - this.field_4620 + 0.5, pathNode.z - this.field_4619 + 0.5)
                    .color(k, l, m, 255)
                    .next();
            }
        }

        tessellator.draw();
    }

    private float method_3867(PathNode pathNode) {
        return (float)(
            Math.abs(pathNode.x - this.camera.getPos().x) + Math.abs(pathNode.y - this.camera.getPos().y) + Math.abs(pathNode.z - this.camera.getPos().z)
        );
    }
}

