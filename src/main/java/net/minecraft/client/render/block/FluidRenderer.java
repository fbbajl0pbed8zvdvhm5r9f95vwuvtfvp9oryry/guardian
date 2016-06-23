package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockColors;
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
    private final BlockColors field_13549;
    private final Sprite[] lavaSprites = new Sprite[2];
    private final Sprite[] waterSprites = new Sprite[2];
    private Sprite field_13550;

    public FluidRenderer(BlockColors blockColors) {
        this.field_13549 = blockColors;
        this.onResourceReload();
    }

    protected void onResourceReload() {
        SpriteAtlasTexture spriteAtlasTexture = MinecraftClient.getInstance().getSpriteAtlasTexture();
        this.lavaSprites[0] = spriteAtlasTexture.getSprite("minecraft:blocks/lava_still");
        this.lavaSprites[1] = spriteAtlasTexture.getSprite("minecraft:blocks/lava_flow");
        this.waterSprites[0] = spriteAtlasTexture.getSprite("minecraft:blocks/water_still");
        this.waterSprites[1] = spriteAtlasTexture.getSprite("minecraft:blocks/water_flow");
        this.field_13550 = spriteAtlasTexture.getSprite("minecraft:blocks/water_overlay");
    }

    public boolean render(BlockView world, BlockState state, BlockPos pos, BufferBuilder buffer) {
        AbstractFluidBlock abstractFluidBlock = (AbstractFluidBlock)state.getBlock();
        boolean bl = state.getMaterial() == Material.LAVA;
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        int i = this.field_13549.method_12157(state, world, pos, 0);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = state.method_11724(world, pos, Direction.UP);
        boolean bl3 = state.method_11724(world, pos, Direction.DOWN);
        boolean[] bls = new boolean[]{
            state.method_11724(world, pos, Direction.NORTH),
            state.method_11724(world, pos, Direction.SOUTH),
            state.method_11724(world, pos, Direction.WEST),
            state.method_11724(world, pos, Direction.EAST)
        };
        if (!bl2 && !bl3 && !bls[0] && !bls[1] && !bls[2] && !bls[3]) {
            return false;
        }

        boolean bl4 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        Material material = state.getMaterial();
        float n = this.getFluidHeight(world, pos, material);
        float o = this.getFluidHeight(world, pos.south(), material);
        float p = this.getFluidHeight(world, pos.east().south(), material);
        float q = this.getFluidHeight(world, pos.east(), material);
        double d = pos.getX();
        double e = pos.getY();
        double r = pos.getZ();
        float s = 0.001F;
        if (bl2) {
            bl4 = true;
            float t = AbstractFluidBlock.method_11618(world, pos, material, state);
            Sprite sprite = t > -999.0F ? sprites[1] : sprites[0];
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

            int nb = state.method_11712(world, pos);
            int ob = nb >> 16 & 65535;
            int pb = nb & 65535;
            float qb = 1.0F * f;
            float rb = 1.0F * g;
            float sb = 1.0F * h;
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

        if (bl3) {
            float tb = sprites[0].getMinU();
            float ub = sprites[0].getMaxU();
            float vb = sprites[0].getMinV();
            float wb = sprites[0].getMaxV();
            int xb = state.method_11712(world, pos.down());
            int yb = xb >> 16 & 65535;
            int zb = xb & 65535;
            buffer.vertex(d, e, r + 1.0).color(0.5F, 0.5F, 0.5F, 1.0F).texture(tb, wb).texture2(yb, zb).next();
            buffer.vertex(d, e, r).color(0.5F, 0.5F, 0.5F, 1.0F).texture(tb, vb).texture2(yb, zb).next();
            buffer.vertex(d + 1.0, e, r).color(0.5F, 0.5F, 0.5F, 1.0F).texture(ub, vb).texture2(yb, zb).next();
            buffer.vertex(d + 1.0, e, r + 1.0).color(0.5F, 0.5F, 0.5F, 1.0F).texture(ub, wb).texture2(yb, zb).next();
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

            BlockPos blockPos = pos.add(bc, 0, cc);
            Sprite sprite2 = sprites[1];
            if (!bl) {
                Block block = world.getBlockState(blockPos).getBlock();
                if (block == Blocks.GLASS || block == Blocks.STAINED_GLASS) {
                    sprite2 = this.field_13550;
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
                float bd = sprite2.getFrameU(0.0);
                float cd = sprite2.getFrameU(8.0);
                float dd = sprite2.getFrameV((1.0F - dc) * 16.0F * 0.5F);
                float ed = sprite2.getFrameV((1.0F - ec) * 16.0F * 0.5F);
                float fd = sprite2.getFrameV(8.0);
                int gd = state.method_11712(world, blockPos);
                int hd = gd >> 16 & 65535;
                int id = gd & 65535;
                float jd = ac < 2 ? 0.8F : 0.6F;
                float kd = 1.0F * jd * f;
                float ld = 1.0F * jd * g;
                float md = 1.0F * jd * h;
                buffer.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture2(hd, id).next();
                buffer.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture2(hd, id).next();
                buffer.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture2(hd, id).next();
                buffer.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture2(hd, id).next();
                if (sprite2 != this.field_13550) {
                    buffer.vertex(fc, e + 0.0, hc).color(kd, ld, md, 1.0F).texture(bd, fd).texture2(hd, id).next();
                    buffer.vertex(gc, e + 0.0, ic).color(kd, ld, md, 1.0F).texture(cd, fd).texture2(hd, id).next();
                    buffer.vertex(gc, e + ec, ic).color(kd, ld, md, 1.0F).texture(cd, ed).texture2(hd, id).next();
                    buffer.vertex(fc, e + dc, hc).color(kd, ld, md, 1.0F).texture(bd, dd).texture2(hd, id).next();
                }
            }
        }

        return bl4;
    }

    private float getFluidHeight(BlockView world, BlockPos pos, Material material) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos = pos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (world.getBlockState(blockPos.up()).getMaterial() == material) {
                return 1.0F;
            }

            BlockState blockState = world.getBlockState(blockPos);
            Material material2 = blockState.getMaterial();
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

