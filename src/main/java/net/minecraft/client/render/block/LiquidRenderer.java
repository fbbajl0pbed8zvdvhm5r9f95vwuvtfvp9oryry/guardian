package net.minecraft.client.render.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockBiomeView;
import net.minecraft.world.BlockView;
import net.minecraft.world.gen.noise.ImprovedNoise;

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
        this.lavaSprites[0] = Minecraft.getInstance().getModelManager().getModelShaper().getModel(Blocks.LAVA.defaultState()).getParticleIcon();
        this.lavaSprites[1] = textureAtlas.getSprite(ModelBakery.LAVA_FLOW_LOCATION);
        this.waterSprites[0] = Minecraft.getInstance().getModelManager().getModelShaper().getModel(Blocks.WATER.defaultState()).getParticleIcon();
        this.waterSprites[1] = textureAtlas.getSprite(ModelBakery.WATER_FLOW_LOCATION);
        this.waterOverlay = textureAtlas.getSprite(ModelBakery.WATER_OVERLAY_LOCATION);
    }

    private static boolean isNeighborSameLiquid(BlockView blockView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        FluidState fluidState2 = blockView.getFluidState(blockPos2);
        return fluidState2.getFluid().is(fluidState.getFluid());
    }

    private static boolean shouldNotRender(BlockView blockView, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockView.getBlockState(blockPos2);
        if (blockState.hasAmbientOcclusion()) {
            VoxelShape voxelShape = VoxelShapes.block(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockView, blockPos2);
            return VoxelShapes.isSideCovered(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean render(BlockBiomeView blockBiomeView, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(blockBiomeView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.DOWN, fluidState)
            && !shouldNotRender(blockBiomeView, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameLiquid(blockBiomeView, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getLiquidHeight(blockBiomeView, blockPos, fluidState.getFluid());
        float o = this.getLiquidHeight(blockBiomeView, blockPos.south(), fluidState.getFluid());
        float p = this.getLiquidHeight(blockBiomeView, blockPos.east().south(), fluidState.getFluid());
        float q = this.getLiquidHeight(blockBiomeView, blockPos.east(), fluidState.getFluid());
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2 && !shouldNotRender(blockBiomeView, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.getFlow(blockBiomeView, blockPos);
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

            float nb = (t + v + x + z) / 4.0F;
            float ob = (u + w + y + ab) / 4.0F;
            t = (float)ImprovedNoise.lerp(0.004, t, nb);
            v = (float)ImprovedNoise.lerp(0.004, v, nb);
            x = (float)ImprovedNoise.lerp(0.004, x, nb);
            z = (float)ImprovedNoise.lerp(0.004, z, nb);
            u = (float)ImprovedNoise.lerp(0.004, u, ob);
            w = (float)ImprovedNoise.lerp(0.004, w, ob);
            y = (float)ImprovedNoise.lerp(0.004, y, ob);
            ab = (float)ImprovedNoise.lerp(0.004, ab, ob);
            int pb = this.getLightColor(blockBiomeView, blockPos);
            int qb = pb >> 16 & 65535;
            int rb = pb & 65535;
            float sb = 1.0F * f;
            float tb = 1.0F * g;
            float ub = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(sb, tb, ub, 1.0F).texture(t, u).texture(qb, rb).nextVertex();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(sb, tb, ub, 1.0F).texture(v, w).texture(qb, rb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(sb, tb, ub, 1.0F).texture(x, y).texture(qb, rb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(sb, tb, ub, 1.0F).texture(z, ab).texture(qb, rb).nextVertex();
            if (fluidState.shouldRenderBackwardUpFace(blockBiomeView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(sb, tb, ub, 1.0F).texture(t, u).texture(qb, rb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(sb, tb, ub, 1.0F).texture(z, ab).texture(qb, rb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(sb, tb, ub, 1.0F).texture(x, y).texture(qb, rb).nextVertex();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(sb, tb, ub, 1.0F).texture(v, w).texture(qb, rb).nextVertex();
            }
        }

        if (bl3) {
            float vb = textureAtlasSprites[0].getUMin();
            float wb = textureAtlasSprites[0].getUMax();
            float xb = textureAtlasSprites[0].getVMin();
            float yb = textureAtlasSprites[0].getVMax();
            int zb = this.getLightColor(blockBiomeView, blockPos.down());
            int ac = zb >> 16 & 65535;
            int bc = zb & 65535;
            float cc = 0.5F * f;
            float dc = 0.5F * g;
            float ec = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(cc, dc, ec, 1.0F).texture(vb, yb).texture(ac, bc).nextVertex();
            bufferBuilder.vertex(d, e, r).color(cc, dc, ec, 1.0F).texture(vb, xb).texture(ac, bc).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r).color(cc, dc, ec, 1.0F).texture(wb, xb).texture(ac, bc).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(cc, dc, ec, 1.0F).texture(wb, yb).texture(ac, bc).nextVertex();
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

            if (bl9 && !shouldNotRender(blockBiomeView, blockPos, direction, Math.max(gc, hc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockBiomeView.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float ed = textureAtlasSprite3.getU(0.0);
                float fd = textureAtlasSprite3.getU(8.0);
                float gd = textureAtlasSprite3.getV((1.0F - gc) * 16.0F * 0.5F);
                float hd = textureAtlasSprite3.getV((1.0F - hc) * 16.0F * 0.5F);
                float id = textureAtlasSprite3.getV(8.0);
                int jd = this.getLightColor(blockBiomeView, blockPos2);
                int kd = jd >> 16 & 65535;
                int ld = jd & 65535;
                float md = fc < 2 ? 0.8F : 0.6F;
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

        return bl8;
    }

    private int getLightColor(BlockBiomeView blockBiomeView, BlockPos blockPos) {
        int i = blockBiomeView.getLightColor(blockPos, 0);
        int j = blockBiomeView.getLightColor(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getLiquidHeight(BlockView blockView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (blockView.getFluidState(blockPos2.up()).getFluid().is(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = blockView.getFluidState(blockPos2);
            if (fluidState.getFluid().is(fluid)) {
                if (fluidState.getHeight() >= 0.8F) {
                    f += fluidState.getHeight() * 10.0F;
                    i += 10;
                } else {
                    f += fluidState.getHeight();
                    i++;
                }
            } else if (!blockView.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

