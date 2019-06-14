package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StainedGlassBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.ExtendedBlockView;

@Environment(EnvType.CLIENT)
public class FluidRenderer {
    private final Sprite[] field_4165 = new Sprite[2];
    private final Sprite[] field_4166 = new Sprite[2];
    private Sprite field_4164;

    protected void onResourceReload() {
        SpriteAtlasTexture spriteAtlasTexture = MinecraftClient.getInstance().method_1549();
        this.field_4165[0] = MinecraftClient.getInstance().method_1554().getBlockStateMaps().method_3335(Blocks.field_10164.method_9564()).getSprite();
        this.field_4165[1] = spriteAtlasTexture.method_4608(ModelLoader.LAVA_FLOW);
        this.field_4166[0] = MinecraftClient.getInstance().method_1554().getBlockStateMaps().method_3335(Blocks.field_10382.method_9564()).getSprite();
        this.field_4166[1] = spriteAtlasTexture.method_4608(ModelLoader.WATER_FLOW);
        this.field_4164 = spriteAtlasTexture.method_4608(ModelLoader.WATER_OVERLAY);
    }

    private static boolean isSameFluid(BlockView blockView, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.offset(direction);
        FluidState fluidState2 = blockView.method_8316(blockPos2);
        return fluidState2.getFluid().matchesType(fluidState.getFluid());
    }

