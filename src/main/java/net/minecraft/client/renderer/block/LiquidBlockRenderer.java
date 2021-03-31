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

    private static boolean isNeighborSameFluid(BlockGetter blockGetter, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.relative(direction);
        FluidState fluidState2 = blockGetter.getFluidState(blockPos2);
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

    private static boolean isFaceOccludedByNeighbor(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        return isFaceOccludedByState(blockGetter, direction, f, blockPos2, blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction) {
        return isFaceOccludedByState(blockGetter, direction.getOpposite(), 1.0F, blockPos, blockState);
    }

    public static boolean shouldRenderFace(
        BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, FluidState fluidState, BlockState blockState, Direction direction
    ) {
        return !isFaceOccludedBySelf(blockAndTintGetter, blockPos, blockState, direction)
            && !isNeighborSameFluid(blockAndTintGetter, blockPos, direction, fluidState);
    }

    public boolean tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.DOWN)
            && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.NORTH);
        boolean bl5 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.SOUTH);
        boolean bl6 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.WEST);
        boolean bl7 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.EAST);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = blockAndTintGetter.getShade(Direction.DOWN, true);
        float k = blockAndTintGetter.getShade(Direction.UP, true);
        float l = blockAndTintGetter.getShade(Direction.NORTH, true);
        float m = blockAndTintGetter.getShade(Direction.WEST, true);
        float n = this.getWaterHeight(blockAndTintGetter, blockPos, fluidState.getType());
        float o = this.getWaterHeight(blockAndTintGetter, blockPos.south(), fluidState.getType());
        float p = this.getWaterHeight(blockAndTintGetter, blockPos.east().south(), fluidState.getType());
        float q = this.getWaterHeight(blockAndTintGetter, blockPos.east(), fluidState.getType());
        double d = blockPos.getX() & 15;
        double e = blockPos.getY() & 15;
        double r = blockPos.getZ() & 15;
        float s = 0.001F;
        float t = bl3 ? 0.001F : 0.0F;
        if (bl2 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
            float u;
            float w;
            float y;
            float ab;
            float v;
            float x;
            float z;
            float bb;
            if (vec3.x == 0.0 && vec3.z == 0.0) {
                TextureAtlasSprite textureAtlasSprite = textureAtlasSprites[0];
                u = textureAtlasSprite.getU(0.0);
                v = textureAtlasSprite.getV(0.0);
                w = u;
                x = textureAtlasSprite.getV(16.0);
                y = textureAtlasSprite.getU(16.0);
                z = x;
                ab = y;
                bb = v;
            } else {
                TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
                float cb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                float db = Mth.sin(cb) * 0.25F;
                float eb = Mth.cos(cb) * 0.25F;
                float fb = 8.0F;
                u = textureAtlasSprite2.getU(8.0F + (-eb - db) * 16.0F);
                v = textureAtlasSprite2.getV(8.0F + (-eb + db) * 16.0F);
                w = textureAtlasSprite2.getU(8.0F + (-eb + db) * 16.0F);
                x = textureAtlasSprite2.getV(8.0F + (eb + db) * 16.0F);
                y = textureAtlasSprite2.getU(8.0F + (eb + db) * 16.0F);
                z = textureAtlasSprite2.getV(8.0F + (eb - db) * 16.0F);
                ab = textureAtlasSprite2.getU(8.0F + (eb - db) * 16.0F);
                bb = textureAtlasSprite2.getV(8.0F + (-eb - db) * 16.0F);
            }

            float ob = (u + w + y + ab) / 4.0F;
            float pb = (v + x + z + bb) / 4.0F;
            float qb = textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
            float rb = textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
            float sb = 4.0F / Math.max(rb, qb);
            u = Mth.lerp(sb, u, ob);
            w = Mth.lerp(sb, w, ob);
            y = Mth.lerp(sb, y, ob);
            ab = Mth.lerp(sb, ab, ob);
            v = Mth.lerp(sb, v, pb);
            x = Mth.lerp(sb, x, pb);
            z = Mth.lerp(sb, z, pb);
            bb = Mth.lerp(sb, bb, pb);
            int tb = this.getLightColor(blockAndTintGetter, blockPos);
            float ub = k * f;
            float vb = k * g;
            float wb = k * h;
            this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
            this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
            this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
            if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
                this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
                this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
                this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            }
        }

        if (bl3) {
            float xb = textureAtlasSprites[0].getU0();
            float yb = textureAtlasSprites[0].getU1();
            float zb = textureAtlasSprites[0].getV0();
            float ac = textureAtlasSprites[0].getV1();
            int bc = this.getLightColor(blockAndTintGetter, blockPos.below());
            float cc = j * f;
            float dc = j * g;
            float ec = j * h;
            this.vertex(vertexConsumer, d, e + t, r + 1.0, cc, dc, ec, xb, ac, bc);
            this.vertex(vertexConsumer, d, e + t, r, cc, dc, ec, xb, zb, bc);
            this.vertex(vertexConsumer, d + 1.0, e + t, r, cc, dc, ec, yb, zb, bc);
            this.vertex(vertexConsumer, d + 1.0, e + t, r + 1.0, cc, dc, ec, yb, ac, bc);
            bl8 = true;
        }

        for (int fc = 0; fc < 4; fc++) {
            float gc;
            float hc;
            double ic;
            double kc;
            double jc;
            double lc;
            Direction direction;
            boolean bl9;
            if (fc == 0) {
                gc = n;
                hc = q;
                ic = d;
                jc = d + 1.0;
                kc = r + 0.001F;
                lc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (fc == 1) {
                gc = p;
                hc = o;
                ic = d + 1.0;
                jc = d;
                kc = r + 1.0 - 0.001F;
                lc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (fc == 2) {
                gc = o;
                hc = n;
                ic = d + 0.001F;
                jc = d + 0.001F;
                kc = r + 1.0;
                lc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                gc = q;
                hc = p;
                ic = d + 1.0 - 0.001F;
                jc = d + 1.0 - 0.001F;
                kc = r;
                lc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, direction, Math.max(gc, hc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.relative(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                    if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float ed = textureAtlasSprite3.getU(0.0);
                float fd = textureAtlasSprite3.getU(8.0);
                float gd = textureAtlasSprite3.getV((1.0F - gc) * 16.0F * 0.5F);
                float hd = textureAtlasSprite3.getV((1.0F - hc) * 16.0F * 0.5F);
                float id = textureAtlasSprite3.getV(8.0);
                int jd = this.getLightColor(blockAndTintGetter, blockPos2);
                float kd = fc < 2 ? l : m;
                float ld = k * kd * f;
                float md = k * kd * g;
                float nd = k * kd * h;
                this.vertex(vertexConsumer, ic, e + gc, kc, ld, md, nd, ed, gd, jd);
                this.vertex(vertexConsumer, jc, e + hc, lc, ld, md, nd, fd, hd, jd);
                this.vertex(vertexConsumer, jc, e + t, lc, ld, md, nd, fd, id, jd);
                this.vertex(vertexConsumer, ic, e + t, kc, ld, md, nd, ed, id, jd);
                if (textureAtlasSprite3 != this.waterOverlay) {
                    this.vertex(vertexConsumer, ic, e + t, kc, ld, md, nd, ed, id, jd);
                    this.vertex(vertexConsumer, jc, e + t, lc, ld, md, nd, fd, id, jd);
                    this.vertex(vertexConsumer, jc, e + hc, lc, ld, md, nd, fd, hd, jd);
                    this.vertex(vertexConsumer, ic, e + gc, kc, ld, md, nd, ed, gd, jd);
                }
            }
        }

        return bl8;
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

    private float getWaterHeight(BlockGetter blockGetter, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.offset(-(j & 1), 0, -(j >> 1 & 1));
            if (blockGetter.getFluidState(blockPos2.above()).getType().isSame(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = blockGetter.getFluidState(blockPos2);
            if (fluidState.getType().isSame(fluid)) {
                float g = fluidState.getHeight(blockGetter, blockPos2);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!blockGetter.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

