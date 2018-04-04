package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;

@Environment(EnvType.CLIENT)
public class LiquidRenderer {
    private final TextureAtlasSprite[] lavaSprites = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterSprites = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    public LiquidRenderer() {
        this.reload();
    }

    protected void reload() {
        TextureAtlas textureAtlas = Minecraft.getInstance().getBlocksAtlas();
        this.lavaSprites[0] = textureAtlas.getSprite("minecraft:blocks/lava_still");
        this.lavaSprites[1] = textureAtlas.getSprite("minecraft:blocks/lava_flow");
        this.waterSprites[0] = textureAtlas.getSprite("minecraft:blocks/water_still");
        this.waterSprites[1] = textureAtlas.getSprite("minecraft:blocks/water_flow");
        this.waterOverlay = textureAtlas.getSprite("minecraft:blocks/water_overlay");
    }

    public static boolean isNeighborSameLiquid(BlockLightView blockLightView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockLightView.getBlockState(blockPos2);
        FluidState fluidState2 = blockState.getFluidState();
        if (fluidState2.getFluid() == fluidState.getFluid()) {
            return false;
        } else if (blockState.hasAmbientOcclusion()) {
            VoxelShape voxelShape = LiquidBlock.FULL_LIQUID_SHAPE;
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockLightView, blockPos2);
            return !VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return true;
        }
    }

    public boolean render(BlockLightView blockLightView, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.getFluid() == Fluids.WATER;
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaSprites : this.waterSprites;
        int i = BiomeColors.getWaterColor(blockLightView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = isNeighborSameLiquid(blockLightView, blockPos, Direction.UP, fluidState);
        boolean bl3 = isNeighborSameLiquid(blockLightView, blockPos, Direction.DOWN, fluidState);
        boolean[] bls = new boolean[]{
            isNeighborSameLiquid(blockLightView, blockPos, Direction.NORTH, fluidState),
            isNeighborSameLiquid(blockLightView, blockPos, Direction.SOUTH, fluidState),
            isNeighborSameLiquid(blockLightView, blockPos, Direction.WEST, fluidState),
            isNeighborSameLiquid(blockLightView, blockPos, Direction.EAST, fluidState)
        };
        if (!bl2 && !bl3 && !bls[0] && !bls[1] && !bls[2] && !bls[3]) {
            return false;
        }

        boolean bl4 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getLiquidHeight(blockLightView, blockPos, fluidState.getFluid());
        float o = this.getLiquidHeight(blockLightView, blockPos.south(), fluidState.getFluid());
        float p = this.getLiquidHeight(blockLightView, blockPos.east().south(), fluidState.getFluid());
        float q = this.getLiquidHeight(blockLightView, blockPos.east(), fluidState.getFluid());
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2) {
            bl4 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.m_00507738(blockLightView, blockPos);
            float t;
            float v;
            float x;
            float z;
            float u;
            float w;
            float y;
            float ab;
            if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                TextureAtlasSprite textureAtlasSprite = textureAtlasSprites[0];
                t = textureAtlasSprite.getU(0.0);
                u = textureAtlasSprite.getV(0.0);
                v = t;
                w = textureAtlasSprite.getV(16.0);
                x = textureAtlasSprite.getU(16.0);
                y = w;
                z = x;
                ab = u;
            } else {
                TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
                float bb = (float)MathHelper.fastAtan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float cb = MathHelper.sin(bb) * 0.25F;
                float db = MathHelper.cos(bb) * 0.25F;
                float eb = 8.0F;
                t = textureAtlasSprite2.getU(8.0F + (-db - cb) * 16.0F);
                u = textureAtlasSprite2.getV(8.0F + (-db + cb) * 16.0F);
                v = textureAtlasSprite2.getU(8.0F + (-db + cb) * 16.0F);
                w = textureAtlasSprite2.getV(8.0F + (db + cb) * 16.0F);
                x = textureAtlasSprite2.getU(8.0F + (db + cb) * 16.0F);
                y = textureAtlasSprite2.getV(8.0F + (db - cb) * 16.0F);
                z = textureAtlasSprite2.getU(8.0F + (db - cb) * 16.0F);
                ab = textureAtlasSprite2.getV(8.0F + (-db - cb) * 16.0F);
            }

            int nb = this.getLightColor(blockLightView, blockPos);
            int ob = nb >> 16 & 65535;
            int pb = nb & 65535;
            float qb = 1.0F * f;
            float rb = 1.0F * g;
            float sb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(t, u).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(v, w).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(x, y).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(z, ab).texture(ob, pb).nextVertex();
            if (fluidState.shouldRenderBackwardUpFace(blockLightView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(t, u).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(z, ab).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(x, y).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(v, w).texture(ob, pb).nextVertex();
            }
        }

        if (bl3) {
            float tb = textureAtlasSprites[0].getUMin();
            float ub = textureAtlasSprites[0].getUMax();
            float vb = textureAtlasSprites[0].getVMin();
            float wb = textureAtlasSprites[0].getVMax();
            int xb = this.getLightColor(blockLightView, blockPos.down());
            int yb = xb >> 16 & 65535;
            int zb = xb & 65535;
            bufferBuilder.vertex(d, e, r + 1.0).color(0.5F, 0.5F, 0.5F, 1.0F).texture(tb, wb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d, e, r).color(0.5F, 0.5F, 0.5F, 1.0F).texture(tb, vb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r).color(0.5F, 0.5F, 0.5F, 1.0F).texture(ub, vb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(0.5F, 0.5F, 0.5F, 1.0F).texture(ub, wb).texture(yb, zb).nextVertex();
            bl4 = true;
        }

        for (int ac = 0; ac < 4; ac++) {
            int bc = 0;
            int cc = 0;
            if (ac == 0) {
                cc--;
            }

            if (ac == 1) {
                cc++;
            }

            if (ac == 2) {
                bc--;
            }

            if (ac == 3) {
                bc++;
            }

            BlockPos blockPos2 = blockPos.add(bc, 0, cc);
            TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
            if (!bl) {
                Block block = blockLightView.getBlockState(blockPos2).getBlock();
                if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                    textureAtlasSprite3 = this.waterOverlay;
                }
            }

            if (bls[ac]) {
                float dc;
                float ec;
                double fc;
                double hc;
                double gc;
                double ic;
                if (ac == 0) {
                    dc = n;
                    ec = q;
                    fc = d;
                    gc = d + 1.0;
                    hc = r + 0.001F;
                    ic = r + 0.001F;
                } else if (ac == 1) {
                    dc = p;
                    ec = o;
                    fc = d + 1.0;
                    gc = d;
                    hc = r + 1.0 - 0.001F;
                    ic = r + 1.0 - 0.001F;
                } else if (ac == 2) {
                    dc = o;
                    ec = n;
                    fc = d + 0.001F;
                    gc = d + 0.001F;
                    hc = r + 1.0;
                    ic = r;
                } else {
                    dc = q;
                    ec = p;
                    fc = d + 1.0 - 0.001F;
                    gc = d + 1.0 - 0.001F;
                    hc = r;
                    ic = r + 1.0;
                }

                bl4 = true;
                float bd = textureAtlasSprite3.getU(0.0);
                float cd = textureAtlasSprite3.getU(8.0);
                float dd = textureAtlasSprite3.getV((1.0F - dc) * 16.0F * 0.5F);
                float ed = textureAtlasSprite3.getV((1.0F - ec) * 16.0F * 0.5F);
                float fd = textureAtlasSprite3.getV(8.0);
                int gd = this.getLightColor(blockLightView, blockPos2);
                int hd = gd >> 16 & 65535;
                int id = gd & 65535;
                float jd = ac < 2 ? 0.8F : 0.6F;
                float kd = 1.0F * jd * f;
                float ld = 1.0F * jd * g;
                float md = 1.0F * jd * h;
                bufferBuilder.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture(hd, id).nextVertex();
                bufferBuilder.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture(hd, id).nextVertex();
                bufferBuilder.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture(hd, id).nextVertex();
                bufferBuilder.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture(hd, id).nextVertex();
                if (textureAtlasSprite3 != this.waterOverlay) {
                    bufferBuilder.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture(hd, id).nextVertex();
                }
            }
        }

        return bl4;
    }

    private int getLightColor(BlockLightView blockLightView, BlockPos blockPos) {
        int i = blockLightView.getLightColor(blockPos, 0);
        int j = blockLightView.getLightColor(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getLiquidHeight(BlockLightView blockLightView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (blockLightView.getFluidState(blockPos2.up()).getFluid() == fluid) {
                return 1.0F;
            }

            BlockState blockState = blockLightView.getBlockState(blockPos2);
            FluidState fluidState = blockState.getFluidState();
            if (fluidState.getFluid() == fluid) {
                if (!fluidState.isSource() && !(fluidState.getHeight() >= 0.8F)) {
                    f += fluidState.getHeight();
                    i++;
                } else {
                    f += fluidState.getHeight() * 10.0F;
                    i += 10;
                }
            } else if (!blockState.getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

