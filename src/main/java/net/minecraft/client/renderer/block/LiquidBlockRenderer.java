package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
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

    public boolean tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.UP, fluidState);
        boolean bl3 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.DOWN, fluidState)
            && !isFaceOccluded(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F);
        boolean bl4 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.NORTH, fluidState);
        boolean bl5 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.SOUTH, fluidState);
        boolean bl6 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.WEST, fluidState);
        boolean bl7 = !isNeighborSameFluid(blockAndTintGetter, blockPos, Direction.EAST, fluidState);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = 0.5F;
        float k = 1.0F;
        float l = 0.8F;
        float m = 0.6F;
        float n = this.getWaterHeight(blockAndTintGetter, blockPos, fluidState.getType());
        float o = this.getWaterHeight(blockAndTintGetter, blockPos.south(), fluidState.getType());
        float p = this.getWaterHeight(blockAndTintGetter, blockPos.east().south(), fluidState.getType());
        float q = this.getWaterHeight(blockAndTintGetter, blockPos.east(), fluidState.getType());
        double d = blockPos.getX() & 15;
        double e = blockPos.getY() & 15;
        double r = blockPos.getZ() & 15;
        float s = 0.001F;
        if (bl2 && !isFaceOccluded(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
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
            int sb = this.getLightColor(blockAndTintGetter, blockPos);
            float tb = 1.0F * f;
            float ub = 1.0F * g;
            float vb = 1.0F * h;
            this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
            this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
            this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
            if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                this.vertex(vertexConsumer, d + 0.0, e + n, r + 0.0, tb, ub, vb, t, u, sb);
                this.vertex(vertexConsumer, d + 1.0, e + q, r + 0.0, tb, ub, vb, z, ab, sb);
                this.vertex(vertexConsumer, d + 1.0, e + p, r + 1.0, tb, ub, vb, x, y, sb);
                this.vertex(vertexConsumer, d + 0.0, e + o, r + 1.0, tb, ub, vb, v, w, sb);
            }
        }

        if (bl3) {
            float wb = textureAtlasSprites[0].getU0();
            float xb = textureAtlasSprites[0].getU1();
            float yb = textureAtlasSprites[0].getV0();
            float zb = textureAtlasSprites[0].getV1();
            int ac = this.getLightColor(blockAndTintGetter, blockPos.below());
            float bc = 0.5F * f;
            float cc = 0.5F * g;
            float dc = 0.5F * h;
            this.vertex(vertexConsumer, d, e, r + 1.0, bc, cc, dc, wb, zb, ac);
            this.vertex(vertexConsumer, d, e, r, bc, cc, dc, wb, yb, ac);
            this.vertex(vertexConsumer, d + 1.0, e, r, bc, cc, dc, xb, yb, ac);
            this.vertex(vertexConsumer, d + 1.0, e, r + 1.0, bc, cc, dc, xb, zb, ac);
            bl8 = true;
        }

        for (int ec = 0; ec < 4; ec++) {
            float fc;
            float gc;
            double hc;
            double jc;
            double ic;
            double kc;
            Direction direction;
            boolean bl9;
            if (ec == 0) {
                fc = n;
                gc = q;
                hc = d;
                ic = d + 1.0;
                jc = r + 0.001F;
                kc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (ec == 1) {
                fc = p;
                gc = o;
                hc = d + 1.0;
                ic = d;
                jc = r + 1.0 - 0.001F;
                kc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (ec == 2) {
                fc = o;
                gc = n;
                hc = d + 0.001F;
                ic = d + 0.001F;
                jc = r + 1.0;
                kc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                fc = q;
                gc = p;
                hc = d + 1.0 - 0.001F;
                ic = d + 1.0 - 0.001F;
                jc = r;
                kc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !isFaceOccluded(blockAndTintGetter, blockPos, direction, Math.max(fc, gc))) {
                bl8 = true;
                BlockPos blockPos2 = blockPos.relative(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                    if (block == Blocks.GLASS || block instanceof StainedGlassBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float dd = textureAtlasSprite3.getU(0.0);
                float ed = textureAtlasSprite3.getU(8.0);
                float fd = textureAtlasSprite3.getV((1.0F - fc) * 16.0F * 0.5F);
                float gd = textureAtlasSprite3.getV((1.0F - gc) * 16.0F * 0.5F);
                float hd = textureAtlasSprite3.getV(8.0);
                int id = this.getLightColor(blockAndTintGetter, blockPos2);
                float jd = ec < 2 ? 0.8F : 0.6F;
                float kd = 1.0F * jd * f;
                float ld = 1.0F * jd * g;
                float md = 1.0F * jd * h;
                this.vertex(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                this.vertex(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                this.vertex(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                this.vertex(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                if (textureAtlasSprite3 != this.waterOverlay) {
                    this.vertex(vertexConsumer, hc, e + 0.0, jc, kd, ld, md, dd, hd, id);
                    this.vertex(vertexConsumer, ic, e + 0.0, kc, kd, ld, md, ed, hd, id);
                    this.vertex(vertexConsumer, ic, e + gc, kc, kd, ld, md, ed, gd, id);
                    this.vertex(vertexConsumer, hc, e + fc, jc, kd, ld, md, dd, fd, id);
                }
            }
        }

        return bl8;
    }

    private void vertex(VertexConsumer vertexConsumer, double d, double e, double f, float g, float h, float i, float j, float k, int l) {
        vertexConsumer.vertex(d, e, f).color(g, h, i, 1.0F).uv(j, k).uv2(l).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        int i = LevelRenderer.getLightColor(blockAndTintGetter, blockPos);
        int j = LevelRenderer.getLightColor(blockAndTintGetter, blockPos.above());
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

