package net.minecraft.client.render.block;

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
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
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

    public boolean render(BlockLightView blockLightView, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(blockLightView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.DOWN, fluidState)
            && !shouldNotRender(blockLightView, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameLiquid(blockLightView, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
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
        if (bl2 && !shouldNotRender(blockLightView, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.getFlow(blockLightView, blockPos);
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
            bl8 = true;
        }

        for (int dc = 0; dc < 4; dc++) {
            float ec;
            float fc;
            double gc;
            double ic;
            double hc;
            double jc;
            Direction direction;
            boolean bl9;
            if (dc == 0) {
                ec = n;
                fc = q;
                gc = d;
                hc = d + 1.0;
                ic = r + 0.001F;
                jc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (dc == 1) {
                ec = p;
                fc = o;
                gc = d + 1.0;
                hc = d;
                ic = r + 1.0 - 0.001F;
                jc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (dc == 2) {
                ec = o;
                fc = n;
                gc = d + 0.001F;
                hc = d + 0.001F;
                ic = r + 1.0;
                jc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                ec = q;
                fc = p;
                gc = d + 1.0 - 0.001F;
                hc = d + 1.0 - 0.001F;
                ic = r;
                jc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !shouldNotRender(blockLightView, blockPos, direction, Math.max(ec, fc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockLightView.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float cd = textureAtlasSprite3.getU(0.0);
                float dd = textureAtlasSprite3.getU(8.0);
                float ed = textureAtlasSprite3.getV((1.0F - ec) * 16.0F * 0.5F);
                float fd = textureAtlasSprite3.getV((1.0F - fc) * 16.0F * 0.5F);
                float gd = textureAtlasSprite3.getV(8.0);
                int hd = this.getLightColor(blockLightView, blockPos2);
                int id = hd >> 16 & 65535;
                int jd = hd & 65535;
                float kd = dc < 2 ? 0.8F : 0.6F;
                float ld = 1.0F * kd * f;
                float md = 1.0F * kd * g;
                float nd = 1.0F * kd * h;
                bufferBuilder.vertex(gc, e + ec, ic).color(ld, md, nd, 1.0F).texture(cd, ed).texture(id, jd).nextVertex();
                bufferBuilder.vertex(hc, e + fc, jc).color(ld, md, nd, 1.0F).texture(dd, fd).texture(id, jd).nextVertex();
                bufferBuilder.vertex(hc, e + 0.0, jc).color(ld, md, nd, 1.0F).texture(dd, gd).texture(id, jd).nextVertex();
                bufferBuilder.vertex(gc, e + 0.0, ic).color(ld, md, nd, 1.0F).texture(cd, gd).texture(id, jd).nextVertex();
                if (textureAtlasSprite3 != this.waterOverlay) {
                    bufferBuilder.vertex(gc, e + 0.0, ic).color(ld, md, nd, 1.0F).texture(cd, gd).texture(id, jd).nextVertex();
                    bufferBuilder.vertex(hc, e + 0.0, jc).color(ld, md, nd, 1.0F).texture(dd, gd).texture(id, jd).nextVertex();
                    bufferBuilder.vertex(hc, e + fc, jc).color(ld, md, nd, 1.0F).texture(dd, fd).texture(id, jd).nextVertex();
                    bufferBuilder.vertex(gc, e + ec, ic).color(ld, md, nd, 1.0F).texture(cd, ed).texture(id, jd).nextVertex();
                }
            }
        }

        return bl8;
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
            if (worldView.getFluidState(blockPos2.up()).getFluid().is(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = worldView.getFluidState(blockPos2);
            if (fluidState.getFluid().is(fluid)) {
                if (fluidState.getHeight() >= 0.8F) {
                    f += fluidState.getHeight() * 10.0F;
                    i += 10;
                } else {
                    f += fluidState.getHeight();
                    i++;
                }
            } else if (!worldView.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

