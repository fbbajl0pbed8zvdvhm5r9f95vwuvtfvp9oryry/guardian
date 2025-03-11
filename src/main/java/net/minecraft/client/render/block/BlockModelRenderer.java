package net.minecraft.client.render.block;

import it.unimi.dsi.fastutil.longs.Long2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntLinkedOpenHashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_778$class_10931;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

@Environment(EnvType.CLIENT)
public class BlockModelRenderer {
    private static final Direction[] DIRECTIONS = Direction.values();
    private final BlockColors colors;
    private static final int BRIGHTNESS_CACHE_MAX_SIZE = 100;
    static final ThreadLocal<BlockModelRenderer.BrightnessCache> BRIGHTNESS_CACHE = ThreadLocal.withInitial(BlockModelRenderer.BrightnessCache::new);

    public BlockModelRenderer(BlockColors colors) {
        this.colors = colors;
    }

    public void render(
        BlockRenderView world,
        List<BlockModelPart> parts,
        BlockState state,
        BlockPos pos,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        boolean cull,
        int overlay
    ) {
        if (!parts.isEmpty()) {
            boolean bl = MinecraftClient.isAmbientOcclusionEnabled() && state.getLuminance() == 0 && parts.getFirst().useAmbientOcclusion();
            matrices.translate(state.getModelOffset(pos));

            try {
                if (bl) {
                    this.renderSmooth(world, parts, state, pos, matrices, vertexConsumer, cull, overlay);
                } else {
                    this.renderFlat(world, parts, state, pos, matrices, vertexConsumer, cull, overlay);
                }
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Tesselating block model");
                CrashReportSection crashReportSection = crashReport.addElement("Block model being tesselated");
                CrashReportSection.addBlockInfo(crashReportSection, world, pos, state);
                crashReportSection.add("Using AO", bl);
                throw new CrashException(crashReport);
            }
        }
    }

    private static boolean method_68826(BlockRenderView blockRenderView, BlockState blockState, boolean bl, Direction direction, BlockPos blockPos) {
        if (!bl) {
            return true;
        }

        BlockState blockState2 = blockRenderView.getBlockState(blockPos);
        return Block.shouldDrawSide(blockState, blockState2, direction);
    }

    public void renderSmooth(
        BlockRenderView world,
        List<BlockModelPart> parts,
        BlockState state,
        BlockPos pos,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        boolean cull,
        int overlay
    ) {
        BlockModelRenderer.AmbientOcclusionCalculator ambientOcclusionCalculator = new BlockModelRenderer.AmbientOcclusionCalculator();
        int i = 0;
        int j = 0;

        for (BlockModelPart blockModelPart : parts) {
            for (Direction direction : DIRECTIONS) {
                int k = 1 << direction.ordinal();
                boolean bl = (i & k) == 1;
                boolean bl2 = (j & k) == 1;
                if (!bl || bl2) {
                    List<BakedQuad> list = blockModelPart.getQuads(direction);
                    if (!list.isEmpty()) {
                        if (!bl) {
                            bl2 = method_68826(world, state, cull, direction, ambientOcclusionCalculator.field_58159.set(pos, direction));
                            i |= k;
                            if (bl2) {
                                j |= k;
                            }
                        }

                        if (bl2) {
                            this.renderQuadsSmooth(world, state, pos, matrices, vertexConsumer, list, ambientOcclusionCalculator, overlay);
                        }
                    }
                }
            }

            List<BakedQuad> list2 = blockModelPart.getQuads(null);
            if (!list2.isEmpty()) {
                this.renderQuadsSmooth(world, state, pos, matrices, vertexConsumer, list2, ambientOcclusionCalculator, overlay);
            }
        }
    }

