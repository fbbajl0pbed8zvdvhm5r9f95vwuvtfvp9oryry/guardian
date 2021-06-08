package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ModelBlockRenderer {
    private static final int FACE_CUBIC = 0;
    private static final int FACE_PARTIAL = 1;
    static final Direction[] DIRECTIONS = Direction.values();
    private final BlockColors blockColors;
    private static final int CACHE_SIZE = 100;
    static final ThreadLocal<ModelBlockRenderer.Cache> CACHE = ThreadLocal.withInitial(ModelBlockRenderer.Cache::new);

    public ModelBlockRenderer(BlockColors blockColors) {
        this.blockColors = blockColors;
    }

    public boolean tesselateBlock(
        BlockAndTintGetter level,
        BakedModel model,
        BlockState state,
        BlockPos pos,
        PoseStack matrix,
        VertexConsumer buffer,
        boolean checkSides,
        Random random,
        long rand,
        int combinedOverlay
    ) {
        boolean bl = Minecraft.useAmbientOcclusion() && state.getLightEmission() == 0 && model.useAmbientOcclusion();
        Vec3 vec3 = state.getOffset(level, pos);
        matrix.translate(vec3.x, vec3.y, vec3.z);

        try {
            return bl
                ? this.tesselateWithAO(level, model, state, pos, matrix, buffer, checkSides, random, rand, combinedOverlay)
                : this.tesselateWithoutAO(level, model, state, pos, matrix, buffer, checkSides, random, rand, combinedOverlay);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Tesselating block model");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashReportCategory, level, pos, state);
            crashReportCategory.setDetail("Using AO", bl);
            throw new ReportedException(crashReport);
        }
    }

    public boolean tesselateWithAO(
        BlockAndTintGetter level,
        BakedModel model,
        BlockState state,
        BlockPos pos,
        PoseStack matrixStack,
        VertexConsumer buffer,
        boolean checkSides,
        Random random,
        long rand,
        int combinedOverlay
    ) {
        boolean bl = false;
        float[] fs = new float[DIRECTIONS.length * 2];
        BitSet bitSet = new BitSet(3);
        ModelBlockRenderer.AmbientOcclusionFace ambientOcclusionFace = new ModelBlockRenderer.AmbientOcclusionFace();
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (Direction direction : DIRECTIONS) {
            random.setSeed(rand);
            List<BakedQuad> list = model.getQuads(state, direction, random);
            if (!list.isEmpty()) {
                mutableBlockPos.setWithOffset(pos, direction);
                if (!checkSides || Block.shouldRenderFace(state, level, pos, direction, mutableBlockPos)) {
                    this.renderModelFaceAO(level, state, pos, matrixStack, buffer, list, fs, bitSet, ambientOcclusionFace, combinedOverlay);
                    bl = true;
                }
            }
        }

        random.setSeed(rand);
        List<BakedQuad> list2 = model.getQuads(state, null, random);
        if (!list2.isEmpty()) {
            this.renderModelFaceAO(level, state, pos, matrixStack, buffer, list2, fs, bitSet, ambientOcclusionFace, combinedOverlay);
            bl = true;
        }

        return bl;
    }

    public boolean tesselateWithoutAO(
        BlockAndTintGetter level,
        BakedModel model,
        BlockState state,
        BlockPos pos,
        PoseStack matrixStack,
        VertexConsumer buffer,
        boolean checkSides,
        Random random,
        long rand,
        int combinedOverlay
    ) {
        boolean bl = false;
        BitSet bitSet = new BitSet(3);
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (Direction direction : DIRECTIONS) {
            random.setSeed(rand);
            List<BakedQuad> list = model.getQuads(state, direction, random);
            if (!list.isEmpty()) {
                mutableBlockPos.setWithOffset(pos, direction);
                if (!checkSides || Block.shouldRenderFace(state, level, pos, direction, mutableBlockPos)) {
                    int i = LevelRenderer.getLightColor(level, state, mutableBlockPos);
                    this.renderModelFaceFlat(level, state, pos, i, combinedOverlay, false, matrixStack, buffer, list, bitSet);
                    bl = true;
                }
            }
        }

        random.setSeed(rand);
        List<BakedQuad> list2 = model.getQuads(state, null, random);
        if (!list2.isEmpty()) {
            this.renderModelFaceFlat(level, state, pos, -1, combinedOverlay, true, matrixStack, buffer, list2, bitSet);
            bl = true;
        }

        return bl;
    }

    private void renderModelFaceAO(
        BlockAndTintGetter blockAccess,
        BlockState state,
        BlockPos pos,
        PoseStack matrixStack,
        VertexConsumer buffer,
        List<BakedQuad> list,
        float[] quadBounds,
        BitSet bitSet,
        ModelBlockRenderer.AmbientOcclusionFace aoFace,
        int combinedOverlay
    ) {
        for (BakedQuad bakedQuad : list) {
            this.calculateShape(blockAccess, state, pos, bakedQuad.getVertices(), bakedQuad.getDirection(), quadBounds, bitSet);
            aoFace.calculate(blockAccess, state, pos, bakedQuad.getDirection(), quadBounds, bitSet, bakedQuad.isShade());
            this.putQuadData(
                blockAccess,
                state,
                pos,
                buffer,
                matrixStack.last(),
                bakedQuad,
                aoFace.brightness[0],
                aoFace.brightness[1],
                aoFace.brightness[2],
                aoFace.brightness[3],
                aoFace.lightmap[0],
                aoFace.lightmap[1],
                aoFace.lightmap[2],
                aoFace.lightmap[3],
                combinedOverlay
            );
        }
    }

    private void putQuadData(
        BlockAndTintGetter blockAccess,
        BlockState state,
        BlockPos pos,
        VertexConsumer buffer,
        PoseStack.Pose matrixEntry,
        BakedQuad quad,
        float colorMul0,
        float colorMul1,
        float colorMul2,
        float colorMul3,
        int brightness0,
        int brightness1,
        int brightness2,
        int brightness3,
        int combinedOverlay
    ) {
        float f;
        float g;
        float h;
        if (quad.isTinted()) {
            int i = this.blockColors.getColor(state, blockAccess, pos, quad.getTintIndex());
            f = (i >> 16 & 0xFF) / 255.0F;
            g = (i >> 8 & 0xFF) / 255.0F;
            h = (i & 0xFF) / 255.0F;
        } else {
            f = 1.0F;
            g = 1.0F;
            h = 1.0F;
        }

        buffer.putBulkData(
            matrixEntry,
            quad,
            new float[]{colorMul0, colorMul1, colorMul2, colorMul3},
            f,
            g,
            h,
            new int[]{brightness0, brightness1, brightness2, brightness3},
            combinedOverlay,
            true
        );
    }

    private void calculateShape(
        BlockAndTintGetter blockReader, BlockState state, BlockPos pos, int[] vertexData, Direction face, @Nullable float[] quadBounds, BitSet boundsFlags
    ) {
        float f = 32.0F;
        float g = 32.0F;
        float h = 32.0F;
        float i = -32.0F;
        float j = -32.0F;
        float k = -32.0F;

        for (int l = 0; l < 4; l++) {
            float m = Float.intBitsToFloat(vertexData[l * 8]);
            float n = Float.intBitsToFloat(vertexData[l * 8 + 1]);
            float o = Float.intBitsToFloat(vertexData[l * 8 + 2]);
            f = Math.min(f, m);
            g = Math.min(g, n);
            h = Math.min(h, o);
            i = Math.max(i, m);
            j = Math.max(j, n);
            k = Math.max(k, o);
        }

        if (quadBounds != null) {
            quadBounds[Direction.WEST.get3DDataValue()] = f;
            quadBounds[Direction.EAST.get3DDataValue()] = i;
            quadBounds[Direction.DOWN.get3DDataValue()] = g;
            quadBounds[Direction.UP.get3DDataValue()] = j;
            quadBounds[Direction.NORTH.get3DDataValue()] = h;
            quadBounds[Direction.SOUTH.get3DDataValue()] = k;
            int p = DIRECTIONS.length;
            quadBounds[Direction.WEST.get3DDataValue() + p] = 1.0F - f;
            quadBounds[Direction.EAST.get3DDataValue() + p] = 1.0F - i;
            quadBounds[Direction.DOWN.get3DDataValue() + p] = 1.0F - g;
            quadBounds[Direction.UP.get3DDataValue() + p] = 1.0F - j;
            quadBounds[Direction.NORTH.get3DDataValue() + p] = 1.0F - h;
            quadBounds[Direction.SOUTH.get3DDataValue() + p] = 1.0F - k;
        }

        float q = 1.0E-4F;
        float r = 0.9999F;
        switch (face) {
            case DOWN:
                boundsFlags.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                boundsFlags.set(0, g == j && (g < 1.0E-4F || state.isCollisionShapeFullBlock(blockReader, pos)));
                break;
            case UP:
                boundsFlags.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                boundsFlags.set(0, g == j && (j > 0.9999F || state.isCollisionShapeFullBlock(blockReader, pos)));
                break;
            case NORTH:
                boundsFlags.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                boundsFlags.set(0, h == k && (h < 1.0E-4F || state.isCollisionShapeFullBlock(blockReader, pos)));
                break;
            case SOUTH:
                boundsFlags.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                boundsFlags.set(0, h == k && (k > 0.9999F || state.isCollisionShapeFullBlock(blockReader, pos)));
                break;
            case WEST:
                boundsFlags.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                boundsFlags.set(0, f == i && (f < 1.0E-4F || state.isCollisionShapeFullBlock(blockReader, pos)));
                break;
            case EAST:
                boundsFlags.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                boundsFlags.set(0, f == i && (i > 0.9999F || state.isCollisionShapeFullBlock(blockReader, pos)));
        }
    }

    private void renderModelFaceFlat(
        BlockAndTintGetter blockAccess,
        BlockState state,
        BlockPos pos,
        int brightness,
        int combinedOverlay,
        boolean ownBrightness,
        PoseStack matrixStack,
        VertexConsumer buffer,
        List<BakedQuad> list,
        BitSet bitSet
    ) {
        for (BakedQuad bakedQuad : list) {
            if (ownBrightness) {
                this.calculateShape(blockAccess, state, pos, bakedQuad.getVertices(), bakedQuad.getDirection(), null, bitSet);
                BlockPos blockPos = bitSet.get(0) ? pos.relative(bakedQuad.getDirection()) : pos;
                brightness = LevelRenderer.getLightColor(blockAccess, state, blockPos);
            }

            float f = blockAccess.getShade(bakedQuad.getDirection(), bakedQuad.isShade());
            this.putQuadData(
                blockAccess, state, pos, buffer, matrixStack.last(), bakedQuad, f, f, f, f, brightness, brightness, brightness, brightness, combinedOverlay
            );
        }
    }

    public void renderModel(
        PoseStack.Pose matrixEntry,
        VertexConsumer buffer,
        @Nullable BlockState state,
        BakedModel model,
        float red,
        float green,
        float blue,
        int combinedLight,
        int combinedOverlay
    ) {
        Random random = new Random();
        long l = 42L;

        for (Direction direction : DIRECTIONS) {
            random.setSeed(42L);
            renderQuadList(matrixEntry, buffer, red, green, blue, model.getQuads(state, direction, random), combinedLight, combinedOverlay);
        }

        random.setSeed(42L);
        renderQuadList(matrixEntry, buffer, red, green, blue, model.getQuads(state, null, random), combinedLight, combinedOverlay);
    }

    private static void renderQuadList(
        PoseStack.Pose matrixEntry,
        VertexConsumer buffer,
        float red,
        float green,
        float blue,
        List<BakedQuad> listQuads,
        int combinedLight,
        int combinedOverlay
    ) {
        for (BakedQuad bakedQuad : listQuads) {
            float f;
            float g;
            float h;
            if (bakedQuad.isTinted()) {
                f = Mth.clamp(red, 0.0F, 1.0F);
                g = Mth.clamp(green, 0.0F, 1.0F);
                h = Mth.clamp(blue, 0.0F, 1.0F);
            } else {
                f = 1.0F;
                g = 1.0F;
                h = 1.0F;
            }

            buffer.putBulkData(matrixEntry, bakedQuad, f, g, h, combinedLight, combinedOverlay);
        }
    }

    public static void enableCaching() {
        CACHE.get().enable();
    }

    public static void clearCache() {
        CACHE.get().disable();
    }

    @Environment(EnvType.CLIENT)
    protected enum AdjacencyInfo {
        DOWN(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
            0.5F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.SOUTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.SOUTH
            }
        ),
        UP(
            new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
            1.0F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.SOUTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.SOUTH
            }
        ),
        NORTH(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
            0.8F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_WEST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_EAST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_EAST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_WEST
            }
        ),
        SOUTH(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
            0.8F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.WEST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_WEST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.WEST,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.WEST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.EAST
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_EAST,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.EAST,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.EAST
            }
        ),
        WEST(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.SOUTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.SOUTH
            }
        ),
        EAST(
            new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.SOUTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.DOWN,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.NORTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_NORTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.NORTH
            },
            new ModelBlockRenderer.SizeInfo[]{
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.SOUTH,
                ModelBlockRenderer.SizeInfo.FLIP_UP,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.FLIP_SOUTH,
                ModelBlockRenderer.SizeInfo.UP,
                ModelBlockRenderer.SizeInfo.SOUTH
            }
        );

        final Direction[] corners;
        final boolean doNonCubicWeight;
        final ModelBlockRenderer.SizeInfo[] vert0Weights;
        final ModelBlockRenderer.SizeInfo[] vert1Weights;
        final ModelBlockRenderer.SizeInfo[] vert2Weights;
        final ModelBlockRenderer.SizeInfo[] vert3Weights;
        private static final ModelBlockRenderer.AdjacencyInfo[] BY_FACING = Util.make(new ModelBlockRenderer.AdjacencyInfo[6], adjacencyInfos -> {
            adjacencyInfos[Direction.DOWN.get3DDataValue()] = DOWN;
            adjacencyInfos[Direction.UP.get3DDataValue()] = UP;
            adjacencyInfos[Direction.NORTH.get3DDataValue()] = NORTH;
            adjacencyInfos[Direction.SOUTH.get3DDataValue()] = SOUTH;
            adjacencyInfos[Direction.WEST.get3DDataValue()] = WEST;
            adjacencyInfos[Direction.EAST.get3DDataValue()] = EAST;
        });

        AdjacencyInfo(
            Direction[] directions,
            float f,
            boolean bl,
            ModelBlockRenderer.SizeInfo[] sizeInfos,
            ModelBlockRenderer.SizeInfo[] sizeInfos2,
            ModelBlockRenderer.SizeInfo[] sizeInfos3,
            ModelBlockRenderer.SizeInfo[] sizeInfos4
        ) {
            this.corners = directions;
            this.doNonCubicWeight = bl;
            this.vert0Weights = sizeInfos;
            this.vert1Weights = sizeInfos2;
            this.vert2Weights = sizeInfos3;
            this.vert3Weights = sizeInfos4;
        }

        public static ModelBlockRenderer.AdjacencyInfo fromFacing(Direction facing) {
            return BY_FACING[facing.get3DDataValue()];
        }
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionFace {
        final float[] brightness = new float[4];
        final int[] lightmap = new int[4];

        public AmbientOcclusionFace() {
        }

        public void calculate(
            BlockAndTintGetter reader, BlockState state, BlockPos pos, Direction direction, float[] vertexes, BitSet bitSet, boolean applyDiffuseLighting
        ) {
            BlockPos blockPos = bitSet.get(0) ? pos.relative(direction) : pos;
            ModelBlockRenderer.AdjacencyInfo adjacencyInfo = ModelBlockRenderer.AdjacencyInfo.fromFacing(direction);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            ModelBlockRenderer.Cache cache = ModelBlockRenderer.CACHE.get();
            mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[0]);
            BlockState blockState = reader.getBlockState(mutableBlockPos);
            int i = cache.getLightColor(blockState, reader, mutableBlockPos);
            float f = cache.getShadeBrightness(blockState, reader, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[1]);
            BlockState blockState2 = reader.getBlockState(mutableBlockPos);
            int j = cache.getLightColor(blockState2, reader, mutableBlockPos);
            float g = cache.getShadeBrightness(blockState2, reader, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[2]);
            BlockState blockState3 = reader.getBlockState(mutableBlockPos);
            int k = cache.getLightColor(blockState3, reader, mutableBlockPos);
            float h = cache.getShadeBrightness(blockState3, reader, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[3]);
            BlockState blockState4 = reader.getBlockState(mutableBlockPos);
            int l = cache.getLightColor(blockState4, reader, mutableBlockPos);
            float m = cache.getShadeBrightness(blockState4, reader, mutableBlockPos);
            BlockState blockState5 = reader.getBlockState(mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[0]).move(direction));
            boolean bl = !blockState5.isViewBlocking(reader, mutableBlockPos) || blockState5.getLightBlock(reader, mutableBlockPos) == 0;
            BlockState blockState6 = reader.getBlockState(mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[1]).move(direction));
            boolean bl2 = !blockState6.isViewBlocking(reader, mutableBlockPos) || blockState6.getLightBlock(reader, mutableBlockPos) == 0;
            BlockState blockState7 = reader.getBlockState(mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[2]).move(direction));
            boolean bl3 = !blockState7.isViewBlocking(reader, mutableBlockPos) || blockState7.getLightBlock(reader, mutableBlockPos) == 0;
            BlockState blockState8 = reader.getBlockState(mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[3]).move(direction));
            boolean bl4 = !blockState8.isViewBlocking(reader, mutableBlockPos) || blockState8.getLightBlock(reader, mutableBlockPos) == 0;
            float p;
            int q;
            if (!bl3 && !bl) {
                p = f;
                q = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[0]).move(adjacencyInfo.corners[2]);
                BlockState blockState9 = reader.getBlockState(mutableBlockPos);
                p = cache.getShadeBrightness(blockState9, reader, mutableBlockPos);
                q = cache.getLightColor(blockState9, reader, mutableBlockPos);
            }

            float t;
            int u;
            if (!bl4 && !bl) {
                t = f;
                u = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[0]).move(adjacencyInfo.corners[3]);
                BlockState blockState10 = reader.getBlockState(mutableBlockPos);
                t = cache.getShadeBrightness(blockState10, reader, mutableBlockPos);
                u = cache.getLightColor(blockState10, reader, mutableBlockPos);
            }

            float x;
            int y;
            if (!bl3 && !bl2) {
                x = f;
                y = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[1]).move(adjacencyInfo.corners[2]);
                BlockState blockState11 = reader.getBlockState(mutableBlockPos);
                x = cache.getShadeBrightness(blockState11, reader, mutableBlockPos);
                y = cache.getLightColor(blockState11, reader, mutableBlockPos);
            }

            float bb;
            int cb;
            if (!bl4 && !bl2) {
                bb = f;
                cb = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos, adjacencyInfo.corners[1]).move(adjacencyInfo.corners[3]);
                BlockState blockState12 = reader.getBlockState(mutableBlockPos);
                bb = cache.getShadeBrightness(blockState12, reader, mutableBlockPos);
                cb = cache.getLightColor(blockState12, reader, mutableBlockPos);
            }

            int db = cache.getLightColor(state, reader, pos);
            mutableBlockPos.setWithOffset(pos, direction);
            BlockState blockState13 = reader.getBlockState(mutableBlockPos);
            if (bitSet.get(0) || !blockState13.isSolidRender(reader, mutableBlockPos)) {
                db = cache.getLightColor(blockState13, reader, mutableBlockPos);
            }

            float eb = bitSet.get(0)
                ? cache.getShadeBrightness(reader.getBlockState(blockPos), reader, blockPos)
                : cache.getShadeBrightness(reader.getBlockState(pos), reader, pos);
            ModelBlockRenderer.AmbientVertexRemap ambientVertexRemap = ModelBlockRenderer.AmbientVertexRemap.fromFacing(direction);
            if (bitSet.get(1) && adjacencyInfo.doNonCubicWeight) {
                float jb = (m + f + t + eb) * 0.25F;
                float kb = (h + f + p + eb) * 0.25F;
                float lb = (h + g + x + eb) * 0.25F;
                float mb = (m + g + bb + eb) * 0.25F;
                float nb = vertexes[adjacencyInfo.vert0Weights[0].shape] * vertexes[adjacencyInfo.vert0Weights[1].shape];
                float ob = vertexes[adjacencyInfo.vert0Weights[2].shape] * vertexes[adjacencyInfo.vert0Weights[3].shape];
                float pb = vertexes[adjacencyInfo.vert0Weights[4].shape] * vertexes[adjacencyInfo.vert0Weights[5].shape];
                float qb = vertexes[adjacencyInfo.vert0Weights[6].shape] * vertexes[adjacencyInfo.vert0Weights[7].shape];
                float rb = vertexes[adjacencyInfo.vert1Weights[0].shape] * vertexes[adjacencyInfo.vert1Weights[1].shape];
                float sb = vertexes[adjacencyInfo.vert1Weights[2].shape] * vertexes[adjacencyInfo.vert1Weights[3].shape];
                float tb = vertexes[adjacencyInfo.vert1Weights[4].shape] * vertexes[adjacencyInfo.vert1Weights[5].shape];
                float ub = vertexes[adjacencyInfo.vert1Weights[6].shape] * vertexes[adjacencyInfo.vert1Weights[7].shape];
                float vb = vertexes[adjacencyInfo.vert2Weights[0].shape] * vertexes[adjacencyInfo.vert2Weights[1].shape];
                float wb = vertexes[adjacencyInfo.vert2Weights[2].shape] * vertexes[adjacencyInfo.vert2Weights[3].shape];
                float xb = vertexes[adjacencyInfo.vert2Weights[4].shape] * vertexes[adjacencyInfo.vert2Weights[5].shape];
                float yb = vertexes[adjacencyInfo.vert2Weights[6].shape] * vertexes[adjacencyInfo.vert2Weights[7].shape];
                float zb = vertexes[adjacencyInfo.vert3Weights[0].shape] * vertexes[adjacencyInfo.vert3Weights[1].shape];
                float ac = vertexes[adjacencyInfo.vert3Weights[2].shape] * vertexes[adjacencyInfo.vert3Weights[3].shape];
                float bc = vertexes[adjacencyInfo.vert3Weights[4].shape] * vertexes[adjacencyInfo.vert3Weights[5].shape];
                float cc = vertexes[adjacencyInfo.vert3Weights[6].shape] * vertexes[adjacencyInfo.vert3Weights[7].shape];
                this.brightness[ambientVertexRemap.vert0] = jb * nb + kb * ob + lb * pb + mb * qb;
                this.brightness[ambientVertexRemap.vert1] = jb * rb + kb * sb + lb * tb + mb * ub;
                this.brightness[ambientVertexRemap.vert2] = jb * vb + kb * wb + lb * xb + mb * yb;
                this.brightness[ambientVertexRemap.vert3] = jb * zb + kb * ac + lb * bc + mb * cc;
                int dc = this.blend(l, i, u, db);
                int ec = this.blend(k, i, q, db);
                int fc = this.blend(k, j, y, db);
                int gc = this.blend(l, j, cb, db);
                this.lightmap[ambientVertexRemap.vert0] = this.blend(dc, ec, fc, gc, nb, ob, pb, qb);
                this.lightmap[ambientVertexRemap.vert1] = this.blend(dc, ec, fc, gc, rb, sb, tb, ub);
                this.lightmap[ambientVertexRemap.vert2] = this.blend(dc, ec, fc, gc, vb, wb, xb, yb);
                this.lightmap[ambientVertexRemap.vert3] = this.blend(dc, ec, fc, gc, zb, ac, bc, cc);
            } else {
                float fb = (m + f + t + eb) * 0.25F;
                float gb = (h + f + p + eb) * 0.25F;
                float hb = (h + g + x + eb) * 0.25F;
                float ib = (m + g + bb + eb) * 0.25F;
                this.lightmap[ambientVertexRemap.vert0] = this.blend(l, i, u, db);
                this.lightmap[ambientVertexRemap.vert1] = this.blend(k, i, q, db);
                this.lightmap[ambientVertexRemap.vert2] = this.blend(k, j, y, db);
                this.lightmap[ambientVertexRemap.vert3] = this.blend(l, j, cb, db);
                this.brightness[ambientVertexRemap.vert0] = fb;
                this.brightness[ambientVertexRemap.vert1] = gb;
                this.brightness[ambientVertexRemap.vert2] = hb;
                this.brightness[ambientVertexRemap.vert3] = ib;
            }

            float hc = reader.getShade(direction, applyDiffuseLighting);

            for (int ic = 0; ic < this.brightness.length; ic++) {
                this.brightness[ic] = this.brightness[ic] * hc;
            }
        }

        /**
         * Get ambient occlusion brightness
         */
        private int blend(int br1, int br2, int br3, int br4) {
            if (br1 == 0) {
                br1 = br4;
            }

            if (br2 == 0) {
                br2 = br4;
            }

            if (br3 == 0) {
                br3 = br4;
            }

            return br1 + br2 + br3 + br4 >> 2 & 16711935;
        }

        private int blend(int b1, int b2, int b3, int b4, float w1, float w2, float w3, float w4) {
            int i = (int)((b1 >> 16 & 0xFF) * w1 + (b2 >> 16 & 0xFF) * w2 + (b3 >> 16 & 0xFF) * w3 + (b4 >> 16 & 0xFF) * w4) & 0xFF;
            int j = (int)((b1 & 0xFF) * w1 + (b2 & 0xFF) * w2 + (b3 & 0xFF) * w3 + (b4 & 0xFF) * w4) & 0xFF;
            return i << 16 | j;
        }
    }

    @Environment(EnvType.CLIENT)
    enum AmbientVertexRemap {
        DOWN(0, 1, 2, 3),
        UP(2, 3, 0, 1),
        NORTH(3, 0, 1, 2),
        SOUTH(0, 1, 2, 3),
        WEST(3, 0, 1, 2),
        EAST(1, 2, 3, 0);

        final int vert0;
        final int vert1;
        final int vert2;
        final int vert3;
        private static final ModelBlockRenderer.AmbientVertexRemap[] BY_FACING = Util.make(
            new ModelBlockRenderer.AmbientVertexRemap[6], ambientVertexRemaps -> {
                ambientVertexRemaps[Direction.DOWN.get3DDataValue()] = DOWN;
                ambientVertexRemaps[Direction.UP.get3DDataValue()] = UP;
                ambientVertexRemaps[Direction.NORTH.get3DDataValue()] = NORTH;
                ambientVertexRemaps[Direction.SOUTH.get3DDataValue()] = SOUTH;
                ambientVertexRemaps[Direction.WEST.get3DDataValue()] = WEST;
                ambientVertexRemaps[Direction.EAST.get3DDataValue()] = EAST;
            }
        );

        AmbientVertexRemap(int i, int j, int k, int l) {
            this.vert0 = i;
            this.vert1 = j;
            this.vert2 = k;
            this.vert3 = l;
        }

        public static ModelBlockRenderer.AmbientVertexRemap fromFacing(Direction facing) {
            return BY_FACING[facing.get3DDataValue()];
        }
    }

    @Environment(EnvType.CLIENT)
    static class Cache {
        private boolean enabled;
        private final Long2IntLinkedOpenHashMap colorCache = Util.make(() -> {
            Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap = new Long2IntLinkedOpenHashMap(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            long2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
            return long2IntLinkedOpenHashMap;
        });
        private final Long2FloatLinkedOpenHashMap brightnessCache = Util.make(() -> {
            Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return long2FloatLinkedOpenHashMap;
        });

        private Cache() {
        }

        public void enable() {
            this.enabled = true;
        }

        public void disable() {
            this.enabled = false;
            this.colorCache.clear();
            this.brightnessCache.clear();
        }

        public int getLightColor(BlockState blockState, BlockAndTintGetter lightReader, BlockPos blockPos) {
            long l = blockPos.asLong();
            if (this.enabled) {
                int i = this.colorCache.get(l);
                if (i != Integer.MAX_VALUE) {
                    return i;
                }
            }

            int j = LevelRenderer.getLightColor(lightReader, blockState, blockPos);
            if (this.enabled) {
                if (this.colorCache.size() == 100) {
                    this.colorCache.removeFirstInt();
                }

                this.colorCache.put(l, j);
            }

            return j;
        }

        public float getShadeBrightness(BlockState blockState, BlockAndTintGetter lightReader, BlockPos blockPos) {
            long l = blockPos.asLong();
            if (this.enabled) {
                float f = this.brightnessCache.get(l);
                if (!Float.isNaN(f)) {
                    return f;
                }
            }

            float g = blockState.getShadeBrightness(lightReader, blockPos);
            if (this.enabled) {
                if (this.brightnessCache.size() == 100) {
                    this.brightnessCache.removeFirstFloat();
                }

                this.brightnessCache.put(l, g);
            }

            return g;
        }
    }

    @Environment(EnvType.CLIENT)
    protected enum SizeInfo {
        DOWN(Direction.DOWN, false),
        UP(Direction.UP, false),
        NORTH(Direction.NORTH, false),
        SOUTH(Direction.SOUTH, false),
        WEST(Direction.WEST, false),
        EAST(Direction.EAST, false),
        FLIP_DOWN(Direction.DOWN, true),
        FLIP_UP(Direction.UP, true),
        FLIP_NORTH(Direction.NORTH, true),
        FLIP_SOUTH(Direction.SOUTH, true),
        FLIP_WEST(Direction.WEST, true),
        FLIP_EAST(Direction.EAST, true);

        final int shape;

        SizeInfo(Direction direction, boolean bl) {
            this.shape = direction.get3DDataValue() + (bl ? ModelBlockRenderer.DIRECTIONS.length : 0);
        }
    }
}

