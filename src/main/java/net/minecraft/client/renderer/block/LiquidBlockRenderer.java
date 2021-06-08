package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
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
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class LiquidBlockRenderer {
    private static final float MAX_FLUID_HEIGHT = 0.8888889F;
    private final TextureAtlasSprite[] lavaIcons = new TextureAtlasSprite[2];
    private final TextureAtlasSprite[] waterIcons = new TextureAtlasSprite[2];
    private TextureAtlasSprite waterOverlay;

    protected void setupSprites() {
        this.lavaIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.LAVA.defaultBlockState()).getParticleIcon();
        this.lavaIcons[1] = ModelBakery.LAVA_FLOW.sprite();
        this.waterIcons[0] = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(Blocks.WATER.defaultBlockState()).getParticleIcon();
        this.waterIcons[1] = ModelBakery.WATER_FLOW.sprite();
        this.waterOverlay = ModelBakery.WATER_OVERLAY.sprite();
    }

    private static boolean isNeighborSameFluid(BlockGetter level, BlockPos pos, Direction side, FluidState state) {
        BlockPos blockPos = pos.relative(side);
        FluidState fluidState = level.getFluidState(blockPos);
        return fluidState.getType().isSame(state.getType());
    }

    private static boolean isFaceOccludedByState(BlockGetter blockGetter, Direction direction, float f, BlockPos blockPos, BlockState blockState) {
        if (blockState.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockGetter, blockPos);
            return Shapes.blockOccudes(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    private static boolean isFaceOccludedByNeighbor(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f) {
        BlockPos blockPos2 = blockPos.relative(direction);
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        return isFaceOccludedByState(blockGetter, direction, f, blockPos2, blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction) {
        return isFaceOccludedByState(blockGetter, direction.getOpposite(), 1.0F, blockPos, blockState);
    }

    public static boolean shouldRenderFace(
        BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, FluidState fluidState, BlockState blockState, Direction direction
    ) {
        return !isFaceOccludedBySelf(blockAndTintGetter, blockPos, blockState, direction)
            && !isNeighborSameFluid(blockAndTintGetter, blockPos, direction, fluidState);
    }

    public boolean tesselate(BlockAndTintGetter lightReader, BlockPos pos, VertexConsumer vertexBuilder, FluidState fluidState) {
        boolean bl = fluidState.is(FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        BlockState blockState = lightReader.getBlockState(pos);
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(lightReader, pos);
        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        boolean bl2 = !isNeighborSameFluid(lightReader, pos, Direction.UP, fluidState);
        boolean bl3 = shouldRenderFace(lightReader, pos, fluidState, blockState, Direction.DOWN)
            && !isFaceOccludedByNeighbor(lightReader, pos, Direction.DOWN, 0.8888889F);
        boolean bl4 = shouldRenderFace(lightReader, pos, fluidState, blockState, Direction.NORTH);
        boolean bl5 = shouldRenderFace(lightReader, pos, fluidState, blockState, Direction.SOUTH);
        boolean bl6 = shouldRenderFace(lightReader, pos, fluidState, blockState, Direction.WEST);
        boolean bl7 = shouldRenderFace(lightReader, pos, fluidState, blockState, Direction.EAST);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        }

        boolean bl8 = false;
        float j = lightReader.getShade(Direction.DOWN, true);
        float k = lightReader.getShade(Direction.UP, true);
        float l = lightReader.getShade(Direction.NORTH, true);
        float m = lightReader.getShade(Direction.WEST, true);
        float n = this.getWaterHeight(lightReader, pos, fluidState.getType());
        float o = this.getWaterHeight(lightReader, pos.south(), fluidState.getType());
        float p = this.getWaterHeight(lightReader, pos.east().south(), fluidState.getType());
        float q = this.getWaterHeight(lightReader, pos.east(), fluidState.getType());
        double d = pos.getX() & 15;
        double e = pos.getY() & 15;
        double r = pos.getZ() & 15;
        float s = 0.001F;
        float t = bl3 ? 0.001F : 0.0F;
        if (bl2 && !isFaceOccludedByNeighbor(lightReader, pos, Direction.UP, Math.min(Math.min(n, o), Math.min(p, q)))) {
            bl8 = true;
            n -= 0.001F;
            o -= 0.001F;
            p -= 0.001F;
            q -= 0.001F;
            Vec3 vec3 = fluidState.getFlow(lightReader, pos);
            float u;
            float w;
            float y;
            float ab;
            float v;
            float x;
            float z;
            float bb;
            if (vec3.x == 0.0 && vec3.z == 0.0) {
                TextureAtlasSprite textureAtlasSprite = textureAtlasSprites[0];
                u = textureAtlasSprite.getU(0.0);
                v = textureAtlasSprite.getV(0.0);
                w = u;
                x = textureAtlasSprite.getV(16.0);
                y = textureAtlasSprite.getU(16.0);
                z = x;
                ab = y;
                bb = v;
            } else {
                TextureAtlasSprite textureAtlasSprite2 = textureAtlasSprites[1];
                float cb = (float)Mth.atan2(vec3.z, vec3.x) - (float) (Math.PI / 2);
                float db = Mth.sin(cb) * 0.25F;
                float eb = Mth.cos(cb) * 0.25F;
                float fb = 8.0F;
                u = textureAtlasSprite2.getU(8.0F + (-eb - db) * 16.0F);
                v = textureAtlasSprite2.getV(8.0F + (-eb + db) * 16.0F);
                w = textureAtlasSprite2.getU(8.0F + (-eb + db) * 16.0F);
                x = textureAtlasSprite2.getV(8.0F + (eb + db) * 16.0F);
                y = textureAtlasSprite2.getU(8.0F + (eb + db) * 16.0F);
                z = textureAtlasSprite2.getV(8.0F + (eb - db) * 16.0F);
                ab = textureAtlasSprite2.getU(8.0F + (eb - db) * 16.0F);
                bb = textureAtlasSprite2.getV(8.0F + (-eb - db) * 16.0F);
            }

            float ob = (u + w + y + ab) / 4.0F;
            float pb = (v + x + z + bb) / 4.0F;
            float qb = textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
            float rb = textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
            float sb = 4.0F / Math.max(rb, qb);
            u = Mth.lerp(sb, u, ob);
            w = Mth.lerp(sb, w, ob);
            y = Mth.lerp(sb, y, ob);
            ab = Mth.lerp(sb, ab, ob);
            v = Mth.lerp(sb, v, pb);
            x = Mth.lerp(sb, x, pb);
            z = Mth.lerp(sb, z, pb);
            bb = Mth.lerp(sb, bb, pb);
            int tb = this.getLightColor(lightReader, pos);
            float ub = k * f;
            float vb = k * g;
            float wb = k * h;
            this.vertex(vertexBuilder, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
            this.vertex(vertexBuilder, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            this.vertex(vertexBuilder, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
            this.vertex(vertexBuilder, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
            if (fluidState.shouldRenderBackwardUpFace(lightReader, pos.above())) {
                this.vertex(vertexBuilder, d + 0.0, e + n, r + 0.0, ub, vb, wb, u, v, tb);
                this.vertex(vertexBuilder, d + 1.0, e + q, r + 0.0, ub, vb, wb, ab, bb, tb);
                this.vertex(vertexBuilder, d + 1.0, e + p, r + 1.0, ub, vb, wb, y, z, tb);
                this.vertex(vertexBuilder, d + 0.0, e + o, r + 1.0, ub, vb, wb, w, x, tb);
            }
        }

        if (bl3) {
            float xb = textureAtlasSprites[0].getU0();
            float yb = textureAtlasSprites[0].getU1();
            float zb = textureAtlasSprites[0].getV0();
            float ac = textureAtlasSprites[0].getV1();
            int bc = this.getLightColor(lightReader, pos.below());
            float cc = j * f;
            float dc = j * g;
            float ec = j * h;
            this.vertex(vertexBuilder, d, e + t, r + 1.0, cc, dc, ec, xb, ac, bc);
            this.vertex(vertexBuilder, d, e + t, r, cc, dc, ec, xb, zb, bc);
            this.vertex(vertexBuilder, d + 1.0, e + t, r, cc, dc, ec, yb, zb, bc);
            this.vertex(vertexBuilder, d + 1.0, e + t, r + 1.0, cc, dc, ec, yb, ac, bc);
            bl8 = true;
        }

        int fc = this.getLightColor(lightReader, pos);

        for (int gc = 0; gc < 4; gc++) {
            float hc;
            float ic;
            double jc;
            double lc;
            double kc;
            double mc;
            Direction direction;
            boolean bl9;
            if (gc == 0) {
                hc = n;
                ic = q;
                jc = d;
                kc = d + 1.0;
                lc = r + 0.001F;
                mc = r + 0.001F;
                direction = Direction.NORTH;
                bl9 = bl4;
            } else if (gc == 1) {
                hc = p;
                ic = o;
                jc = d + 1.0;
                kc = d;
                lc = r + 1.0 - 0.001F;
                mc = r + 1.0 - 0.001F;
                direction = Direction.SOUTH;
                bl9 = bl5;
            } else if (gc == 2) {
                hc = o;
                ic = n;
                jc = d + 0.001F;
                kc = d + 0.001F;
                lc = r + 1.0;
                mc = r;
                direction = Direction.WEST;
                bl9 = bl6;
            } else {
                hc = q;
                ic = p;
                jc = d + 1.0 - 0.001F;
                kc = d + 1.0 - 0.001F;
                lc = r;
                mc = r + 1.0;
                direction = Direction.EAST;
                bl9 = bl7;
            }

            if (bl9 && !isFaceOccludedByNeighbor(lightReader, pos, direction, Math.max(hc, ic))) {
                bl8 = true;
                BlockPos blockPos = pos.relative(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = lightReader.getBlockState(blockPos).getBlock();
                    if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                float fd = textureAtlasSprite3.getU(0.0);
                float gd = textureAtlasSprite3.getU(8.0);
                float hd = textureAtlasSprite3.getV((1.0F - hc) * 16.0F * 0.5F);
                float id = textureAtlasSprite3.getV((1.0F - ic) * 16.0F * 0.5F);
                float jd = textureAtlasSprite3.getV(8.0);
                float kd = gc < 2 ? l : m;
                float ld = k * kd * f;
                float md = k * kd * g;
                float nd = k * kd * h;
                this.vertex(vertexBuilder, jc, e + hc, lc, ld, md, nd, fd, hd, fc);
                this.vertex(vertexBuilder, kc, e + ic, mc, ld, md, nd, gd, id, fc);
                this.vertex(vertexBuilder, kc, e + t, mc, ld, md, nd, gd, jd, fc);
                this.vertex(vertexBuilder, jc, e + t, lc, ld, md, nd, fd, jd, fc);
                if (textureAtlasSprite3 != this.waterOverlay) {
                    this.vertex(vertexBuilder, jc, e + t, lc, ld, md, nd, fd, jd, fc);
                    this.vertex(vertexBuilder, kc, e + t, mc, ld, md, nd, gd, jd, fc);
                    this.vertex(vertexBuilder, kc, e + ic, mc, ld, md, nd, gd, id, fc);
                    this.vertex(vertexBuilder, jc, e + hc, lc, ld, md, nd, fd, hd, fc);
                }
            }
        }

        return bl8;
    }

    private void vertex(VertexConsumer vertexBuilder, double x, double y, double z, float red, float green, float blue, float u, float v, int packedLight) {
        vertexBuilder.vertex(x, y, z).color(red, green, blue, 1.0F).uv(u, v).uv2(packedLight).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter lightReader, BlockPos pos) {
        int i = LevelRenderer.getLightColor(lightReader, pos);
        int j = LevelRenderer.getLightColor(lightReader, pos.above());
        int k = i & 0xFF;
        int l = j & 0xFF;
        int m = i >> 16 & 0xFF;
        int n = j >> 16 & 0xFF;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }

    private float getWaterHeight(BlockGetter reader, BlockPos pos, Fluid fluid) {
        int i = 0;
        float f = 0.0F;

        for (int j = 0; j < 4; j++) {
            BlockPos blockPos = pos.offset(-(j & 1), 0, -(j >> 1 & 1));
            if (reader.getFluidState(blockPos.above()).getType().isSame(fluid)) {
                return 1.0F;
            }

            FluidState fluidState = reader.getFluidState(blockPos);
            if (fluidState.getType().isSame(fluid)) {
                float g = fluidState.getHeight(reader, blockPos);
                if (g >= 0.8F) {
                    f += g * 10.0F;
                    i += 10;
                } else {
                    f += g;
                    i++;
                }
            } else if (!reader.getBlockState(blockPos).getMaterial().isSolid()) {
                i++;
            }
        }

        return f / i;
    }
}