    public void renderFlat(
        BlockRenderView world,
        List<BlockModelPart> parts,
        BlockState state,
        BlockPos pos,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        boolean cull,
        int overlay
    ) {
        class_778$class_10931 lvt9 = new class_778$class_10931();
        int i = 0;
        int j = 0;

        for (BlockModelPart blockModelPart : parts) {
            for (Direction direction : DIRECTIONS) {
                int k = 1 << direction.ordinal();
                boolean bl = (i & k) == 1;
                boolean bl2 = (j & k) == 1;
                if (!bl || bl2) {
                    List<BakedQuad> list = blockModelPart.getQuads(direction);
                    if (!list.isEmpty()) {
                        BlockPos blockPos = lvt9.field_58159.set(pos, direction);
                        if (!bl) {
                            bl2 = method_68826(world, state, cull, direction, blockPos);
                            i |= k;
                            if (bl2) {
                                j |= k;
                            }
                        }

                        if (bl2) {
                            int l = lvt9.field_58166.getInt(state, world, blockPos);
                            this.renderQuadsFlat(world, state, pos, l, overlay, false, matrices, vertexConsumer, list, lvt9);
                        }
                    }
                }
            }

            List<BakedQuad> list2 = blockModelPart.getQuads(null);
            if (!list2.isEmpty()) {
                this.renderQuadsFlat(world, state, pos, -1, overlay, true, matrices, vertexConsumer, list2, lvt9);
            }
        }
    }

    private void renderQuadsSmooth(
        BlockRenderView world,
        BlockState state,
        BlockPos pos,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        List<BakedQuad> quads,
        BlockModelRenderer.AmbientOcclusionCalculator ambientOcclusionCalculator,
        int i
    ) {
        for (BakedQuad bakedQuad : quads) {
            getQuadDimensions(world, state, pos, bakedQuad.vertexData(), bakedQuad.face(), ambientOcclusionCalculator);
            ambientOcclusionCalculator.apply(world, state, pos, bakedQuad.face(), bakedQuad.shade());
            this.renderQuad(world, state, pos, vertexConsumer, matrices.peek(), bakedQuad, ambientOcclusionCalculator, i);
        }
    }

    private void renderQuad(
        BlockRenderView world,
        BlockState state,
        BlockPos pos,
        VertexConsumer vertexConsumer,
        MatrixStack.Entry matrixEntry,
        BakedQuad quad,
        class_778$class_10931 lvt7,
        int i
    ) {
        int j = quad.tintIndex();
        float f;
        float g;
        float h;
        if (j != -1) {
            int k;
            if (lvt7.field_58164 == j) {
                k = lvt7.field_58165;
            } else {
                k = this.colors.getColor(state, world, pos, j);
                lvt7.field_58164 = j;
                lvt7.field_58165 = k;
            }

            f = ColorHelper.getRedFloat(k);
            g = ColorHelper.getGreenFloat(k);
            h = ColorHelper.getBlueFloat(k);
        } else {
            f = 1.0F;
            g = 1.0F;
            h = 1.0F;
        }

        vertexConsumer.quad(matrixEntry, quad, lvt7.field_58162, f, g, h, 1.0F, lvt7.field_58163, i, true);
    }

