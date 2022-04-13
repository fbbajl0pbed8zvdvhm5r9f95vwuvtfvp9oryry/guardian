package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.BitSet;
import java.util.Iterator;
import java.util.List;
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
import net.minecraft.util.RandomSource;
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
    static final ThreadLocal<Cache> CACHE = ThreadLocal.withInitial(Cache::new);

    public ModelBlockRenderer(BlockColors blockColors) {
        this.blockColors = blockColors;
    }

    public boolean tesselateBlock(BlockAndTintGetter blockAndTintGetter, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, PoseStack poseStack, VertexConsumer vertexConsumer, boolean bl, RandomSource randomSource, long l, int i) {
        boolean bl2 = Minecraft.useAmbientOcclusion() && blockState.getLightEmission() == 0 && bakedModel.useAmbientOcclusion();
        Vec3 vec3 = blockState.getOffset(blockAndTintGetter, blockPos);
        poseStack.translate(vec3.x, vec3.y, vec3.z);

        try {
            return bl2 ? this.tesselateWithAO(blockAndTintGetter, bakedModel, blockState, blockPos, poseStack, vertexConsumer, bl, randomSource, l, i) : this.tesselateWithoutAO(blockAndTintGetter, bakedModel, blockState, blockPos, poseStack, vertexConsumer, bl, randomSource, l, i);
        } catch (Throwable var17) {
            CrashReport crashReport = CrashReport.forThrowable(var17, "Tesselating block model");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashReportCategory, blockAndTintGetter, blockPos, blockState);
            crashReportCategory.setDetail("Using AO", (Object)bl2);
            throw new ReportedException(crashReport);
        }
    }

    public boolean tesselateWithAO(BlockAndTintGetter blockAndTintGetter, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, PoseStack poseStack, VertexConsumer vertexConsumer, boolean bl, RandomSource randomSource, long l, int i) {
        boolean bl2 = false;
        float[] fs = new float[DIRECTIONS.length * 2];
        BitSet bitSet = new BitSet(3);
        AmbientOcclusionFace ambientOcclusionFace = new AmbientOcclusionFace();
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        Direction[] var17 = DIRECTIONS;
        int var18 = var17.length;

        for(int var19 = 0; var19 < var18; ++var19) {
            Direction direction = var17[var19];
            randomSource.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, randomSource);
            if (!list.isEmpty()) {
                mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
                if (!bl || Block.shouldRenderFace(blockState, blockAndTintGetter, blockPos, direction, mutableBlockPos)) {
                    this.renderModelFaceAO(blockAndTintGetter, blockState, blockPos, poseStack, vertexConsumer, list, fs, bitSet, ambientOcclusionFace, i);
                    bl2 = true;
                }
            }
        }

        randomSource.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, (Direction)null, randomSource);
        if (!list2.isEmpty()) {
            this.renderModelFaceAO(blockAndTintGetter, blockState, blockPos, poseStack, vertexConsumer, list2, fs, bitSet, ambientOcclusionFace, i);
            bl2 = true;
        }

        return bl2;
    }

    public boolean tesselateWithoutAO(BlockAndTintGetter blockAndTintGetter, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, PoseStack poseStack, VertexConsumer vertexConsumer, boolean bl, RandomSource randomSource, long l, int i) {
        boolean bl2 = false;
        BitSet bitSet = new BitSet(3);
        BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
        Direction[] var15 = DIRECTIONS;
        int var16 = var15.length;

        for(int var17 = 0; var17 < var16; ++var17) {
            Direction direction = var15[var17];
            randomSource.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, randomSource);
            if (!list.isEmpty()) {
                mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
                if (!bl || Block.shouldRenderFace(blockState, blockAndTintGetter, blockPos, direction, mutableBlockPos)) {
                    int j = LevelRenderer.getLightColor(blockAndTintGetter, blockState, mutableBlockPos);
                    this.renderModelFaceFlat(blockAndTintGetter, blockState, blockPos, j, i, false, poseStack, vertexConsumer, list, bitSet);
                    bl2 = true;
                }
            }
        }

        randomSource.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, (Direction)null, randomSource);
        if (!list2.isEmpty()) {
            this.renderModelFaceFlat(blockAndTintGetter, blockState, blockPos, -1, i, true, poseStack, vertexConsumer, list2, bitSet);
            bl2 = true;
        }

        return bl2;
    }

    private void renderModelFaceAO(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, PoseStack poseStack, VertexConsumer vertexConsumer, List<BakedQuad> list, float[] fs, BitSet bitSet, AmbientOcclusionFace ambientOcclusionFace, int i) {
        Iterator var11 = list.iterator();

        while(var11.hasNext()) {
            BakedQuad bakedQuad = (BakedQuad)var11.next();
            this.calculateShape(blockAndTintGetter, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getDirection(), fs, bitSet);
            ambientOcclusionFace.calculate(blockAndTintGetter, blockState, blockPos, bakedQuad.getDirection(), fs, bitSet, bakedQuad.isShade());
            this.putQuadData(blockAndTintGetter, blockState, blockPos, vertexConsumer, poseStack.last(), bakedQuad, ambientOcclusionFace.brightness[0], ambientOcclusionFace.brightness[1], ambientOcclusionFace.brightness[2], ambientOcclusionFace.brightness[3], ambientOcclusionFace.lightmap[0], ambientOcclusionFace.lightmap[1], ambientOcclusionFace.lightmap[2], ambientOcclusionFace.lightmap[3], i);
        }

    }

    private void putQuadData(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, VertexConsumer vertexConsumer, PoseStack.Pose pose, BakedQuad bakedQuad, float f, float g, float h, float i, int j, int k, int l, int m, int n) {
        float s;
        float t;
        float u;
        if (bakedQuad.isTinted()) {
            int o = this.blockColors.getColor(blockState, blockAndTintGetter, blockPos, bakedQuad.getTintIndex());
            s = (float)(o >> 16 & 255) / 255.0F;
            t = (float)(o >> 8 & 255) / 255.0F;
            u = (float)(o & 255) / 255.0F;
        } else {
            s = 1.0F;
            t = 1.0F;
            u = 1.0F;
        }

        vertexConsumer.putBulkData(pose, bakedQuad, new float[]{f, g, h, i}, s, t, u, new int[]{j, k, l, m}, n, true);
    }

    private void calculateShape(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int[] is, Direction direction, @Nullable float[] fs, BitSet bitSet) {
        float f = 32.0F;
        float g = 32.0F;
        float h = 32.0F;
        float i = -32.0F;
        float j = -32.0F;
        float k = -32.0F;

        int p;
        float r;
        for(p = 0; p < 4; ++p) {
            r = Float.intBitsToFloat(is[p * 8]);
            float n = Float.intBitsToFloat(is[p * 8 + 1]);
            float o = Float.intBitsToFloat(is[p * 8 + 2]);
            f = Math.min(f, r);
            g = Math.min(g, n);
            h = Math.min(h, o);
            i = Math.max(i, r);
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
            p = DIRECTIONS.length;
            fs[Direction.WEST.get3DDataValue() + p] = 1.0F - f;
            fs[Direction.EAST.get3DDataValue() + p] = 1.0F - i;
            fs[Direction.DOWN.get3DDataValue() + p] = 1.0F - g;
            fs[Direction.UP.get3DDataValue() + p] = 1.0F - j;
            fs[Direction.NORTH.get3DDataValue() + p] = 1.0F - h;
            fs[Direction.SOUTH.get3DDataValue() + p] = 1.0F - k;
        }

        float q = 1.0E-4F;
        r = 0.9999F;
        switch (direction) {
            case DOWN:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, g == j && (g < 1.0E-4F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
                break;
            case UP:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, g == j && (j > 0.9999F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
                break;
            case NORTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, h == k && (h < 1.0E-4F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
                break;
            case SOUTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, h == k && (k > 0.9999F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
                break;
            case WEST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, f == i && (f < 1.0E-4F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
                break;
            case EAST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, f == i && (i > 0.9999F || isInteriorOccluded(blockAndTintGetter, blockState, blockPos)));
        }

    }

    private static boolean isInteriorOccluded(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos) {
        return blockState.canOcclude() && blockState.isCollisionShapeFullBlock(blockAndTintGetter, blockPos);
    }

    private void renderModelFaceFlat(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, int i, int j, boolean bl, PoseStack poseStack, VertexConsumer vertexConsumer, List<BakedQuad> list, BitSet bitSet) {
        Iterator var11 = list.iterator();

        while(var11.hasNext()) {
            BakedQuad bakedQuad = (BakedQuad)var11.next();
            if (bl) {
                this.calculateShape(blockAndTintGetter, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getDirection(), (float[])null, bitSet);
                BlockPos blockPos2 = bitSet.get(0) ? blockPos.relative(bakedQuad.getDirection()) : blockPos;
                i = LevelRenderer.getLightColor(blockAndTintGetter, blockState, blockPos2);
            }

            float f = blockAndTintGetter.getShade(bakedQuad.getDirection(), bakedQuad.isShade());
            this.putQuadData(blockAndTintGetter, blockState, blockPos, vertexConsumer, poseStack.last(), bakedQuad, f, f, f, f, i, i, i, i, j);
        }

    }

    public void renderModel(PoseStack.Pose pose, VertexConsumer vertexConsumer, @Nullable BlockState blockState, BakedModel bakedModel, float f, float g, float h, int i, int j) {
        RandomSource randomSource = RandomSource.create();
        long l = 42L;
        Direction[] var13 = DIRECTIONS;
        int var14 = var13.length;

        for(int var15 = 0; var15 < var14; ++var15) {
            Direction direction = var13[var15];
            randomSource.setSeed(42L);
            renderQuadList(pose, vertexConsumer, f, g, h, bakedModel.getQuads(blockState, direction, randomSource), i, j);
        }

        randomSource.setSeed(42L);
        renderQuadList(pose, vertexConsumer, f, g, h, bakedModel.getQuads(blockState, (Direction)null, randomSource), i, j);
    }

    private static void renderQuadList(PoseStack.Pose pose, VertexConsumer vertexConsumer, float f, float g, float h, List<BakedQuad> list, int i, int j) {
        BakedQuad bakedQuad;
        float n;
        float o;
        float p;
        for(Iterator var8 = list.iterator(); var8.hasNext(); vertexConsumer.putBulkData(pose, bakedQuad, n, o, p, i, j)) {
            bakedQuad = (BakedQuad)var8.next();
            if (bakedQuad.isTinted()) {
                n = Mth.clamp(f, 0.0F, 1.0F);
                o = Mth.clamp(g, 0.0F, 1.0F);
                p = Mth.clamp(h, 0.0F, 1.0F);
            } else {
                n = 1.0F;
                o = 1.0F;
                p = 1.0F;
            }
        }

    }

    public static void enableCaching() {
        ((Cache)CACHE.get()).enable();
    }

    public static void clearCache() {
        ((Cache)CACHE.get()).disable();
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionFace {
        final float[] brightness = new float[4];
        final int[] lightmap = new int[4];

        public AmbientOcclusionFace() {
        }

        public void calculate(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos, Direction direction, float[] fs, BitSet bitSet, boolean bl) {
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.relative(direction) : blockPos;
            AdjacencyInfo adjacencyInfo = ModelBlockRenderer.AdjacencyInfo.fromFacing(direction);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            Cache cache = (Cache)ModelBlockRenderer.CACHE.get();
            mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[0]);
            BlockState blockState2 = blockAndTintGetter.getBlockState(mutableBlockPos);
            int i = cache.getLightColor(blockState2, blockAndTintGetter, mutableBlockPos);
            float f = cache.getShadeBrightness(blockState2, blockAndTintGetter, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[1]);
            BlockState blockState3 = blockAndTintGetter.getBlockState(mutableBlockPos);
            int j = cache.getLightColor(blockState3, blockAndTintGetter, mutableBlockPos);
            float g = cache.getShadeBrightness(blockState3, blockAndTintGetter, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[2]);
            BlockState blockState4 = blockAndTintGetter.getBlockState(mutableBlockPos);
            int k = cache.getLightColor(blockState4, blockAndTintGetter, mutableBlockPos);
            float h = cache.getShadeBrightness(blockState4, blockAndTintGetter, mutableBlockPos);
            mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[3]);
            BlockState blockState5 = blockAndTintGetter.getBlockState(mutableBlockPos);
            int l = cache.getLightColor(blockState5, blockAndTintGetter, mutableBlockPos);
            float m = cache.getShadeBrightness(blockState5, blockAndTintGetter, mutableBlockPos);
            BlockState blockState6 = blockAndTintGetter.getBlockState(mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[0]).move(direction));
            boolean bl2 = !blockState6.isViewBlocking(blockAndTintGetter, mutableBlockPos) || blockState6.getLightBlock(blockAndTintGetter, mutableBlockPos) == 0;
            BlockState blockState7 = blockAndTintGetter.getBlockState(mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[1]).move(direction));
            boolean bl3 = !blockState7.isViewBlocking(blockAndTintGetter, mutableBlockPos) || blockState7.getLightBlock(blockAndTintGetter, mutableBlockPos) == 0;
            BlockState blockState8 = blockAndTintGetter.getBlockState(mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[2]).move(direction));
            boolean bl4 = !blockState8.isViewBlocking(blockAndTintGetter, mutableBlockPos) || blockState8.getLightBlock(blockAndTintGetter, mutableBlockPos) == 0;
            BlockState blockState9 = blockAndTintGetter.getBlockState(mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[3]).move(direction));
            boolean bl5 = !blockState9.isViewBlocking(blockAndTintGetter, mutableBlockPos) || blockState9.getLightBlock(blockAndTintGetter, mutableBlockPos) == 0;
            float p;
            int q;
            BlockState blockState13;
            if (!bl4 && !bl2) {
                p = f;
                q = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[0]).move(adjacencyInfo.corners[2]);
                blockState13 = blockAndTintGetter.getBlockState(mutableBlockPos);
                p = cache.getShadeBrightness(blockState13, blockAndTintGetter, mutableBlockPos);
                q = cache.getLightColor(blockState13, blockAndTintGetter, mutableBlockPos);
            }

            float t;
            int u;
            if (!bl5 && !bl2) {
                t = f;
                u = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[0]).move(adjacencyInfo.corners[3]);
                blockState13 = blockAndTintGetter.getBlockState(mutableBlockPos);
                t = cache.getShadeBrightness(blockState13, blockAndTintGetter, mutableBlockPos);
                u = cache.getLightColor(blockState13, blockAndTintGetter, mutableBlockPos);
            }

            float x;
            int y;
            if (!bl4 && !bl3) {
                x = f;
                y = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[1]).move(adjacencyInfo.corners[2]);
                blockState13 = blockAndTintGetter.getBlockState(mutableBlockPos);
                x = cache.getShadeBrightness(blockState13, blockAndTintGetter, mutableBlockPos);
                y = cache.getLightColor(blockState13, blockAndTintGetter, mutableBlockPos);
            }

            float bb;
            int cb;
            if (!bl5 && !bl3) {
                bb = f;
                cb = i;
            } else {
                mutableBlockPos.setWithOffset(blockPos2, (Direction)adjacencyInfo.corners[1]).move(adjacencyInfo.corners[3]);
                blockState13 = blockAndTintGetter.getBlockState(mutableBlockPos);
                bb = cache.getShadeBrightness(blockState13, blockAndTintGetter, mutableBlockPos);
                cb = cache.getLightColor(blockState13, blockAndTintGetter, mutableBlockPos);
            }

            int db = cache.getLightColor(blockState, blockAndTintGetter, blockPos);
            mutableBlockPos.setWithOffset(blockPos, (Direction)direction);
            BlockState blockState14 = blockAndTintGetter.getBlockState(mutableBlockPos);
            if (bitSet.get(0) || !blockState14.isSolidRender(blockAndTintGetter, mutableBlockPos)) {
                db = cache.getLightColor(blockState14, blockAndTintGetter, mutableBlockPos);
            }

            float eb = bitSet.get(0) ? cache.getShadeBrightness(blockAndTintGetter.getBlockState(blockPos2), blockAndTintGetter, blockPos2) : cache.getShadeBrightness(blockAndTintGetter.getBlockState(blockPos), blockAndTintGetter, blockPos);
            AmbientVertexRemap ambientVertexRemap = ModelBlockRenderer.AmbientVertexRemap.fromFacing(direction);
            float hc;
            float gb;
            float hb;
            float ib;
            if (bitSet.get(1) && adjacencyInfo.doNonCubicWeight) {
                hc = (m + f + t + eb) * 0.25F;
                gb = (h + f + p + eb) * 0.25F;
                hb = (h + g + x + eb) * 0.25F;
                ib = (m + g + bb + eb) * 0.25F;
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
                this.brightness[ambientVertexRemap.vert0] = hc * nb + gb * ob + hb * pb + ib * qb;
                this.brightness[ambientVertexRemap.vert1] = hc * rb + gb * sb + hb * tb + ib * ub;
                this.brightness[ambientVertexRemap.vert2] = hc * vb + gb * wb + hb * xb + ib * yb;
                this.brightness[ambientVertexRemap.vert3] = hc * zb + gb * ac + hb * bc + ib * cc;
                int dc = this.blend(l, i, u, db);
                int ec = this.blend(k, i, q, db);
                int fc = this.blend(k, j, y, db);
                int gc = this.blend(l, j, cb, db);
                this.lightmap[ambientVertexRemap.vert0] = this.blend(dc, ec, fc, gc, nb, ob, pb, qb);
                this.lightmap[ambientVertexRemap.vert1] = this.blend(dc, ec, fc, gc, rb, sb, tb, ub);
                this.lightmap[ambientVertexRemap.vert2] = this.blend(dc, ec, fc, gc, vb, wb, xb, yb);
                this.lightmap[ambientVertexRemap.vert3] = this.blend(dc, ec, fc, gc, zb, ac, bc, cc);
            } else {
                hc = (m + f + t + eb) * 0.25F;
                gb = (h + f + p + eb) * 0.25F;
                hb = (h + g + x + eb) * 0.25F;
                ib = (m + g + bb + eb) * 0.25F;
                this.lightmap[ambientVertexRemap.vert0] = this.blend(l, i, u, db);
                this.lightmap[ambientVertexRemap.vert1] = this.blend(k, i, q, db);
                this.lightmap[ambientVertexRemap.vert2] = this.blend(k, j, y, db);
                this.lightmap[ambientVertexRemap.vert3] = this.blend(l, j, cb, db);
                this.brightness[ambientVertexRemap.vert0] = hc;
                this.brightness[ambientVertexRemap.vert1] = gb;
                this.brightness[ambientVertexRemap.vert2] = hb;
                this.brightness[ambientVertexRemap.vert3] = ib;
            }

            hc = blockAndTintGetter.getShade(direction, bl);

            for(int ic = 0; ic < this.brightness.length; ++ic) {
                float[] var10000 = this.brightness;
                var10000[ic] *= hc;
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
            int n = (int)((float)(i >> 16 & 255) * f + (float)(j >> 16 & 255) * g + (float)(k >> 16 & 255) * h + (float)(l >> 16 & 255) * m) & 255;
            int o = (int)((float)(i & 255) * f + (float)(j & 255) * g + (float)(k & 255) * h + (float)(l & 255) * m) & 255;
            return n << 16 | o;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class Cache {
        private boolean enabled;
        private final Long2IntLinkedOpenHashMap colorCache = (Long2IntLinkedOpenHashMap)Util.make(() -> {
            Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap = new Long2IntLinkedOpenHashMap(100, 0.25F) {
                protected void rehash(int i) {
                }
            };
            long2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
            return long2IntLinkedOpenHashMap;
        });
        private final Long2FloatLinkedOpenHashMap brightnessCache = (Long2FloatLinkedOpenHashMap)Util.make(() -> {
            Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
                protected void rehash(int i) {
                }
            };
            long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return long2FloatLinkedOpenHashMap;
        });

        public void enable() {
            this.enabled = true;
        }

        public void disable() {
            this.enabled = false;
            this.colorCache.clear();
            this.brightnessCache.clear();
        }

        public int getLightColor(BlockState blockState, BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
            long l = blockPos.asLong();
            int j;
            if (this.enabled) {
                j = this.colorCache.get(l);
                if (j != Integer.MAX_VALUE) {
                    return j;
                }
            }

            j = LevelRenderer.getLightColor(blockAndTintGetter, blockState, blockPos);
            if (this.enabled) {
                if (this.colorCache.size() == 100) {
                    this.colorCache.removeFirstInt();
                }

                this.colorCache.put(l, j);
            }

            return j;
        }

        public float getShadeBrightness(BlockState blockState, BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
            long l = blockPos.asLong();
            float g;
            if (this.enabled) {
                g = this.brightnessCache.get(l);
                if (!Float.isNaN(g)) {
                    return g;
                }
            }

            g = blockState.getShadeBrightness(blockAndTintGetter, blockPos);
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
    protected static enum AdjacencyInfo {
        DOWN(new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH}, 0.5F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.SOUTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.SOUTH}),
        UP(new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH}, 1.0F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.SOUTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.SOUTH}),
        NORTH(new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST}, 0.8F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_WEST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_EAST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_EAST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_WEST}),
        SOUTH(new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP}, 0.8F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.WEST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_WEST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.WEST, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.WEST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.EAST}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_EAST, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.EAST, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.EAST}),
        WEST(new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH}, 0.6F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.SOUTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.SOUTH}),
        EAST(new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH}, 0.6F, true, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.SOUTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.FLIP_DOWN, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.DOWN, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.NORTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_NORTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.NORTH}, new SizeInfo[]{ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.SOUTH, ModelBlockRenderer.SizeInfo.FLIP_UP, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.FLIP_SOUTH, ModelBlockRenderer.SizeInfo.UP, ModelBlockRenderer.SizeInfo.SOUTH});

        final Direction[] corners;
        final boolean doNonCubicWeight;
        final SizeInfo[] vert0Weights;
        final SizeInfo[] vert1Weights;
        final SizeInfo[] vert2Weights;
        final SizeInfo[] vert3Weights;
        private static final AdjacencyInfo[] BY_FACING = (AdjacencyInfo[])Util.make(new AdjacencyInfo[6], (adjacencyInfos) -> {
            adjacencyInfos[Direction.DOWN.get3DDataValue()] = DOWN;
            adjacencyInfos[Direction.UP.get3DDataValue()] = UP;
            adjacencyInfos[Direction.NORTH.get3DDataValue()] = NORTH;
            adjacencyInfos[Direction.SOUTH.get3DDataValue()] = SOUTH;
            adjacencyInfos[Direction.WEST.get3DDataValue()] = WEST;
            adjacencyInfos[Direction.EAST.get3DDataValue()] = EAST;
        });

        private AdjacencyInfo(Direction[] directions, float f, boolean bl, SizeInfo[] sizeInfos, SizeInfo[] sizeInfos2, SizeInfo[] sizeInfos3, SizeInfo[] sizeInfos4) {
            this.corners = directions;
            this.doNonCubicWeight = bl;
            this.vert0Weights = sizeInfos;
            this.vert1Weights = sizeInfos2;
            this.vert2Weights = sizeInfos3;
            this.vert3Weights = sizeInfos4;
        }

        public static AdjacencyInfo fromFacing(Direction direction) {
            return BY_FACING[direction.get3DDataValue()];
        }
    }

    @Environment(EnvType.CLIENT)
    protected static enum SizeInfo {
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

        private SizeInfo(Direction direction, boolean bl) {
            this.shape = direction.get3DDataValue() + (bl ? ModelBlockRenderer.DIRECTIONS.length : 0);
        }
    }

    @Environment(EnvType.CLIENT)
    private static enum AmbientVertexRemap {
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
        private static final AmbientVertexRemap[] BY_FACING = (AmbientVertexRemap[])Util.make(new AmbientVertexRemap[6], (ambientVertexRemaps) -> {
            ambientVertexRemaps[Direction.DOWN.get3DDataValue()] = DOWN;
            ambientVertexRemaps[Direction.UP.get3DDataValue()] = UP;
            ambientVertexRemaps[Direction.NORTH.get3DDataValue()] = NORTH;
            ambientVertexRemaps[Direction.SOUTH.get3DDataValue()] = SOUTH;
            ambientVertexRemaps[Direction.WEST.get3DDataValue()] = WEST;
            ambientVertexRemaps[Direction.EAST.get3DDataValue()] = EAST;
        });

        private AmbientVertexRemap(int i, int j, int k, int l) {
            this.vert0 = i;
            this.vert1 = j;
            this.vert2 = k;
            this.vert3 = l;
        }

        public static AmbientVertexRemap fromFacing(Direction direction) {
            return BY_FACING[direction.get3DDataValue()];
        }
    }
}

