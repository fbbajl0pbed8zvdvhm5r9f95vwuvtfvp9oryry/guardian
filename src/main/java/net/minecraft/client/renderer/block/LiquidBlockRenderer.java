package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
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
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class LiquidBlockRenderer {
    private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    protected void setupSprites() {
        TextureAtlas textureAtlas = Minecraft.getInstance().getTextureAtlas();
        this.lavaIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.LAVA.defaultBlockState()).getParticleIcon();
        this.lavaIcons[1] = textureAtlas.getSprite(ModelBakery.LAVA_FLOW);
        this.waterIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        this.waterIcons[1] = textureAtlas.getSprite(ModelBakery.WATER_FLOW);
        this.waterOverlay = textureAtlas.getSprite(ModelBakery.WATER_OVERLAY);
    }

    private static boolean isNeighborSameFluid(BlockGetter blockGetter, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.relative(direction);
        FluidState fluidState2 = blockGetter.getFluidState(blockPos2);
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccluded(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        if (blockState.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, (double)f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockGetter, blockPos2);
            return Shapes.blockOccudes(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float f = (float)(i >> 16 & 255) / 255.0F;
        float g = (float)(i >> 8 & 255) / 255.0F;
        float h = (float)(i & 255) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.DOWN, fluidState) && !isFaceOccluded(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        } else {
            boolean bl8 = false;
            float j = 0.5F;
            float k = 1.0F;
            float l = 0.8F;
            float m = 0.6F;
            float n = this.getWaterHeight(blockAndTintGetter, blockPos, fluidState.getType());
            float o = this.getWaterHeight(blockAndTintGetter, blockPos.south(), fluidState.getType());
            float p = this.getWaterHeight(blockAndTintGetter, blockPos.east().south(), fluidState.getType());
            float q = this.getWaterHeight(blockAndTintGetter, blockPos.east(), fluidState.getType());
            double d = (double)(blockPos.getX() & 15);
            double e = (double)(blockPos.getY() & 15);
            double r = (double)(blockPos.getZ() & 15);
            float s = 0.001F;
            float fb;
            float xc;
            float yc;
            float lb;
            float ib;
            float kb;
            float mb;
            float dd;
            float ed;
            float fd;
            if (bl2 && !isFaceOccluded(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
                bl8 = true;
                n -= 0.001F;
                o -= 0.001F;
                p -= 0.001F;
                q -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
                float gb;
                TextureAtlasSprite textureAtlasSprite2;
                float ob;
                float pb;
                float qb;
                float rb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    textureAtlasSprite2 = textureAtlasSprites[0];
                    fb = textureAtlasSprite2.getU(0.0);
                    gb = textureAtlasSprite2.getV(0.0);
                    xc = fb;
                    ib = textureAtlasSprite2.getV(16.0);
                    yc = textureAtlasSprite2.getU(16.0);
                    kb = ib;
                    lb = yc;
                    mb = gb;
                } else {
                    textureAtlasSprite2 = textureAtlasSprites[1];
                    ob = (float)Mth.atan2(vec3.z, vec3.x) - 1.5707964F;
                    pb = Mth.sin(ob) * 0.25F;
                    qb = Mth.cos(ob) * 0.25F;
                    rb = 8.0F;
                    fb = textureAtlasSprite2.getU((double)(8.0F + (-qb - pb) * 16.0F));
                    gb = textureAtlasSprite2.getV((double)(8.0F + (-qb + pb) * 16.0F));
                    xc = textureAtlasSprite2.getU((double)(8.0F + (-qb + pb) * 16.0F));
                    ib = textureAtlasSprite2.getV((double)(8.0F + (qb + pb) * 16.0F));
                    yc = textureAtlasSprite2.getU((double)(8.0F + (qb + pb) * 16.0F));
                    kb = textureAtlasSprite2.getV((double)(8.0F + (qb - pb) * 16.0F));
                    lb = textureAtlasSprite2.getU((double)(8.0F + (qb - pb) * 16.0F));
                    mb = textureAtlasSprite2.getV((double)(8.0F + (-qb - pb) * 16.0F));
                }

                float nb = (fb + xc + yc + lb) / 4.0F;
                ob = (gb + ib + kb + mb) / 4.0F;
                pb = (float)textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
                qb = (float)textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
                rb = 4.0F / Math.max(qb, pb);
                fb = Mth.lerp(rb, fb, nb);
                xc = Mth.lerp(rb, xc, nb);
                yc = Mth.lerp(rb, yc, nb);
                lb = Mth.lerp(rb, lb, nb);
                gb = Mth.lerp(rb, gb, ob);
                ib = Mth.lerp(rb, ib, ob);
                kb = Mth.lerp(rb, kb, ob);
                mb = Mth.lerp(rb, mb, ob);
                int sb = this.getLightColor(blockAndTintGetter, blockPos);
                dd = 1.0F * f;
                ed = 1.0F * g;
                fd = 1.0F * h;
                this.vertex(vertexConsumer, d + 0.0, e + (double)n, r + 0.0, dd, ed, fd, fb, gb, sb);
                this.vertex(vertexConsumer, d + 0.0, e + (double)o, r + 1.0, dd, ed, fd, xc, ib, sb);
                this.vertex(vertexConsumer, d + 1.0, e + (double)p, r + 1.0, dd, ed, fd, yc, kb, sb);
                this.vertex(vertexConsumer, d + 1.0, e + (double)q, r + 0.0, dd, ed, fd, lb, mb, sb);
                if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + (double)n, r + 0.0, dd, ed, fd, fb, gb, sb);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)q, r + 0.0, dd, ed, fd, lb, mb, sb);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)p, r + 1.0, dd, ed, fd, yc, kb, sb);
                    this.vertex(vertexConsumer, d + 0.0, e + (double)o, r + 1.0, dd, ed, fd, xc, ib, sb);
                }
            }

            if (bl3) {
                fb = textureAtlasSprites[0].getU0();
                xc = textureAtlasSprites[0].getU1();
                yc = textureAtlasSprites[0].getV0();
                lb = textureAtlasSprites[0].getV1();
                int ac = this.getLightColor(blockAndTintGetter, blockPos.below());
                ib = 0.5F * f;
                kb = 0.5F * g;
                mb = 0.5F * h;
                this.vertex(vertexConsumer, d, e, r + 1.0, ib, kb, mb, fb, lb, ac);
                this.vertex(vertexConsumer, d, e, r, ib, kb, mb, fb, yc, ac);
                this.vertex(vertexConsumer, d + 1.0, e, r, ib, kb, mb, xc, yc, ac);
                this.vertex(vertexConsumer, d + 1.0, e, r + 1.0, ib, kb, mb, xc, lb, ac);
                bl8 = true;
            }

            for(int ec = 0; ec < 4; ++ec) {
                double zc;
                double bd;
                double ad;
                double cd;
                Direction direction3;
                boolean bl12;
                if (ec == 0) {
                    xc = n;
                    yc = q;
                    zc = d;
                    ad = d + 1.0;
                    bd = r + 0.0010000000474974513;
                    cd = r + 0.0010000000474974513;
                    direction3 = Direction.NORTH;
                    bl12 = bl4;
                } else if (ec == 1) {
                    xc = p;
                    yc = o;
                    zc = d + 1.0;
                    ad = d;
                    bd = r + 1.0 - 0.0010000000474974513;
                    cd = r + 1.0 - 0.0010000000474974513;
                    direction3 = Direction.SOUTH;
                    bl12 = bl5;
                } else if (ec == 2) {
                    xc = o;
                    yc = n;
                    zc = d + 0.0010000000474974513;
                    ad = d + 0.0010000000474974513;
                    bd = r + 1.0;
                    cd = r;
                    direction3 = Direction.WEST;
                    bl12 = bl6;
                } else {
                    xc = q;
                    yc = p;
                    zc = d + 1.0 - 0.0010000000474974513;
                    ad = d + 1.0 - 0.0010000000474974513;
                    bd = r;
                    cd = r + 1.0;
                    direction3 = Direction.EAST;
                    bl12 = bl7;
                }

                if (bl12 && !isFaceOccluded(blockAndTintGetter, blockPos, direction3, Math.max(xc, yc))) {
                    bl8 = true;
                    BlockPos blockPos2 = blockPos.relative(direction3);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                        if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    dd = textureAtlasSprite3.getU(0.0);
                    ed = textureAtlasSprite3.getU(8.0);
                    fd = textureAtlasSprite3.getV((double)((1.0F - xc) * 16.0F * 0.5F));
                    float gd = textureAtlasSprite3.getV((double)((1.0F - yc) * 16.0F * 0.5F));
                    float hd = textureAtlasSprite3.getV(8.0);
                    int id = this.getLightColor(blockAndTintGetter, blockPos2);
                    float jd = ec < 2 ? 0.8F : 0.6F;
                    float kd = 1.0F * jd * f;
                    float ld = 1.0F * jd * g;
                    float md = 1.0F * jd * h;
                    this.vertex(vertexConsumer, zc, e + (double)xc, bd, kd, ld, md, dd, fd, id);
                    this.vertex(vertexConsumer, ad, e + (double)yc, cd, kd, ld, md, ed, gd, id);
                    this.vertex(vertexConsumer, ad, e + 0.0, cd, kd, ld, md, ed, hd, id);
                    this.vertex(vertexConsumer, zc, e + 0.0, bd, kd, ld, md, dd, hd, id);
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        this.vertex(vertexConsumer, zc, e + 0.0, bd, kd, ld, md, dd, hd, id);
                        this.vertex(vertexConsumer, ad, e + 0.0, cd, kd, ld, md, ed, hd, id);
                        this.vertex(vertexConsumer, ad, e + (double)yc, cd, kd, ld, md, ed, gd, id);
                        this.vertex(vertexConsumer, zc, e + (double)xc, bd, kd, ld, md, dd, fd, id);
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