    private static boolean method_3344(BlockView blockView, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.offset(direction);
        BlockState blockState = blockView.method_8320(blockPos2);
        if (blockState.isOpaque()) {
            VoxelShape voxelShape = VoxelShapes.method_1081(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.method_11615(blockView, blockPos2);
            return VoxelShapes.method_1083(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean tesselate(ExtendedBlockView extendedBlockView, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.matches(FluidTags.field_15518);
        Sprite[] sprites = bl ? this.field_4165 : this.field_4166;
        int i = bl ? 16777215 : BiomeColors.getWaterColor(extendedBlockView, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11036, fluidState);
        boolean bl3 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11033, fluidState)
            && !method_3344(extendedBlockView, blockPos, Direction.field_11033, 0.8888889F);
        boolean bl4 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11043, fluidState);
        boolean bl5 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11035, fluidState);
        boolean bl6 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11039, fluidState);
        boolean bl7 = !isSameFluid(extendedBlockView, blockPos, Direction.field_11034, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getNorthWestCornerFluidHeight(extendedBlockView, blockPos, fluidState.getFluid());
        float o = this.getNorthWestCornerFluidHeight(extendedBlockView, blockPos.south(), fluidState.getFluid());
        float p = this.getNorthWestCornerFluidHeight(extendedBlockView, blockPos.east().south(), fluidState.getFluid());
        float q = this.getNorthWestCornerFluidHeight(extendedBlockView, blockPos.east(), fluidState.getFluid());
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2 && !method_3344(extendedBlockView, blockPos, Direction.field_11036, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3d vec3d = fluidState.method_15758(extendedBlockView, blockPos);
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
                t = sprite.getU(0.0);
                u = sprite.getV(0.0);
                v = t;
                w = sprite.getV(16.0);
                x = sprite.getU(16.0);
                y = w;
                z = x;
                ab = u;
            } else {
                Sprite sprite2 = sprites[1];
                float bb = (float)MathHelper.atan2(vec3d.z, vec3d.x) - (float) (Math.PI / 2);
                float cb = MathHelper.sin(bb) * 0.25F;
                float db = MathHelper.cos(bb) * 0.25F;
                float eb = 8.0F;
                t = sprite2.getU(8.0F + (-db - cb) * 16.0F);
                u = sprite2.getV(8.0F + (-db + cb) * 16.0F);
                v = sprite2.getU(8.0F + (-db + cb) * 16.0F);
                w = sprite2.getV(8.0F + (db + cb) * 16.0F);
                x = sprite2.getU(8.0F + (db + cb) * 16.0F);
                y = sprite2.getV(8.0F + (db - cb) * 16.0F);
                z = sprite2.getU(8.0F + (db - cb) * 16.0F);
                ab = sprite2.getV(8.0F + (-db - cb) * 16.0F);
            }

            float nb = (t + v + x + z) / 4.0F;
            float ob = (u + w + y + ab) / 4.0F;
            float pb = sprites[0].getWidth() / (sprites[0].getMaxU() - sprites[0].getMinU());
            float qb = sprites[0].getHeight() / (sprites[0].getMaxV() - sprites[0].getMinV());
            float rb = 4.0F / Math.max(qb, pb);
            t = MathHelper.lerp(rb, t, nb);
            v = MathHelper.lerp(rb, v, nb);
            x = MathHelper.lerp(rb, x, nb);
            z = MathHelper.lerp(rb, z, nb);
            u = MathHelper.lerp(rb, u, ob);
            w = MathHelper.lerp(rb, w, ob);
            y = MathHelper.lerp(rb, y, ob);
            ab = MathHelper.lerp(rb, ab, ob);
            int sb = this.method_3343(extendedBlockView, blockPos);
            int tb = sb >> 16 & 65535;
            int ub = sb & 65535;
            float vb = 1.0F * f;
            float wb = 1.0F * g;
            float xb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).texture(t, u).texture(tb, ub).next();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).texture(v, w).texture(tb, ub).next();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).texture(x, y).texture(tb, ub).next();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).texture(z, ab).texture(tb, ub).next();
            if (fluidState.method_15756(extendedBlockView, blockPos.up())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).texture(t, u).texture(tb, ub).next();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).texture(z, ab).texture(tb, ub).next();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).texture(x, y).texture(tb, ub).next();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).texture(v, w).texture(tb, ub).next();
            }
        }

        if (bl3) {
            float yb = sprites[0].getMinU();
            float zb = sprites[0].getMaxU();
            float ac = sprites[0].getMinV();
            float bc = sprites[0].getMaxV();
            int cc = this.method_3343(extendedBlockView, blockPos.down());
            int dc = cc >> 16 & 65535;
            int ec = cc & 65535;
            float fc = 0.5F * f;
            float gc = 0.5F * g;
            float hc = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(fc, gc, hc, 1.0F).texture(yb, bc).texture(dc, ec).next();
            bufferBuilder.vertex(d, e, r).color(fc, gc, hc, 1.0F).texture(yb, ac).texture(dc, ec).next();
            bufferBuilder.vertex(d + 1.0, e, r).color(fc, gc, hc, 1.0F).texture(zb, ac).texture(dc, ec).next();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(fc, gc, hc, 1.0F).texture(zb, bc).texture(dc, ec).next();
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
                direction = Direction.field_11043;
                bl9 = bl4;
            } else if (ic == 1) {
                jc = p;
                kc = o;
                lc = d + 1.0;
                mc = d;
                nc = r + 1.0 - 0.001F;
                oc = r + 1.0 - 0.001F;
                direction = Direction.field_11035;
                bl9 = bl5;
            } else if (ic == 2) {
                jc = o;
                kc = n;
                lc = d + 0.001F;
                mc = d + 0.001F;
                nc = r + 1.0;
                oc = r;
                direction = Direction.field_11039;
                bl9 = bl6;
            } else {
                jc = q;
                kc = p;
                lc = d + 1.0 - 0.001F;
                mc = d + 1.0 - 0.001F;
                nc = r;
                oc = r + 1.0;
                direction = Direction.field_11034;
                bl9 = bl7;
            }

            if (bl9 && !method_3344(extendedBlockView, blockPos, direction, Math.max(jc, kc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.offset(direction);
                Sprite sprite3 = sprites[1];
                if (!bl) {
                    Block block = extendedBlockView.method_8320(blockPos2).getBlock();
                    if (block == Blocks.field_10033 || block instanceof StainedGlassBlock) {
                        sprite3 = this.field_4164;
                    }
                }

                float hd = sprite3.getU(0.0);
                float id = sprite3.getU(8.0);
                float jd = sprite3.getV((1.0F - jc) * 16.0F * 0.5F);
                float kd = sprite3.getV((1.0F - kc) * 16.0F * 0.5F);
                float ld = sprite3.getV(8.0);
                int md = this.method_3343(extendedBlockView, blockPos2);
                int nd = md >> 16 & 65535;
                int od = md & 65535;
                float pd = ic < 2 ? 0.8F : 0.6F;
                float qd = 1.0F * pd * f;
                float rd = 1.0F * pd * g;
                float sd = 1.0F * pd * h;
                bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).texture(hd, jd).texture(nd, od).next();
                bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).texture(id, kd).texture(nd, od).next();
                bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).texture(id, ld).texture(nd, od).next();
                bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).texture(hd, ld).texture(nd, od).next();
                if (sprite3 != this.field_4164) {
                    bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).texture(hd, ld).texture(nd, od).next();
                    bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).texture(id, ld).texture(nd, od).next();
                    bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).texture(id, kd).texture(nd, od).next();
                    bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).texture(hd, jd).texture(nd, od).next();
                }
            }
        }

        return bl8;
    }

    private int method_3343(ExtendedBlockView extendedBlockView, BlockPos blockPos) {
        int i = extendedBlockView.getLightmapIndex(blockPos, 0);
        int j = extendedBlockView.getLightmapIndex(blockPos.up(), 0);
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getNorthWestCornerFluidHeight(BlockView blockView, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.add(-(j & 1), 0, -(j >> 1 & 1));
            if (blockView.method_8316(blockPos2.up()).getFluid().matchesType(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = blockView.method_8316(blockPos2);
            if (fluidState.getFluid().matchesType(fluid)) {
                float g = fluidState.getHeight(blockView, blockPos2);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!blockView.method_8320(blockPos2).method_11620().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

