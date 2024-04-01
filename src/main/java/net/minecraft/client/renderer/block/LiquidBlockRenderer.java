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

    private static boolean isNeighborSameFluid(FluidState fluidState, FluidState fluidState2) {
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccludedByState(BlockGetter blockGetter, Direction direction, float f, BlockPos blockPos, BlockState blockState) {
        if (blockState.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockGetter, blockPos);
            return Shapes.blockOccudes(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    private static boolean isFaceOccludedByNeighbor(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f, BlockState blockState) {
        return isFaceOccludedByState(blockGetter, direction, f, blockPos.relative(direction), blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction) {
        return isFaceOccludedByState(blockGetter, direction.getOpposite(), 1.0F, blockPos, blockState);
    }

    public static boolean shouldRenderFace(
        BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, FluidState fluidState, BlockState blockState, Direction direction, FluidState fluidState2
    ) {
        return !isFaceOccludedBySelf(blockAndTintGetter, blockPos, blockState, direction) && !isNeighborSameFluid(fluidState, fluidState2);
    }

    public void tesselate(
        BlockAndTintGetter blockAndTintGetter,
        BlockPos blockPos,
        VertexConsumer vertexConsumer,
        BlockState blockState,
        FluidState fluidState,
        double d,
        double e,
        double f
    ) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float g = (i >> 16 & 0xFF) / 255.0F;
        float h = (i >> 8 & 0xFF) / 255.0F;
        float j = (i & 0xFF) / 255.0F;
        BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.DOWN));
        FluidState fluidState2 = blockState2.getFluidState();
        BlockState blockState3 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.UP));
        FluidState fluidState3 = blockState3.getFluidState();
        BlockState blockState4 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.NORTH));
        FluidState fluidState4 = blockState4.getFluidState();
        BlockState blockState5 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.SOUTH));
        FluidState fluidState5 = blockState5.getFluidState();
        BlockState blockState6 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.WEST));
        FluidState fluidState6 = blockState6.getFluidState();
        BlockState blockState7 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.EAST));
        FluidState fluidState7 = blockState7.getFluidState();
        boolean bl2 = !isNeighborSameFluid(fluidState, fluidState3);
        boolean bl3 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.DOWN, fluidState2)
            && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.EAST, fluidState7);
        if (bl2 || bl3 || bl7 || bl6 || bl4 || bl5) {
            float k = blockAndTintGetter.getShade(Direction.DOWN, true);
            float l = blockAndTintGetter.getShade(Direction.UP, true);
            float m = blockAndTintGetter.getShade(Direction.NORTH, true);
            float n = blockAndTintGetter.getShade(Direction.WEST, true);
            Fluid fluid = fluidState.getType();
            float o = this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, fluidState);
            float p;
            float q;
            float r;
            float s;
            if (o >= 1.0F) {
                p = 1.0F;
                q = 1.0F;
                r = 1.0F;
                s = 1.0F;
            } else {
                float t = this.getHeight(blockAndTintGetter, fluid, blockPos.north(), blockState4, fluidState4);
                float u = this.getHeight(blockAndTintGetter, fluid, blockPos.south(), blockState5, fluidState5);
                float v = this.getHeight(blockAndTintGetter, fluid, blockPos.east(), blockState7, fluidState7);
                float w = this.getHeight(blockAndTintGetter, fluid, blockPos.west(), blockState6, fluidState6);
                p = this.calculateAverageHeight(blockAndTintGetter, fluid, o, t, v, blockPos.relative(Direction.NORTH).relative(Direction.EAST));
                q = this.calculateAverageHeight(blockAndTintGetter, fluid, o, t, w, blockPos.relative(Direction.NORTH).relative(Direction.WEST));
                r = this.calculateAverageHeight(blockAndTintGetter, fluid, o, u, v, blockPos.relative(Direction.SOUTH).relative(Direction.EAST));
                s = this.calculateAverageHeight(blockAndTintGetter, fluid, o, u, w, blockPos.relative(Direction.SOUTH).relative(Direction.WEST));
            }

            float bb = 0.001F;
            float cb = bl3 ? 0.001F : 0.0F;
            if (bl2 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(q, s), Math.min(r, p)), blockState3)) {
                q -= 0.001F;
                s -= 0.001F;
                r -= 0.001F;
                p -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
                float hb;
                float jb;
                float eb;
                float gb;
                float ib;
                float kb;
                float db;
                float fb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    TextureAtlasSprite textureAtlasSprite = textureAtlasSprites[0];
                    db = textureAtlasSprite.getU(0.0F);
                    eb = textureAtlasSprite.getV(0.0F);
                    fb = db;
                    gb = textureAtlasSprite.getV(1.0F);
                    hb = textureAtlasSprite.getU(1.0F);
                    ib = gb;
                    jb = hb;
                    kb = eb;
                } else {
                    TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
                    float lb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                    float mb = Mth.sin(lb) * 0.25F;
                    float nb = Mth.cos(lb) * 0.25F;
                    float ob = 0.5F;
                    db = textureAtlasSprite2.getU(0.5F + (-nb - mb));
                    eb = textureAtlasSprite2.getV(0.5F + (-nb + mb));
                    fb = textureAtlasSprite2.getU(0.5F + (-nb + mb));
                    gb = textureAtlasSprite2.getV(0.5F + (nb + mb));
                    hb = textureAtlasSprite2.getU(0.5F + (nb + mb));
                    ib = textureAtlasSprite2.getV(0.5F + (nb - mb));
                    jb = textureAtlasSprite2.getU(0.5F + (nb - mb));
                    kb = textureAtlasSprite2.getV(0.5F + (-nb - mb));
                }

                float xb = (db + fb + hb + jb) / 4.0F;
                float yb = (eb + gb + ib + kb) / 4.0F;
                float zb = textureAtlasSprites[0].uvShrinkRatio();
                db = Mth.lerp(zb, db, xb);
                fb = Mth.lerp(zb, fb, xb);
                hb = Mth.lerp(zb, hb, xb);
                jb = Mth.lerp(zb, jb, xb);
                eb = Mth.lerp(zb, eb, yb);
                gb = Mth.lerp(zb, gb, yb);
                ib = Mth.lerp(zb, ib, yb);
                kb = Mth.lerp(zb, kb, yb);
                int ac = this.getLightColor(blockAndTintGetter, blockPos);
                float bc = l * g;
                float cc = l * h;
                float dc = l * j;
                this.vertex(vertexConsumer, d + 0.0, e + q, f + 0.0, bc, cc, dc, db, eb, ac);
                this.vertex(vertexConsumer, d + 0.0, e + s, f + 1.0, bc, cc, dc, fb, gb, ac);
                this.vertex(vertexConsumer, d + 1.0, e + r, f + 1.0, bc, cc, dc, hb, ib, ac);
                this.vertex(vertexConsumer, d + 1.0, e + p, f + 0.0, bc, cc, dc, jb, kb, ac);
                if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + q, f + 0.0, bc, cc, dc, db, eb, ac);
                    this.vertex(vertexConsumer, d + 1.0, e + p, f + 0.0, bc, cc, dc, jb, kb, ac);
                    this.vertex(vertexConsumer, d + 1.0, e + r, f + 1.0, bc, cc, dc, hb, ib, ac);
                    this.vertex(vertexConsumer, d + 0.0, e + s, f + 1.0, bc, cc, dc, fb, gb, ac);
                }
            }

            if (bl3) {
                float ec = textureAtlasSprites[0].getU0();
                float fc = textureAtlasSprites[0].getU1();
                float gc = textureAtlasSprites[0].getV0();
                float hc = textureAtlasSprites[0].getV1();
                int ic = this.getLightColor(blockAndTintGetter, blockPos.below());
                float jc = k * g;
                float kc = k * h;
                float lc = k * j;
                this.vertex(vertexConsumer, d, e + cb, f + 1.0, jc, kc, lc, ec, hc, ic);
                this.vertex(vertexConsumer, d, e + cb, f, jc, kc, lc, ec, gc, ic);
                this.vertex(vertexConsumer, d + 1.0, e + cb, f, jc, kc, lc, fc, gc, ic);
                this.vertex(vertexConsumer, d + 1.0, e + cb, f + 1.0, jc, kc, lc, fc, hc, ic);
            }

            int mc = this.getLightColor(blockAndTintGetter, blockPos);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                float nc;
                float oc;
                double pc;
                double rc;
                double qc;
                double sc;
                boolean bl8;
                switch (direction) {
                    case NORTH:
                        nc = q;
                        oc = p;
                        pc = d;
                        qc = d + 1.0;
                        rc = f + 0.001F;
                        sc = f + 0.001F;
                        bl8 = bl4;
                        break;
                    case SOUTH:
                        nc = r;
                        oc = s;
                        pc = d + 1.0;
                        qc = d;
                        rc = f + 1.0 - 0.001F;
                        sc = f + 1.0 - 0.001F;
                        bl8 = bl5;
                        break;
                    case WEST:
                        nc = s;
                        oc = q;
                        pc = d + 0.001F;
                        qc = d + 0.001F;
                        rc = f + 1.0;
                        sc = f;
                        bl8 = bl6;
                        break;
                    default:
                        nc = p;
                        oc = r;
                        pc = d + 1.0 - 0.001F;
                        qc = d + 1.0 - 0.001F;
                        rc = f;
                        sc = f + 1.0;
                        bl8 = bl7;
                }

                if (bl8
                    && !isFaceOccludedByNeighbor(
                        blockAndTintGetter, blockPos, direction, Math.max(nc, oc), blockAndTintGetter.getBlockState(blockPos.relative(direction))
                    )) {
                    BlockPos blockPos2 = blockPos.relative(direction);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                        if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    float ld = textureAtlasSprite3.getU(0.0F);
                    float md = textureAtlasSprite3.getU(0.5F);
                    float nd = textureAtlasSprite3.getV((1.0F - nc) * 0.5F);
                    float od = textureAtlasSprite3.getV((1.0F - oc) * 0.5F);
                    float pd = textureAtlasSprite3.getV(0.5F);
                    float qd = direction.getAxis() == Direction.Axis.Z ? m : n;
                    float rd = l * qd * g;
                    float sd = l * qd * h;
                    float td = l * qd * j;
                    this.vertex(vertexConsumer, pc, e + nc, rc, rd, sd, td, ld, nd, mc);
                    this.vertex(vertexConsumer, qc, e + oc, sc, rd, sd, td, md, od, mc);
                    this.vertex(vertexConsumer, qc, e + cb, sc, rd, sd, td, md, pd, mc);
                    this.vertex(vertexConsumer, pc, e + cb, rc, rd, sd, td, ld, pd, mc);
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        this.vertex(vertexConsumer, pc, e + cb, rc, rd, sd, td, ld, pd, mc);
                        this.vertex(vertexConsumer, qc, e + cb, sc, rd, sd, td, md, pd, mc);
                        this.vertex(vertexConsumer, qc, e + oc, sc, rd, sd, td, md, od, mc);
                        this.vertex(vertexConsumer, pc, e + nc, rc, rd, sd, td, ld, nd, mc);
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

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (fluid.isSame(fluidState.getType())) {
            BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.above());
            return fluid.isSame(blockState2.getFluidState().getType()) ? 1.0F : fluidState.getOwnHeight();
        } else {
            return !blockState.isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, double d, double e, double f, float g, float h, float i, float j, float k, int l) {
        vertexConsumer.vertex(d, e, f).color(g, h, i, 1.0F).uv(j, k).uv2(l).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        int i = LevelRenderer.getLightColor(blockAndTintGetter, blockPos);
        int j = LevelRenderer.getLightColor(blockAndTintGetter, blockPos.above());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

