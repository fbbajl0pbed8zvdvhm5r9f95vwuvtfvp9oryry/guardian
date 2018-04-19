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
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;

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

    public static boolean isNeighborSameLiquid(BlockView blockView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockView.getBlockState(blockPos2);
        FluidState fluidState2 = blockState.getFluidState();
        if (fluidState2.getFluid() == fluidState.getFluid()) {
            return false;
        } else if (blockState.hasAmbientOcclusion()) {
            VoxelShape voxelShape = LiquidBlock.FULL_LIQUID_SHAPE;
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockView, blockPos2);
            return !VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return true;
        }
    }

    public boolean render(BlockLightView blockLightView, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.getFluid() == Fluids.WATER;
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(blockLightView, blockPos);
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
            Vec3d vec3d = fluidState.getFluid().getFlow(blockLightView, blockPos, fluidState);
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
            float ac = 0.5F * f;
            float bc = 0.5F * g;
            float cc = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(ac, bc, cc, 1.0F).texture(tb, wb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d, e, r).color(ac, bc, cc, 1.0F).texture(tb, vb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r).color(ac, bc, cc, 1.0F).texture(ub, vb).texture(yb, zb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(ac, bc, cc, 1.0F).texture(ub, wb).texture(yb, zb).nextVertex();
            bl4 = true;
        }

        for (int dc = 0; dc < 4; dc++) {
            int ec = 0;
            int fc = 0;
            if (dc == 0) {
                fc--;
            }

            if (dc == 1) {
                fc++;
            }

            if (dc == 2) {
                ec--;
            }

            if (dc == 3) {
                ec++;
            }

            BlockPos blockPos2 = blockPos.add(ec, 0, fc);
            TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
            if (!bl) {
                Block block = blockLightView.getBlockState(blockPos2).getBlock();
                if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                    textureAtlasSprite3 = this.waterOverlay;
                }
            }

            if (bls[dc]) {
                float gc;
                float hc;
                double ic;
                double kc;
                double jc;
                double lc;
                if (dc == 0) {
                    gc = n;
                    hc = q;
                    ic = d;
                    jc = d + 1.0;
                    kc = r + 0.001F;
                    lc = r + 0.001F;
                } else if (dc == 1) {
                    gc = p;
                    hc = o;
                    ic = d + 1.0;
                    jc = d;
                    kc = r + 1.0 - 0.001F;
                    lc = r + 1.0 - 0.001F;
                } else if (dc == 2) {
                    gc = o;
                    hc = n;
                    ic = d + 0.001F;
                    jc = d + 0.001F;
                    kc = r + 1.0;
                    lc = r;
                } else {
                    gc = q;
                    hc = p;
                    ic = d + 1.0 - 0.001F;
                    jc = d + 1.0 - 0.001F;
                    kc = r;
                    lc = r + 1.0;
                }

                bl4 = true;
                float ed = textureAtlasSprite3.getU(0.0);
                float fd = textureAtlasSprite3.getU(8.0);
                float gd = textureAtlasSprite3.getV((1.0F - gc) * 16.0F * 0.5F);
                float hd = textureAtlasSprite3.getV((1.0F - hc) * 16.0F * 0.5F);
                float id = textureAtlasSprite3.getV(8.0);
                int jd = this.getLightColor(blockLightView, blockPos2);
                int kd = jd >> 16 & 65535;
                int ld = jd & 65535;
                float md = dc < 2 ? 0.8F : 0.6F;
                float nd = 1.0F * md * f;
                float od = 1.0F * md * g;
                float pd = 1.0F * md * h;
                bufferBuilder.vertex(ic, e + gc, kc).color(nd, od, pd, 1.0F).texture(ed, gd).texture(kd, ld).nextVertex();
                bufferBuilder.vertex(jc, e + hc, lc).color(nd, od, pd, 1.0F).texture(fd, hd).texture(kd, ld).nextVertex();
                bufferBuilder.vertex(jc, e + 0.0, lc).color(nd, od, pd, 1.0F).texture(fd, id).texture(kd, ld).nextVertex();
                bufferBuilder.vertex(ic, e + 0.0, kc).color(nd, od, pd, 1.0F).texture(ed, id).texture(kd, ld).nextVertex();
                if (textureAtlasSprite3 != this.waterOverlay) {
                    bufferBuilder.vertex(ic, e + 0.0, kc).color(nd, od, pd, 1.0F).texture(ed, id).texture(kd, ld).nextVertex();
                    bufferBuilder.vertex(jc, e + 0.0, lc).color(nd, od, pd, 1.0F).texture(fd, id).texture(kd, ld).nextVertex();
                    bufferBuilder.vertex(jc, e + hc, lc).color(nd, od, pd, 1.0F).texture(fd, hd).texture(kd, ld).nextVertex();
                    bufferBuilder.vertex(ic, e + gc, kc).color(nd, od, pd, 1.0F).texture(ed, gd).texture(kd, ld).nextVertex();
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

    private float getLiquidHeight(WorldView worldView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (worldView.getFluidState(blockPos2.up()).getFluid() == fluid) {
                return 1.0F;
            }

            BlockState blockState = worldView.getBlockState(blockPos2);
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

