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
                float zb = textureAtlasSprites[0].uvShrinkRatio();
                db = Mth.lerp(zb, db, xb);
                fb = Mth.lerp(zb, fb, xb);
                hb = Mth.lerp(zb, hb, xb);
                jb = Mth.lerp(zb, jb, xb);
                eb = Mth.lerp(zb, eb, yb);
                gb = Mth.lerp(zb, gb, yb);
                ib = Mth.lerp(zb, ib, yb);
                kb = Mth.lerp(zb, kb, yb);
                int ac = this.getLightColor(level, pos);
                float bc = k * f;
                float cc = k * g;
                float dc = k * h;
                this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, bc, cc, dc, db, eb, ac);
                this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, bc, cc, dc, fb, gb, ac);
                this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, bc, cc, dc, hb, ib, ac);
                this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, bc, cc, dc, jb, kb, ac);
                if (fluidState.shouldRenderBackwardUpFace(level, pos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, bc, cc, dc, db, eb, ac);
                    this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, bc, cc, dc, jb, kb, ac);
                    this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, bc, cc, dc, hb, ib, ac);
                    this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, bc, cc, dc, fb, gb, ac);
                }
            }

            if (bl3) {
                float ec = textureAtlasSprites[0].getU0();
                float fc = textureAtlasSprites[0].getU1();
                float gc = textureAtlasSprites[0].getV0();
                float hc = textureAtlasSprites[0].getV1();
                int ic = this.getLightColor(level, pos.below());
                float jc = j * f;
                float kc = j * g;
                float lc = j * h;
                this.vertex(vertexConsumer, d, e + cb, ab + 1.0, jc, kc, lc, ec, hc, ic);
                this.vertex(vertexConsumer, d, e + cb, ab, jc, kc, lc, ec, gc, ic);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab, jc, kc, lc, fc, gc, ic);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab + 1.0, jc, kc, lc, fc, hc, ic);
            }

            int mc = this.getLightColor(level, pos);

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
                        nc = p;
                        oc = o;
                        pc = d;
                        qc = d + 1.0;
                        rc = ab + 0.001F;
                        sc = ab + 0.001F;
                        bl8 = bl4;
                        break;
                    case SOUTH:
                        nc = q;
                        oc = r;
                        pc = d + 1.0;
                        qc = d;
                        rc = ab + 1.0 - 0.001F;
                        sc = ab + 1.0 - 0.001F;
                        bl8 = bl5;
                        break;
                    case WEST:
                        nc = r;
                        oc = p;
                        pc = d + 0.001F;
                        qc = d + 0.001F;
                        rc = ab + 1.0;
                        sc = ab;
                        bl8 = bl6;
                        break;
                    default:
                        nc = o;
                        oc = q;
                        pc = d + 1.0 - 0.001F;
                        qc = d + 1.0 - 0.001F;
                        rc = ab;
                        sc = ab + 1.0;
                        bl8 = bl7;
                }

                if (bl8 && !isFaceOccludedByNeighbor(level, pos, direction, Math.max(nc, oc), level.getBlockState(pos.relative(direction)))) {
                    BlockPos blockPos = pos.relative(direction);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = level.getBlockState(blockPos).getBlock();
                        if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    float ld = textureAtlasSprite3.getU(0.0);
                    float md = textureAtlasSprite3.getU(8.0);
                    float nd = textureAtlasSprite3.getV((1.0F - nc) * 16.0F * 0.5F);
                    float od = textureAtlasSprite3.getV((1.0F - oc) * 16.0F * 0.5F);
                    float pd = textureAtlasSprite3.getV(8.0);
                    float qd = direction.getAxis() == Direction.Axis.Z ? l : m;
                    float rd = k * qd * f;
                    float sd = k * qd * g;
                    float td = k * qd * h;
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

    private float calculateAverageHeight(BlockAndTintGetter level, Fluid fluid, float currentHeight, float height1, float height2, BlockPos pos) {
        if (!(height2 >= 1.0F) && !(height1 >= 1.0F)) {
            float[] fs = new float[2];
            if (height2 > 0.0F || height1 > 0.0F) {
                float f = this.getHeight(level, fluid, pos);
                if (f >= 1.0F) {
                    return 1.0F;
                }

                this.addWeightedHeight(fs, f);
            }

            this.addWeightedHeight(fs, currentHeight);
            this.addWeightedHeight(fs, height2);
            this.addWeightedHeight(fs, height1);
            return fs[0] / fs[1];
        } else {
            return 1.0F;
        }
    }

    private void addWeightedHeight(float[] output, float height) {
        if (height >= 0.8F) {
            output[0] += height * 10.0F;
            output[1] += 10.0F;
        } else if (height >= 0.0F) {
            output[0] += height;
            output[1]++;
        }
    }

    private float getHeight(BlockAndTintGetter level, Fluid fluid, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return this.getHeight(level, fluid, pos, blockState, blockState.getFluidState());
    }

    private float getHeight(BlockAndTintGetter level, Fluid fluid, BlockPos pos, BlockState blockState, FluidState fluidState) {
        if (fluid.isSame(fluidState.getType())) {
            BlockState blockState2 = level.getBlockState(pos.above());
            return fluid.isSame(blockState2.getFluidState().getType()) ? 1.0F : fluidState.getOwnHeight();
        } else {
            return !blockState.isSolid() ? 0.0F : -1.0F;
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

