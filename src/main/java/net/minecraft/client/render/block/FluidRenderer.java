package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private Sprite[] lavaSprites = new Sprite[2];
    private Sprite[] waterSprites = new Sprite[2];

    public FluidRenderer() {
        this.onResourceReload();
    }

    protected void onResourceReload() {
        SpriteAtlasTexture spriteAtlasTexture = MinecraftClient.getInstance().getSpriteAtlasTexture();
        this.lavaSprites[0] = spriteAtlasTexture.getSprite("minecraft:blocks/lava_still");
        this.lavaSprites[1] = spriteAtlasTexture.getSprite("minecraft:blocks/lava_flow");
        this.waterSprites[0] = spriteAtlasTexture.getSprite("minecraft:blocks/water_still");
        this.waterSprites[1] = spriteAtlasTexture.getSprite("minecraft:blocks/water_flow");
    }

    public boolean render(BlockView world, BlockState state, BlockPos pos, BufferBuilder buffer) {
        AbstractFluidBlock abstractFluidBlock = (AbstractFluidBlock)state.getBlock();
        abstractFluidBlock.setBoundingBox(world, pos);
        Sprite[] sprites = abstractFluidBlock.getMaterial() == Material.LAVA ? this.lavaSprites : this.waterSprites;
        int i = abstractFluidBlock.getBlendColor(world, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl = abstractFluidBlock.isSideInvisible(world, pos.up(), Direction.UP);
        boolean bl2 = abstractFluidBlock.isSideInvisible(world, pos.down(), Direction.DOWN);
        boolean[] bls = new boolean[]{
            abstractFluidBlock.isSideInvisible(world, pos.north(), Direction.NORTH),
            abstractFluidBlock.isSideInvisible(world, pos.south(), Direction.SOUTH),
            abstractFluidBlock.isSideInvisible(world, pos.west(), Direction.WEST),
            abstractFluidBlock.isSideInvisible(world, pos.east(), Direction.EAST)
        };
        if (!bl && !bl2 && !bls[0] && !bls[1] && !bls[2] && !bls[3]) {
            return false;
        }

        boolean bl3 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        Material material = abstractFluidBlock.getMaterial();
        float n = this.getFluidHeight(world, pos, material);
        float o = this.getFluidHeight(world, pos.south(), material);
        float p = this.getFluidHeight(world, pos.east().south(), material);
        float q = this.getFluidHeight(world, pos.east(), material);
        double d = pos.getX();
        double e = pos.getY();
        double r = pos.getZ();
        float s = 0.001F;
        if (bl) {
            bl3 = true;
            Sprite sprite = sprites[0];
            float t = (float)AbstractFluidBlock.getDirection(world, pos, material);
            if (t > -999.0F) {
                sprite = sprites[1];
            }

            n -= s;
            o -= s;
            p -= s;
            q -= s;
            float u;
            float w;
            float y;
            float ab;
            float v;
            float x;
            float z;
            float bb;
            if (t < -999.0F) {
                u = sprite.getFrameU(0.0);
                v = sprite.getFrameV(0.0);
                w = u;
                x = sprite.getFrameV(16.0);
                y = sprite.getFrameU(16.0);
                z = x;
                ab = y;
                bb = v;
            } else {
                float cb = MathHelper.sin(t) * 0.25F;
                float db = MathHelper.cos(t) * 0.25F;
                float eb = 8.0F;
                u = sprite.getFrameU(8.0F + (-db - cb) * 16.0F);
                v = sprite.getFrameV(8.0F + (-db + cb) * 16.0F);
                w = sprite.getFrameU(8.0F + (-db + cb) * 16.0F);
                x = sprite.getFrameV(8.0F + (db + cb) * 16.0F);
                y = sprite.getFrameU(8.0F + (db + cb) * 16.0F);
                z = sprite.getFrameV(8.0F + (db - cb) * 16.0F);
                ab = sprite.getFrameU(8.0F + (db - cb) * 16.0F);
                bb = sprite.getFrameV(8.0F + (-db - cb) * 16.0F);
            }

            int nb = abstractFluidBlock.getBrightness(world, pos);
            int ob = nb >> 16 & 65535;
            int pb = nb & 65535;
            float qb = k * f;
            float rb = k * g;
            float sb = k * h;
            buffer.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(u, v).texture2(ob, pb).next();
            buffer.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(w, x).texture2(ob, pb).next();
            buffer.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(y, z).texture2(ob, pb).next();
            buffer.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(ab, bb).texture2(ob, pb).next();
            if (abstractFluidBlock.shouldDisableCullingSides(world, pos.up())) {
                buffer.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(u, v).texture2(ob, pb).next();
                buffer.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(ab, bb).texture2(ob, pb).next();
                buffer.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(y, z).texture2(ob, pb).next();
                buffer.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(w, x).texture2(ob, pb).next();
            }
        }

        if (bl2) {
            float tb = sprites[0].getMinU();
            float ub = sprites[0].getMaxU();
            float vb = sprites[0].getMinV();
            float wb = sprites[0].getMaxV();
            int xb = abstractFluidBlock.getBrightness(world, pos.down());
            int yb = xb >> 16 & 65535;
            int zb = xb & 65535;
            buffer.vertex(d, e, r + 1.0).color(j, j, j, 1.0F).texture(tb, wb).texture2(yb, zb).next();
            buffer.vertex(d, e, r).color(j, j, j, 1.0F).texture(tb, vb).texture2(yb, zb).next();
            buffer.vertex(d + 1.0, e, r).color(j, j, j, 1.0F).texture(ub, vb).texture2(yb, zb).next();
            buffer.vertex(d + 1.0, e, r + 1.0).color(j, j, j, 1.0F).texture(ub, wb).texture2(yb, zb).next();
            bl3 = true;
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

            BlockPos blockPos = pos.add(bc, 0, cc);
            Sprite sprite2 = sprites[1];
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
                    hc = r + s;
                    ic = r + s;
                } else if (ac == 1) {
                    dc = p;
                    ec = o;
                    fc = d + 1.0;
                    gc = d;
                    hc = r + 1.0 - s;
                    ic = r + 1.0 - s;
                } else if (ac == 2) {
                    dc = o;
                    ec = n;
                    fc = d + s;
                    gc = d + s;
                    hc = r + 1.0;
                    ic = r;
                } else {
                    dc = q;
                    ec = p;
                    fc = d + 1.0 - s;
                    gc = d + 1.0 - s;
                    hc = r;
                    ic = r + 1.0;
                }

                bl3 = true;
                float bd = sprite2.getFrameU(0.0);
                float cd = sprite2.getFrameU(8.0);
                float dd = sprite2.getFrameV((1.0F - dc) * 16.0F * 0.5F);
                float ed = sprite2.getFrameV((1.0F - ec) * 16.0F * 0.5F);
                float fd = sprite2.getFrameV(8.0);
                int gd = abstractFluidBlock.getBrightness(world, blockPos);
                int hd = gd >> 16 & 65535;
                int id = gd & 65535;
                float jd = ac < 2 ? l : m;
                float kd = k * jd * f;
                float ld = k * jd * g;
                float md = k * jd * h;
                buffer.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture2(hd, id).next();
                buffer.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture2(hd, id).next();
                buffer.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture2(hd, id).next();
                buffer.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture2(hd, id).next();
                buffer.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture2(hd, id).next();
                buffer.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture2(hd, id).next();
                buffer.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture2(hd, id).next();
                buffer.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture2(hd, id).next();
            }
        }

        return bl3;
    }

    private float getFluidHeight(BlockView world, BlockPos pos, Material material) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos = pos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (world.getBlockState(blockPos.up()).getBlock().getMaterial() == material) {
                return 1.0F;
            }

            BlockState blockState = world.getBlockState(blockPos);
            Material material2 = blockState.getBlock().getMaterial();
            if (material2 == material) {
                int k = blockState.get(AbstractFluidBlock.LEVEL);
                if (k >= 8 || k == 0) {
                    f += AbstractFluidBlock.getHeightPercent(k) * 10.0F;
                    i += 10;
                }

                f += AbstractFluidBlock.getHeightPercent(k);
                i++;
            } else if (!material2.isSolid()) {
                f++;
                i++;
            }
        }

        return 1.0F - f / i;
    }
}

