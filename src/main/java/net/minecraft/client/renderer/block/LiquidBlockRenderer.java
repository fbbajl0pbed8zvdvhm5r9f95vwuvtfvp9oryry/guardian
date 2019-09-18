package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndBiomeGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class LiquidBlockRenderer {
    private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    protected void setupSprites() {
        TextureAtlas textureAtlas = Minecraft.getInstance().getTextureAtlas();
        this.lavaIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.LAVA.defaultBlockState()).getParticleIcon();
        this.lavaIcons[1] = textureAtlas.getSprite(ModelBakery.LAVA_FLOW);
        this.waterIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        this.waterIcons[1] = textureAtlas.getSprite(ModelBakery.WATER_FLOW);
        this.waterOverlay = textureAtlas.getSprite(ModelBakery.WATER_OVERLAY);
    }

    private static boolean isNeighborSameFluid(BlockGetter blockGetter, BlockPos blockPos, Direction direction, FluidState fluidState) {
        BlockPos blockPos2 = blockPos.relative(direction);
        FluidState fluidState2 = blockGetter.getFluidState(blockPos2);
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccluded(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        if (blockState.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockGetter, blockPos2);
            return Shapes.blockOccudes(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    public boolean tesselate(BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos, BufferBuilder bufferBuilder, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndBiomeGetter, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.DOWN, fluidState)
            && !isFaceOccluded(blockAndBiomeGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameFluid(blockAndBiomeGetter, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getWaterHeight(blockAndBiomeGetter, blockPos, fluidState.getType());
        float o = this.getWaterHeight(blockAndBiomeGetter, blockPos.south(), fluidState.getType());
        float p = this.getWaterHeight(blockAndBiomeGetter, blockPos.east().south(), fluidState.getType());
        float q = this.getWaterHeight(blockAndBiomeGetter, blockPos.east(), fluidState.getType());
        double d = blockPos.getX();
        double e = blockPos.getY();
        double r = blockPos.getZ();
        float s = 0.001F;
        if (bl2 && !isFaceOccluded(blockAndBiomeGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3 vec3 = fluidState.getFlow(blockAndBiomeGetter, blockPos);
            float t;
            float v;
            float x;
            float z;
            float u;
            float w;
            float y;
            float ab;
            if (vec3.x == 0.0 && vec3.z == 0.0) {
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
                float bb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                float cb = Mth.sin(bb) * 0.25F;
                float db = Mth.cos(bb) * 0.25F;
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
            float pb = textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
            float qb = textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
            float rb = 4.0F / Math.max(qb, pb);
            t = Mth.lerp(rb, t, nb);
            v = Mth.lerp(rb, v, nb);
            x = Mth.lerp(rb, x, nb);
            z = Mth.lerp(rb, z, nb);
            u = Mth.lerp(rb, u, ob);
            w = Mth.lerp(rb, w, ob);
            y = Mth.lerp(rb, y, ob);
            ab = Mth.lerp(rb, ab, ob);
            int sb = this.getLightColor(blockAndBiomeGetter, blockPos);
            int tb = sb >> 16 & 65535;
            int ub = sb & 65535;
            float vb = 1.0F * f;
            float wb = 1.0F * g;
            float xb = 1.0F * h;
            bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).uv(t, u).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).uv(v, w).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).uv(x, y).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).uv(z, ab).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
            if (fluidState.shouldRenderBackwardUpFace(blockAndBiomeGetter, blockPos.above())) {
                bufferBuilder.vertex(d + 0.0, e + n, r + 0.0).color(vb, wb, xb, 1.0F).uv(t, u).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e + q, r + 0.0).color(vb, wb, xb, 1.0F).uv(z, ab).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 1.0, e + p, r + 1.0).color(vb, wb, xb, 1.0F).uv(x, y).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(d + 0.0, e + o, r + 1.0).color(vb, wb, xb, 1.0F).uv(v, w).uv2(tb, ub).normal(0.0F, 1.0F, 0.0F).endVertex();
            }
        }

        if (bl3) {
            float yb = textureAtlasSprites[0].getU0();
            float zb = textureAtlasSprites[0].getU1();
            float ac = textureAtlasSprites[0].getV0();
            float bc = textureAtlasSprites[0].getV1();
            int cc = this.getLightColor(blockAndBiomeGetter, blockPos.below());
            int dc = cc >> 16 & 65535;
            int ec = cc & 65535;
            float fc = 0.5F * f;
            float gc = 0.5F * g;
            float hc = 0.5F * h;
            bufferBuilder.vertex(d, e, r + 1.0).color(fc, gc, hc, 1.0F).uv(yb, bc).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d, e, r).color(fc, gc, hc, 1.0F).uv(yb, ac).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d + 1.0, e, r).color(fc, gc, hc, 1.0F).uv(zb, ac).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(d + 1.0, e, r + 1.0).color(fc, gc, hc, 1.0F).uv(zb, bc).uv2(dc, ec).normal(0.0F, 1.0F, 0.0F).endVertex();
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

            if (bl9 && !isFaceOccluded(blockAndBiomeGetter, blockPos, direction, Math.max(jc, kc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.relative(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockAndBiomeGetter.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float hd = textureAtlasSprite3.getU(0.0);
                float id = textureAtlasSprite3.getU(8.0);
                float jd = textureAtlasSprite3.getV((1.0F - jc) * 16.0F * 0.5F);
                float kd = textureAtlasSprite3.getV((1.0F - kc) * 16.0F * 0.5F);
                float ld = textureAtlasSprite3.getV(8.0);
                int md = this.getLightColor(blockAndBiomeGetter, blockPos2);
                int nd = md >> 16 & 65535;
                int od = md & 65535;
                float pd = ic < 2 ? 0.8F : 0.6F;
                float qd = 1.0F * pd * f;
                float rd = 1.0F * pd * g;
                float sd = 1.0F * pd * h;
                bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).uv(hd, jd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).uv(id, kd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).uv(id, ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).uv(hd, ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                if (textureAtlasSprite3 != this.waterOverlay) {
                    bufferBuilder.vertex(lc, e + 0.0, nc).color(qd, rd, sd, 1.0F).uv(hd, ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(mc, e + 0.0, oc).color(qd, rd, sd, 1.0F).uv(id, ld).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(mc, e + kc, oc).color(qd, rd, sd, 1.0F).uv(id, kd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(lc, e + jc, nc).color(qd, rd, sd, 1.0F).uv(hd, jd).uv2(nd, od).normal(0.0F, 1.0F, 0.0F).endVertex();
                }
            }
        }

        return bl8;
    }

    private int getLightColor(BlockAndBiomeGetter blockAndBiomeGetter, BlockPos blockPos) {
        int i = blockAndBiomeGetter.getLightColor(blockPos);
        int j = blockAndBiomeGetter.getLightColor(blockPos.above());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getWaterHeight(BlockGetter blockGetter, BlockPos blockPos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos2 = blockPos.offset(-(j & 1), 0, -(j >> 1 & 1));
            if (blockGetter.getFluidState(blockPos2.above()).getType().isSame(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = blockGetter.getFluidState(blockPos2);
            if (fluidState.getType().isSame(fluid)) {
                float g = fluidState.getHeight(blockGetter, blockPos2);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!blockGetter.getBlockState(blockPos2).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

