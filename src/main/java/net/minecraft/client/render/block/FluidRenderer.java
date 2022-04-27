package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.TransparentBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.texture.Sprite;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private static final float field_32781 = 0.8888889F;
    private final Sprite[] lavaSprites = new Sprite[2];
    private final Sprite[] waterSprites = new Sprite[2];
    private Sprite waterOverlaySprite;

    protected void onResourceReload() {
        this.lavaSprites[0] = MinecraftClient.getInstance().getBakedModelManager().getBlockModels().getModel(Blocks.LAVA.getDefaultState()).getParticleSprite();
        this.lavaSprites[1] = ModelLoader.LAVA_FLOW.getSprite();
        this.waterSprites[0] = MinecraftClient.getInstance()
            .getBakedModelManager()
            .getBlockModels()
            .getModel(Blocks.WATER.getDefaultState())
            .getParticleSprite();
        this.waterSprites[1] = ModelLoader.WATER_FLOW.getSprite();
        this.waterOverlaySprite = ModelLoader.WATER_OVERLAY.getSprite();
    }

    private static boolean isSameFluid(FluidState a, FluidState b) {
        return b.getFluid().matchesType(a.getFluid());
    }

    private static boolean isSideCovered(BlockView world, Direction direction, float height, BlockPos pos, BlockState state) {
        if (state.isOpaque()) {
            VoxelShape voxelShape = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, height, 1.0);
            VoxelShape voxelShape2 = state.getCullingShape(world, pos);
            return VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    private static boolean isSideCovered(BlockView world, BlockPos pos, Direction direction, float maxDeviation, BlockState state) {
        return isSideCovered(world, direction, maxDeviation, pos.offset(direction), state);
    }

    private static boolean isOppositeSideCovered(BlockView world, BlockPos pos, BlockState state, Direction direction) {
        return isSideCovered(world, direction.getOpposite(), 1.0F, pos, state);
    }

    public static boolean shouldRenderSide(
        BlockRenderView world, BlockPos pos, FluidState fluidState, BlockState blockState, Direction direction, FluidState neighborFluidState
    ) {
        return !isOppositeSideCovered(world, pos, blockState, direction) && !isSameFluid(fluidState, neighborFluidState);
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
        boolean bl3 = shouldRenderSide(world, pos, fluidState, blockState, Direction.DOWN, fluidState2)
            && !isSideCovered(world, pos, Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderSide(world, pos, fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderSide(world, pos, fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderSide(world, pos, fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderSide(world, pos, fluidState, blockState, Direction.EAST, fluidState7);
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

            double d = pos.getX() & 15;
            double e = pos.getY() & 15;
            double ab = pos.getZ() & 15;
            float bb = 0.001F;
            float cb = bl3 ? 0.001F : 0.0F;
            if (bl2 && !isSideCovered(world, pos, Direction.UP, Math.min(Math.min(p, r), Math.min(q, o)), blockState3)) {
                p -= 0.001F;
                r -= 0.001F;
                q -= 0.001F;
                o -= 0.001F;
                Vec3d vec3d = fluidState.getVelocity(world, pos);
                float db;
                float fb;
                float hb;
                float jb;
                float eb;
                float gb;
                float ib;
                float kb;
                if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                    Sprite sprite = sprites[0];
                    db = sprite.getFrameU(0.0);
                    eb = sprite.getFrameV(0.0);
                    fb = db;
                    gb = sprite.getFrameV(16.0);
                    hb = sprite.getFrameU(16.0);
                    ib = gb;
                    jb = hb;
                    kb = eb;
                } else {
                    Sprite sprite2 = sprites[1];
                    float lb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                    float mb = MathHelper.sin(lb) * 0.25F;
                    float nb = MathHelper.cos(lb) * 0.25F;
                    float ob = 8.0F;
                    db = sprite2.getFrameU(8.0F + (-nb - mb) * 16.0F);
                    eb = sprite2.getFrameV(8.0F + (-nb + mb) * 16.0F);
                    fb = sprite2.getFrameU(8.0F + (-nb + mb) * 16.0F);
                    gb = sprite2.getFrameV(8.0F + (nb + mb) * 16.0F);
                    hb = sprite2.getFrameU(8.0F + (nb + mb) * 16.0F);
                    ib = sprite2.getFrameV(8.0F + (nb - mb) * 16.0F);
                    jb = sprite2.getFrameU(8.0F + (nb - mb) * 16.0F);
                    kb = sprite2.getFrameV(8.0F + (-nb - mb) * 16.0F);
                }

                float xb = (db + fb + hb + jb) / 4.0F;
                float yb = (eb + gb + ib + kb) / 4.0F;
                float zb = sprites[0].getWidth() / (sprites[0].getMaxU() - sprites[0].getMinU());
                float ac = sprites[0].getHeight() / (sprites[0].getMaxV() - sprites[0].getMinV());
                float bc = 4.0F / Math.max(ac, zb);
                db = MathHelper.lerp(bc, db, xb);
                fb = MathHelper.lerp(bc, fb, xb);
                hb = MathHelper.lerp(bc, hb, xb);
                jb = MathHelper.lerp(bc, jb, xb);
                eb = MathHelper.lerp(bc, eb, yb);
                gb = MathHelper.lerp(bc, gb, yb);
                ib = MathHelper.lerp(bc, ib, yb);
                kb = MathHelper.lerp(bc, kb, yb);
                int cc = this.getLight(world, pos);
                float dc = k * f;
                float ec = k * g;
                float fc = k * h;
                this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, dc, ec, fc, db, eb, cc);
                this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, dc, ec, fc, fb, gb, cc);
                this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, dc, ec, fc, hb, ib, cc);
                this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, dc, ec, fc, jb, kb, cc);
                if (fluidState.method_15756(world, pos.up())) {
                    this.vertex(vertexConsumer, d + 0.0, e + p, ab + 0.0, dc, ec, fc, db, eb, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + o, ab + 0.0, dc, ec, fc, jb, kb, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + q, ab + 1.0, dc, ec, fc, hb, ib, cc);
                    this.vertex(vertexConsumer, d + 0.0, e + r, ab + 1.0, dc, ec, fc, fb, gb, cc);
                }
            }

            if (bl3) {
                float gc = sprites[0].getMinU();
                float hc = sprites[0].getMaxU();
                float ic = sprites[0].getMinV();
                float jc = sprites[0].getMaxV();
                int kc = this.getLight(world, pos.down());
                float lc = j * f;
                float mc = j * g;
                float nc = j * h;
                this.vertex(vertexConsumer, d, e + cb, ab + 1.0, lc, mc, nc, gc, jc, kc);
                this.vertex(vertexConsumer, d, e + cb, ab, lc, mc, nc, gc, ic, kc);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab, lc, mc, nc, hc, ic, kc);
                this.vertex(vertexConsumer, d + 1.0, e + cb, ab + 1.0, lc, mc, nc, hc, jc, kc);
            }

            int oc = this.getLight(world, pos);

            for (Direction direction : Direction.Type.HORIZONTAL) {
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

                if (bl8 && !isSideCovered(world, pos, direction, Math.max(pc, qc), world.getBlockState(pos.offset(direction)))) {
                    BlockPos blockPos = pos.offset(direction);
                    Sprite sprite3 = sprites[1];
                    if (!bl) {
                        Block block = world.getBlockState(blockPos).getBlock();
                        if (block instanceof TransparentBlock || block instanceof LeavesBlock) {
                            sprite3 = this.waterOverlaySprite;
                        }
                    }

                    float nd = sprite3.getFrameU(0.0);
                    float od = sprite3.getFrameU(8.0);
                    float pd = sprite3.getFrameV((1.0F - pc) * 16.0F * 0.5F);
                    float qd = sprite3.getFrameV((1.0F - qc) * 16.0F * 0.5F);
                    float rd = sprite3.getFrameV(8.0);
                    float sd = direction.getAxis() == Direction.Axis.Z ? l : m;
                    float td = k * sd * f;
                    float ud = k * sd * g;
                    float vd = k * sd * h;
                    this.vertex(vertexConsumer, rc, e + pc, tc, td, ud, vd, nd, pd, oc);
                    this.vertex(vertexConsumer, sc, e + qc, uc, td, ud, vd, od, qd, oc);
                    this.vertex(vertexConsumer, sc, e + cb, uc, td, ud, vd, od, rd, oc);
                    this.vertex(vertexConsumer, rc, e + cb, tc, td, ud, vd, nd, rd, oc);
                    if (sprite3 != this.waterOverlaySprite) {
                        this.vertex(vertexConsumer, rc, e + cb, tc, td, ud, vd, nd, rd, oc);
                        this.vertex(vertexConsumer, sc, e + cb, uc, td, ud, vd, od, rd, oc);
                        this.vertex(vertexConsumer, sc, e + qc, uc, td, ud, vd, od, qd, oc);
                        this.vertex(vertexConsumer, rc, e + pc, tc, td, ud, vd, nd, pd, oc);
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
            return !blockState.getMaterial().isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, double x, double y, double z, float red, float green, float blue, float u, float v, int light) {
        vertexConsumer.vertex(x, y, z).color(red, green, blue, 1.0F).texture(u, v).light(light).normal(0.0F, 1.0F, 0.0F).next();
    }

    private int getLight(BlockRenderView world, BlockPos pos) {
        int i = WorldRenderer.getLightmapCoordinates(world, pos);
        int j = WorldRenderer.getLightmapCoordinates(world, pos.up());
        int k = i & (LightmapTextureManager.MAX_BLOCK_LIGHT_COORDINATE | 15);
        int l = j & (LightmapTextureManager.MAX_BLOCK_LIGHT_COORDINATE | 15);
        int m = i >> 16 & (LightmapTextureManager.MAX_BLOCK_LIGHT_COORDINATE | 15);
        int n = j >> 16 & (LightmapTextureManager.MAX_BLOCK_LIGHT_COORDINATE | 15);
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

