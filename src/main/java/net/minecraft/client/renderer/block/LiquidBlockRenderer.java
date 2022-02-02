package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Iterator;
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
import net.minecraft.tags.Tag;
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

    private static boolean isNeighborSameFluid(FluidState fluidState, FluidState fluidState2) {
        return fluidState2.getType().isSame(fluidState.getType());
    }

    private static boolean isFaceOccludedByState(BlockGetter blockGetter, Direction direction, float f, BlockPos blockPos, BlockState blockState) {
        if (blockState.canOcclude()) {
            VoxelShape voxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, (double)f, 1.0);
            VoxelShape voxelShape2 = blockState.getOcclusionShape(blockGetter, blockPos);
            return Shapes.blockOccudes(voxelShape, voxelShape2, direction);
        } else {
            return false;
        }
    }

    private static boolean isFaceOccludedByNeighbor(BlockGetter blockGetter, BlockPos blockPos, Direction direction, float f, BlockState blockState) {
        return isFaceOccludedByState(blockGetter, direction, f, blockPos.relative(direction), blockState);
    }

    private static boolean isFaceOccludedBySelf(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Direction direction) {
        return isFaceOccludedByState(blockGetter, direction.getOpposite(), 1.0F, blockPos, blockState);
    }

    public static boolean shouldRenderFace(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, FluidState fluidState, BlockState blockState, Direction direction, FluidState fluidState2) {
        return !isFaceOccludedBySelf(blockAndTintGetter, blockPos, blockState, direction) && !isNeighborSameFluid(fluidState, fluidState2);
    }

    public boolean tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState) {
        boolean bl = fluidState.is((Tag)FluidTags.LAVA);
        TextureAtlasSprite[] textureAtlasSprites = bl ? this.lavaIcons : this.waterIcons;
        int i = bl ? 16777215 : BiomeColors.getAverageWaterColor(blockAndTintGetter, blockPos);
        float f = (float)(i >> 16 & 255) / 255.0F;
        float g = (float)(i >> 8 & 255) / 255.0F;
        float h = (float)(i & 255) / 255.0F;
        BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.DOWN));
        FluidState fluidState2 = blockState2.getFluidState();
        BlockState blockState3 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.UP));
        FluidState fluidState3 = blockState3.getFluidState();
        BlockState blockState4 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.NORTH));
        FluidState fluidState4 = blockState4.getFluidState();
        BlockState blockState5 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.SOUTH));
        FluidState fluidState5 = blockState5.getFluidState();
        BlockState blockState6 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.WEST));
        FluidState fluidState6 = blockState6.getFluidState();
        BlockState blockState7 = blockAndTintGetter.getBlockState(blockPos.relative(Direction.EAST));
        FluidState fluidState7 = blockState7.getFluidState();
        boolean bl2 = !isNeighborSameFluid(fluidState, fluidState3);
        boolean bl3 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.DOWN, fluidState2) && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.DOWN, 0.8888889F, blockState2);
        boolean bl4 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.NORTH, fluidState4);
        boolean bl5 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.SOUTH, fluidState5);
        boolean bl6 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.WEST, fluidState6);
        boolean bl7 = shouldRenderFace(blockAndTintGetter, blockPos, fluidState, blockState, Direction.EAST, fluidState7);
        if (!bl2 && !bl3 && !bl7 && !bl6 && !bl4 && !bl5) {
            return false;
        } else {
            boolean bl8 = false;
            float j = blockAndTintGetter.getShade(Direction.DOWN, true);
            float k = blockAndTintGetter.getShade(Direction.UP, true);
            float l = blockAndTintGetter.getShade(Direction.NORTH, true);
            float m = blockAndTintGetter.getShade(Direction.WEST, true);
            Fluid fluid = fluidState.getType();
            float n = this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, fluidState);
            float w;
            float x;
            float y;
            float z;
            if (n >= 1.0F) {
                w = 1.0F;
                x = 1.0F;
                y = 1.0F;
                z = 1.0F;
            } else {
                float s = this.getHeight(blockAndTintGetter, fluid, blockPos.north(), blockState4, fluidState4);
                float t = this.getHeight(blockAndTintGetter, fluid, blockPos.south(), blockState5, fluidState5);
                float u = this.getHeight(blockAndTintGetter, fluid, blockPos.east(), blockState7, fluidState7);
                float v = this.getHeight(blockAndTintGetter, fluid, blockPos.west(), blockState6, fluidState6);
                w = this.calculateAverageHeight(blockAndTintGetter, fluid, n, s, u, blockPos.relative(Direction.NORTH).relative(Direction.EAST));
                x = this.calculateAverageHeight(blockAndTintGetter, fluid, n, s, v, blockPos.relative(Direction.NORTH).relative(Direction.WEST));
                y = this.calculateAverageHeight(blockAndTintGetter, fluid, n, t, u, blockPos.relative(Direction.SOUTH).relative(Direction.EAST));
                z = this.calculateAverageHeight(blockAndTintGetter, fluid, n, t, v, blockPos.relative(Direction.SOUTH).relative(Direction.WEST));
            }

            double d = (double)(blockPos.getX() & 15);
            double e = (double)(blockPos.getY() & 15);
            double ab = (double)(blockPos.getZ() & 15);
            float bb = 0.001F;
            float cb = bl3 ? 0.001F : 0.0F;
            float pb;
            float rb;
            float tb;
            float hd;
            float id;
            float sb;
            float ub;
            float wb;
            float nd;
            float od;
            if (bl2 && !isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, Direction.UP, Math.min(Math.min(x, z), Math.min(y, w)), blockState3)) {
                bl8 = true;
                x -= 0.001F;
                z -= 0.001F;
                y -= 0.001F;
                w -= 0.001F;
                Vec3 vec3 = fluidState.getFlow(blockAndTintGetter, blockPos);
                TextureAtlasSprite textureAtlasSprite2;
                float yb;
                float zb;
                float ac;
                float bc;
                if (vec3.x == 0.0 && vec3.z == 0.0) {
                    textureAtlasSprite2 = textureAtlasSprites[0];
                    pb = textureAtlasSprite2.getU(0.0);
                    id = textureAtlasSprite2.getV(0.0);
                    rb = pb;
                    sb = textureAtlasSprite2.getV(16.0);
                    tb = textureAtlasSprite2.getU(16.0);
                    ub = sb;
                    hd = tb;
                    wb = id;
                } else {
                    textureAtlasSprite2 = textureAtlasSprites[1];
                    yb = (float)Mth.atan2(vec3.z, vec3.x) - 1.5707964F;
                    zb = Mth.sin(yb) * 0.25F;
                    ac = Mth.cos(yb) * 0.25F;
                    bc = 8.0F;
                    pb = textureAtlasSprite2.getU((double)(8.0F + (-ac - zb) * 16.0F));
                    id = textureAtlasSprite2.getV((double)(8.0F + (-ac + zb) * 16.0F));
                    rb = textureAtlasSprite2.getU((double)(8.0F + (-ac + zb) * 16.0F));
                    sb = textureAtlasSprite2.getV((double)(8.0F + (ac + zb) * 16.0F));
                    tb = textureAtlasSprite2.getU((double)(8.0F + (ac + zb) * 16.0F));
                    ub = textureAtlasSprite2.getV((double)(8.0F + (ac - zb) * 16.0F));
                    hd = textureAtlasSprite2.getU((double)(8.0F + (ac - zb) * 16.0F));
                    wb = textureAtlasSprite2.getV((double)(8.0F + (-ac - zb) * 16.0F));
                }

                float xb = (pb + rb + tb + hd) / 4.0F;
                yb = (id + sb + ub + wb) / 4.0F;
                zb = (float)textureAtlasSprites[0].getWidth() / (textureAtlasSprites[0].getU1() - textureAtlasSprites[0].getU0());
                ac = (float)textureAtlasSprites[0].getHeight() / (textureAtlasSprites[0].getV1() - textureAtlasSprites[0].getV0());
                bc = 4.0F / Math.max(ac, zb);
                pb = Mth.lerp(bc, pb, xb);
                rb = Mth.lerp(bc, rb, xb);
                tb = Mth.lerp(bc, tb, xb);
                hd = Mth.lerp(bc, hd, xb);
                id = Mth.lerp(bc, id, yb);
                sb = Mth.lerp(bc, sb, yb);
                ub = Mth.lerp(bc, ub, yb);
                wb = Mth.lerp(bc, wb, yb);
                int cc = this.getLightColor(blockAndTintGetter, blockPos);
                float dc = k * f;
                nd = k * g;
                od = k * h;
                this.vertex(vertexConsumer, d + 0.0, e + (double)x, ab + 0.0, dc, nd, od, pb, id, cc);
                this.vertex(vertexConsumer, d + 0.0, e + (double)z, ab + 1.0, dc, nd, od, rb, sb, cc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)y, ab + 1.0, dc, nd, od, tb, ub, cc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)w, ab + 0.0, dc, nd, od, hd, wb, cc);
                if (fluidState.shouldRenderBackwardUpFace(blockAndTintGetter, blockPos.above())) {
                    this.vertex(vertexConsumer, d + 0.0, e + (double)x, ab + 0.0, dc, nd, od, pb, id, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)w, ab + 0.0, dc, nd, od, hd, wb, cc);
                    this.vertex(vertexConsumer, d + 1.0, e + (double)y, ab + 1.0, dc, nd, od, tb, ub, cc);
                    this.vertex(vertexConsumer, d + 0.0, e + (double)z, ab + 1.0, dc, nd, od, rb, sb, cc);
                }
            }

            if (bl3) {
                pb = textureAtlasSprites[0].getU0();
                rb = textureAtlasSprites[0].getU1();
                tb = textureAtlasSprites[0].getV0();
                hd = textureAtlasSprites[0].getV1();
                int kc = this.getLightColor(blockAndTintGetter, blockPos.below());
                sb = j * f;
                ub = j * g;
                wb = j * h;
                this.vertex(vertexConsumer, d, e + (double)cb, ab + 1.0, sb, ub, wb, pb, hd, kc);
                this.vertex(vertexConsumer, d, e + (double)cb, ab, sb, ub, wb, pb, tb, kc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)cb, ab, sb, ub, wb, rb, tb, kc);
                this.vertex(vertexConsumer, d + 1.0, e + (double)cb, ab + 1.0, sb, ub, wb, rb, hd, kc);
                bl8 = true;
            }

            int oc = this.getLightColor(blockAndTintGetter, blockPos);
            Iterator var77 = Direction.Plane.HORIZONTAL.iterator();

            while(true) {
                Direction direction;
                double jd;
                double ld;
                double kd;
                double md;
                boolean bl12;
                do {
                    do {
                        if (!var77.hasNext()) {
                            return bl8;
                        }

                        direction = (Direction)var77.next();
                        switch (direction) {
                            case NORTH:
                                hd = x;
                                id = w;
                                jd = d;
                                kd = d + 1.0;
                                ld = ab + 0.0010000000474974513;
                                md = ab + 0.0010000000474974513;
                                bl12 = bl4;
                                break;
                            case SOUTH:
                                hd = y;
                                id = z;
                                jd = d + 1.0;
                                kd = d;
                                ld = ab + 1.0 - 0.0010000000474974513;
                                md = ab + 1.0 - 0.0010000000474974513;
                                bl12 = bl5;
                                break;
                            case WEST:
                                hd = z;
                                id = x;
                                jd = d + 0.0010000000474974513;
                                kd = d + 0.0010000000474974513;
                                ld = ab + 1.0;
                                md = ab;
                                bl12 = bl6;
                                break;
                            default:
                                hd = w;
                                id = y;
                                jd = d + 1.0 - 0.0010000000474974513;
                                kd = d + 1.0 - 0.0010000000474974513;
                                ld = ab;
                                md = ab + 1.0;
                                bl12 = bl7;
                        }
                    } while(!bl12);
                } while(isFaceOccludedByNeighbor(blockAndTintGetter, blockPos, direction, Math.max(hd, id), blockAndTintGetter.getBlockState(blockPos.relative(direction))));

                bl8 = true;
                BlockPos blockPos2 = blockPos.relative(direction);
                TextureAtlasSprite textureAtlasSprite3 = textureAtlasSprites[1];
                if (!bl) {
                    Block block = blockAndTintGetter.getBlockState(blockPos2).getBlock();
                    if (block instanceof HalfTransparentBlock || block instanceof LeavesBlock) {
                        textureAtlasSprite3 = this.waterOverlay;
                    }
                }

                nd = textureAtlasSprite3.getU(0.0);
                od = textureAtlasSprite3.getU(8.0);
                float pd = textureAtlasSprite3.getV((double)((1.0F - hd) * 16.0F * 0.5F));
                float qd = textureAtlasSprite3.getV((double)((1.0F - id) * 16.0F * 0.5F));
                float rd = textureAtlasSprite3.getV(8.0);
                float sd = direction.getAxis() == Direction.Axis.Z ? l : m;
                float td = k * sd * f;
                float ud = k * sd * g;
                float vd = k * sd * h;
                this.vertex(vertexConsumer, jd, e + (double)hd, ld, td, ud, vd, nd, pd, oc);
                this.vertex(vertexConsumer, kd, e + (double)id, md, td, ud, vd, od, qd, oc);
                this.vertex(vertexConsumer, kd, e + (double)cb, md, td, ud, vd, od, rd, oc);
                this.vertex(vertexConsumer, jd, e + (double)cb, ld, td, ud, vd, nd, rd, oc);
                if (textureAtlasSprite3 != this.waterOverlay) {
                    this.vertex(vertexConsumer, jd, e + (double)cb, ld, td, ud, vd, nd, rd, oc);
                    this.vertex(vertexConsumer, kd, e + (double)cb, md, td, ud, vd, od, rd, oc);
                    this.vertex(vertexConsumer, kd, e + (double)id, md, td, ud, vd, od, qd, oc);
                    this.vertex(vertexConsumer, jd, e + (double)hd, ld, td, ud, vd, nd, pd, oc);
                }
            }
        }
    }

    private float calculateAverageHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, float f, float g, float h, BlockPos blockPos) {
        if (!(h >= 1.0F) && !(g >= 1.0F)) {
            float[] fs = new float[2];
            if (h > 0.0F || g > 0.0F) {
                float i = this.getHeight(blockAndTintGetter, fluid, blockPos);
                if (i >= 1.0F) {
                    return 1.0F;
                }

                this.addWeightedHeight(fs, i);
            }

            this.addWeightedHeight(fs, f);
            this.addWeightedHeight(fs, h);
            this.addWeightedHeight(fs, g);
            return fs[0] / fs[1];
        } else {
            return 1.0F;
        }
    }

    private void addWeightedHeight(float[] fs, float f) {
        if (f >= 0.8F) {
            fs[0] += f * 10.0F;
            fs[1] += 10.0F;
        } else if (f >= 0.0F) {
            fs[0] += f;
            int var10002 = fs[1]++;
        }

    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos) {
        BlockState blockState = blockAndTintGetter.getBlockState(blockPos);
        return this.getHeight(blockAndTintGetter, fluid, blockPos, blockState, blockState.getFluidState());
    }

    private float getHeight(BlockAndTintGetter blockAndTintGetter, Fluid fluid, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (fluid.isSame(fluidState.getType())) {
            BlockState blockState2 = blockAndTintGetter.getBlockState(blockPos.above());
            return fluid.isSame(blockState2.getFluidState().getType()) ? 1.0F : fluidState.getOwnHeight();
        } else {
            return !blockState.getMaterial().isSolid() ? 0.0F : -1.0F;
        }
    }

    private void vertex(VertexConsumer vertexConsumer, double d, double e, double f, float g, float h, float i, float j, float k, int l) {
        vertexConsumer.vertex(d, e, f).color(g, h, i, 1.0F).uv(j, k).uv2(l).normal(0.0F, 1.0F, 0.0F).endVertex();
    }

    private int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        int i = LevelRenderer.getLightColor(blockAndTintGetter, blockPos);
        int j = LevelRenderer.getLightColor(blockAndTintGetter, blockPos.above());
        int k = i & 255;
        int l = j & 255;
        int m = i >> 16 & 255;
        int n = j >> 16 & 255;
        return (k > l ? k : l) | (m > n ? m : n) << 16;
    }
}

