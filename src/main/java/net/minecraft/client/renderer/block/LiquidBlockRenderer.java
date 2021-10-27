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
import net.minecraft.tags.Tag;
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
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, (double)f, 1.0);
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

    public static boolean shouldRenderFace(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, FluidState fluidState, BlockState blockState, Direction direction) {
        return !isFaceOccludedBySelf(blockAndTintGetter, blockPos, blockState, direction) && !isNeighborSameFluid(blockAndTintGetter, blockPos, direction, fluidState);
    }

    public boolean tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, FluidState fluidState) {
        boolean bl = fluidState.is((Tag)FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float f = (float)(i >> 16 & 255) / 255.0F;
        float g = (float)(i >> 8 & 255) / 255.0F;
        float h = (float)(i & 255) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.DOWN) && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.NORTH);
        boolean bl5 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.SOUTH);
        boolean bl6 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.WEST);
        boolean bl7 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.EAST);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        } else {
            boolean bl8 = false;
            float j = blockAndTintGetter.getShade(Direction.DOWN, true);
            float k = blockAndTintGetter.getShade(Direction.UP, true);
            float l = blockAndTintGetter.getShade(Direction.NORTH, true);
            float m = blockAndTintGetter.getShade(Direction.WEST, true);
            float n = this.getWaterHeight(blockAndTintGetter, blockPos, fluidState.getType());
            float o = this.getWaterHeight(blockAndTintGetter, blockPos.south(), fluidState.getType());
            float p = this.getWaterHeight(blockAndTintGetter, blockPos.east().south(), fluidState.getType());
            float q = this.getWaterHeight(blockAndTintGetter, blockPos.east(), fluidState.getType());
            double d = (double)(blockPos.getX() & 15);
            double e = (double)(blockPos.getY() & 15);
            double r = (double)(blockPos.getZ() & 15);
            float s = 0.001F;
            float t = bl3 ? 0.001F : 0.0F;
            float gb;
            float ib;
            float zc;
            float ad;
            float jb;
            float lb;
            float nb;
            float fd;
            float gd;
            if (bl2 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
                bl8 = true;
                n -= 0.001F;
                o -= 0.001F;
                p -= 0.001F;
                q -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
                float hb;
                TextureAtlasSprite textureAtlasSprite2;
                float pb;
                float qb;
                float rb;
                float sb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    textureAtlasSprite2 = textureAtlasSprites[0];
                    gb = textureAtlasSprite2.getU(0.0);
                    hb = textureAtlasSprite2.getV(0.0);
                    ib = gb;
                    jb = textureAtlasSprite2.getV(16.0);
                    zc = textureAtlasSprite2.getU(16.0);
                    lb = jb;
                    ad = zc;
                    nb = hb;
                } else {
                    textureAtlasSprite2 = textureAtlasSprites[1];
                    pb = (float)Mth.atan2(vec3.z, vec3.x) - 1.5707964F;
                    qb = Mth.sin(pb) * 0.25F;
                    rb = Mth.cos(pb) * 0.25F;
                    sb = 8.0F;
                    gb = textureAtlasSprite2.getU((double)(8.0F + (-rb - qb) * 16.0F));
                    hb = textureAtlasSprite2.getV((double)(8.0F + (-rb + qb) * 16.0F));
                    ib = textureAtlasSprite2.getU((double)(8.0F + (-rb + qb) * 16.0F));
                    jb = textureAtlasSprite2.getV((double)(8.0F + (rb + qb) * 16.0F));
                    zc = textureAtlasSprite2.getU((double)(8.0F + (rb + qb) * 16.0F));
                    lb = textureAtlasSprite2.getV((double)(8.0F + (rb - qb) * 16.0F));
                    ad = textureAtlasSprite2.getU((double)(8.0F + (rb - qb) * 16.0F));
                    nb = textureAtlasSprite2.getV((double)(8.0F + (-rb - qb) * 16.0F));
                }

                float ob = (gb + ib + zc + ad) / 4.0F;
                pb = (hb + jb + lb + nb) / 4.0F;
                qb = (float)textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
                rb = (float)textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
                sb = 4.0F / Math.max(rb, qb);
                gb = Mth.lerp(sb, gb, ob);
                ib = Mth.lerp(sb, ib, ob);
                zc = Mth.lerp(sb, zc, ob);
                ad = Mth.lerp(sb, ad, ob);
                hb = Mth.lerp(sb, hb, pb);
                jb = Mth.lerp(sb, jb, pb);
                lb = Mth.lerp(sb, lb, pb);
                nb = Mth.lerp(sb, nb, pb);
                int tb = this.getLightColor(blockAndTintGetter, blockPos);
                float ub = k * f;
                fd = k * g;
                gd = k * h;
                this.vertex(vertexConsumer, d + 0.0, e + (double)n, r + 0.0, ub, fd, gd, gb, hb, tb);
                this.vertex(vertexConsumer, d + 0.0, e + (double)o, r + 1.0, ub, fd, gd, ib, jb, tb);
                this.vertex(vertexConsumer, d + 1.0, e + (double)p, r + 1.0, ub, fd, gd, zc, lb, tb);
                this.vertex(vertexConsumer, d + 1.0, e + (double)q, r + 0.0, ub, fd, gd, ad, nb, tb);
                if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + (double)n, r + 0.0, ub, fd, gd, gb, hb, tb);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)q, r + 0.0, ub, fd, gd, ad, nb, tb);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)p, r + 1.0, ub, fd, gd, zc, lb, tb);
                    this.vertex(vertexConsumer, d + 0.0, e + (double)o, r + 1.0, ub, fd, gd, ib, jb, tb);
                }
            }

            if (bl3) {
                gb = textureAtlasSprites[0].getU0();
                ib = textureAtlasSprites[0].getU1();
                zc = textureAtlasSprites[0].getV0();
                ad = textureAtlasSprites[0].getV1();
                int bc = this.getLightColor(blockAndTintGetter, blockPos.below());
                jb = j * f;
                lb = j * g;
                nb = j * h;
                this.vertex(vertexConsumer, d, e + (double)t, r + 1.0, jb, lb, nb, gb, ad, bc);
                this.vertex(vertexConsumer, d, e + (double)t, r, jb, lb, nb, gb, zc, bc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)t, r, jb, lb, nb, ib, zc, bc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)t, r + 1.0, jb, lb, nb, ib, ad, bc);
                bl8 = true;
            }

            int fc = this.getLightColor(blockAndTintGetter, blockPos);

            for(int gc = 0; gc < 4; ++gc) {
                double bd;
                double dd;
                double cd;
                double ed;
                Direction direction3;
                boolean bl12;
                if (gc == 0) {
                    zc = n;
                    ad = q;
                    bd = d;
                    cd = d + 1.0;
                    dd = r + 0.0010000000474974513;
                    ed = r + 0.0010000000474974513;
                    direction3 = Direction.NORTH;
                    bl12 = bl4;
                } else if (gc == 1) {
                    zc = p;
                    ad = o;
                    bd = d + 1.0;
                    cd = d;
                    dd = r + 1.0 - 0.0010000000474974513;
                    ed = r + 1.0 - 0.0010000000474974513;
                    direction3 = Direction.SOUTH;
                    bl12 = bl5;
                } else if (gc == 2) {
                    zc = o;
                    ad = n;
                    bd = d + 0.0010000000474974513;
                    cd = d + 0.0010000000474974513;
                    dd = r + 1.0;
                    ed = r;
                    direction3 = Direction.WEST;
                    bl12 = bl6;
                } else {
                    zc = q;
                    ad = p;
                    bd = d + 1.0 - 0.0010000000474974513;
                    cd = d + 1.0 - 0.0010000000474974513;
                    dd = r;
                    ed = r + 1.0;
                    direction3 = Direction.EAST;
                    bl12 = bl7;
                }

                if (bl12 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, direction3, Math.max(zc, ad))) {
                    bl8 = true;
                    BlockPos blockPos2 = blockPos.relative(direction3);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                        if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    fd = textureAtlasSprite3.getU(0.0);
                    gd = textureAtlasSprite3.getU(8.0);
                    float hd = textureAtlasSprite3.getV((double)((1.0F - zc) * 16.0F * 0.5F));
                    float id = textureAtlasSprite3.getV((double)((1.0F - ad) * 16.0F * 0.5F));
                    float jd = textureAtlasSprite3.getV(8.0);
                    float kd = gc < 2 ? l : m;
                    float ld = k * kd * f;
                    float md = k * kd * g;
                    float nd = k * kd * h;
                    this.vertex(vertexConsumer, bd, e + (double)zc, dd, ld, md, nd, fd, hd, fc);
                    this.vertex(vertexConsumer, cd, e + (double)ad, ed, ld, md, nd, gd, id, fc);
                    this.vertex(vertexConsumer, cd, e + (double)t, ed, ld, md, nd, gd, jd, fc);
                    this.vertex(vertexConsumer, bd, e + (double)t, dd, ld, md, nd, fd, jd, fc);
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        this.vertex(vertexConsumer, bd, e + (double)t, dd, ld, md, nd, fd, jd, fc);
                        this.vertex(vertexConsumer, cd, e + (double)t, ed, ld, md, nd, gd, jd, fc);
                        this.vertex(vertexConsumer, cd, e + (double)ad, ed, ld, md, nd, gd, id, fc);
                        this.vertex(vertexConsumer, bd, e + (double)zc, dd, ld, md, nd, fd, hd, fc);
                    }
                }
            }

            return bl8;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, double d, double e, double f, float g, float h, float i, float j, float k, int l) {
        vertexConsumer.vertex(d, e, f).color(g, h, i, 1.0F).uv(j, k).uv2(l).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        int i = LevelRenderer.getLightColor(blockAndTintGetter, blockPos);
        int j = LevelRenderer.getLightColor(blockAndTintGetter, blockPos.above());
        int k = i & 255;
        int l = j & 255;
        int m = i >> 16 & 255;
        int n = j >> 16 & 255;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getWaterHeight(BlockGetter blockGetter, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for(int j = 0; j < 4; ++j) {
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
                    ++i;
                }
            } else if (!blockGetter.getBlockState(blockPos2).getMaterial().isSolid()) {
                ++i;
            }
        }

        return f / (float)i;
    }
}

