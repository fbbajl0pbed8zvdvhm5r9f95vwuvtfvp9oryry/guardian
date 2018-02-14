package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockLightView;

@Environment(EnvType.CLIENT)
public class LiquidRenderer {
    private final BlockColors colors;
    private final TextureAtlasSprite[] lavaSprites = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterSprites = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    public LiquidRenderer(BlockColors blockColors) {
        this.colors = blockColors;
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

    public boolean render(BlockLightView blockLightView, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder) {
        LiquidBlock liquidBlock = (LiquidBlock)blockState.getBlock();
        boolean bl = blockState.getMaterial() == Material.LAVA;
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaSprites : this.waterSprites;
        int i = this.colors.get(blockState, blockLightView, blockPos, 0);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = Block.shouldRender(blockState, blockLightView, blockPos, Direction.UP);
        boolean bl3 = Block.shouldRender(blockState, blockLightView, blockPos, Direction.DOWN);
        boolean[] bls = new boolean[]{
            Block.shouldRender(blockState, blockLightView, blockPos, Direction.NORTH),
            Block.shouldRender(blockState, blockLightView, blockPos, Direction.SOUTH),
            Block.shouldRender(blockState, blockLightView, blockPos, Direction.WEST),
            Block.shouldRender(blockState, blockLightView, blockPos, Direction.EAST)
        };
        if (!bl2 && !bl3 && !bls[0] && !bls[1] && !bls[2] && !bls[3]) {
            return false;
        }

        boolean bl4 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        Material material = blockState.getMaterial();
        float n = this.getLiquidHeight(blockLightView, blockPos, material);
        float o = this.getLiquidHeight(blockLightView, blockPos.south(), material);
        float p = this.getLiquidHeight(blockLightView, blockPos.east().south(), material);
        float q = this.getLiquidHeight(blockLightView, blockPos.east(), material);
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2) {
            if (BlockTags.WATER_HACKED.contains(blockLightView.getBlockState(blockPos.up()).getBlock())) {
                return false;
            }

            bl4 = true;
            float t = LiquidBlock.getFlowAngle(blockLightView, blockPos, material, blockState);
            TextureAtlasSprite textureAtlasSprite = t > -999.0F ? textureAtlasSprites[1] : textureAtlasSprites[0];
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            float u;
            float w;
            float y;
            float ab;
            float v;
            float x;
            float z;
            float bb;
            if (t < -999.0F) {
                u = textureAtlasSprite.getU(0.0);
                v = textureAtlasSprite.getV(0.0);
                w = u;
                x = textureAtlasSprite.getV(16.0);
                y = textureAtlasSprite.getU(16.0);
                z = x;
                ab = y;
                bb = v;
            } else {
                float cb = MathHelper.sin(t) * 0.25F;
                float db = MathHelper.cos(t) * 0.25F;
                float eb = 8.0F;
                u = textureAtlasSprite.getU(8.0F + (-db - cb) * 16.0F);
                v = textureAtlasSprite.getV(8.0F + (-db + cb) * 16.0F);
                w = textureAtlasSprite.getU(8.0F + (-db + cb) * 16.0F);
                x = textureAtlasSprite.getV(8.0F + (db + cb) * 16.0F);
                y = textureAtlasSprite.getU(8.0F + (db + cb) * 16.0F);
                z = textureAtlasSprite.getV(8.0F + (db - cb) * 16.0F);
                ab = textureAtlasSprite.getU(8.0F + (db - cb) * 16.0F);
                bb = textureAtlasSprite.getV(8.0F + (-db - cb) * 16.0F);
            }

            int nb = blockState.getLightColor(blockLightView, blockPos);
            int ob = nb >> 16 & 65535;
            int pb = nb & 65535;
            float qb = 1.0F * f;
            float rb = 1.0F * g;
            float sb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(u, v).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(w, x).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(y, z).texture(ob, pb).nextVertex();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(ab, bb).texture(ob, pb).nextVertex();
            if (liquidBlock.isNeighboringGap(blockLightView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(u, v).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(ab, bb).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(y, z).texture(ob, pb).nextVertex();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(w, x).texture(ob, pb).nextVertex();
            }
        }

        if (bl3) {
            if (BlockTags.WATER_HACKED.contains(blockLightView.getBlockState(blockPos.down()).getBlock())) {
                return false;
            }

            float tb = textureAtlasSprites[0].getUMin();
            float ub = textureAtlasSprites[0].getUMax();
            float vb = textureAtlasSprites[0].getVMin();
            float wb = textureAtlasSprites[0].getVMax();
            int xb = blockState.getLightColor(blockLightView, blockPos.down());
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
            TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
            if (!bl) {
                Block block = blockLightView.getBlockState(blockPos2).getBlock();
                if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                    textureAtlasSprite2 = this.waterOverlay;
                }

                if (BlockTags.WATER_HACKED.contains(block)) {
                    return false;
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
                float bd = textureAtlasSprite2.getU(0.0);
                float cd = textureAtlasSprite2.getU(8.0);
                float dd = textureAtlasSprite2.getV((1.0F - dc) * 16.0F * 0.5F);
                float ed = textureAtlasSprite2.getV((1.0F - ec) * 16.0F * 0.5F);
                float fd = textureAtlasSprite2.getV(8.0);
                int gd = blockState.getLightColor(blockLightView, blockPos2);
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
                if (textureAtlasSprite2 != this.waterOverlay) {
                    bufferBuilder.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture(hd, id).nextVertex();
                    bufferBuilder.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture(hd, id).nextVertex();
                }
            }
        }

        return bl4;
    }

    private float getLiquidHeight(BlockLightView blockLightView, BlockPos blockPos, Material material) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (blockLightView.getBlockState(blockPos2.up()).getMaterial() == material) {
                return 1.0F;
            }

            BlockState blockState = blockLightView.getBlockState(blockPos2);
            Material material2 = blockState.getMaterial();
            if (material2 == material) {
                int k = blockState.get(LiquidBlock.LEVEL);
                if (k >= 8 || k == 0) {
                    f += LiquidBlock.getHeightLoss(blockState) * 10.0F;
                    i += 10;
                }

                f += LiquidBlock.getHeightLoss(blockState);
                i++;
            } else if (!material2.isSolid()) {
                f++;
                i++;
            }
        }

        return 1.0F - f / i;
    }
}

