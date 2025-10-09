package net.minecraft.client.render.debug;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class ChunkDebugRenderer implements DebugRenderer.Renderer {
    public static final Direction[] DIRECTIONS = Direction.values();
    private final MinecraftClient client;

    public ChunkDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(double d, double cameraX, double cameraY, DebugDataStore store, Frustum frustum, float tickDelta) {
        WorldRenderer worldRenderer = this.client.worldRenderer;
        boolean bl = this.client.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_SECTION_PATHS);
        boolean bl2 = this.client.debugHudEntryList.isEntryVisible(DebugHudEntries.CHUNK_SECTION_VISIBILITY);
        if (bl || bl2) {
            ChunkRenderingDataPreparer chunkRenderingDataPreparer = worldRenderer.getChunkRenderingDataPreparer();

            for (ChunkBuilder.BuiltChunk builtChunk : worldRenderer.getBuiltChunks()) {
                ChunkRenderingDataPreparer.ChunkInfo chunkInfo = chunkRenderingDataPreparer.getInfo(builtChunk);
                if (chunkInfo != null) {
                    BlockPos blockPos = builtChunk.getOrigin();
                    if (bl) {
                        int i = chunkInfo.propagationLevel == 0 ? 0 : MathHelper.hsvToRgb(chunkInfo.propagationLevel / 50.0F, 0.9F, 0.9F);

                        for (int j = 0; j < DIRECTIONS.length; j++) {
                            if (chunkInfo.hasDirection(j)) {
                                Direction direction = DIRECTIONS[j];
                                GizmoDrawing.line(
                                    Vec3d.add(blockPos, 8.0, 8.0, 8.0),
                                    Vec3d.add(blockPos, 8 - 16 * direction.getOffsetX(), 8 - 16 * direction.getOffsetY(), 8 - 16 * direction.getOffsetZ()),
                                    ColorHelper.fullAlpha(i)
                                );
                            }
                        }
                    }

                    if (bl2 && builtChunk.getCurrentRenderData().hasData()) {
                        int k = 0;

                        for (Direction direction2 : DIRECTIONS) {
                            for (Direction direction3 : DIRECTIONS) {
                                boolean bl3 = builtChunk.getCurrentRenderData().isVisibleThrough(direction2, direction3);
                                if (!bl3) {
                                    k++;
                                    GizmoDrawing.line(
                                        Vec3d.add(blockPos, 8 + 8 * direction2.getOffsetX(), 8 + 8 * direction2.getOffsetY(), 8 + 8 * direction2.getOffsetZ()),
                                        Vec3d.add(blockPos, 8 + 8 * direction3.getOffsetX(), 8 + 8 * direction3.getOffsetY(), 8 + 8 * direction3.getOffsetZ()),
                                        ColorHelper.getArgb(255, 255, 0, 0)
                                    );
                                }
                            }
                        }

                        if (k > 0) {
                            float f = 0.5F;
                            float g = 0.2F;
                            GizmoDrawing.box(builtChunk.getBoundingBox().contract(0.5), DrawStyle.filled(ColorHelper.fromFloats(0.2F, 0.9F, 0.9F, 0.0F)));
                        }
                    }
                }
            }
        }

        Frustum frustum2 = worldRenderer.getCapturedFrustum();
        if (frustum2 != null) {
            Vec3d vec3d = new Vec3d(frustum2.getX(), frustum2.getY(), frustum2.getZ());
            Vector4f[] vector4fs = frustum2.getBoundaryPoints();
            this.addFace(vec3d, vector4fs, 0, 1, 2, 3, 0, 1, 1);
            this.addFace(vec3d, vector4fs, 4, 5, 6, 7, 1, 0, 0);
            this.addFace(vec3d, vector4fs, 0, 1, 5, 4, 1, 1, 0);
            this.addFace(vec3d, vector4fs, 2, 3, 7, 6, 0, 0, 1);
            this.addFace(vec3d, vector4fs, 0, 4, 7, 3, 0, 1, 0);
            this.addFace(vec3d, vector4fs, 1, 5, 6, 2, 1, 0, 1);
            this.method_75429(vec3d, vector4fs[0], vector4fs[1]);
            this.method_75429(vec3d, vector4fs[1], vector4fs[2]);
            this.method_75429(vec3d, vector4fs[2], vector4fs[3]);
            this.method_75429(vec3d, vector4fs[3], vector4fs[0]);
            this.method_75429(vec3d, vector4fs[4], vector4fs[5]);
            this.method_75429(vec3d, vector4fs[5], vector4fs[6]);
            this.method_75429(vec3d, vector4fs[6], vector4fs[7]);
            this.method_75429(vec3d, vector4fs[7], vector4fs[4]);
            this.method_75429(vec3d, vector4fs[0], vector4fs[4]);
            this.method_75429(vec3d, vector4fs[1], vector4fs[5]);
            this.method_75429(vec3d, vector4fs[2], vector4fs[6]);
            this.method_75429(vec3d, vector4fs[3], vector4fs[7]);
        }
    }

    private void method_75429(Vec3d vec3d, Vector4f vector4f, Vector4f vector4f2) {
        GizmoDrawing.line(
            new Vec3d(vec3d.x + vector4f.x, vec3d.y + vector4f.y, vec3d.z + vector4f.z),
            new Vec3d(vec3d.x + vector4f2.x, vec3d.y + vector4f2.y, vec3d.z + vector4f2.z),
            -16777216
        );
    }

    private void addFace(Vec3d vec3d, Vector4f[] vector4fs, int i, int j, int k, int l, int m, int n, int o) {
        float f = 0.25F;
        GizmoDrawing.quad(
            new Vec3d(vector4fs[i].x(), vector4fs[i].y(), vector4fs[i].z()).add(vec3d),
            new Vec3d(vector4fs[j].x(), vector4fs[j].y(), vector4fs[j].z()).add(vec3d),
            new Vec3d(vector4fs[k].x(), vector4fs[k].y(), vector4fs[k].z()).add(vec3d),
            new Vec3d(vector4fs[l].x(), vector4fs[l].y(), vector4fs[l].z()).add(vec3d),
            DrawStyle.filled(ColorHelper.fromFloats(0.25F, m, n, o))
        );
    }
}

