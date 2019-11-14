package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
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
    private final Sprite[] lavaSprites = new Sprite[2];
    private final Sprite[] waterSprites = new Sprite[2];
    private Sprite waterOverlaySprite;

    protected void onResourceReload() {
        SpriteAtlasTexture spriteAtlasTexture = MinecraftClient.getInstance().getSpriteAtlas();
        this.lavaSprites[0] = MinecraftClient.getInstance().getBakedModelManager().getBlockModels().getModel(Blocks.LAVA.getDefaultState()).getSprite();
        this.lavaSprites[1] = spriteAtlasTexture.getSprite(ModelLoader.LAVA_FLOW);
        this.waterSprites[0] = MinecraftClient.getInstance().getBakedModelManager().getBlockModels().getModel(Blocks.WATER.getDefaultState()).getSprite();
        this.waterSprites[1] = spriteAtlasTexture.getSprite(ModelLoader.WATER_FLOW);
        this.waterOverlaySprite = spriteAtlasTexture.getSprite(ModelLoader.WATER_OVERLAY);
    }

    private static boolean isSameFluid(BlockView world, BlockPos pos, Direction side, FluidState state) {
        BlockPos blockPos = pos.offset(side);
        FluidState fluidState = world.getFluidState(blockPos);
        return fluidState.getFluid().matchesType(state.getFluid());
    }

    private static boolean isSideCovered(BlockView world, BlockPos pos, Direction direction, float maxDeviation) {
        BlockPos blockPos = pos.offset(direction);
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.isOpaque()) {
            VoxelShape voxelShape = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, maxDeviation, 1.0);
            VoxelShape voxelShape2 = blockState.getCullingShape(world, blockPos);
            return VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean render(BlockRenderView world, BlockPos pos, VertexConsumer vertexConsumer, FluidState state) {
        boolean bl = state.matches(FluidTags.LAVA);
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(world, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isSameFluid(world, pos, Direction.UP, state);
        boolean bl3 = !isSameFluid(world, pos, Direction.DOWN, state) && !isSideCovered(world, pos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isSameFluid(world, pos, Direction.NORTH, state);
        boolean bl5 = !isSameFluid(world, pos, Direction.SOUTH, state);
        boolean bl6 = !isSameFluid(world, pos, Direction.WEST, state);
        boolean bl7 = !isSameFluid(world, pos, Direction.EAST, state);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getNorthWestCornerFluidHeight(world, pos, state.getFluid());
        float o = this.getNorthWestCornerFluidHeight(world, pos.south(), state.getFluid());
        float p = this.getNorthWestCornerFluidHeight(world, pos.east().south(), state.getFluid());
        float q = this.getNorthWestCornerFluidHeight(world, pos.east(), state.getFluid());
        double d = pos.getX() & 15;
        double e = pos.getY() & 15;
        double r = pos.getZ() & 15;
        float s = 0.001F;
        if (bl2 && !isSideCovered(world, pos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = state.getVelocity(world, pos);
            float t;
            float v;
            float x;
            float z;
            float u;
            float w;
            float y;
            float ab;
            if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                Sprite sprite = sprites[0];
                t = sprite.getFrameU(0.0);
                u = sprite.getFrameV(0.0);
                v = t;
                w = sprite.getFrameV(16.0);
                x = sprite.getFrameU(16.0);
                y = w;
                z = x;
                ab = u;
            } else {
                Sprite sprite2 = sprites[1];
                float bb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float cb = MathHelper.sin(bb) * 0.25F;
                float db = MathHelper.cos(bb) * 0.25F;
                float eb = 8.0F;
                t = sprite2.getFrameU(8.0F + (-db - cb) * 16.0F);
                u = sprite2.getFrameV(8.0F + (-db + cb) * 16.0F);
                v = sprite2.getFrameU(8.0F + (-db + cb) * 16.0F);
                w = sprite2.getFrameV(8.0F + (db + cb) * 16.0F);
                x = sprite2.getFrameU(8.0F + (db + cb) * 16.0F);
                y = sprite2.getFrameV(8.0F + (db - cb) * 16.0F);
                z = sprite2.getFrameU(8.0F + (db - cb) * 16.0F);
                ab = sprite2.getFrameV(8.0F + (-db - cb) * 16.0F);
            }

            float nb = (t + v + x + z) / 4.0F;
            float ob = (u + w + y + ab) / 4.0F;
            float pb = sprites[0].getWidth() / (sprites[0].getMaxU() - sprites[0].getMinU());
            float qb = sprites[0].getHeight() / (sprites[0].getMaxV() - sprites[0].getMinV());
            float rb = 4.0F / Math.max(qb, pb);
            t = MathHelper.lerp(rb, t, nb);
            v = MathHelper.lerp(rb, v, nb);
            x = MathHelper.lerp(rb, x, nb);
            z = MathHelper.lerp(rb, z, nb);
            u = MathHelper.lerp(rb, u, ob);
            w = MathHelper.lerp(rb, w, ob);
            y = MathHelper.lerp(rb, y, ob);
            ab = MathHelper.lerp(rb, ab, ob);
            int sb = this.getLight(world, pos);
            float tb = 1.0F * f;
            float ub = 1.0F * g;
            float vb = 1.0F * h;
            this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
            this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
            this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
            if (state.method_15756(world, pos.up())) {
                this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
                this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
                this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
                this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            }
        }

        if (bl3) {
            float wb = sprites[0].getMinU();
            float xb = sprites[0].getMaxU();
            float yb = sprites[0].getMinV();
            float zb = sprites[0].getMaxV();
            int ac = this.getLight(world, pos.method_10074());
            float bc = 0.5F * f;
            float cc = 0.5F * g;
            float dc = 0.5F * h;
            this.vertex(vertexConsumer, d, e, r + 1.0, bc, cc, dc, wb, zb, ac);
            this.vertex(vertexConsumer, d, e, r, bc, cc, dc, wb, yb, ac);
            this.vertex(vertexConsumer, d + 1.0, e, r, bc, cc, dc, xb, yb, ac);
            this.vertex(vertexConsumer, d + 1.0, e, r + 1.0, bc, cc, dc, xb, zb, ac);
            bl8 = true;
        }

        for (int ec = 0; ec < 4; ec++) {
            float fc;
            float gc;
            double hc;
            double jc;
            double ic;
            double kc;
            Direction direction;
            boolean bl9;
            if (ec == 0) {
                fc = n;
                gc = q;
                hc = d;
                ic = d + 1.0;
                jc = r + 0.001F;
                kc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (ec == 1) {
                fc = p;
                gc = o;
                hc = d + 1.0;
                ic = d;
                jc = r + 1.0 - 0.001F;
                kc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (ec == 2) {
                fc = o;
                gc = n;
                hc = d + 0.001F;
                ic = d + 0.001F;
                jc = r + 1.0;
                kc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                fc = q;
                gc = p;
                hc = d + 1.0 - 0.001F;
                ic = d + 1.0 - 0.001F;
                jc = r;
                kc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !isSideCovered(world, pos, direction, Math.max(fc, gc))) {
                bl8 = true;
                BlockPos blockPos = pos.offset(direction);
                Sprite sprite3 = sprites[1];
                if (!bl) {
                    Block block = world.getBlockState(blockPos).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        sprite3 = this.waterOverlaySprite;
                    }
                }

                float dd = sprite3.getFrameU(0.0);
                float ed = sprite3.getFrameU(8.0);
                float fd = sprite3.getFrameV((1.0F - fc) * 16.0F * 0.5F);
                float gd = sprite3.getFrameV((1.0F - gc) * 16.0F * 0.5F);
                float hd = sprite3.getFrameV(8.0);
                int id = this.getLight(world, blockPos);
                float jd = ec < 2 ? 0.8F : 0.6F;
                float kd = 1.0F * jd * f;
                float ld = 1.0F * jd * g;
                float md = 1.0F * jd * h;
                this.vertex(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                this.vertex(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                this.vertex(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                this.vertex(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                if (sprite3 != this.waterOverlaySprite) {
                    this.vertex(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                    this.vertex(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                    this.vertex(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                    this.vertex(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                }
            }
        }

        return bl8;
    }

    private void vertex(VertexConsumer vertexConsumer, double x, double y, double z, float red, float green, float blue, float u, float v, int light) {
        vertexConsumer.vertex(x, y, z).color(red, green, blue, 1.0F).texture(u, v).light(light).normal(0.0F, 1.0F, 0.0F).next();
    }

    private int getLight(BlockRenderView world, BlockPos pos) {
        int i = WorldRenderer.method_23794(world, pos);
        int j = WorldRenderer.method_23794(world, pos.up());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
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

