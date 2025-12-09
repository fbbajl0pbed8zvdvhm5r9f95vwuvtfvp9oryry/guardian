package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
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
    private final TextureAtlasSprite lavaStill;
    private final TextureAtlasSprite lavaFlowing;
    private final TextureAtlasSprite waterStill;
    private final TextureAtlasSprite waterFlowing;
    private final TextureAtlasSprite waterOverlay;

    public LiquidBlockRenderer(MaterialSet materials) {
        this.lavaStill = materials.get(ModelBakery.LAVA_STILL);
        this.lavaFlowing = materials.get(ModelBakery.LAVA_FLOW);
        this.waterStill = materials.get(ModelBakery.WATER_STILL);
        this.waterFlowing = materials.get(ModelBakery.WATER_FLOW);
        this.waterOverlay = materials.get(ModelBakery.WATER_OVERLAY);
    }

    private static boolean isNeighborSameFluid(FluidState firstState, FluidState secondState) {
        return secondState.getType().isSame(firstState.getType());
    }

    private static boolean isFaceOccludedByState(Direction face, float height, BlockState state) {
        VoxelShape voxelShape = state.getFaceOcclusionShape(face.getOpposite());
        if (voxelShape == Shapes.empty()) {
            return false;
        } else if (voxelShape == Shapes.block()) {
            boolean bl = height == 1.0F;
            return face != Direction.UP || bl;
        } else {
            VoxelShape voxelShape2 = Shapes.box(0.0, 0.0, 0.0, 1.0, height, 1.0);
            return Shapes.blockOccludes(voxelShape2, voxelShape, face);
        }
    }

    private static boolean isFaceOccludedByNeighbor(Direction face, float height, BlockState state) {
        return isFaceOccludedByState(face, height, state);
    }

    private static boolean isFaceOccludedBySelf(BlockState state, Direction face) {
        return isFaceOccludedByState(face.getOpposite(), 1.0F, state);
    }

    public static boolean shouldRenderFace(FluidState fluidState, BlockState blockState, Direction side, FluidState neighborFluid) {
        return !isFaceOccludedBySelf(blockState, side) && !isNeighborSameFluid(fluidState, neighborFluid);
    }

    public void tesselate(BlockAndTintGetter level, BlockPos pos, VertexConsumer buffer, BlockState blockState, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite textureAtlasSprite = bl ? this.lavaStill : this.waterStill;
        TextureAtlasSprite textureAtlasSprite2 = bl ? this.lavaFlowing : this.waterFlowing;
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
        boolean bl3 = shouldRenderFace(fluidState, blockState, Direction.DOWN, fluidState2)
            && !isFaceOccludedByNeighbor(Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderFace(fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderFace(fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderFace(fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderFace(fluidState, blockState, Direction.EAST, fluidState7);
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

            float ab = pos.getX() & 15;
            float bb = pos.getY() & 15;
            float cb = pos.getZ() & 15;
            float db = 0.001F;
            float eb = bl3 ? 0.001F : 0.0F;
            if (bl2 && !isFaceOccludedByNeighbor(Direction.UP, Math.min(Math.min(p, r), Math.min(q, o)), blockState3)) {
                p -= 0.001F;
                r -= 0.001F;
                q -= 0.001F;
                o -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(level, pos);
                float fb;
                float hb;
                float jb;
                float lb;
                float gb;
                float ib;
                float kb;
                float mb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    fb = textureAtlasSprite.getU(0.0F);
                    gb = textureAtlasSprite.getV(0.0F);
                    hb = fb;
                    ib = textureAtlasSprite.getV(1.0F);
                    jb = textureAtlasSprite.getU(1.0F);
                    kb = ib;
                    lb = jb;
                    mb = gb;
                } else {
                    float nb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                    float ob = Mth.sin(nb) * 0.25F;
                    float pb = Mth.cos(nb) * 0.25F;
                    float qb = 0.5F;
                    fb = textureAtlasSprite2.getU(0.5F + (-pb - ob));
                    gb = textureAtlasSprite2.getV(0.5F + (-pb + ob));
                    hb = textureAtlasSprite2.getU(0.5F + (-pb + ob));
                    ib = textureAtlasSprite2.getV(0.5F + (pb + ob));
                    jb = textureAtlasSprite2.getU(0.5F + (pb + ob));
                    kb = textureAtlasSprite2.getV(0.5F + (pb - ob));
                    lb = textureAtlasSprite2.getU(0.5F + (pb - ob));
                    mb = textureAtlasSprite2.getV(0.5F + (-pb - ob));
                }

                int zb = this.getLightColor(level, pos);
                float ac = k * f;
                float bc = k * g;
                float cc = k * h;
                this.vertex(buffer, ab + 0.0F, bb + p, cb + 0.0F, ac, bc, cc, fb, gb, zb);
                this.vertex(buffer, ab + 0.0F, bb + r, cb + 1.0F, ac, bc, cc, hb, ib, zb);
                this.vertex(buffer, ab + 1.0F, bb + q, cb + 1.0F, ac, bc, cc, jb, kb, zb);
                this.vertex(buffer, ab + 1.0F, bb + o, cb + 0.0F, ac, bc, cc, lb, mb, zb);
                if (fluidState.shouldRenderBackwardUpFace(level, pos.above())) {
                    this.vertex(buffer, ab + 0.0F, bb + p, cb + 0.0F, ac, bc, cc, fb, gb, zb);
                    this.vertex(buffer, ab + 1.0F, bb + o, cb + 0.0F, ac, bc, cc, lb, mb, zb);
                    this.vertex(buffer, ab + 1.0F, bb + q, cb + 1.0F, ac, bc, cc, jb, kb, zb);
                    this.vertex(buffer, ab + 0.0F, bb + r, cb + 1.0F, ac, bc, cc, hb, ib, zb);
                }
            }

            if (bl3) {
                float dc = textureAtlasSprite.getU0();
                float ec = textureAtlasSprite.getU1();
                float fc = textureAtlasSprite.getV0();
                float gc = textureAtlasSprite.getV1();
                int hc = this.getLightColor(level, pos.below());
                float ic = j * f;
                float jc = j * g;
                float kc = j * h;
                this.vertex(buffer, ab, bb + eb, cb + 1.0F, ic, jc, kc, dc, gc, hc);
                this.vertex(buffer, ab, bb + eb, cb, ic, jc, kc, dc, fc, hc);
                this.vertex(buffer, ab + 1.0F, bb + eb, cb, ic, jc, kc, ec, fc, hc);
                this.vertex(buffer, ab + 1.0F, bb + eb, cb + 1.0F, ic, jc, kc, ec, gc, hc);
            }

            int lc = this.getLightColor(level, pos);

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                float mc;
                float nc;
                float oc;
                float qc;
                float pc;
                float rc;
                boolean bl8;
                switch (direction) {
                    case NORTH:
                        mc = p;
                        nc = o;
                        oc = ab;
                        pc = ab + 1.0F;
                        qc = cb + 0.001F;
                        rc = cb + 0.001F;
                        bl8 = bl4;
                        break;
                    case SOUTH:
                        mc = q;
                        nc = r;
                        oc = ab + 1.0F;
                        pc = ab;
                        qc = cb + 1.0F - 0.001F;
                        rc = cb + 1.0F - 0.001F;
                        bl8 = bl5;
                        break;
                    case WEST:
                        mc = r;
                        nc = p;
                        oc = ab + 0.001F;
                        pc = ab + 0.001F;
                        qc = cb + 1.0F;
                        rc = cb;
                        bl8 = bl6;
                        break;
                    default:
                        mc = o;
                        nc = q;
                        oc = ab + 1.0F - 0.001F;
                        pc = ab + 1.0F - 0.001F;
                        qc = cb;
                        rc = cb + 1.0F;
                        bl8 = bl7;
                }

                if (bl8 && !isFaceOccludedByNeighbor(direction, Math.max(mc, nc), level.getBlockState(pos.relative(direction)))) {
                    BlockPos blockPos = pos.relative(direction);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprite2;
                    if (!bl) {
                        Block block = level.getBlockState(blockPos).getBlock();
                        if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    float kd = textureAtlasSprite3.getU(0.0F);
                    float ld = textureAtlasSprite3.getU(0.5F);
                    float md = textureAtlasSprite3.getV((1.0F - mc) * 0.5F);
                    float nd = textureAtlasSprite3.getV((1.0F - nc) * 0.5F);
                    float od = textureAtlasSprite3.getV(0.5F);
                    float pd = direction.getAxis() == Direction.Axis.Z ? l : m;
                    float qd = k * pd * f;
                    float rd = k * pd * g;
                    float sd = k * pd * h;
                    this.vertex(buffer, oc, bb + mc, qc, qd, rd, sd, kd, md, lc);
                    this.vertex(buffer, pc, bb + nc, rc, qd, rd, sd, ld, nd, lc);
                    this.vertex(buffer, pc, bb + eb, rc, qd, rd, sd, ld, od, lc);
                    this.vertex(buffer, oc, bb + eb, qc, qd, rd, sd, kd, od, lc);
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        this.vertex(buffer, oc, bb + eb, qc, qd, rd, sd, kd, od, lc);
                        this.vertex(buffer, pc, bb + eb, rc, qd, rd, sd, ld, od, lc);
                        this.vertex(buffer, pc, bb + nc, rc, qd, rd, sd, ld, nd, lc);
                        this.vertex(buffer, oc, bb + mc, qc, qd, rd, sd, kd, md, lc);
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

    private void vertex(VertexConsumer buffer, float x, float y, float z, float red, float green, float blue, float u, float v, int packedLight) {
        buffer.addVertex(x, y, z).setColor(red, green, blue, 1.0F).setUv(u, v).setLight(packedLight).setNormal(0.0F, 1.0F, 0.0F);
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

