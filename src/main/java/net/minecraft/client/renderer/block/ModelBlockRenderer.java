package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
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
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.BlockAndBiomeGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ModelBlockRenderer {
    private final BlockColors blockColors;
    private static final ThreadLocal<ModelBlockRenderer.Cache> CACHE = ThreadLocal.withInitial(() -> new ModelBlockRenderer.Cache());

    public ModelBlockRenderer(BlockColors blockColors) {
        this.blockColors = blockColors;
    }

    public boolean tesselateBlock(
        BlockAndBiomeGetter blockAndBiomeGetter,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = Minecraft.useAmbientOcclusion() && blockState.getLightEmission() == 0 && bakedModel.useAmbientOcclusion();

        try {
            return bl2
                ? this.tesselateWithAO(blockAndBiomeGetter, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l)
                : this.tesselateWithoutAO(blockAndBiomeGetter, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Tesselating block model");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashReportCategory, blockPos, blockState);
            crashReportCategory.setDetail("Using AO", bl2);
            throw new ReportedException(crashReport);
        }
    }

    public boolean tesselateWithAO(
        BlockAndBiomeGetter blockAndBiomeGetter,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = false;
        float[] fs = new float[Direction.values().length * 2];
        BitSet bitSet = new BitSet(3);
        ModelBlockRenderer.AmbientOcclusionFace ambientOcclusionFace = new ModelBlockRenderer.AmbientOcclusionFace();

        for (Direction direction : Direction.values()) {
            random.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty() && (!bl || Block.shouldRenderFace(blockState, blockAndBiomeGetter, blockPos, direction))) {
                this.renderModelFaceAO(blockAndBiomeGetter, blockState, blockPos, bufferBuilder, list, fs, bitSet, ambientOcclusionFace);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.renderModelFaceAO(blockAndBiomeGetter, blockState, blockPos, bufferBuilder, list2, fs, bitSet, ambientOcclusionFace);
            bl2 = true;
        }

        return bl2;
    }

    public boolean tesselateWithoutAO(
        BlockAndBiomeGetter blockAndBiomeGetter,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = false;
        BitSet bitSet = new BitSet(3);

        for (Direction direction : Direction.values()) {
            random.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty() && (!bl || Block.shouldRenderFace(blockState, blockAndBiomeGetter, blockPos, direction))) {
                int i = blockState.getLightColor(blockAndBiomeGetter, blockPos.relative(direction));
                this.renderModelFaceFlat(blockAndBiomeGetter, blockState, blockPos, i, false, bufferBuilder, list, bitSet);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.renderModelFaceFlat(blockAndBiomeGetter, blockState, blockPos, -1, true, bufferBuilder, list2, bitSet);
            bl2 = true;
        }

        return bl2;
    }

    private void renderModelFaceAO(
        BlockAndBiomeGetter blockAndBiomeGetter,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        float[] fs,
        BitSet bitSet,
        ModelBlockRenderer.AmbientOcclusionFace ambientOcclusionFace
    ) {
        Vec3 vec3 = blockState.getOffset(blockAndBiomeGetter, blockPos);
        double d = blockPos.getX() + vec3.x;
        double e = blockPos.getY() + vec3.y;
        double f = blockPos.getZ() + vec3.z;
        int i = 0;

        for (int j = list.size(); i < j; i++) {
            BakedQuad bakedQuad = list.get(i);
            this.calculateShape(blockAndBiomeGetter, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getDirection(), fs, bitSet);
            ambientOcclusionFace.calculate(blockAndBiomeGetter, blockState, blockPos, bakedQuad.getDirection(), fs, bitSet);
            bufferBuilder.putBulkData(bakedQuad.getVertices());
            bufferBuilder.faceTex2(
                ambientOcclusionFace.lightmap[0], ambientOcclusionFace.lightmap[1], ambientOcclusionFace.lightmap[2], ambientOcclusionFace.lightmap[3]
            );
            if (bakedQuad.isTinted()) {
                int k = this.blockColors.getColor(blockState, blockAndBiomeGetter, blockPos, bakedQuad.getTintIndex());
                float g = (k >> 16 & 0xFF) / 255.0F;
                float h = (k >> 8 & 0xFF) / 255.0F;
                float l = (k & 0xFF) / 255.0F;
                bufferBuilder.faceTint(
                    ambientOcclusionFace.brightness[0] * g, ambientOcclusionFace.brightness[0] * h, ambientOcclusionFace.brightness[0] * l, 4
                );
                bufferBuilder.faceTint(
                    ambientOcclusionFace.brightness[1] * g, ambientOcclusionFace.brightness[1] * h, ambientOcclusionFace.brightness[1] * l, 3
                );
                bufferBuilder.faceTint(
                    ambientOcclusionFace.brightness[2] * g, ambientOcclusionFace.brightness[2] * h, ambientOcclusionFace.brightness[2] * l, 2
                );
                bufferBuilder.faceTint(
                    ambientOcclusionFace.brightness[3] * g, ambientOcclusionFace.brightness[3] * h, ambientOcclusionFace.brightness[3] * l, 1
                );
            } else {
                bufferBuilder.faceTint(ambientOcclusionFace.brightness[0], ambientOcclusionFace.brightness[0], ambientOcclusionFace.brightness[0], 4);
                bufferBuilder.faceTint(ambientOcclusionFace.brightness[1], ambientOcclusionFace.brightness[1], ambientOcclusionFace.brightness[1], 3);
                bufferBuilder.faceTint(ambientOcclusionFace.brightness[2], ambientOcclusionFace.brightness[2], ambientOcclusionFace.brightness[2], 2);
                bufferBuilder.faceTint(ambientOcclusionFace.brightness[3], ambientOcclusionFace.brightness[3], ambientOcclusionFace.brightness[3], 1);
            }

            bufferBuilder.postProcessFacePosition(d, e, f);
        }
    }

    private void calculateShape(
        BlockAndBiomeGetter blockAndBiomeGetter, BlockState blockState, BlockPos blockPos, int[] is, Direction direction, @Nullable float[] fs, BitSet bitSet
    ) {
        float f = 32.0F;
        float g = 32.0F;
        float h = 32.0F;
        float i = -32.0F;
        float j = -32.0F;
        float k = -32.0F;

        for (int l = 0; l < 4; l++) {
            float m = Float.intBitsToFloat(is[l * 7]);
            float n = Float.intBitsToFloat(is[l * 7 + 1]);
            float o = Float.intBitsToFloat(is[l * 7 + 2]);
            f = Math.min(f, m);
            g = Math.min(g, n);
            h = Math.min(h, o);
            i = Math.max(i, m);
            j = Math.max(j, n);
            k = Math.max(k, o);
        }

        if (fs != null) {
            fs[Direction.WEST.get3DDataValue()] = f;
            fs[Direction.EAST.get3DDataValue()] = i;
            fs[Direction.DOWN.get3DDataValue()] = g;
            fs[Direction.UP.get3DDataValue()] = j;
            fs[Direction.NORTH.get3DDataValue()] = h;
            fs[Direction.SOUTH.get3DDataValue()] = k;
            int p = Direction.values().length;
            fs[Direction.WEST.get3DDataValue() + p] = 1.0F - f;
            fs[Direction.EAST.get3DDataValue() + p] = 1.0F - i;
            fs[Direction.DOWN.get3DDataValue() + p] = 1.0F - g;
            fs[Direction.UP.get3DDataValue() + p] = 1.0F - j;
            fs[Direction.NORTH.get3DDataValue() + p] = 1.0F - h;
            fs[Direction.SOUTH.get3DDataValue() + p] = 1.0F - k;
        }

        float q = 1.0E-4F;
        float r = 0.9999F;
        switch (direction) {
            case DOWN:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, g == j && (g < 1.0E-4F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
                break;
            case UP:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, g == j && (j > 0.9999F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
                break;
            case NORTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, h == k && (h < 1.0E-4F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
                break;
            case SOUTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, h == k && (k > 0.9999F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
                break;
            case WEST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, f == i && (f < 1.0E-4F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
                break;
            case EAST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, f == i && (i > 0.9999F || blockState.isCollisionShapeFullBlock(blockAndBiomeGetter, blockPos)));
        }
    }

    private void renderModelFaceFlat(
        BlockAndBiomeGetter blockAndBiomeGetter,
        BlockState blockState,
        BlockPos blockPos,
        int i,
        boolean bl,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        BitSet bitSet
    ) {
        Vec3 vec3 = blockState.getOffset(blockAndBiomeGetter, blockPos);
        double d = blockPos.getX() + vec3.x;
        double e = blockPos.getY() + vec3.y;
        double f = blockPos.getZ() + vec3.z;
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            if (bl) {
                this.calculateShape(blockAndBiomeGetter, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getDirection(), null, bitSet);
                BlockPos blockPos2 = bitSet.get(0) ? blockPos.relative(bakedQuad.getDirection()) : blockPos;
                i = blockState.getLightColor(blockAndBiomeGetter, blockPos2);
            }

            bufferBuilder.putBulkData(bakedQuad.getVertices());
            bufferBuilder.faceTex2(i, i, i, i);
            if (bakedQuad.isTinted()) {
                int l = this.blockColors.getColor(blockState, blockAndBiomeGetter, blockPos, bakedQuad.getTintIndex());
                float g = (l >> 16 & 0xFF) / 255.0F;
                float h = (l >> 8 & 0xFF) / 255.0F;
                float m = (l & 0xFF) / 255.0F;
                bufferBuilder.faceTint(g, h, m, 4);
                bufferBuilder.faceTint(g, h, m, 3);
                bufferBuilder.faceTint(g, h, m, 2);
                bufferBuilder.faceTint(g, h, m, 1);
            }

            bufferBuilder.postProcessFacePosition(d, e, f);
        }
    }

    public void renderModel(BakedModel bakedModel, float f, float g, float h, float i) {
        this.renderModel(null, bakedModel, f, g, h, i);
    }

    public void renderModel(@Nullable BlockState blockState, BakedModel bakedModel, float f, float g, float h, float i) {
        Random random = new Random();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            this.renderQuadList(f, g, h, i, bakedModel.getQuads(blockState, direction, random));
        }

        random.setSeed(42L);
        this.renderQuadList(f, g, h, i, bakedModel.getQuads(blockState, null, random));
    }

    public void renderSingleBlock(BakedModel bakedModel, BlockState blockState, float f, boolean bl) {
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        int i = this.blockColors.getColor(blockState, null, null, 0);
        float g = (i >> 16 & 0xFF) / 255.0F;
        float h = (i >> 8 & 0xFF) / 255.0F;
        float j = (i & 0xFF) / 255.0F;
        if (!bl) {
            GlStateManager.color4f(f, f, f, 1.0F);
        }

        this.renderModel(blockState, bakedModel, f, g, h, j);
    }

    private void renderQuadList(float f, float g, float h, float i, List<BakedQuad> list) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            bufferBuilder.begin(7, DefaultVertexFormat.BLOCK_NORMALS);
            bufferBuilder.putBulkData(bakedQuad.getVertices());
            if (bakedQuad.isTinted()) {
                bufferBuilder.fixupQuadColor(g * f, h * f, i * f);
            } else {
                bufferBuilder.fixupQuadColor(f, f, f);
            }

            Vec3i vec3i = bakedQuad.getDirection().getNormal();
            bufferBuilder.postNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            tesselator.end();
        }
    }

    public static void enableCaching() {
        CACHE.get().enable();
    }

    public static void clearCache() {
        CACHE.get().disable();
    }

    @Environment(EnvType.CLIENT)
    public enum AdjacencyInfo {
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

        private final Direction[] corners;
        private final boolean doNonCubicWeight;
        private final ModelBlockRenderer.SizeInfo[] vert0Weights;
        private final ModelBlockRenderer.SizeInfo[] vert1Weights;
        private final ModelBlockRenderer.SizeInfo[] vert2Weights;
        private final ModelBlockRenderer.SizeInfo[] vert3Weights;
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

        public static ModelBlockRenderer.AdjacencyInfo fromFacing(Direction direction) {
            return BY_FACING[direction.get3DDataValue()];
        }
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionFace {
        private final float[] brightness = new float[4];
        private final int[] lightmap = new int[4];

        public AmbientOcclusionFace() {
        }

        public void calculate(BlockAndBiomeGetter blockAndBiomeGetter, BlockState blockState, BlockPos blockPos, Direction direction, float[] fs, BitSet bitSet) {
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.relative(direction) : blockPos;
            ModelBlockRenderer.AdjacencyInfo adjacencyInfo = ModelBlockRenderer.AdjacencyInfo.fromFacing(direction);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            ModelBlockRenderer.Cache cache = ModelBlockRenderer.CACHE.get();
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[0]);
            BlockState blockState2 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
            int i = cache.getLightColor(blockState2, blockAndBiomeGetter, mutableBlockPos);
            float f = cache.getShadeBrightness(blockState2, blockAndBiomeGetter, mutableBlockPos);
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[1]);
            BlockState blockState3 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
            int j = cache.getLightColor(blockState3, blockAndBiomeGetter, mutableBlockPos);
            float g = cache.getShadeBrightness(blockState3, blockAndBiomeGetter, mutableBlockPos);
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[2]);
            BlockState blockState4 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
            int k = cache.getLightColor(blockState4, blockAndBiomeGetter, mutableBlockPos);
            float h = cache.getShadeBrightness(blockState4, blockAndBiomeGetter, mutableBlockPos);
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[3]);
            BlockState blockState5 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
            int l = cache.getLightColor(blockState5, blockAndBiomeGetter, mutableBlockPos);
            float m = cache.getShadeBrightness(blockState5, blockAndBiomeGetter, mutableBlockPos);
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[0]).move(direction);
            boolean bl = blockAndBiomeGetter.getBlockState(mutableBlockPos).getLightBlock(blockAndBiomeGetter, mutableBlockPos) == 0;
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[1]).move(direction);
            boolean bl2 = blockAndBiomeGetter.getBlockState(mutableBlockPos).getLightBlock(blockAndBiomeGetter, mutableBlockPos) == 0;
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[2]).move(direction);
            boolean bl3 = blockAndBiomeGetter.getBlockState(mutableBlockPos).getLightBlock(blockAndBiomeGetter, mutableBlockPos) == 0;
            mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[3]).move(direction);
            boolean bl4 = blockAndBiomeGetter.getBlockState(mutableBlockPos).getLightBlock(blockAndBiomeGetter, mutableBlockPos) == 0;
            float p;
            int q;
            if (!bl3 && !bl) {
                p = f;
                q = i;
            } else {
                mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[0]).move(adjacencyInfo.corners[2]);
                BlockState blockState6 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
                p = cache.getShadeBrightness(blockState6, blockAndBiomeGetter, mutableBlockPos);
                q = cache.getLightColor(blockState6, blockAndBiomeGetter, mutableBlockPos);
            }

            float t;
            int u;
            if (!bl4 && !bl) {
                t = f;
                u = i;
            } else {
                mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[0]).move(adjacencyInfo.corners[3]);
                BlockState blockState7 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
                t = cache.getShadeBrightness(blockState7, blockAndBiomeGetter, mutableBlockPos);
                u = cache.getLightColor(blockState7, blockAndBiomeGetter, mutableBlockPos);
            }

            float x;
            int y;
            if (!bl3 && !bl2) {
                x = f;
                y = i;
            } else {
                mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[1]).move(adjacencyInfo.corners[2]);
                BlockState blockState8 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
                x = cache.getShadeBrightness(blockState8, blockAndBiomeGetter, mutableBlockPos);
                y = cache.getLightColor(blockState8, blockAndBiomeGetter, mutableBlockPos);
            }

            float bb;
            int cb;
            if (!bl4 && !bl2) {
                bb = f;
                cb = i;
            } else {
                mutableBlockPos.set(blockPos2).move(adjacencyInfo.corners[1]).move(adjacencyInfo.corners[3]);
                BlockState blockState9 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
                bb = cache.getShadeBrightness(blockState9, blockAndBiomeGetter, mutableBlockPos);
                cb = cache.getLightColor(blockState9, blockAndBiomeGetter, mutableBlockPos);
            }

            int db = cache.getLightColor(blockState, blockAndBiomeGetter, blockPos);
            mutableBlockPos.set(blockPos).move(direction);
            BlockState blockState10 = blockAndBiomeGetter.getBlockState(mutableBlockPos);
            if (bitSet.get(0) || !blockState10.isSolidRender(blockAndBiomeGetter, mutableBlockPos)) {
                db = cache.getLightColor(blockState10, blockAndBiomeGetter, mutableBlockPos);
            }

            float eb = bitSet.get(0)
                ? cache.getShadeBrightness(blockAndBiomeGetter.getBlockState(blockPos2), blockAndBiomeGetter, blockPos2)
                : cache.getShadeBrightness(blockAndBiomeGetter.getBlockState(blockPos), blockAndBiomeGetter, blockPos);
            ModelBlockRenderer.AmbientVertexRemap ambientVertexRemap = ModelBlockRenderer.AmbientVertexRemap.fromFacing(direction);
            if (bitSet.get(1) && adjacencyInfo.doNonCubicWeight) {
                float jb = (m + f + t + eb) * 0.25F;
                float kb = (h + f + p + eb) * 0.25F;
                float lb = (h + g + x + eb) * 0.25F;
                float mb = (m + g + bb + eb) * 0.25F;
                float nb = fs[adjacencyInfo.vert0Weights[0].shape] * fs[adjacencyInfo.vert0Weights[1].shape];
                float ob = fs[adjacencyInfo.vert0Weights[2].shape] * fs[adjacencyInfo.vert0Weights[3].shape];
                float pb = fs[adjacencyInfo.vert0Weights[4].shape] * fs[adjacencyInfo.vert0Weights[5].shape];
                float qb = fs[adjacencyInfo.vert0Weights[6].shape] * fs[adjacencyInfo.vert0Weights[7].shape];
                float rb = fs[adjacencyInfo.vert1Weights[0].shape] * fs[adjacencyInfo.vert1Weights[1].shape];
                float sb = fs[adjacencyInfo.vert1Weights[2].shape] * fs[adjacencyInfo.vert1Weights[3].shape];
                float tb = fs[adjacencyInfo.vert1Weights[4].shape] * fs[adjacencyInfo.vert1Weights[5].shape];
                float ub = fs[adjacencyInfo.vert1Weights[6].shape] * fs[adjacencyInfo.vert1Weights[7].shape];
                float vb = fs[adjacencyInfo.vert2Weights[0].shape] * fs[adjacencyInfo.vert2Weights[1].shape];
                float wb = fs[adjacencyInfo.vert2Weights[2].shape] * fs[adjacencyInfo.vert2Weights[3].shape];
                float xb = fs[adjacencyInfo.vert2Weights[4].shape] * fs[adjacencyInfo.vert2Weights[5].shape];
                float yb = fs[adjacencyInfo.vert2Weights[6].shape] * fs[adjacencyInfo.vert2Weights[7].shape];
                float zb = fs[adjacencyInfo.vert3Weights[0].shape] * fs[adjacencyInfo.vert3Weights[1].shape];
                float ac = fs[adjacencyInfo.vert3Weights[2].shape] * fs[adjacencyInfo.vert3Weights[3].shape];
                float bc = fs[adjacencyInfo.vert3Weights[4].shape] * fs[adjacencyInfo.vert3Weights[5].shape];
                float cc = fs[adjacencyInfo.vert3Weights[6].shape] * fs[adjacencyInfo.vert3Weights[7].shape];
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
        }

        private int blend(int i, int j, int k, int l) {
            if (i == 0) {
                i = l;
            }

            if (j == 0) {
                j = l;
            }

            if (k == 0) {
                k = l;
            }

            return i + j + k + l >> 2 & 16711935;
        }

        private int blend(int i, int j, int k, int l, float f, float g, float h, float m) {
            int n = (int)((i >> 16 & 0xFF) * f + (j >> 16 & 0xFF) * g + (k >> 16 & 0xFF) * h + (l >> 16 & 0xFF) * m) & 0xFF;
            int o = (int)((i & 0xFF) * f + (j & 0xFF) * g + (k & 0xFF) * h + (l & 0xFF) * m) & 0xFF;
            return n << 16 | o;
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

        private final int vert0;
        private final int vert1;
        private final int vert2;
        private final int vert3;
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

        public static ModelBlockRenderer.AmbientVertexRemap fromFacing(Direction direction) {
            return BY_FACING[direction.get3DDataValue()];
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

        public int getLightColor(BlockState blockState, BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos) {
            long l = blockPos.asLong();
            if (this.enabled) {
                int i = this.colorCache.get(l);
                if (i != Integer.MAX_VALUE) {
                    return i;
                }
            }

            int j = blockState.getLightColor(blockAndBiomeGetter, blockPos);
            if (this.enabled) {
                if (this.colorCache.size() == 100) {
                    this.colorCache.removeFirstInt();
                }

                this.colorCache.put(l, j);
            }

            return j;
        }

        public float getShadeBrightness(BlockState blockState, BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos) {
            long l = blockPos.asLong();
            if (this.enabled) {
                float f = this.brightnessCache.get(l);
                if (!Float.isNaN(f)) {
                    return f;
                }
            }

            float g = blockState.getShadeBrightness(blockAndBiomeGetter, blockPos);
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
    public enum SizeInfo {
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

        private final int shape;

        SizeInfo(Direction direction, boolean bl) {
            this.shape = direction.get3DDataValue() + (bl ? Direction.values().length : 0);
        }
    }
}

