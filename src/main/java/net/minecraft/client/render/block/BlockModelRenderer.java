package net.minecraft.client.render.block;

import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.objects.Object2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.util.SystemUtil;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.ExtendedBlockView;

@Environment(EnvType.CLIENT)
public class BlockModelRenderer {
    private final BlockColors colorMap;
    private static final ThreadLocal<BlockModelRenderer.BrightnessCache> brightnessCache = ThreadLocal.withInitial(
        () -> new BlockModelRenderer.BrightnessCache()
    );

    public BlockModelRenderer(BlockColors blockColors) {
        this.colorMap = blockColors;
    }

    public boolean tesselate(
        ExtendedBlockView extendedBlockView,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = MinecraftClient.isAmbientOcclusionEnabled() && blockState.getLuminance() == 0 && bakedModel.useAmbientOcclusion();

        try {
            return bl2
                ? this.tesselateSmooth(extendedBlockView, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l)
                : this.tesselateFlat(extendedBlockView, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Tesselating block model");
            CrashReportSection crashReportSection = crashReport.addElement("Block model being tesselated");
            CrashReportSection.addBlockInfo(crashReportSection, blockPos, blockState);
            crashReportSection.add("Using AO", bl2);
            throw new CrashException(crashReport);
        }
    }

    public boolean tesselateSmooth(
        ExtendedBlockView extendedBlockView,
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
        BlockModelRenderer.AmbientOcclusionCalculator ambientOcclusionCalculator = new BlockModelRenderer.AmbientOcclusionCalculator();

        for (Direction direction : Direction.values()) {
            random.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty() && (!bl || Block.shouldDrawSide(blockState, extendedBlockView, blockPos, direction))) {
                this.tesselateQuadsSmooth(extendedBlockView, blockState, blockPos, bufferBuilder, list, fs, bitSet, ambientOcclusionCalculator);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.tesselateQuadsSmooth(extendedBlockView, blockState, blockPos, bufferBuilder, list2, fs, bitSet, ambientOcclusionCalculator);
            bl2 = true;
        }

        return bl2;
    }

    public boolean tesselateFlat(
        ExtendedBlockView extendedBlockView,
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
            if (!list.isEmpty() && (!bl || Block.shouldDrawSide(blockState, extendedBlockView, blockPos, direction))) {
                int i = blockState.getBlockBrightness(extendedBlockView, blockPos.offset(direction));
                this.tesselateQuadsFlat(extendedBlockView, blockState, blockPos, i, false, bufferBuilder, list, bitSet);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.tesselateQuadsFlat(extendedBlockView, blockState, blockPos, -1, true, bufferBuilder, list2, bitSet);
            bl2 = true;
        }

        return bl2;
    }

    private void tesselateQuadsSmooth(
        ExtendedBlockView extendedBlockView,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        float[] fs,
        BitSet bitSet,
        BlockModelRenderer.AmbientOcclusionCalculator ambientOcclusionCalculator
    ) {
        Vec3d vec3d = blockState.getOffsetPos(extendedBlockView, blockPos);
        double d = blockPos.getX() + vec3d.x;
        double e = blockPos.getY() + vec3d.y;
        double f = blockPos.getZ() + vec3d.z;
        int i = 0;

        for (int j = list.size(); i < j; i++) {
            BakedQuad bakedQuad = list.get(i);
            this.updateShape(extendedBlockView, blockState, blockPos, bakedQuad.getVertexData(), bakedQuad.getFace(), fs, bitSet);
            ambientOcclusionCalculator.apply(extendedBlockView, blockState, blockPos, bakedQuad.getFace(), fs, bitSet);
            bufferBuilder.putVertexData(bakedQuad.getVertexData());
            bufferBuilder.brightness(
                ambientOcclusionCalculator.brightness[0],
                ambientOcclusionCalculator.brightness[1],
                ambientOcclusionCalculator.brightness[2],
                ambientOcclusionCalculator.brightness[3]
            );
            if (bakedQuad.hasColor()) {
                int k = this.colorMap.getColorMultiplier(blockState, extendedBlockView, blockPos, bakedQuad.getColorIndex());
                float g = (k >> 16 & 0xFF) / 255.0F;
                float h = (k >> 8 & 0xFF) / 255.0F;
                float l = (k & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[0] * g,
                    ambientOcclusionCalculator.colorMultiplier[0] * h,
                    ambientOcclusionCalculator.colorMultiplier[0] * l,
                    4
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[1] * g,
                    ambientOcclusionCalculator.colorMultiplier[1] * h,
                    ambientOcclusionCalculator.colorMultiplier[1] * l,
                    3
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[2] * g,
                    ambientOcclusionCalculator.colorMultiplier[2] * h,
                    ambientOcclusionCalculator.colorMultiplier[2] * l,
                    2
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[3] * g,
                    ambientOcclusionCalculator.colorMultiplier[3] * h,
                    ambientOcclusionCalculator.colorMultiplier[3] * l,
                    1
                );
            } else {
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[0],
                    ambientOcclusionCalculator.colorMultiplier[0],
                    ambientOcclusionCalculator.colorMultiplier[0],
                    4
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[1],
                    ambientOcclusionCalculator.colorMultiplier[1],
                    ambientOcclusionCalculator.colorMultiplier[1],
                    3
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[2],
                    ambientOcclusionCalculator.colorMultiplier[2],
                    ambientOcclusionCalculator.colorMultiplier[2],
                    2
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionCalculator.colorMultiplier[3],
                    ambientOcclusionCalculator.colorMultiplier[3],
                    ambientOcclusionCalculator.colorMultiplier[3],
                    1
                );
            }

            bufferBuilder.postPosition(d, e, f);
        }
    }

