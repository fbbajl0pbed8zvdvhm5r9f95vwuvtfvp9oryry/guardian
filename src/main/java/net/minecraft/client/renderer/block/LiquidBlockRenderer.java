package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class LiquidBlockRenderer {
    private static final float MAX_FLUID_HEIGHT = 0.8888889F;
    private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    protected void setupSprites() {
        this.lavaIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.LAVA.defaultBlockState()).getParticleIcon();
        this.lavaIcons[1] = ModelBakery.LAVA_FLOW.sprite();
        this.waterIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        this.waterIcons[1] = ModelBakery.WATER_FLOW.sprite();
        this.waterOverlay = ModelBakery.WATER_OVERLAY.sprite();
    }

    private static boolean isNeighborSameFluid(FluidState firstState, FluidState secondState) {
        return secondState.getType().isSame(firstState.getType());
    }

    private static boolean isFaceOccludedByState(BlockGetter level, Direction face, float height, BlockPos pos, BlockState state) {
        if (state.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, height, 1.0);
            VoxelShape voxelShape2 = state.getOcclusionShape(level, pos);
            return Shapes.blockOccudes(voxelShape, voxelShape2, face);
        } else {
            return false;
        }
    }

    private static boolean isFaceOccludedByNeighbor(BlockGetter level, BlockPos pos, Direction side, float height, BlockState blockState) {
        return isFaceOccludedByState(level, side, height, pos.relative(side), blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockGetter level, BlockPos pos, BlockState state, Direction face) {
        return isFaceOccludedByState(level, face.getOpposite(), 1.0F, pos, state);
    }

    public static boolean shouldRenderFace(
        BlockAndTintGetter level, BlockPos pos, FluidState fluidState, BlockState blockState, Direction side, FluidState neighborFluid
    ) {
        return !isFaceOccludedBySelf(level, pos, blockState, side) && !isNeighborSameFluid(fluidState, neighborFluid);
    }

    public void tesselate(BlockAndTintGetter level, BlockPos pos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(level, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        BlockState blockState2 = level.getBlockState(pos.relative(Direction.DOWN));
        FluidState fluidState2 = blockState2.getFluidState();
        BlockState blockState3 = level.getBlockState(pos.relative(Direction.UP));
        FluidState fluidState3 = blockState3.getFluidState();
        BlockState blockState4 = level.getBlockState(pos.relative(Direction.NORTH));
        FluidState fluidState4 = blockState4.getFluidState();
        BlockState blockState5 = level.getBlockState(pos.relative(Direction.SOUTH));
        FluidState fluidState5 = blockState5.getFluidState();
        BlockState blockState6 = level.getBlockState(pos.relative(Direction.WEST));
        FluidState fluidState6 = blockState6.getFluidState();
        BlockState blockState7 = level.getBlockState(pos.relative(Direction.EAST));
        FluidState fluidState7 = blockState7.getFluidState();
        boolean bl2 = !isNeighborSameFluid(fluidState, fluidState3);
        boolean bl3 = shouldRenderFace(level, pos, fluidState, blockState, Direction.DOWN, fluidState2)
            && !isFaceOccludedByNeighbor(level, pos, Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderFace(level, pos, fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderFace(level, pos, fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderFace(level, pos, fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderFace(level, pos, fluidState, blockState, Direction.EAST, fluidState7);
        if (bl2 || bl3 || bl7 || bl6 || bl4 || bl5) {
            float j = level.getShade(Direction.DOWN, true);
            float k = level.getShade(Direction.UP, true);
            float l = level.getShade(Direction.NORTH, true);
            float m = level.getShade(Direction.WEST, true);
            Fluid fluid = fluidState.getType();
            float n = this.getHeight(level, fluid, pos, blockState, fluidState);
            float o;
            float p;
            float q;
            float r;
            if (n >= 1.0F) {
                o = 1.0F;
                p = 1.0F;
                q = 1.0F;
                r = 1.0F;
            } else {
                float s = this.getHeight(level, fluid, pos.north(), blockState4, fluidState4);
                float t = this.getHeight(level, fluid, pos.south(), blockState5, fluidState5);
                float u = this.getHeight(level, fluid, pos.east(), blockState7, fluidState7);
                float v = this.getHeight(level, fluid, pos.west(), blockState6, fluidState6);
                o = this.calculateAverageHeight(level, fluid, n, s, u, pos.relative(Direction.NORTH).relative(Direction.EAST));
                p = this.calculateAverageHeight(level, fluid, n, s, v, pos.relative(Direction.NORTH).relative(Direction.WEST));
                q = this.calculateAverageHeight(level, fluid, n, t, u, pos.relative(Direction.SOUTH).relative(Direction.EAST));
                r = this.calculateAverageHeight(level, fluid, n, t, v, pos.relative(Direction.SOUTH).relative(Direction.WEST));
            }

            double d = pos.getX() & 15;
            double e = pos.getY() & 15;
            double ab = pos.getZ() & 15;
            float bb = 0.001F;
            float cb = bl3 ? 0.001F : 0.0F;
            if (bl2 && !isFaceOccludedByNeighbor(level, pos, Direction.UP, Math.min(Math.min(p, r), Math.min(q, o)), blockState3)) {
                p -= 0.001F;
                r -= 0.001F;
                q -= 0.001F;
                o -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(level, pos);
                float db;
                float fb;
                float hb;
                float jb;
                float eb;
                float gb;
                float ib;
                float kb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    TextureAtlasSprite textureAtlasSprite = textureAtlasSprites[0];
                    db = textureAtlasSprite.getU(0.0);
                    eb = textureAtlasSprite.getV(0.0);
                    fb = db;
                    gb = textureAtlasSprite.getV(16.0);
                    hb = textureAtlasSprite.getU(16.0);
                    ib = gb;
                    jb = hb;
                    kb = eb;
                } else {
                    TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
                    float lb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                    float mb = Mth.sin(lb) * 0.25F;
                    float nb = Mth.cos(lb) * 0.25F;
                    float ob = 8.0F;
                    db = textureAtlasSprite2.getU(8.0F + (-nb - mb) * 16.0F);
                    eb = textureAtlasSprite2.getV(8.0F + (-nb + mb) * 16.0F);
                    fb = textureAtlasSprite2.getU(8.0F + (-nb + mb) * 16.0F);
                    gb = textureAtlasSprite2.getV(8.0F + (nb + mb) * 16.0F);
                    hb = textureAtlasSprite2.getU(8.0F + (nb + mb) * 16.0F);
                    ib = textureAtlasSprite2.getV(8.0F + (nb - mb) * 16.0F);
                    jb = textureAtlasSprite2.getU(8.0F + (nb - mb) * 16.0F);
                    kb = textureAtlasSprite2.getV(8.0F + (-nb - mb) * 16.0F);
                }

                float xb = (db + fb + hb + jb) / 4.0F;
                float yb = (eb + gb + ib + kb) / 4.0F;
                float zb = textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
                float ac = textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
                float bc = 4.0F / Math.max(ac, zb);
                db = Mth.lerp(bc, db, xb);
                fb = Mth.lerp(bc, fb, xb);
                hb = Mth.lerp(bc, hb, xb);
                jb = Mth.lerp(bc, jb, xb);
                eb = Mth.lerp(bc, eb, yb);
                gb = Mth.lerp(bc, gb, yb);
                ib = Mth.lerp(bc, ib, yb);
                kb = Mth.lerp(bc, kb, yb);
                int cc = this.getLightColor(level, pos);
                float dc = k * f;
                float ec = k * g;
                float fc = k * h;
                this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, dc, ec, fc, db, eb, cc);
                this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, dc, ec, fc, fb, gb, cc);
                this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, dc, ec, fc, hb, ib, cc);
                this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, dc, ec, fc, jb, kb, cc);
                if (fluidState.shouldRenderBackwardUpFace(level, pos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, dc, ec, fc, db, eb, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, dc, ec, fc, jb, kb, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, dc, ec, fc, hb, ib, cc);
                    this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, dc, ec, fc, fb, gb, cc);
                }
            }

            if (bl3) {
                float gc = textureAtlasSprites[0].getU0();
                float hc = textureAtlasSprites[0].getU1();
                float ic = textureAtlasSprites[0].getV0();
                float jc = textureAtlasSprites[0].getV1();
                int kc = this.getLightColor(level, pos.below());
                float lc = j * f;
                float mc = j * g;
                float nc = j * h;
                this.vertex(vertexConsumer, d, e + cb, ab + 1.0, lc, mc, nc, gc, jc, kc);
                this.vertex(vertexConsumer, d, e + cb, ab, lc, mc, nc, gc, ic, kc);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab, lc, mc, nc, hc, ic, kc);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab + 1.0, lc, mc, nc, hc, jc, kc);
            }

            int oc = this.getLightColor(level, pos);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                float pc;
                float qc;
                double rc;
                double tc;
                double sc;
                double uc;
                boolean bl8;
                switch (direction) {
                    case NORTH:
                        pc = p;
                        qc = o;
                        rc = d;
                        sc = d + 1.0;
                        tc = ab + 0.001F;
                        uc = ab + 0.001F;
                        bl8 = bl4;
                        break;
                    case SOUTH:
                        pc = q;
                        qc = r;
                        rc = d + 1.0;
                        sc = d;
                        tc = ab + 1.0 - 0.001F;
                        uc = ab + 1.0 - 0.001F;
                        bl8 = bl5;
                        break;
                    case WEST:
                        pc = r;
                        qc = p;
                        rc = d + 0.001F;
                        sc = d + 0.001F;
                        tc = ab + 1.0;
                        uc = ab;
                        bl8 = bl6;
                        break;
                    default:
                        pc = o;
                        qc = q;
                        rc = d + 1.0 - 0.001F;
                        sc = d + 1.0 - 0.001F;
                        tc = ab;
                        uc = ab + 1.0;
                        bl8 = bl7;
                }

                if (bl8 && !isFaceOccludedByNeighbor(level, pos, direction, Math.max(pc, qc), level.getBlockState(pos.relative(direction)))) {
                    BlockPos blockPos = pos.relative(direction);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = level.getBlockState(blockPos).getBlock();
                        if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    float nd = textureAtlasSprite3.getU(0.0);
                    float od = textureAtlasSprite3.getU(8.0);
                    float pd = textureAtlasSprite3.getV((1.0F - pc) * 16.0F * 0.5F);
                    float qd = textureAtlasSprite3.getV((1.0F - qc) * 16.0F * 0.5F);
                    float rd = textureAtlasSprite3.getV(8.0);
                    float sd = direction.getAxis() == Direction.Axis.Z ? l : m;
                    float td = k * sd * f;
                    float ud = k * sd * g;
                    float vd = k * sd * h;
                    this.vertex(vertexConsumer, rc, e + pc, tc, td, ud, vd, nd, pd, oc);
                    this.vertex(vertexConsumer, sc, e + qc, uc, td, ud, vd, od, qd, oc);
                    this.vertex(vertexConsumer, sc, e + cb, uc, td, ud, vd, od, rd, oc);
                    this.vertex(vertexConsumer, rc, e + cb, tc, td, ud, vd, nd, rd, oc);
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        this.vertex(vertexConsumer, rc, e + cb, tc, td, ud, vd, nd, rd, oc);
                        this.vertex(vertexConsumer, sc, e + cb, uc, td, ud, vd, od, rd, oc);
                        this.vertex(vertexConsumer, sc, e + qc, uc, td, ud, vd, od, qd, oc);
                        this.vertex(vertexConsumer, rc, e + pc, tc, td, ud, vd, nd, pd, oc);
                    }
                }
            }
        }
    }

    private float calculateAverageHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, float f, float g, float h, BlockPos blockPos) {
        if (!(h >= 1.0F) && !(g >= 1.0F)) {
            float[] fs = new float[2];
            if (h > 0.0F || g > 0.0F) {
                float i = this.getHeight(blockAndTintGetter, fluid, blockPos);
                if (i >= 1.0F) {
                    return 1.0F;
                }

                this.addWeightedHeight(fs, i);
            }

            this.addWeightedHeight(fs, f);
            this.addWeightedHeight(fs, h);
            this.addWeightedHeight(fs, g);
            return fs[0] / fs[1];
        } else {
            return 1.0F;
        }
    }

    private void addWeightedHeight(float[] fs, float f) {
        if (f >= 0.8F) {
            fs[0] += f * 10.0F;
            fs[1] += 10.0F;
        } else if (f >= 0.0F) {
            fs[0] += f;
            fs[1]++;
        }
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos) {
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        return this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, blockState.getFluidState());
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, FluidState state) {
        if (fluid.isSame(state.getType())) {
            BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.above());
            return fluid.isSame(blockState2.getFluidState().getType()) ? 1.0F : state.getOwnHeight();
        } else {
            return !blockState.getMaterial().isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer consumer, double x, double y, double z, float red, float green, float blue, float u, float v, int packedLight) {
        consumer.vertex(x, y, z).color(red, green, blue, 1.0F).uv(u, v).uv2(packedLight).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter level, BlockPos pos) {
        int i = LevelRenderer.getLightColor(level, pos);
        int j = LevelRenderer.getLightColor(level, pos.above());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

