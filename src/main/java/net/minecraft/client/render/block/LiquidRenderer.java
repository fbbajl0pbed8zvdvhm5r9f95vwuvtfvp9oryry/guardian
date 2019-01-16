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
            float pb = textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getUMax() - textureAtlasSprites[0].getUMin());
            float qb = textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getVMax() - textureAtlasSprites[0].getVMin());
            float rb = 4.0F / Math.max(qb, pb);
            t = MathHelper.m_59757993(rb, t, nb);
            v = MathHelper.m_59757993(rb, v, nb);
            x = MathHelper.m_59757993(rb, x, nb);
            z = MathHelper.m_59757993(rb, z, nb);
            u = MathHelper.m_59757993(rb, u, ob);
            w = MathHelper.m_59757993(rb, w, ob);
            y = MathHelper.m_59757993(rb, y, ob);
            ab = MathHelper.m_59757993(rb, ab, ob);
            int sb = this.getLightColor(blockBiomeView, blockPos);
            int tb = sb >> 16 & 65535;
            int ub = sb & 65535;
            float vb = 1.0F * f;
            float wb = 1.0F * g;
            float xb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).texture(t, u).texture(tb, ub).nextVertex();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).texture(v, w).texture(tb, ub).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).texture(x, y).texture(tb, ub).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).texture(z, ab).texture(tb, ub).nextVertex();
            if (fluidState.shouldRenderBackwardUpFace(blockBiomeView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).texture(t, u).texture(tb, ub).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).texture(z, ab).texture(tb, ub).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).texture(x, y).texture(tb, ub).nextVertex();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).texture(v, w).texture(tb, ub).nextVertex();
            }
        }

        if (bl3) {
            float yb = textureAtlasSprites[0].getUMin();
            float zb = textureAtlasSprites[0].getUMax();
            float ac = textureAtlasSprites[0].getVMin();
            float bc = textureAtlasSprites[0].getVMax();
            int cc = this.getLightColor(blockBiomeView, blockPos.down());
            int dc = cc >> 16 & 65535;
            int ec = cc & 65535;
            float fc = 0.5F * f;
            float gc = 0.5F * g;
            float hc = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(fc, gc, hc, 1.0F).texture(yb, bc).texture(dc, ec).nextVertex();
            bufferBuilder.vertex(d, e, r).color(fc, gc, hc, 1.0F).texture(yb, ac).texture(dc, ec).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r).color(fc, gc, hc, 1.0F).texture(zb, ac).texture(dc, ec).nextVertex();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(fc, gc, hc, 1.0F).texture(zb, bc).texture(dc, ec).nextVertex();
            bl8 = true;
        }

        for (int ic = 0; ic < 4; ic++) {
            float jc;
            float kc;
            double lc;
            double nc;
            double mc;
            double oc;
            Direction direction;
            boolean bl9;
            if (ic == 0) {
                jc = n;
                kc = q;
                lc = d;
                mc = d + 1.0;
                nc = r + 0.001F;
                oc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (ic == 1) {
                jc = p;
                kc = o;
                lc = d + 1.0;
                mc = d;
                nc = r + 1.0 - 0.001F;
                oc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (ic == 2) {
                jc = o;
                kc = n;
                lc = d + 0.001F;
                mc = d + 0.001F;
                nc = r + 1.0;
                oc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                jc = q;
                kc = p;
                lc = d + 1.0 - 0.001F;
                mc = d + 1.0 - 0.001F;
                nc = r;
                oc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !shouldNotRender(blockBiomeView, blockPos, direction, Math.max(jc, kc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockBiomeView.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float hd = textureAtlasSprite3.getU(0.0);
                float id = textureAtlasSprite3.getU(8.0);
                float jd = textureAtlasSprite3.getV((1.0F - jc) * 16.0F * 0.5F);
                float kd = textureAtlasSprite3.getV((1.0F - kc) * 16.0F * 0.5F);
                float ld = textureAtlasSprite3.getV(8.0);
                int md = this.getLightColor(blockBiomeView, blockPos2);
                int nd = md >> 16 & 65535;
                int od = md & 65535;
                float pd = ic < 2 ? 0.8F : 0.6F;
                float qd = 1.0F * pd * f;
                float rd = 1.0F * pd * g;
                float sd = 1.0F * pd * h;
                bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).texture(hd, jd).texture(nd, od).nextVertex();
                bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).texture(id, kd).texture(nd, od).nextVertex();
                bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).texture(id, ld).texture(nd, od).nextVertex();
                bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).texture(hd, ld).texture(nd, od).nextVertex();
                if (textureAtlasSprite3 != this.waterOverlay) {
                    bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).texture(hd, ld).texture(nd, od).nextVertex();
                    bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).texture(id, ld).texture(nd, od).nextVertex();
                    bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).texture(id, kd).texture(nd, od).nextVertex();
                    bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).texture(hd, jd).texture(nd, od).nextVertex();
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