    private void updateShape(
        ExtendedBlockView extendedBlockView, BlockState blockState, BlockPos blockPos, int[] is, Direction direction, @Nullable float[] fs, BitSet bitSet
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
            fs[Direction.field_11039.getId()] = f;
            fs[Direction.field_11034.getId()] = i;
            fs[Direction.field_11033.getId()] = g;
            fs[Direction.field_11036.getId()] = j;
            fs[Direction.field_11043.getId()] = h;
            fs[Direction.field_11035.getId()] = k;
            int p = Direction.values().length;
            fs[Direction.field_11039.getId() + p] = 1.0F - f;
            fs[Direction.field_11034.getId() + p] = 1.0F - i;
            fs[Direction.field_11033.getId() + p] = 1.0F - g;
            fs[Direction.field_11036.getId() + p] = 1.0F - j;
            fs[Direction.field_11043.getId() + p] = 1.0F - h;
            fs[Direction.field_11035.getId() + p] = 1.0F - k;
        }

        float q = 1.0E-4F;
        float r = 0.9999F;
        switch (direction) {
            case field_11033:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (g < 1.0E-4F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && g == j);
                break;
            case field_11036:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (j > 0.9999F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && g == j);
                break;
            case field_11043:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (h < 1.0E-4F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && h == k);
                break;
            case field_11035:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (k > 0.9999F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && h == k);
                break;
            case field_11039:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (f < 1.0E-4F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && f == i);
                break;
            case field_11034:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (i > 0.9999F || Block.isShapeFullCube(blockState.getCollisionShape(extendedBlockView, blockPos))) && f == i);
        }
    }

    private void tesselateQuadsFlat(
        ExtendedBlockView extendedBlockView,
        BlockState blockState,
        BlockPos blockPos,
        int i,
        boolean bl,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        BitSet bitSet
    ) {
        Vec3d vec3d = blockState.getOffsetPos(extendedBlockView, blockPos);
        double d = blockPos.getX() + vec3d.x;
        double e = blockPos.getY() + vec3d.y;
        double f = blockPos.getZ() + vec3d.z;
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            if (bl) {
                this.updateShape(extendedBlockView, blockState, blockPos, bakedQuad.getVertexData(), bakedQuad.getFace(), null, bitSet);
                BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(bakedQuad.getFace()) : blockPos;
                i = blockState.getBlockBrightness(extendedBlockView, blockPos2);
            }

            bufferBuilder.putVertexData(bakedQuad.getVertexData());
            bufferBuilder.brightness(i, i, i, i);
            if (bakedQuad.hasColor()) {
                int l = this.colorMap.getColorMultiplier(blockState, extendedBlockView, blockPos, bakedQuad.getColorIndex());
                float g = (l >> 16 & 0xFF) / 255.0F;
                float h = (l >> 8 & 0xFF) / 255.0F;
                float m = (l & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(g, h, m, 4);
                bufferBuilder.multiplyColor(g, h, m, 3);
                bufferBuilder.multiplyColor(g, h, m, 2);
                bufferBuilder.multiplyColor(g, h, m, 1);
            }

            bufferBuilder.postPosition(d, e, f);
        }
    }

    public void render(BakedModel bakedModel, float f, float g, float h, float i) {
        this.render(null, bakedModel, f, g, h, i);
    }

    public void render(@Nullable BlockState blockState, BakedModel bakedModel, float f, float g, float h, float i) {
        Random random = new Random();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            this.renderQuad(f, g, h, i, bakedModel.getQuads(blockState, direction, random));
        }

        random.setSeed(42L);
        this.renderQuad(f, g, h, i, bakedModel.getQuads(blockState, null, random));
    }

    public void render(BakedModel bakedModel, BlockState blockState, float f, boolean bl) {
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        int i = this.colorMap.getColorMultiplier(blockState, null, null, 0);
        float g = (i >> 16 & 0xFF) / 255.0F;
        float h = (i >> 8 & 0xFF) / 255.0F;
        float j = (i & 0xFF) / 255.0F;
        if (!bl) {
            GlStateManager.color4f(f, f, f, 1.0F);
        }

        this.render(blockState, bakedModel, f, g, h, j);
    }

    private void renderQuad(float f, float g, float h, float i, List<BakedQuad> list) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            bufferBuilder.begin(7, VertexFormats.POSITION_COLOR_UV_NORMAL);
            bufferBuilder.putVertexData(bakedQuad.getVertexData());
            if (bakedQuad.hasColor()) {
                bufferBuilder.setQuadColor(g * f, h * f, i * f);
            } else {
                bufferBuilder.setQuadColor(f, f, f);
            }

            Vec3i vec3i = bakedQuad.getFace().getVector();
            bufferBuilder.postNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            tessellator.draw();
        }
    }

    public static void enableBrightnessCache() {
        brightnessCache.get().enable();
    }

    public static void disableBrightnessCache() {
        brightnessCache.get().disable();
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionCalculator {
        private final float[] colorMultiplier = new float[4];
        private final int[] brightness = new int[4];

        public AmbientOcclusionCalculator() {
        }

        public void apply(ExtendedBlockView extendedBlockView, BlockState blockState, BlockPos blockPos, Direction direction, float[] fs, BitSet bitSet) {
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(direction) : blockPos;
            BlockModelRenderer.NeighborData neighborData = BlockModelRenderer.NeighborData.getData(direction);
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            BlockModelRenderer.BrightnessCache brightnessCache = BlockModelRenderer.brightnessCache.get();
            mutable.set(blockPos2).setOffset(neighborData.faces[0]);
            BlockState blockState2 = extendedBlockView.getBlockState(mutable);
            int i = brightnessCache.getInt(blockState2, extendedBlockView, mutable);
            float f = brightnessCache.getFloat(blockState2, extendedBlockView, mutable);
            mutable.set(blockPos2).setOffset(neighborData.faces[1]);
            BlockState blockState3 = extendedBlockView.getBlockState(mutable);
            int j = brightnessCache.getInt(blockState3, extendedBlockView, mutable);
            float g = brightnessCache.getFloat(blockState3, extendedBlockView, mutable);
            mutable.set(blockPos2).setOffset(neighborData.faces[2]);
            BlockState blockState4 = extendedBlockView.getBlockState(mutable);
            int k = brightnessCache.getInt(blockState4, extendedBlockView, mutable);
            float h = brightnessCache.getFloat(blockState4, extendedBlockView, mutable);
            mutable.set(blockPos2).setOffset(neighborData.faces[3]);
            BlockState blockState5 = extendedBlockView.getBlockState(mutable);
            int l = brightnessCache.getInt(blockState5, extendedBlockView, mutable);
            float m = brightnessCache.getFloat(blockState5, extendedBlockView, mutable);
            mutable.set(blockPos2).setOffset(neighborData.faces[0]).setOffset(direction);
            boolean bl = extendedBlockView.getBlockState(mutable).getLightSubtracted(extendedBlockView, mutable) == 0;
            mutable.set(blockPos2).setOffset(neighborData.faces[1]).setOffset(direction);
            boolean bl2 = extendedBlockView.getBlockState(mutable).getLightSubtracted(extendedBlockView, mutable) == 0;
            mutable.set(blockPos2).setOffset(neighborData.faces[2]).setOffset(direction);
            boolean bl3 = extendedBlockView.getBlockState(mutable).getLightSubtracted(extendedBlockView, mutable) == 0;
            mutable.set(blockPos2).setOffset(neighborData.faces[3]).setOffset(direction);
            boolean bl4 = extendedBlockView.getBlockState(mutable).getLightSubtracted(extendedBlockView, mutable) == 0;
            float p;
            int q;
            if (!bl3 && !bl) {
                p = f;
                q = i;
            } else {
                mutable.set(blockPos2).setOffset(neighborData.faces[0]).setOffset(neighborData.faces[2]);
                BlockState blockState6 = extendedBlockView.getBlockState(mutable);
                p = brightnessCache.getFloat(blockState6, extendedBlockView, mutable);
                q = brightnessCache.getInt(blockState6, extendedBlockView, mutable);
            }

            float t;
            int u;
            if (!bl4 && !bl) {
                t = f;
                u = i;
            } else {
                mutable.set(blockPos2).setOffset(neighborData.faces[0]).setOffset(neighborData.faces[3]);
                BlockState blockState7 = extendedBlockView.getBlockState(mutable);
                t = brightnessCache.getFloat(blockState7, extendedBlockView, mutable);
                u = brightnessCache.getInt(blockState7, extendedBlockView, mutable);
            }

            float x;
            int y;
            if (!bl3 && !bl2) {
                x = f;
                y = i;
            } else {
                mutable.set(blockPos2).setOffset(neighborData.faces[1]).setOffset(neighborData.faces[2]);
                BlockState blockState8 = extendedBlockView.getBlockState(mutable);
                x = brightnessCache.getFloat(blockState8, extendedBlockView, mutable);
                y = brightnessCache.getInt(blockState8, extendedBlockView, mutable);
            }

            float bb;
            int cb;
            if (!bl4 && !bl2) {
                bb = f;
                cb = i;
            } else {
                mutable.set(blockPos2).setOffset(neighborData.faces[1]).setOffset(neighborData.faces[3]);
                BlockState blockState9 = extendedBlockView.getBlockState(mutable);
                bb = brightnessCache.getFloat(blockState9, extendedBlockView, mutable);
                cb = brightnessCache.getInt(blockState9, extendedBlockView, mutable);
            }

            int db = brightnessCache.getInt(blockState, extendedBlockView, blockPos);
            mutable.set(blockPos).setOffset(direction);
            BlockState blockState10 = extendedBlockView.getBlockState(mutable);
            if (bitSet.get(0) || !blockState10.isFullOpaque(extendedBlockView, mutable)) {
                db = brightnessCache.getInt(blockState10, extendedBlockView, mutable);
            }

            float eb = bitSet.get(0)
                ? brightnessCache.getFloat(extendedBlockView.getBlockState(blockPos2), extendedBlockView, blockPos2)
                : brightnessCache.getFloat(extendedBlockView.getBlockState(blockPos), extendedBlockView, blockPos);
            BlockModelRenderer.Translation translation = BlockModelRenderer.Translation.getTranslations(direction);
            if (bitSet.get(1) && neighborData.nonCubicWeight) {
                float jb = (m + f + t + eb) * 0.25F;
                float kb = (h + f + p + eb) * 0.25F;
                float lb = (h + g + x + eb) * 0.25F;
                float mb = (m + g + bb + eb) * 0.25F;
                float nb = fs[neighborData.field_4192[0].shape] * fs[neighborData.field_4192[1].shape];
                float ob = fs[neighborData.field_4192[2].shape] * fs[neighborData.field_4192[3].shape];
                float pb = fs[neighborData.field_4192[4].shape] * fs[neighborData.field_4192[5].shape];
                float qb = fs[neighborData.field_4192[6].shape] * fs[neighborData.field_4192[7].shape];
                float rb = fs[neighborData.field_4185[0].shape] * fs[neighborData.field_4185[1].shape];
                float sb = fs[neighborData.field_4185[2].shape] * fs[neighborData.field_4185[3].shape];
                float tb = fs[neighborData.field_4185[4].shape] * fs[neighborData.field_4185[5].shape];
                float ub = fs[neighborData.field_4185[6].shape] * fs[neighborData.field_4185[7].shape];
                float vb = fs[neighborData.field_4180[0].shape] * fs[neighborData.field_4180[1].shape];
                float wb = fs[neighborData.field_4180[2].shape] * fs[neighborData.field_4180[3].shape];
                float xb = fs[neighborData.field_4180[4].shape] * fs[neighborData.field_4180[5].shape];
                float yb = fs[neighborData.field_4180[6].shape] * fs[neighborData.field_4180[7].shape];
                float zb = fs[neighborData.field_4188[0].shape] * fs[neighborData.field_4188[1].shape];
                float ac = fs[neighborData.field_4188[2].shape] * fs[neighborData.field_4188[3].shape];
                float bc = fs[neighborData.field_4188[4].shape] * fs[neighborData.field_4188[5].shape];
                float cc = fs[neighborData.field_4188[6].shape] * fs[neighborData.field_4188[7].shape];
                this.colorMultiplier[translation.firstCorner] = jb * nb + kb * ob + lb * pb + mb * qb;
                this.colorMultiplier[translation.secondCorner] = jb * rb + kb * sb + lb * tb + mb * ub;
                this.colorMultiplier[translation.thirdCorner] = jb * vb + kb * wb + lb * xb + mb * yb;
                this.colorMultiplier[translation.fourthCorner] = jb * zb + kb * ac + lb * bc + mb * cc;
                int dc = this.getAmbientOcclusionBrightness(l, i, u, db);
                int ec = this.getAmbientOcclusionBrightness(k, i, q, db);
                int fc = this.getAmbientOcclusionBrightness(k, j, y, db);
                int gc = this.getAmbientOcclusionBrightness(l, j, cb, db);
                this.brightness[translation.firstCorner] = this.getBrightness(dc, ec, fc, gc, nb, ob, pb, qb);
                this.brightness[translation.secondCorner] = this.getBrightness(dc, ec, fc, gc, rb, sb, tb, ub);
                this.brightness[translation.thirdCorner] = this.getBrightness(dc, ec, fc, gc, vb, wb, xb, yb);
                this.brightness[translation.fourthCorner] = this.getBrightness(dc, ec, fc, gc, zb, ac, bc, cc);
            } else {
                float fb = (m + f + t + eb) * 0.25F;
                float gb = (h + f + p + eb) * 0.25F;
                float hb = (h + g + x + eb) * 0.25F;
                float ib = (m + g + bb + eb) * 0.25F;
                this.brightness[translation.firstCorner] = this.getAmbientOcclusionBrightness(l, i, u, db);
                this.brightness[translation.secondCorner] = this.getAmbientOcclusionBrightness(k, i, q, db);
                this.brightness[translation.thirdCorner] = this.getAmbientOcclusionBrightness(k, j, y, db);
                this.brightness[translation.fourthCorner] = this.getAmbientOcclusionBrightness(l, j, cb, db);
                this.colorMultiplier[translation.firstCorner] = fb;
                this.colorMultiplier[translation.secondCorner] = gb;
                this.colorMultiplier[translation.thirdCorner] = hb;
                this.colorMultiplier[translation.fourthCorner] = ib;
            }
        }

        private int getAmbientOcclusionBrightness(int i, int j, int k, int l) {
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

        private int getBrightness(int i, int j, int k, int l, float f, float g, float h, float m) {
            int n = (int)((i >> 16 & 0xFF) * f + (j >> 16 & 0xFF) * g + (k >> 16 & 0xFF) * h + (l >> 16 & 0xFF) * m) & 0xFF;
            int o = (int)((i & 0xFF) * f + (j & 0xFF) * g + (k & 0xFF) * h + (l & 0xFF) * m) & 0xFF;
            return n << 16 | o;
        }
    }

    @Environment(EnvType.CLIENT)
    static class BrightnessCache {
        private boolean enabled;
        private final Object2IntLinkedOpenHashMap<BlockPos> intCache = SystemUtil.get(() -> {
            Object2IntLinkedOpenHashMap<BlockPos> object2IntLinkedOpenHashMap = new Object2IntLinkedOpenHashMap<BlockPos>(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            object2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
            return object2IntLinkedOpenHashMap;
        });
        private final Object2FloatLinkedOpenHashMap<BlockPos> floatCache = SystemUtil.get(() -> {
            Object2FloatLinkedOpenHashMap<BlockPos> object2FloatLinkedOpenHashMap = new Object2FloatLinkedOpenHashMap<BlockPos>(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            object2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return object2FloatLinkedOpenHashMap;
        });

        private BrightnessCache() {
        }

        public void enable() {
            this.enabled = true;
        }

        public void disable() {
            this.enabled = false;
            this.intCache.clear();
            this.floatCache.clear();
        }

        public int getInt(BlockState blockState, ExtendedBlockView extendedBlockView, BlockPos blockPos) {
            if (this.enabled) {
                int i = this.intCache.getInt(blockPos);
                if (i != Integer.MAX_VALUE) {
                    return i;
                }
            }

            int j = blockState.getBlockBrightness(extendedBlockView, blockPos);
            if (this.enabled) {
                if (this.intCache.size() == 100) {
                    this.intCache.removeFirstInt();
                }

                this.intCache.put(blockPos.toImmutable(), j);
            }

            return j;
        }

        public float getFloat(BlockState blockState, ExtendedBlockView extendedBlockView, BlockPos blockPos) {
            if (this.enabled) {
                float f = this.floatCache.getFloat(blockPos);
                if (!Float.isNaN(f)) {
                    return f;
                }
            }

            float g = blockState.getAmbientOcclusionLightLevel(extendedBlockView, blockPos);
            if (this.enabled) {
                if (this.floatCache.size() == 100) {
                    this.floatCache.removeFirstFloat();
                }

                this.floatCache.put(blockPos.toImmutable(), g);
            }

            return g;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum NeighborData {
        field_4181(
            new Direction[]{Direction.field_11039, Direction.field_11034, Direction.field_11043, Direction.field_11035},
            0.5F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4213
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4213
            }
        ),
        field_4182(
            new Direction[]{Direction.field_11034, Direction.field_11039, Direction.field_11043, Direction.field_11035},
            1.0F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4213
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4213
            }
        ),
        field_4183(
            new Direction[]{Direction.field_11036, Direction.field_11033, Direction.field_11034, Direction.field_11039},
            0.8F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4216
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4214
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4214
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4216
            }
        ),
        field_4184(
            new Direction[]{Direction.field_11039, Direction.field_11034, Direction.field_11033, Direction.field_11036},
            0.8F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4215
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4216,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4215,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4215
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4219
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4214,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4219,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4219
            }
        ),
        field_4187(
            new Direction[]{Direction.field_11036, Direction.field_11033, Direction.field_11043, Direction.field_11035},
            0.6F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4213
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4213
            }
        ),
        field_4186(
            new Direction[]{Direction.field_11033, Direction.field_11036, Direction.field_11043, Direction.field_11035},
            0.6F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4213
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4220,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4210,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4211,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4218,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4211
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4213,
                BlockModelRenderer.NeighborOrientation.field_4217,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4221,
                BlockModelRenderer.NeighborOrientation.field_4212,
                BlockModelRenderer.NeighborOrientation.field_4213
            }
        );

        private final Direction[] faces;
        private final boolean nonCubicWeight;
        private final BlockModelRenderer.NeighborOrientation[] field_4192;
        private final BlockModelRenderer.NeighborOrientation[] field_4185;
        private final BlockModelRenderer.NeighborOrientation[] field_4180;
        private final BlockModelRenderer.NeighborOrientation[] field_4188;
        private static final BlockModelRenderer.NeighborData[] field_4190 = SystemUtil.consume(new BlockModelRenderer.NeighborData[6], neighborDatas -> {
            neighborDatas[Direction.field_11033.getId()] = field_4181;
            neighborDatas[Direction.field_11036.getId()] = field_4182;
            neighborDatas[Direction.field_11043.getId()] = field_4183;
            neighborDatas[Direction.field_11035.getId()] = field_4184;
            neighborDatas[Direction.field_11039.getId()] = field_4187;
            neighborDatas[Direction.field_11034.getId()] = field_4186;
        });

        NeighborData(
            Direction[] directions,
            float f,
            boolean bl,
            BlockModelRenderer.NeighborOrientation[] neighborOrientations,
            BlockModelRenderer.NeighborOrientation[] neighborOrientations2,
            BlockModelRenderer.NeighborOrientation[] neighborOrientations3,
            BlockModelRenderer.NeighborOrientation[] neighborOrientations4
        ) {
            this.faces = directions;
            this.nonCubicWeight = bl;
            this.field_4192 = neighborOrientations;
            this.field_4185 = neighborOrientations2;
            this.field_4180 = neighborOrientations3;
            this.field_4188 = neighborOrientations4;
        }

        public static BlockModelRenderer.NeighborData getData(Direction direction) {
            return field_4190[direction.getId()];
        }
    }

    @Environment(EnvType.CLIENT)
    public enum NeighborOrientation {
        field_4210(Direction.field_11033, false),
        field_4212(Direction.field_11036, false),
        field_4211(Direction.field_11043, false),
        field_4213(Direction.field_11035, false),
        field_4215(Direction.field_11039, false),
        field_4219(Direction.field_11034, false),
        field_4220(Direction.field_11033, true),
        field_4217(Direction.field_11036, true),
        field_4218(Direction.field_11043, true),
        field_4221(Direction.field_11035, true),
        field_4216(Direction.field_11039, true),
        field_4214(Direction.field_11034, true);

        private final int shape;

        NeighborOrientation(Direction direction, boolean bl) {
            this.shape = direction.getId() + (bl ? Direction.values().length : 0);
        }
    }

    @Environment(EnvType.CLIENT)
    enum Translation {
        field_4199(0, 1, 2, 3),
        field_4200(2, 3, 0, 1),
        field_4204(3, 0, 1, 2),
        field_4205(0, 1, 2, 3),
        field_4206(3, 0, 1, 2),
        field_4207(1, 2, 3, 0);

        private final int firstCorner;
        private final int secondCorner;
        private final int thirdCorner;
        private final int fourthCorner;
        private static final BlockModelRenderer.Translation[] VALUES = SystemUtil.consume(new BlockModelRenderer.Translation[6], translations -> {
            translations[Direction.field_11033.getId()] = field_4199;
            translations[Direction.field_11036.getId()] = field_4200;
            translations[Direction.field_11043.getId()] = field_4204;
            translations[Direction.field_11035.getId()] = field_4205;
            translations[Direction.field_11039.getId()] = field_4206;
            translations[Direction.field_11034.getId()] = field_4207;
        });

        Translation(int i, int j, int k, int l) {
            this.firstCorner = i;
            this.secondCorner = j;
            this.thirdCorner = k;
            this.fourthCorner = l;
        }

        public static BlockModelRenderer.Translation getTranslations(Direction direction) {
            return VALUES[direction.getId()];
        }
    }
}

