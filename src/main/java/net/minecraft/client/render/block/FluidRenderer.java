package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3600;
import net.minecraft.class_4288;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shapes.VoxelShape;
import net.minecraft.util.shapes.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.RenderBlockView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private final Sprite[] lavaSprites = new Sprite[2];
    private final Sprite[] waterSprites = new Sprite[2];
    private Sprite field_13550;

    public FluidRenderer() {
        this.onResourceReload();
    }

    protected void onResourceReload() {
        SpriteAtlasTexture spriteAtlasTexture = MinecraftClient.getInstance().getSpriteAtlasTexture();
        this.lavaSprites[0] = MinecraftClient.getInstance().method_18222().getModelShapes().getBakedModel(Blocks.LAVA.getDefaultState()).getParticleSprite();
        this.lavaSprites[1] = spriteAtlasTexture.method_19509(class_4288.field_21066);
        this.waterSprites[0] = MinecraftClient.getInstance().method_18222().getModelShapes().getBakedModel(Blocks.WATER.getDefaultState()).getParticleSprite();
        this.waterSprites[1] = spriteAtlasTexture.method_19509(class_4288.field_21067);
        this.field_13550 = spriteAtlasTexture.method_19509(class_4288.field_21068);
    }

    private static boolean method_19191(BlockView blockView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        FluidState fluidState2 = blockView.getFluidState(blockPos2);
        return fluidState2.getFluid().method_17781(fluidState.getFluid());
    }

    private static boolean method_19190(BlockView blockView, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockView.getBlockState(blockPos2);
        if (blockState.isFullBoundsCubeForCulling()) {
            VoxelShape voxelShape = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.method_16902(blockView, blockPos2);
            return VoxelShapes.method_18056(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean method_19194(class_3600 renderBlockView, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.matches(FluidTags.LAVA);
        Sprite[] sprites = bl ? this.lavaSprites : this.waterSprites;
        int i = bl ? 16777215 : BiomeColors.method_19686(renderBlockView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !method_19191(renderBlockView, blockPos, Direction.UP, fluidState);
        boolean bl3 = !method_19191(renderBlockView, blockPos, Direction.DOWN, fluidState)
            && !method_19190(renderBlockView, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !method_19191(renderBlockView, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !method_19191(renderBlockView, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !method_19191(renderBlockView, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !method_19191(renderBlockView, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.method_19192(renderBlockView, blockPos, fluidState.getFluid());
        float o = this.method_19192(renderBlockView, blockPos.south(), fluidState.getFluid());
        float p = this.method_19192(renderBlockView, blockPos.east().south(), fluidState.getFluid());
        float q = this.method_19192(renderBlockView, blockPos.east(), fluidState.getFluid());
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2 && !method_19190(renderBlockView, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.method_17803(renderBlockView, blockPos);
            float t;
            float v;
            float x;
            float z;
            float u;
            float w;
            float y;
            float ab;
            if (vec3d.x == 0.0 && vec3d.z == 0.0) {
                Sprite sprite = sprites[0];
                t = sprite.getFrameU(0.0);
                u = sprite.getFrameV(0.0);
                v = t;
                w = sprite.getFrameV(16.0);
                x = sprite.getFrameU(16.0);
                y = w;
                z = x;
                ab = u;
            } else {
                Sprite sprite2 = sprites[1];
                float bb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float cb = MathHelper.sin(bb) * 0.25F;
                float db = MathHelper.cos(bb) * 0.25F;
                float eb = 8.0F;
                t = sprite2.getFrameU(8.0F + (-db - cb) * 16.0F);
                u = sprite2.getFrameV(8.0F + (-db + cb) * 16.0F);
                v = sprite2.getFrameU(8.0F + (-db + cb) * 16.0F);
                w = sprite2.getFrameV(8.0F + (db + cb) * 16.0F);
                x = sprite2.getFrameU(8.0F + (db + cb) * 16.0F);
                y = sprite2.getFrameV(8.0F + (db - cb) * 16.0F);
                z = sprite2.getFrameU(8.0F + (db - cb) * 16.0F);
                ab = sprite2.getFrameV(8.0F + (-db - cb) * 16.0F);
            }

            int nb = this.method_19193(renderBlockView, blockPos);
            int ob = nb >> 16 & 65535;
            int pb = nb & 65535;
            float qb = 1.0F * f;
            float rb = 1.0F * g;
            float sb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(t, u).texture2(ob, pb).next();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(v, w).texture2(ob, pb).next();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(x, y).texture2(ob, pb).next();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(z, ab).texture2(ob, pb).next();
            if (fluidState.method_17800(renderBlockView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(qb, rb, sb, 1.0F).texture(t, u).texture2(ob, pb).next();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(qb, rb, sb, 1.0F).texture(z, ab).texture2(ob, pb).next();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(qb, rb, sb, 1.0F).texture(x, y).texture2(ob, pb).next();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(qb, rb, sb, 1.0F).texture(v, w).texture2(ob, pb).next();
            }
        }

        if (bl3) {
            float tb = sprites[0].getMinU();
            float ub = sprites[0].getMaxU();
            float vb = sprites[0].getMinV();
            float wb = sprites[0].getMaxV();
            int xb = this.method_19193(renderBlockView, blockPos.down());
            int yb = xb >> 16 & 65535;
            int zb = xb & 65535;
            float ac = 0.5F * f;
            float bc = 0.5F * g;
            float cc = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(ac, bc, cc, 1.0F).texture(tb, wb).texture2(yb, zb).next();
            bufferBuilder.vertex(d, e, r).color(ac, bc, cc, 1.0F).texture(tb, vb).texture2(yb, zb).next();
            bufferBuilder.vertex(d + 1.0, e, r).color(ac, bc, cc, 1.0F).texture(ub, vb).texture2(yb, zb).next();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(ac, bc, cc, 1.0F).texture(ub, wb).texture2(yb, zb).next();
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

            if (bl9 && !method_19190(renderBlockView, blockPos, direction, Math.max(ec, fc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                Sprite sprite3 = sprites[1];
                if (!bl) {
                    Block block = renderBlockView.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        sprite3 = this.field_13550;
                    }
                }

                float cd = sprite3.getFrameU(0.0);
                float dd = sprite3.getFrameU(8.0);
                float ed = sprite3.getFrameV((1.0F - ec) * 16.0F * 0.5F);
                float fd = sprite3.getFrameV((1.0F - fc) * 16.0F * 0.5F);
                float gd = sprite3.getFrameV(8.0);
                int hd = this.method_19193(renderBlockView, blockPos2);
                int id = hd >> 16 & 65535;
                int jd = hd & 65535;
                float kd = dc < 2 ? 0.8F : 0.6F;
                float ld = 1.0F * kd * f;
                float md = 1.0F * kd * g;
                float nd = 1.0F * kd * h;
                bufferBuilder.vertex(gc, e + ec, ic).color(ld, md, nd, 1.0F).texture(cd, ed).texture2(id, jd).next();
                bufferBuilder.vertex(hc, e + fc, jc).color(ld, md, nd, 1.0F).texture(dd, fd).texture2(id, jd).next();
                bufferBuilder.vertex(hc, e + 0.0, jc).color(ld, md, nd, 1.0F).texture(dd, gd).texture2(id, jd).next();
                bufferBuilder.vertex(gc, e + 0.0, ic).color(ld, md, nd, 1.0F).texture(cd, gd).texture2(id, jd).next();
                if (sprite3 != this.field_13550) {
                    bufferBuilder.vertex(gc, e + 0.0, ic).color(ld, md, nd, 1.0F).texture(cd, gd).texture2(id, jd).next();
                    bufferBuilder.vertex(hc, e + 0.0, jc).color(ld, md, nd, 1.0F).texture(dd, gd).texture2(id, jd).next();
                    bufferBuilder.vertex(hc, e + fc, jc).color(ld, md, nd, 1.0F).texture(dd, fd).texture2(id, jd).next();
                    bufferBuilder.vertex(gc, e + ec, ic).color(ld, md, nd, 1.0F).texture(cd, ed).texture2(id, jd).next();
                }
            }
        }

        return bl8;
    }

    private int method_19193(class_3600 renderBlockView, BlockPos blockPos) {
        int i = renderBlockView.method_8578(blockPos, 0);
        int j = renderBlockView.method_8578(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float method_19192(RenderBlockView renderBlockView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (renderBlockView.getFluidState(blockPos2.up()).getFluid().method_17781(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = renderBlockView.getFluidState(blockPos2);
            if (fluidState.getFluid().method_17781(fluid)) {
                if (fluidState.method_17810() >= 0.8F) {
                    f += fluidState.method_17810() * 10.0F;
                    i += 10;
                } else {
                    f += fluidState.method_17810();
                    i++;
                }
            } else if (!renderBlockView.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

