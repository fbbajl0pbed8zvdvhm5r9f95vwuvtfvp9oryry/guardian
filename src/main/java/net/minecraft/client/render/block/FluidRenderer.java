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
        this.lavaSprites[0] = MinecraftClient.getInstance().getBakedModelManager().getBlockStateMaps().getModel(Blocks.LAVA.getDefaultState()).getSprite();
        this.lavaSprites[1] = spriteAtlasTexture.getSprite(ModelLoader.LAVA_FLOW);
        this.waterSprites[0] = MinecraftClient.getInstance().getBakedModelManager().getBlockStateMaps().getModel(Blocks.WATER.getDefaultState()).getSprite();
        this.waterSprites[1] = spriteAtlasTexture.getSprite(ModelLoader.WATER_FLOW);
        this.waterOverlaySprite = spriteAtlasTexture.getSprite(ModelLoader.WATER_OVERLAY);
    }

    private static boolean isSameFluid(BlockView blockView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        FluidState fluidState2 = blockView.getFluidState(blockPos2);
        return fluidState2.getFluid().matchesType(fluidState.getFluid());
    }

    private static boolean method_3344(BlockView blockView, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockView.getBlockState(blockPos2);
        if (blockState.isOpaque()) {
            VoxelShape voxelShape = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.getCullingShape(blockView, blockPos2);
            return VoxelShapes.method_1083(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean tesselate(BlockRenderView blockRenderView, BlockPos blockPos, VertexConsumer vertexConsumer, FluidState fluidState) {
        boolean bl = fluidState.matches(FluidTags.LAVA);
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(blockRenderView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isSameFluid(blockRenderView, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isSameFluid(blockRenderView, blockPos, Direction.DOWN, fluidState)
            && !method_3344(blockRenderView, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isSameFluid(blockRenderView, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isSameFluid(blockRenderView, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isSameFluid(blockRenderView, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isSameFluid(blockRenderView, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getNorthWestCornerFluidHeight(blockRenderView, blockPos, fluidState.getFluid());
        float o = this.getNorthWestCornerFluidHeight(blockRenderView, blockPos.south(), fluidState.getFluid());
        float p = this.getNorthWestCornerFluidHeight(blockRenderView, blockPos.east().south(), fluidState.getFluid());
        float q = this.getNorthWestCornerFluidHeight(blockRenderView, blockPos.east(), fluidState.getFluid());
        double d = blockPos.getX() & 15;
        double e = blockPos.getY() & 15;
        double r = blockPos.getZ() & 15;
        float s = 0.001F;
        if (bl2 && !method_3344(blockRenderView, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.getVelocity(blockRenderView, blockPos);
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
                t = sprite.getU(0.0);
                u = sprite.getV(0.0);
                v = t;
                w = sprite.getV(16.0);
                x = sprite.getU(16.0);
                y = w;
                z = x;
                ab = u;
            } else {
                Sprite sprite2 = sprites[1];
                float bb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float cb = MathHelper.sin(bb) * 0.25F;
                float db = MathHelper.cos(bb) * 0.25F;
                float eb = 8.0F;
                t = sprite2.getU(8.0F + (-db - cb) * 16.0F);
                u = sprite2.getV(8.0F + (-db + cb) * 16.0F);
                v = sprite2.getU(8.0F + (-db + cb) * 16.0F);
                w = sprite2.getV(8.0F + (db + cb) * 16.0F);
                x = sprite2.getU(8.0F + (db + cb) * 16.0F);
                y = sprite2.getV(8.0F + (db - cb) * 16.0F);
                z = sprite2.getU(8.0F + (db - cb) * 16.0F);
                ab = sprite2.getV(8.0F + (-db - cb) * 16.0F);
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
            int sb = this.method_3343(blockRenderView, blockPos);
            float tb = 1.0F * f;
            float ub = 1.0F * g;
            float vb = 1.0F * h;
            this.method_23072(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
            this.method_23072(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            this.method_23072(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
            this.method_23072(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
            if (fluidState.method_15756(blockRenderView, blockPos.up())) {
                this.method_23072(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
                this.method_23072(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
                this.method_23072(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
                this.method_23072(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            }
        }

        if (bl3) {
            float wb = sprites[0].getMinU();
            float xb = sprites[0].getMaxU();
            float yb = sprites[0].getMinV();
            float zb = sprites[0].getMaxV();
            int ac = this.method_3343(blockRenderView, blockPos.method_10074());
            float bc = 0.5F * f;
            float cc = 0.5F * g;
            float dc = 0.5F * h;
            this.method_23072(vertexConsumer, d, e, r + 1.0, bc, cc, dc, wb, zb, ac);
            this.method_23072(vertexConsumer, d, e, r, bc, cc, dc, wb, yb, ac);
            this.method_23072(vertexConsumer, d + 1.0, e, r, bc, cc, dc, xb, yb, ac);
            this.method_23072(vertexConsumer, d + 1.0, e, r + 1.0, bc, cc, dc, xb, zb, ac);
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

            if (bl9 && !method_3344(blockRenderView, blockPos, direction, Math.max(fc, gc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                Sprite sprite3 = sprites[1];
                if (!bl) {
                    Block block = blockRenderView.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        sprite3 = this.waterOverlaySprite;
                    }
                }

                float dd = sprite3.getU(0.0);
                float ed = sprite3.getU(8.0);
                float fd = sprite3.getV((1.0F - fc) * 16.0F * 0.5F);
                float gd = sprite3.getV((1.0F - gc) * 16.0F * 0.5F);
                float hd = sprite3.getV(8.0);
                int id = this.method_3343(blockRenderView, blockPos2);
                float jd = ec < 2 ? 0.8F : 0.6F;
                float kd = 1.0F * jd * f;
                float ld = 1.0F * jd * g;
                float md = 1.0F * jd * h;
                this.method_23072(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                this.method_23072(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                this.method_23072(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                this.method_23072(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                if (sprite3 != this.waterOverlaySprite) {
                    this.method_23072(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                    this.method_23072(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                    this.method_23072(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                    this.method_23072(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                }
            }
        }

        return bl8;
    }

    private void method_23072(VertexConsumer vertexConsumer, double d, double e, double f, float g, float h, float i, float j, float k, int l) {
        vertexConsumer.vertex(d, e, f).color(g, h, i, 1.0F).texture(j, k).light(l).normal(0.0F, 1.0F, 0.0F).next();
    }

    private int method_3343(BlockRenderView blockRenderView, BlockPos blockPos) {
        int i = blockRenderView.getLightmapCoordinates(blockPos);
        int j = blockRenderView.getLightmapCoordinates(blockPos.up());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getNorthWestCornerFluidHeight(BlockView blockView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (blockView.getFluidState(blockPos2.up()).getFluid().matchesType(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = blockView.getFluidState(blockPos2);
            if (fluidState.getFluid().matchesType(fluid)) {
                float g = fluidState.getHeight(blockView, blockPos2);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!blockView.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