    private static void getQuadDimensions(
        BlockRenderView blockRenderView, BlockState blockState, BlockPos blockPos, int[] is, Direction direction, class_778$class_10931 lvt5
    ) {
        float f = 32.0F;
        float g = 32.0F;
        float h = 32.0F;
        float i = -32.0F;
        float j = -32.0F;
        float k = -32.0F;

        for (int l = 0; l < 4; l++) {
            float m = Float.intBitsToFloat(is[l * 8]);
            float n = Float.intBitsToFloat(is[l * 8 + 1]);
            float o = Float.intBitsToFloat(is[l * 8 + 2]);
            f = Math.min(f, m);
            g = Math.min(g, n);
            h = Math.min(h, o);
            i = Math.max(i, m);
            j = Math.max(j, n);
            k = Math.max(k, o);
        }

        if (lvt5 instanceof BlockModelRenderer.AmbientOcclusionCalculator ambientOcclusionCalculator) {
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.WEST.field_58168] = f;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.EAST.field_58168] = i;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.DOWN.field_58168] = g;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.UP.field_58168] = j;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.NORTH.field_58168] = h;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.SOUTH.field_58168] = k;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_WEST.field_58168] = 1.0F - f;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_EAST.field_58168] = 1.0F - i;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_DOWN.field_58168] = 1.0F - g;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_UP.field_58168] = 1.0F - j;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_NORTH.field_58168] = 1.0F - h;
            ambientOcclusionCalculator.field_58158[BlockModelRenderer.NeighborOrientation.FLIP_SOUTH.field_58168] = 1.0F - k;
        }

        float p = 1.0E-4F;
        float q = 0.9999F;

        lvt5.field_58161 = switch (direction) {
            case DOWN, UP -> f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F;
            case NORTH, SOUTH -> f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F;
            case WEST, EAST -> g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F;
        };

        lvt5.field_58160 = switch (direction) {
            case DOWN -> g == j && (g < 1.0E-4F || blockState.isFullCube(blockRenderView, blockPos));
            case UP -> g == j && (j > 0.9999F || blockState.isFullCube(blockRenderView, blockPos));
            case NORTH -> h == k && (h < 1.0E-4F || blockState.isFullCube(blockRenderView, blockPos));
            case SOUTH -> h == k && (k > 0.9999F || blockState.isFullCube(blockRenderView, blockPos));
            case WEST -> f == i && (f < 1.0E-4F || blockState.isFullCube(blockRenderView, blockPos));
            case EAST -> f == i && (i > 0.9999F || blockState.isFullCube(blockRenderView, blockPos));
        };
    }

    private void renderQuadsFlat(
        BlockRenderView blockRenderView,
        BlockState state,
        BlockPos blockPos,
        int light,
        int overlay,
        boolean useWorldLight,
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        List<BakedQuad> quads,
        class_778$class_10931 lvt10
    ) {
        for (BakedQuad bakedQuad : quads) {
            if (useWorldLight) {
                getQuadDimensions(blockRenderView, state, blockPos, bakedQuad.vertexData(), bakedQuad.face(), lvt10);
                BlockPos blockPos2 = lvt10.field_58160 ? lvt10.field_58159.set(blockPos, bakedQuad.face()) : blockPos;
                light = lvt10.field_58166.getInt(state, blockRenderView, blockPos2);
            }

            float f = blockRenderView.getBrightness(bakedQuad.face(), bakedQuad.shade());
            lvt10.field_58162[0] = f;
            lvt10.field_58162[1] = f;
            lvt10.field_58162[2] = f;
            lvt10.field_58162[3] = f;
            lvt10.field_58163[0] = light;
            lvt10.field_58163[1] = light;
            lvt10.field_58163[2] = light;
            lvt10.field_58163[3] = light;
            this.renderQuad(blockRenderView, state, blockPos, vertexConsumer, matrices.peek(), bakedQuad, lvt10, overlay);
        }
    }

    public static void render(MatrixStack.Entry entry, VertexConsumer vertexConsumer, BlockStateModel blockStateModel, float f, float g, float h, int i, int j) {
        for (BlockModelPart blockModelPart : blockStateModel.getParts(Random.create(42L))) {
            for (Direction direction : DIRECTIONS) {
                renderQuads(entry, vertexConsumer, f, g, h, blockModelPart.getQuads(direction), i, j);
            }

            renderQuads(entry, vertexConsumer, f, g, h, blockModelPart.getQuads(null), i, j);
        }
    }

    private static void renderQuads(
        MatrixStack.Entry entry, VertexConsumer vertexConsumer, float red, float green, float blue, List<BakedQuad> quads, int light, int overlay
    ) {
        for (BakedQuad bakedQuad : quads) {
            float f;
            float g;
            float h;
            if (bakedQuad.hasTint()) {
                f = MathHelper.clamp(red, 0.0F, 1.0F);
                g = MathHelper.clamp(green, 0.0F, 1.0F);
                h = MathHelper.clamp(blue, 0.0F, 1.0F);
            } else {
                f = 1.0F;
                g = 1.0F;
                h = 1.0F;
            }

            vertexConsumer.quad(entry, bakedQuad, f, g, h, 1.0F, light, overlay);
        }
    }

    public static void enableBrightnessCache() {
        BRIGHTNESS_CACHE.get().enable();
    }

    public static void disableBrightnessCache() {
        BRIGHTNESS_CACHE.get().disable();
    }

    @Environment(EnvType.CLIENT)
    static class AmbientOcclusionCalculator extends class_778$class_10931 {
        final float[] field_58158 = new float[BlockModelRenderer.NeighborOrientation.field_58167];

        public AmbientOcclusionCalculator() {
        }

        public void apply(BlockRenderView world, BlockState state, BlockPos pos, Direction direction, boolean bl) {
            BlockPos blockPos = this.field_58160 ? pos.offset(direction) : pos;
            BlockModelRenderer.NeighborData neighborData = BlockModelRenderer.NeighborData.getData(direction);
            BlockPos.Mutable mutable = this.field_58159;
            mutable.set(blockPos, neighborData.faces[0]);
            BlockState blockState = world.getBlockState(mutable);
            int i = this.field_58166.getInt(blockState, world, mutable);
            float f = this.field_58166.getFloat(blockState, world, mutable);
            mutable.set(blockPos, neighborData.faces[1]);
            BlockState blockState2 = world.getBlockState(mutable);
            int j = this.field_58166.getInt(blockState2, world, mutable);
            float g = this.field_58166.getFloat(blockState2, world, mutable);
            mutable.set(blockPos, neighborData.faces[2]);
            BlockState blockState3 = world.getBlockState(mutable);
            int k = this.field_58166.getInt(blockState3, world, mutable);
            float h = this.field_58166.getFloat(blockState3, world, mutable);
            mutable.set(blockPos, neighborData.faces[3]);
            BlockState blockState4 = world.getBlockState(mutable);
            int l = this.field_58166.getInt(blockState4, world, mutable);
            float m = this.field_58166.getFloat(blockState4, world, mutable);
            BlockState blockState5 = world.getBlockState(mutable.set(blockPos, neighborData.faces[0]).move(direction));
            boolean bl2 = !blockState5.shouldBlockVision(world, mutable) || blockState5.getOpacity() == 0;
            BlockState blockState6 = world.getBlockState(mutable.set(blockPos, neighborData.faces[1]).move(direction));
            boolean bl3 = !blockState6.shouldBlockVision(world, mutable) || blockState6.getOpacity() == 0;
            BlockState blockState7 = world.getBlockState(mutable.set(blockPos, neighborData.faces[2]).move(direction));
            boolean bl4 = !blockState7.shouldBlockVision(world, mutable) || blockState7.getOpacity() == 0;
            BlockState blockState8 = world.getBlockState(mutable.set(blockPos, neighborData.faces[3]).move(direction));
            boolean bl5 = !blockState8.shouldBlockVision(world, mutable) || blockState8.getOpacity() == 0;
            float p;
            int q;
            if (!bl4 && !bl2) {
                p = f;
                q = i;
            } else {
                mutable.set(blockPos, neighborData.faces[0]).move(neighborData.faces[2]);
                BlockState blockState9 = world.getBlockState(mutable);
                p = this.field_58166.getFloat(blockState9, world, mutable);
                q = this.field_58166.getInt(blockState9, world, mutable);
            }

            float t;
            int u;
            if (!bl5 && !bl2) {
                t = f;
                u = i;
            } else {
                mutable.set(blockPos, neighborData.faces[0]).move(neighborData.faces[3]);
                BlockState blockState10 = world.getBlockState(mutable);
                t = this.field_58166.getFloat(blockState10, world, mutable);
                u = this.field_58166.getInt(blockState10, world, mutable);
            }

            float x;
            int y;
            if (!bl4 && !bl3) {
                x = f;
                y = i;
            } else {
                mutable.set(blockPos, neighborData.faces[1]).move(neighborData.faces[2]);
                BlockState blockState11 = world.getBlockState(mutable);
                x = this.field_58166.getFloat(blockState11, world, mutable);
                y = this.field_58166.getInt(blockState11, world, mutable);
            }

            float bb;
            int cb;
            if (!bl5 && !bl3) {
                bb = f;
                cb = i;
            } else {
                mutable.set(blockPos, neighborData.faces[1]).move(neighborData.faces[3]);
                BlockState blockState12 = world.getBlockState(mutable);
                bb = this.field_58166.getFloat(blockState12, world, mutable);
                cb = this.field_58166.getInt(blockState12, world, mutable);
            }

            int db = this.field_58166.getInt(state, world, pos);
            mutable.set(pos, direction);
            BlockState blockState13 = world.getBlockState(mutable);
            if (this.field_58160 || !blockState13.isOpaqueFullCube()) {
                db = this.field_58166.getInt(blockState13, world, mutable);
            }

            float eb = this.field_58160
                ? this.field_58166.getFloat(world.getBlockState(blockPos), world, blockPos)
                : this.field_58166.getFloat(world.getBlockState(pos), world, pos);
            BlockModelRenderer.Translation translation = BlockModelRenderer.Translation.getTranslations(direction);
            if (this.field_58161 && neighborData.nonCubicWeight) {
                float jb = (m + f + t + eb) * 0.25F;
                float kb = (h + f + p + eb) * 0.25F;
                float lb = (h + g + x + eb) * 0.25F;
                float mb = (m + g + bb + eb) * 0.25F;
                float nb = this.field_58158[neighborData.field_4192[0].field_58168] * this.field_58158[neighborData.field_4192[1].field_58168];
                float ob = this.field_58158[neighborData.field_4192[2].field_58168] * this.field_58158[neighborData.field_4192[3].field_58168];
                float pb = this.field_58158[neighborData.field_4192[4].field_58168] * this.field_58158[neighborData.field_4192[5].field_58168];
                float qb = this.field_58158[neighborData.field_4192[6].field_58168] * this.field_58158[neighborData.field_4192[7].field_58168];
                float rb = this.field_58158[neighborData.field_4185[0].field_58168] * this.field_58158[neighborData.field_4185[1].field_58168];
                float sb = this.field_58158[neighborData.field_4185[2].field_58168] * this.field_58158[neighborData.field_4185[3].field_58168];
                float tb = this.field_58158[neighborData.field_4185[4].field_58168] * this.field_58158[neighborData.field_4185[5].field_58168];
                float ub = this.field_58158[neighborData.field_4185[6].field_58168] * this.field_58158[neighborData.field_4185[7].field_58168];
                float vb = this.field_58158[neighborData.field_4180[0].field_58168] * this.field_58158[neighborData.field_4180[1].field_58168];
                float wb = this.field_58158[neighborData.field_4180[2].field_58168] * this.field_58158[neighborData.field_4180[3].field_58168];
                float xb = this.field_58158[neighborData.field_4180[4].field_58168] * this.field_58158[neighborData.field_4180[5].field_58168];
                float yb = this.field_58158[neighborData.field_4180[6].field_58168] * this.field_58158[neighborData.field_4180[7].field_58168];
                float zb = this.field_58158[neighborData.field_4188[0].field_58168] * this.field_58158[neighborData.field_4188[1].field_58168];
                float ac = this.field_58158[neighborData.field_4188[2].field_58168] * this.field_58158[neighborData.field_4188[3].field_58168];
                float bc = this.field_58158[neighborData.field_4188[4].field_58168] * this.field_58158[neighborData.field_4188[5].field_58168];
                float cc = this.field_58158[neighborData.field_4188[6].field_58168] * this.field_58158[neighborData.field_4188[7].field_58168];
                this.field_58162[translation.firstCorner] = Math.clamp(jb * nb + kb * ob + lb * pb + mb * qb, 0.0F, 1.0F);
                this.field_58162[translation.secondCorner] = Math.clamp(jb * rb + kb * sb + lb * tb + mb * ub, 0.0F, 1.0F);
                this.field_58162[translation.thirdCorner] = Math.clamp(jb * vb + kb * wb + lb * xb + mb * yb, 0.0F, 1.0F);
                this.field_58162[translation.fourthCorner] = Math.clamp(jb * zb + kb * ac + lb * bc + mb * cc, 0.0F, 1.0F);
                int dc = getAmbientOcclusionBrightness(l, i, u, db);
                int ec = getAmbientOcclusionBrightness(k, i, q, db);
                int fc = getAmbientOcclusionBrightness(k, j, y, db);
                int gc = getAmbientOcclusionBrightness(l, j, cb, db);
                this.field_58163[translation.firstCorner] = getBrightness(dc, ec, fc, gc, nb, ob, pb, qb);
                this.field_58163[translation.secondCorner] = getBrightness(dc, ec, fc, gc, rb, sb, tb, ub);
                this.field_58163[translation.thirdCorner] = getBrightness(dc, ec, fc, gc, vb, wb, xb, yb);
                this.field_58163[translation.fourthCorner] = getBrightness(dc, ec, fc, gc, zb, ac, bc, cc);
            } else {
                float fb = (m + f + t + eb) * 0.25F;
                float gb = (h + f + p + eb) * 0.25F;
                float hb = (h + g + x + eb) * 0.25F;
                float ib = (m + g + bb + eb) * 0.25F;
                this.field_58163[translation.firstCorner] = getAmbientOcclusionBrightness(l, i, u, db);
                this.field_58163[translation.secondCorner] = getAmbientOcclusionBrightness(k, i, q, db);
                this.field_58163[translation.thirdCorner] = getAmbientOcclusionBrightness(k, j, y, db);
                this.field_58163[translation.fourthCorner] = getAmbientOcclusionBrightness(l, j, cb, db);
                this.field_58162[translation.firstCorner] = fb;
                this.field_58162[translation.secondCorner] = gb;
                this.field_58162[translation.thirdCorner] = hb;
                this.field_58162[translation.fourthCorner] = ib;
            }

            float hc = world.getBrightness(direction, bl);

            for (int ic = 0; ic < this.field_58162.length; ic++) {
                this.field_58162[ic] = this.field_58162[ic] * hc;
            }
        }

        private static int getAmbientOcclusionBrightness(int i, int j, int k, int l) {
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

        private static int getBrightness(int i, int j, int k, int l, float f, float g, float h, float m) {
            int n = (int)((i >> 16 & 0xFF) * f + (j >> 16 & 0xFF) * g + (k >> 16 & 0xFF) * h + (l >> 16 & 0xFF) * m) & 0xFF;
            int o = (int)((i & 0xFF) * f + (j & 0xFF) * g + (k & 0xFF) * h + (l & 0xFF) * m) & 0xFF;
            return n << 16 | o;
        }
    }

    @Environment(EnvType.CLIENT)
    static class BrightnessCache {
        private boolean enabled;
        private final Long2IntLinkedOpenHashMap intCache = Util.make(() -> {
            Long2IntLinkedOpenHashMap long2IntLinkedOpenHashMap = new Long2IntLinkedOpenHashMap(100, 0.25F) {
                @Override
                protected void rehash(int newN) {
                }
            };
            long2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
            return long2IntLinkedOpenHashMap;
        });
        private final Long2FloatLinkedOpenHashMap floatCache = Util.make(() -> {
            Long2FloatLinkedOpenHashMap long2FloatLinkedOpenHashMap = new Long2FloatLinkedOpenHashMap(100, 0.25F) {
                @Override
                protected void rehash(int newN) {
                }
            };
            long2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return long2FloatLinkedOpenHashMap;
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

        public int getInt(BlockState state, BlockRenderView world, BlockPos pos) {
            long l = pos.asLong();
            if (this.enabled) {
                int i = this.intCache.get(l);
                if (i != Integer.MAX_VALUE) {
                    return i;
                }
            }

            int j = WorldRenderer.getLightmapCoordinates(world, state, pos);
            if (this.enabled) {
                if (this.intCache.size() == 100) {
                    this.intCache.removeFirstInt();
                }

                this.intCache.put(l, j);
            }

            return j;
        }

        public float getFloat(BlockState state, BlockRenderView blockView, BlockPos pos) {
            long l = pos.asLong();
            if (this.enabled) {
                float f = this.floatCache.get(l);
                if (!Float.isNaN(f)) {
                    return f;
                }
            }

            float g = state.getAmbientOcclusionLightLevel(blockView, pos);
            if (this.enabled) {
                if (this.floatCache.size() == 100) {
                    this.floatCache.removeFirstFloat();
                }

                this.floatCache.put(l, g);
            }

            return g;
        }
    }

    @Environment(EnvType.CLIENT)
    protected enum NeighborData {
        DOWN(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
            0.5F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.SOUTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.SOUTH
            }
        ),
        UP(
            new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
            1.0F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.SOUTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.SOUTH
            }
        ),
        NORTH(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
            0.8F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST
            }
        ),
        SOUTH(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
            0.8F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.WEST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_WEST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.WEST,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.WEST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.EAST
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_EAST,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.EAST,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.EAST
            }
        ),
        WEST(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.SOUTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.SOUTH
            }
        ),
        EAST(
            new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.SOUTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.DOWN,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.NORTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_NORTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.NORTH
            },
            new BlockModelRenderer.NeighborOrientation[]{
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.SOUTH,
                BlockModelRenderer.NeighborOrientation.FLIP_UP,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.FLIP_SOUTH,
                BlockModelRenderer.NeighborOrientation.UP,
                BlockModelRenderer.NeighborOrientation.SOUTH
            }
        );

        final Direction[] faces;
        final boolean nonCubicWeight;
        final BlockModelRenderer.NeighborOrientation[] field_4192;
        final BlockModelRenderer.NeighborOrientation[] field_4185;
        final BlockModelRenderer.NeighborOrientation[] field_4180;
        final BlockModelRenderer.NeighborOrientation[] field_4188;
        private static final BlockModelRenderer.NeighborData[] VALUES = Util.make(new BlockModelRenderer.NeighborData[6], values -> {
            values[Direction.DOWN.getIndex()] = DOWN;
            values[Direction.UP.getIndex()] = UP;
            values[Direction.NORTH.getIndex()] = NORTH;
            values[Direction.SOUTH.getIndex()] = SOUTH;
            values[Direction.WEST.getIndex()] = WEST;
            values[Direction.EAST.getIndex()] = EAST;
        });

        NeighborData(
            final Direction[] faces,
            final float f,
            final boolean nonCubicWeight,
            final BlockModelRenderer.NeighborOrientation[] neighborOrientations,
            final BlockModelRenderer.NeighborOrientation[] neighborOrientations2,
            final BlockModelRenderer.NeighborOrientation[] neighborOrientations3,
            final BlockModelRenderer.NeighborOrientation[] neighborOrientations4
        ) {
            this.faces = faces;
            this.nonCubicWeight = nonCubicWeight;
            this.field_4192 = neighborOrientations;
            this.field_4185 = neighborOrientations2;
            this.field_4180 = neighborOrientations3;
            this.field_4188 = neighborOrientations4;
        }

        public static BlockModelRenderer.NeighborData getData(Direction direction) {
            return VALUES[direction.getIndex()];
        }
    }

    @Environment(EnvType.CLIENT)
    protected enum NeighborOrientation {
        DOWN(0),
        UP(1),
        NORTH(2),
        SOUTH(3),
        WEST(4),
        EAST(5),
        FLIP_DOWN(6),
        FLIP_UP(7),
        FLIP_NORTH(8),
        FLIP_SOUTH(9),
        FLIP_WEST(10),
        FLIP_EAST(11);

        public static final int field_58167 = values().length;
        final int field_58168;

        NeighborOrientation(final int i) {
            this.field_58168 = i;
        }
    }

    @Environment(EnvType.CLIENT)
    enum Translation {
        DOWN(0, 1, 2, 3),
        UP(2, 3, 0, 1),
        NORTH(3, 0, 1, 2),
        SOUTH(0, 1, 2, 3),
        WEST(3, 0, 1, 2),
        EAST(1, 2, 3, 0);

        final int firstCorner;
        final int secondCorner;
        final int thirdCorner;
        final int fourthCorner;
        private static final BlockModelRenderer.Translation[] VALUES = Util.make(new BlockModelRenderer.Translation[6], values -> {
            values[Direction.DOWN.getIndex()] = DOWN;
            values[Direction.UP.getIndex()] = UP;
            values[Direction.NORTH.getIndex()] = NORTH;
            values[Direction.SOUTH.getIndex()] = SOUTH;
            values[Direction.WEST.getIndex()] = WEST;
            values[Direction.EAST.getIndex()] = EAST;
        });

        Translation(final int firstCorner, final int secondCorner, final int thirdCorner, final int fourthCorner) {
            this.firstCorner = firstCorner;
            this.secondCorner = secondCorner;
            this.thirdCorner = thirdCorner;
            this.fourthCorner = fourthCorner;
        }

        public static BlockModelRenderer.Translation getTranslations(Direction direction) {
            return VALUES[direction.getIndex()];
        }
    }
}

