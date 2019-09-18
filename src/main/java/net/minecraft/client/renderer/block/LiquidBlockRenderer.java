package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndBiomeGetter;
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

    public boolean tesselate(BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndBiomeGetter, blockPos);
        float f = (float)(i >> 16 & 255) / 255.0F;
        float g = (float)(i >> 8 & 255) / 255.0F;
        float h = (float)(i & 255) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.DOWN, fluidState) && !isFaceOccluded(blockAndBiomeGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        } else {
            boolean bl8 = false;
            float j = 0.5F;
            float k = 1.0F;
            float l = 0.8F;
            float m = 0.6F;
            float n = this.getWaterHeight(blockAndBiomeGetter, blockPos, fluidState.getType());
            float o = this.getWaterHeight(blockAndBiomeGetter, blockPos.south(), fluidState.getType());
            float p = this.getWaterHeight(blockAndBiomeGetter, blockPos.east().south(), fluidState.getType());
            float q = this.getWaterHeight(blockAndBiomeGetter, blockPos.east(), fluidState.getType());
            double d = (double)blockPos.getX();
            double e = (double)blockPos.getY();
            double r = (double)blockPos.getZ();
            float s = 0.001F;
            float fb;
            float bd;
            float cd;
            float lb;
            float mb;
            float jd;
            float kd;
            float ld;
            float nb;
            if (bl2 && !isFaceOccluded(blockAndBiomeGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
                bl8 = true;
                n -= 0.001F;
                o -= 0.001F;
                p -= 0.001F;
                q -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(blockAndBiomeGetter, blockPos);
                float gb;
                float ib;
                float kb;
                TextureAtlasSprite textureAtlasSprite2;
                float ob;
                float pb;
                float qb;
                float rb;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    textureAtlasSprite2 = textureAtlasSprites[0];
                    fb = textureAtlasSprite2.getU(0.0);
                    gb = textureAtlasSprite2.getV(0.0);
                    bd = fb;
                    ib = textureAtlasSprite2.getV(16.0);
                    cd = textureAtlasSprite2.getU(16.0);
                    kb = ib;
                    lb = cd;
                    mb = gb;
                } else {
                    textureAtlasSprite2 = textureAtlasSprites[1];
                    ob = (float)Mth.atan2(vec3.z, vec3.x) - 1.5707964F;
                    pb = Mth.sin(ob) * 0.25F;
                    qb = Mth.cos(ob) * 0.25F;
                    rb = 8.0F;
                    fb = textureAtlasSprite2.getU((double)(8.0F + (-qb - pb) * 16.0F));
                    gb = textureAtlasSprite2.getV((double)(8.0F + (-qb + pb) * 16.0F));
                    bd = textureAtlasSprite2.getU((double)(8.0F + (-qb + pb) * 16.0F));
                    ib = textureAtlasSprite2.getV((double)(8.0F + (qb + pb) * 16.0F));
                    cd = textureAtlasSprite2.getU((double)(8.0F + (qb + pb) * 16.0F));
                    kb = textureAtlasSprite2.getV((double)(8.0F + (qb - pb) * 16.0F));
                    lb = textureAtlasSprite2.getU((double)(8.0F + (qb - pb) * 16.0F));
                    mb = textureAtlasSprite2.getV((double)(8.0F + (-qb - pb) * 16.0F));
                }

                nb = (fb + bd + cd + lb) / 4.0F;
                ob = (gb + ib + kb + mb) / 4.0F;
                pb = (float)textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
                qb = (float)textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
                rb = 4.0F / Math.max(qb, pb);
                fb = Mth.lerp(rb, fb, nb);
                bd = Mth.lerp(rb, bd, nb);
                cd = Mth.lerp(rb, cd, nb);
                lb = Mth.lerp(rb, lb, nb);
                gb = Mth.lerp(rb, gb, ob);
                ib = Mth.lerp(rb, ib, ob);
                kb = Mth.lerp(rb, kb, ob);
                mb = Mth.lerp(rb, mb, ob);
                int sb = this.getLightColor(blockAndBiomeGetter, blockPos);
                int tb = sb >> 16 & '\uffff';
                int ub = sb & '\uffff';
                jd = 1.0F * f;
                kd = 1.0F * g;
                ld = 1.0F * h;
                bufferBuilder.vertex(d + 0.0, e + (double)n, r + 0.0).color(jd, kd, ld, 1.0F).uv((double)fb, (double)gb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 0.0, e + (double)o, r + 1.0).color(jd, kd, ld, 1.0F).uv((double)bd, (double)ib).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e + (double)p, r + 1.0).color(jd, kd, ld, 1.0F).uv((double)cd, (double)kb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e + (double)q, r + 0.0).color(jd, kd, ld, 1.0F).uv((double)lb, (double)mb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                if (fluidState.shouldRenderBackwardUpFace(blockAndBiomeGetter, blockPos.above())) {
                    bufferBuilder.vertex(d + 0.0, e + (double)n, r + 0.0).color(jd, kd, ld, 1.0F).uv((double)fb, (double)gb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(d + 1.0, e + (double)q, r + 0.0).color(jd, kd, ld, 1.0F).uv((double)lb, (double)mb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(d + 1.0, e + (double)p, r + 1.0).color(jd, kd, ld, 1.0F).uv((double)cd, (double)kb).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(d + 0.0, e + (double)o, r + 1.0).color(jd, kd, ld, 1.0F).uv((double)bd, (double)ib).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                }
            }

            if (bl3) {
                fb = textureAtlasSprites[0].getU0();
                bd = textureAtlasSprites[0].getU1();
                cd = textureAtlasSprites[0].getV0();
                lb = textureAtlasSprites[0].getV1();
                int cc = this.getLightColor(blockAndBiomeGetter, blockPos.below());
                int dc = cc >> 16 & '\uffff';
                int ec = cc & '\uffff';
                mb = 0.5F * f;
                float gc = 0.5F * g;
                nb = 0.5F * h;
                bufferBuilder.vertex(d, e, r + 1.0).color(mb, gc, nb, 1.0F).uv((double)fb, (double)lb).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d, e, r).color(mb, gc, nb, 1.0F).uv((double)fb, (double)cd).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e, r).color(mb, gc, nb, 1.0F).uv((double)bd, (double)cd).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(mb, gc, nb, 1.0F).uv((double)bd, (double)lb).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
                bl8 = true;
            }

            for(int ic = 0; ic < 4; ++ic) {
                double dd;
                double fd;
                double ed;
                double gd;
                Direction direction3;
                boolean bl12;
                if (ic == 0) {
                    bd = n;
                    cd = q;
                    dd = d;
                    ed = d + 1.0;
                    fd = r + 0.0010000000474974513;
                    gd = r + 0.0010000000474974513;
                    direction3 = Direction.NORTH;
                    bl12 = bl4;
                } else if (ic == 1) {
                    bd = p;
                    cd = o;
                    dd = d + 1.0;
                    ed = d;
                    fd = r + 1.0 - 0.0010000000474974513;
                    gd = r + 1.0 - 0.0010000000474974513;
                    direction3 = Direction.SOUTH;
                    bl12 = bl5;
                } else if (ic == 2) {
                    bd = o;
                    cd = n;
                    dd = d + 0.0010000000474974513;
                    ed = d + 0.0010000000474974513;
                    fd = r + 1.0;
                    gd = r;
                    direction3 = Direction.WEST;
                    bl12 = bl6;
                } else {
                    bd = q;
                    cd = p;
                    dd = d + 1.0 - 0.0010000000474974513;
                    ed = d + 1.0 - 0.0010000000474974513;
                    fd = r;
                    gd = r + 1.0;
                    direction3 = Direction.EAST;
                    bl12 = bl7;
                }

                if (bl12 && !isFaceOccluded(blockAndBiomeGetter, blockPos, direction3, Math.max(bd, cd))) {
                    bl8 = true;
                    BlockPos blockPos2 = blockPos.relative(direction3);
                    TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                    if (!bl) {
                        Block block = blockAndBiomeGetter.getBlockState(blockPos2).getBlock();
                        if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                            textureAtlasSprite3 = this.waterOverlay;
                        }
                    }

                    float hd = textureAtlasSprite3.getU(0.0);
                    float id = textureAtlasSprite3.getU(8.0);
                    jd = textureAtlasSprite3.getV((double)((1.0F - bd) * 16.0F * 0.5F));
                    kd = textureAtlasSprite3.getV((double)((1.0F - cd) * 16.0F * 0.5F));
                    ld = textureAtlasSprite3.getV(8.0);
                    int md = this.getLightColor(blockAndBiomeGetter, blockPos2);
                    int nd = md >> 16 & '\uffff';
                    int od = md & '\uffff';
                    float pd = ic < 2 ? 0.8F : 0.6F;
                    float qd = 1.0F * pd * f;
                    float rd = 1.0F * pd * g;
                    float sd = 1.0F * pd * h;
                    bufferBuilder.vertex(dd, e + (double)bd, fd).color(qd, rd, sd, 1.0F).uv((double)hd, (double)jd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(ed, e + (double)cd, gd).color(qd, rd, sd, 1.0F).uv((double)id, (double)kd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(ed, e + 0.0, gd).color(qd, rd, sd, 1.0F).uv((double)id, (double)ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(dd, e + 0.0, fd).color(qd, rd, sd, 1.0F).uv((double)hd, (double)ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    if (textureAtlasSprite3 != this.waterOverlay) {
                        bufferBuilder.vertex(dd, e + 0.0, fd).color(qd, rd, sd, 1.0F).uv((double)hd, (double)ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex(ed, e + 0.0, gd).color(qd, rd, sd, 1.0F).uv((double)id, (double)ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex(ed, e + (double)cd, gd).color(qd, rd, sd, 1.0F).uv((double)id, (double)kd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex(dd, e + (double)bd, fd).color(qd, rd, sd, 1.0F).uv((double)hd, (double)jd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    }
                }
            }

            return bl8;
        }
    }

    private int getLightColor(BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos) {
        int i = blockAndBiomeGetter.getLightColor(blockPos);
        int j = blockAndBiomeGetter.getLightColor(blockPos.above());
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

