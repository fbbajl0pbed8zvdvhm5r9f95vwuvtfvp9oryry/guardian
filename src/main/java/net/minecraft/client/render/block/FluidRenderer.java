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

    private static boolean isSameFluid(BlockView world, BlockPos pos, Direction side, FluidState state) {
        BlockPos blockPos = pos.offset(side);
        FluidState fluidState = world.getFluidState(blockPos);
        return fluidState.getFluid().matchesType(state.getFluid());
    }

    private static boolean isSideCovered(BlockView world, Direction direction, float f, BlockPos pos, BlockState state) {
        if (state.isOpaque()) {
            VoxelShape voxelShape = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = state.getCullingShape(world, pos);
            return VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    private static boolean isSideCovered(BlockView world, BlockPos pos, Direction direction, float maxDeviation) {
        BlockPos blockPos = pos.offset(direction);
        BlockState blockState = world.getBlockState(blockPos);
        return isSideCovered(world, direction, maxDeviation, blockPos, blockState);
    }

    private static boolean isOppositeSideCovered(BlockView world, BlockPos pos, BlockState state, Direction direction) {
        return isSideCovered(world, direction.getOpposite(), 1.0F, pos, state);
    }

    public static boolean shouldRenderSide(BlockRenderView world, BlockPos pos, FluidState fluidState, BlockState blockState, Direction direction) {
        return !isOppositeSideCovered(world, pos, blockState, direction) && !isSameFluid(world, pos, direction, fluidState);
    }

    public boolean render(BlockRenderView world, BlockPos pos, VertexConsumer vertexConsumer, FluidState state) {
        boolean bl = state.isIn(FluidTags.LAVA);
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        BlockState blockState = world.getBlockState(pos);
        int i = bl ? 16777215 : BiomeColors.getWaterColor(world, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isSameFluid(world, pos, Direction.UP, state);
        boolean bl3 = shouldRenderSide(world, pos, state, blockState, Direction.DOWN) && !isSideCovered(world, pos, Direction.DOWN, 0.8888889F);
        boolean bl4 = shouldRenderSide(world, pos, state, blockState, Direction.NORTH);
        boolean bl5 = shouldRenderSide(world, pos, state, blockState, Direction.SOUTH);
        boolean bl6 = shouldRenderSide(world, pos, state, blockState, Direction.WEST);
        boolean bl7 = shouldRenderSide(world, pos, state, blockState, Direction.EAST);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = world.getBrightness(Direction.DOWN, true);
        float k = world.getBrightness(Direction.UP, true);
        float l = world.getBrightness(Direction.NORTH, true);
        float m = world.getBrightness(Direction.WEST, true);
        float n = this.getNorthWestCornerFluidHeight(world, pos, state.getFluid());
        float o = this.getNorthWestCornerFluidHeight(world, pos.south(), state.getFluid());
        float p = this.getNorthWestCornerFluidHeight(world, pos.east().south(), state.getFluid());
        float q = this.getNorthWestCornerFluidHeight(world, pos.east(), state.getFluid());
        double d = pos.getX() & 15;
        double e = pos.getY() & 15;
        double r = pos.getZ() & 15;
        float s = 0.001F;
        float t = bl3 ? 0.001F : 0.0F;
        if (bl2 && !isSideCovered(world, pos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = state.getVelocity(world, pos);
            float u;
            float w;
            float y;
            float ab;
            float v;
            float x;
            float z;
            float bb;
            if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                Sprite sprite = sprites[0];
                u = sprite.getFrameU(0.0);
                v = sprite.getFrameV(0.0);
                w = u;
                x = sprite.getFrameV(16.0);
                y = sprite.getFrameU(16.0);
                z = x;
                ab = y;
                bb = v;
            } else {
                Sprite sprite2 = sprites[1];
                float cb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float db = MathHelper.sin(cb) * 0.25F;
                float eb = MathHelper.cos(cb) * 0.25F;
                float fb = 8.0F;
                u = sprite2.getFrameU(8.0F + (-eb - db) * 16.0F);
                v = sprite2.getFrameV(8.0F + (-eb + db) * 16.0F);
                w = sprite2.getFrameU(8.0F + (-eb + db) * 16.0F);
                x = sprite2.getFrameV(8.0F + (eb + db) * 16.0F);
                y = sprite2.getFrameU(8.0F + (eb + db) * 16.0F);
                z = sprite2.getFrameV(8.0F + (eb - db) * 16.0F);
                ab = sprite2.getFrameU(8.0F + (eb - db) * 16.0F);
                bb = sprite2.getFrameV(8.0F + (-eb - db) * 16.0F);
            }

            float ob = (u + w + y + ab) / 4.0F;
            float pb = (v + x + z + bb) / 4.0F;
            float qb = sprites[0].getWidth() / (sprites[0].getMaxU() - sprites[0].getMinU());
            float rb = sprites[0].getHeight() / (sprites[0].getMaxV() - sprites[0].getMinV());
            float sb = 4.0F / Math.max(rb, qb);
            u = MathHelper.lerp(sb, u, ob);
            w = MathHelper.lerp(sb, w, ob);
            y = MathHelper.lerp(sb, y, ob);
            ab = MathHelper.lerp(sb, ab, ob);
            v = MathHelper.lerp(sb, v, pb);
            x = MathHelper.lerp(sb, x, pb);
            z = MathHelper.lerp(sb, z, pb);
            bb = MathHelper.lerp(sb, bb, pb);
            int tb = this.getLight(world, pos);
            float ub = k * f;
            float vb = k * g;
            float wb = k * h;
            this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
            this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
            this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
            if (state.method_15756(world, pos.up())) {
                this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
                this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
                this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
                this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            }
        }

        if (bl3) {
            float xb = sprites[0].getMinU();
            float yb = sprites[0].getMaxU();
            float zb = sprites[0].getMinV();
            float ac = sprites[0].getMaxV();
            int bc = this.getLight(world, pos.down());
            float cc = j * f;
            float dc = j * g;
            float ec = j * h;
            this.vertex(vertexConsumer, d, e + t, r + 1.0, cc, dc, ec, xb, ac, bc);
            this.vertex(vertexConsumer, d, e + t, r, cc, dc, ec, xb, zb, bc);
            this.vertex(vertexConsumer, d + 1.0, e + t, r, cc, dc, ec, yb, zb, bc);
            this.vertex(vertexConsumer, d + 1.0, e + t, r + 1.0, cc, dc, ec, yb, ac, bc);
            bl8 = true;
        }

        int fc = this.getLight(world, pos);

        for (int gc = 0; gc < 4; gc++) {
            float hc;
            float ic;
            double jc;
            double lc;
            double kc;
            double mc;
            Direction direction;
            boolean bl9;
            if (gc == 0) {
                hc = n;
                ic = q;
                jc = d;
                kc = d + 1.0;
                lc = r + 0.001F;
                mc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (gc == 1) {
                hc = p;
                ic = o;
                jc = d + 1.0;
                kc = d;
                lc = r + 1.0 - 0.001F;
                mc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (gc == 2) {
                hc = o;
                ic = n;
                jc = d + 0.001F;
                kc = d + 0.001F;
                lc = r + 1.0;
                mc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                hc = q;
                ic = p;
                jc = d + 1.0 - 0.001F;
                kc = d + 1.0 - 0.001F;
                lc = r;
                mc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !isSideCovered(world, pos, direction, Math.max(hc, ic))) {
                bl8 = true;
                BlockPos blockPos = pos.offset(direction);
                Sprite sprite3 = sprites[1];
                if (!bl) {
                    Block block = world.getBlockState(blockPos).getBlock();
                    if (block instanceof TransparentBlock || block instanceof LeavesBlock) {
                        sprite3 = this.waterOverlaySprite;
                    }
                }

                float fd = sprite3.getFrameU(0.0);
                float gd = sprite3.getFrameU(8.0);
                float hd = sprite3.getFrameV((1.0F - hc) * 16.0F * 0.5F);
                float id = sprite3.getFrameV((1.0F - ic) * 16.0F * 0.5F);
                float jd = sprite3.getFrameV(8.0);
                float kd = gc < 2 ? l : m;
                float ld = k * kd * f;
                float md = k * kd * g;
                float nd = k * kd * h;
                this.vertex(vertexConsumer, jc, e + hc, lc, ld, md, nd, fd, hd, fc);
                this.vertex(vertexConsumer, kc, e + ic, mc, ld, md, nd, gd, id, fc);
                this.vertex(vertexConsumer, kc, e + t, mc, ld, md, nd, gd, jd, fc);
                this.vertex(vertexConsumer, jc, e + t, lc, ld, md, nd, fd, jd, fc);
                if (sprite3 != this.waterOverlaySprite) {
                    this.vertex(vertexConsumer, jc, e + t, lc, ld, md, nd, fd, jd, fc);
                    this.vertex(vertexConsumer, kc, e + t, mc, ld, md, nd, gd, jd, fc);
                    this.vertex(vertexConsumer, kc, e + ic, mc, ld, md, nd, gd, id, fc);
                    this.vertex(vertexConsumer, jc, e + hc, lc, ld, md, nd, fd, hd, fc);
                }
            }
        }

        return bl8;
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

    private float getNorthWestCornerFluidHeight(BlockView world, BlockPos pos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos = pos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (world.getFluidState(blockPos.up()).getFluid().matchesType(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = world.getFluidState(blockPos);
            if (fluidState.getFluid().matchesType(fluid)) {
                float g = fluidState.getHeight(world, blockPos);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!world.getBlockState(blockPos).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

