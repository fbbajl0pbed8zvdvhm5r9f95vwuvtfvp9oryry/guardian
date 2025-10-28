package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.TranslucentBlock;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockRenderView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private static final float FLUID_HEIGHT = 0.8888889F;
    private final Sprite[] lavaSprites = new Sprite[2];
    private final Sprite[] waterSprites = new Sprite[2];
    private Sprite waterOverlaySprite;

    protected void onResourceReload(BlockModels blockModels, SpriteHolder spriteHolder) {
        this.lavaSprites[0] = blockModels.getModel(Blocks.LAVA.getDefaultState()).particleSprite();
        this.lavaSprites[1] = spriteHolder.getSprite(ModelBaker.LAVA_FLOW);
        this.waterSprites[0] = blockModels.getModel(Blocks.WATER.getDefaultState()).particleSprite();
        this.waterSprites[1] = spriteHolder.getSprite(ModelBaker.WATER_FLOW);
        this.waterOverlaySprite = spriteHolder.getSprite(ModelBaker.WATER_OVERLAY);
    }

    private static boolean isSameFluid(FluidState a, FluidState b) {
        return b.getFluid().matchesType(a.getFluid());
    }

    private static boolean isSideCovered(Direction side, float height, BlockState state) {
        VoxelShape voxelShape = state.getCullingFace(side.getOpposite());
        if (voxelShape == VoxelShapes.empty()) {
            return false;
        } else if (voxelShape == VoxelShapes.fullCube()) {
            boolean bl = height == 1.0F;
            return side != Direction.UP || bl;
        } else {
            VoxelShape voxelShape2 = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, height, 1.0);
            return VoxelShapes.isSideCovered(voxelShape2, voxelShape, side);
        }
    }

    private static boolean shouldSkipRendering(Direction side, float height, BlockState state) {
        return isSideCovered(side, height, state);
    }

    private static boolean isOppositeSideCovered(BlockState state, Direction side) {
        return isSideCovered(side.getOpposite(), 1.0F, state);
    }

    public static boolean shouldRenderSide(FluidState fluid, BlockState state, Direction side, FluidState fluidFromSide) {
        return !isOppositeSideCovered(state, side) && !isSameFluid(fluid, fluidFromSide);
    }

    public void render(BlockRenderView world, BlockPos pos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState) {
        boolean bl = fluidState.isIn(FluidTags.LAVA);
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(world, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        BlockState blockState2 = world.getBlockState(pos.offset(Direction.DOWN));
        FluidState fluidState2 = blockState2.getFluidState();
        BlockState blockState3 = world.getBlockState(pos.offset(Direction.UP));
        FluidState fluidState3 = blockState3.getFluidState();
        BlockState blockState4 = world.getBlockState(pos.offset(Direction.NORTH));
        FluidState fluidState4 = blockState4.getFluidState();
        BlockState blockState5 = world.getBlockState(pos.offset(Direction.SOUTH));
        FluidState fluidState5 = blockState5.getFluidState();
        BlockState blockState6 = world.getBlockState(pos.offset(Direction.WEST));
        FluidState fluidState6 = blockState6.getFluidState();
        BlockState blockState7 = world.getBlockState(pos.offset(Direction.EAST));
        FluidState fluidState7 = blockState7.getFluidState();
        boolean bl2 = !isSameFluid(fluidState, fluidState3);
        boolean bl3 = shouldRenderSide(fluidState, blockState, Direction.DOWN, fluidState2) && !shouldSkipRendering(Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderSide(fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderSide(fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderSide(fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderSide(fluidState, blockState, Direction.EAST, fluidState7);
        if (bl2 || bl3 || bl7 || bl6 || bl4 || bl5) {
            float j = world.getBrightness(Direction.DOWN, true);
            float k = world.getBrightness(Direction.UP, true);
            float l = world.getBrightness(Direction.NORTH, true);
            float m = world.getBrightness(Direction.WEST, true);
            Fluid fluid = fluidState.getFluid();
            float n = this.getFluidHeight(world, fluid, pos, blockState, fluidState);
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
                float s = this.getFluidHeight(world, fluid, pos.north(), blockState4, fluidState4);
                float t = this.getFluidHeight(world, fluid, pos.south(), blockState5, fluidState5);
                float u = this.getFluidHeight(world, fluid, pos.east(), blockState7, fluidState7);
                float v = this.getFluidHeight(world, fluid, pos.west(), blockState6, fluidState6);
                o = this.calculateFluidHeight(world, fluid, n, s, u, pos.offset(Direction.NORTH).offset(Direction.EAST));
                p = this.calculateFluidHeight(world, fluid, n, s, v, pos.offset(Direction.NORTH).offset(Direction.WEST));
                q = this.calculateFluidHeight(world, fluid, n, t, u, pos.offset(Direction.SOUTH).offset(Direction.EAST));
                r = this.calculateFluidHeight(world, fluid, n, t, v, pos.offset(Direction.SOUTH).offset(Direction.WEST));
            }

            float ab = pos.getX() & 15;
            float bb = pos.getY() & 15;
            float cb = pos.getZ() & 15;
            float db = 0.001F;
            float eb = bl3 ? 0.001F : 0.0F;
            if (bl2 && !shouldSkipRendering(Direction.UP, Math.min(Math.min(p, r), Math.min(q, o)), blockState3)) {
                p -= 0.001F;
                r -= 0.001F;
                q -= 0.001F;
                o -= 0.001F;
                Vec3d vec3d = fluidState.getVelocity(world, pos);
                float fb;
                float hb;
                float jb;
                float lb;
                float gb;
                float ib;
                float kb;
                float mb;
                if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                    Sprite sprite = sprites[0];
                    fb = sprite.getFrameU(0.0F);
                    gb = sprite.getFrameV(0.0F);
                    hb = fb;
                    ib = sprite.getFrameV(1.0F);
                    jb = sprite.getFrameU(1.0F);
                    kb = ib;
                    lb = jb;
                    mb = gb;
                } else {
                    Sprite sprite2 = sprites[1];
                    float nb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                    float ob = MathHelper.sin(nb) * 0.25F;
                    float pb = MathHelper.cos(nb) * 0.25F;
                    float qb = 0.5F;
                    fb = sprite2.getFrameU(0.5F + (-pb - ob));
                    gb = sprite2.getFrameV(0.5F + (-pb + ob));
                    hb = sprite2.getFrameU(0.5F + (-pb + ob));
                    ib = sprite2.getFrameV(0.5F + (pb + ob));
                    jb = sprite2.getFrameU(0.5F + (pb + ob));
                    kb = sprite2.getFrameV(0.5F + (pb - ob));
                    lb = sprite2.getFrameU(0.5F + (pb - ob));
                    mb = sprite2.getFrameV(0.5F + (-pb - ob));
                }

                int zb = this.getLight(world, pos);
                float ac = k * f;
                float bc = k * g;
                float cc = k * h;
                this.vertex(vertexConsumer, ab + 0.0F, bb + p, cb + 0.0F, ac, bc, cc, fb, gb, zb);
                this.vertex(vertexConsumer, ab + 0.0F, bb + r, cb + 1.0F, ac, bc, cc, hb, ib, zb);
                this.vertex(vertexConsumer, ab + 1.0F, bb + q, cb + 1.0F, ac, bc, cc, jb, kb, zb);
                this.vertex(vertexConsumer, ab + 1.0F, bb + o, cb + 0.0F, ac, bc, cc, lb, mb, zb);
                if (fluidState.canFlowTo(world, pos.up())) {
                    this.vertex(vertexConsumer, ab + 0.0F, bb + p, cb + 0.0F, ac, bc, cc, fb, gb, zb);
                    this.vertex(vertexConsumer, ab + 1.0F, bb + o, cb + 0.0F, ac, bc, cc, lb, mb, zb);
                    this.vertex(vertexConsumer, ab + 1.0F, bb + q, cb + 1.0F, ac, bc, cc, jb, kb, zb);
                    this.vertex(vertexConsumer, ab + 0.0F, bb + r, cb + 1.0F, ac, bc, cc, hb, ib, zb);
                }
            }

            if (bl3) {
                float dc = sprites[0].getMinU();
                float ec = sprites[0].getMaxU();
                float fc = sprites[0].getMinV();
                float gc = sprites[0].getMaxV();
                int hc = this.getLight(world, pos.down());
                float ic = j * f;
                float jc = j * g;
                float kc = j * h;
                this.vertex(vertexConsumer, ab, bb + eb, cb + 1.0F, ic, jc, kc, dc, gc, hc);
                this.vertex(vertexConsumer, ab, bb + eb, cb, ic, jc, kc, dc, fc, hc);
                this.vertex(vertexConsumer, ab + 1.0F, bb + eb, cb, ic, jc, kc, ec, fc, hc);
                this.vertex(vertexConsumer, ab + 1.0F, bb + eb, cb + 1.0F, ic, jc, kc, ec, gc, hc);
            }

            int lc = this.getLight(world, pos);

            for (Direction direction : Direction.Type.HORIZONTAL) {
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

                if (bl8 && !shouldSkipRendering(direction, Math.max(mc, nc), world.getBlockState(pos.offset(direction)))) {
                    BlockPos blockPos = pos.offset(direction);
                    Sprite sprite3 = sprites[1];
                    if (!bl) {
                        Block block = world.getBlockState(blockPos).getBlock();
                        if (block instanceof TranslucentBlock || block instanceof LeavesBlock) {
                            sprite3 = this.waterOverlaySprite;
                        }
                    }

                    float kd = sprite3.getFrameU(0.0F);
                    float ld = sprite3.getFrameU(0.5F);
                    float md = sprite3.getFrameV((1.0F - mc) * 0.5F);
                    float nd = sprite3.getFrameV((1.0F - nc) * 0.5F);
                    float od = sprite3.getFrameV(0.5F);
                    float pd = direction.getAxis() == Direction.Axis.Z ? l : m;
                    float qd = k * pd * f;
                    float rd = k * pd * g;
                    float sd = k * pd * h;
                    this.vertex(vertexConsumer, oc, bb + mc, qc, qd, rd, sd, kd, md, lc);
                    this.vertex(vertexConsumer, pc, bb + nc, rc, qd, rd, sd, ld, nd, lc);
                    this.vertex(vertexConsumer, pc, bb + eb, rc, qd, rd, sd, ld, od, lc);
                    this.vertex(vertexConsumer, oc, bb + eb, qc, qd, rd, sd, kd, od, lc);
                    if (sprite3 != this.waterOverlaySprite) {
                        this.vertex(vertexConsumer, oc, bb + eb, qc, qd, rd, sd, kd, od, lc);
                        this.vertex(vertexConsumer, pc, bb + eb, rc, qd, rd, sd, ld, od, lc);
                        this.vertex(vertexConsumer, pc, bb + nc, rc, qd, rd, sd, ld, nd, lc);
                        this.vertex(vertexConsumer, oc, bb + mc, qc, qd, rd, sd, kd, md, lc);
                    }
                }
            }
        }
    }

    private float calculateFluidHeight(BlockRenderView world, Fluid fluid, float originHeight, float northSouthHeight, float eastWestHeight, BlockPos pos) {
        if (!(eastWestHeight >= 1.0F) && !(northSouthHeight >= 1.0F)) {
            float[] fs = new float[2];
            if (eastWestHeight > 0.0F || northSouthHeight > 0.0F) {
                float f = this.getFluidHeight(world, fluid, pos);
                if (f >= 1.0F) {
                    return 1.0F;
                }

                this.addHeight(fs, f);
            }

            this.addHeight(fs, originHeight);
            this.addHeight(fs, eastWestHeight);
            this.addHeight(fs, northSouthHeight);
            return fs[0] / fs[1];
        } else {
            return 1.0F;
        }
    }

    private void addHeight(float[] weightedAverageHeight, float height) {
        if (height >= 0.8F) {
            weightedAverageHeight[0] += height * 10.0F;
            weightedAverageHeight[1] += 10.0F;
        } else if (height >= 0.0F) {
            weightedAverageHeight[0] += height;
            weightedAverageHeight[1]++;
        }
    }

    private float getFluidHeight(BlockRenderView world, Fluid fluid, BlockPos pos) {
        BlockState blockState = world.getBlockState(pos);
        return this.getFluidHeight(world, fluid, pos, blockState, blockState.getFluidState());
    }

    private float getFluidHeight(BlockRenderView world, Fluid fluid, BlockPos pos, BlockState blockState, FluidState fluidState) {
        if (fluid.matchesType(fluidState.getFluid())) {
            BlockState blockState2 = world.getBlockState(pos.up());
            return fluid.matchesType(blockState2.getFluidState().getFluid()) ? 1.0F : fluidState.getHeight();
        } else {
            return !blockState.isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, float x, float y, float z, float red, float green, float blue, float u, float v, int light) {
        vertexConsumer.vertex(x, y, z).color(red, green, blue, 1.0F).texture(u, v).light(light).normal(0.0F, 1.0F, 0.0F);
    }

    private int getLight(BlockRenderView world, BlockPos pos) {
        int i = WorldRenderer.getLightmapCoordinates(world, pos);
        int j = WorldRenderer.getLightmapCoordinates(world, pos.up());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

