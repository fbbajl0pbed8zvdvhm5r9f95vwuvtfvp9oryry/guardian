package net.minecraft.world;

import java.util.function.BiFunction;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public interface BlockView {
    @Nullable
    BlockEntity getBlockEntity(BlockPos blockPos);

    BlockState getBlockState(BlockPos blockPos);

    FluidState getFluidState(BlockPos blockPos);

    default int getBlockLight(BlockPos blockPos) {
        return this.getBlockState(blockPos).getLight();
    }

    default int getMaxLight() {
        return 15;
    }

    default int getHeight() {
        return 256;
    }

    default BlockHitResult m_67280428(C_17247191 c_17247191) {
        return m_25750008(c_17247191, (c_17247191x, blockPos) -> {
            BlockState blockState = this.getBlockState(blockPos);
            FluidState fluidState = this.getFluidState(blockPos);
            Vec3d vec3d = c_17247191x.m_85740273();
            Vec3d vec3d2 = c_17247191x.m_64805439();
            VoxelShape voxelShape = c_17247191x.m_64173389(blockState, this, blockPos);
            BlockHitResult blockHitResult = this.m_11322447(vec3d, vec3d2, blockPos, voxelShape, blockState);
            VoxelShape voxelShape2 = c_17247191x.m_08485694(fluidState, this, blockPos);
            BlockHitResult blockHitResult2 = voxelShape2.raycast(vec3d, vec3d2, blockPos);
            double d = blockHitResult == null ? Double.MAX_VALUE : c_17247191x.m_85740273().squaredDistanceTo(blockHitResult.getFacePos());
            double e = blockHitResult2 == null ? Double.MAX_VALUE : c_17247191x.m_85740273().squaredDistanceTo(blockHitResult2.getFacePos());
            return d <= e ? blockHitResult : blockHitResult2;
        }, c_17247191x -> {
            Vec3d vec3d = c_17247191x.m_85740273().subtract(c_17247191x.m_64805439());
            return BlockHitResult.miss(c_17247191x.m_64805439(), Direction.getNearest(vec3d.x, vec3d.y, vec3d.z), new BlockPos(c_17247191x.m_64805439()));
        });
    }

    @Nullable
    default BlockHitResult m_11322447(Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, VoxelShape voxelShape, BlockState blockState) {
        BlockHitResult blockHitResult = voxelShape.raycast(vec3d, vec3d2, blockPos);
        if (blockHitResult != null) {
            BlockHitResult blockHitResult2 = blockState.getInteractionShape(this, blockPos).raycast(vec3d, vec3d2, blockPos);
            if (blockHitResult2 != null
                && blockHitResult2.getFacePos().subtract(vec3d).squaredDistanceToOrigin()
                    < blockHitResult.getFacePos().subtract(vec3d).squaredDistanceToOrigin()) {
                return blockHitResult.withFace(blockHitResult2.getFace());
            }
        }

        return blockHitResult;
    }

    static <T> T m_25750008(C_17247191 c_17247191, BiFunction<C_17247191, BlockPos, T> biFunction, Function<C_17247191, T> function) {
        Vec3d vec3d = c_17247191.m_85740273();
        Vec3d vec3d2 = c_17247191.m_64805439();
        if (vec3d.equals(vec3d2)) {
            return function.apply(c_17247191);
        }

        double d = MathHelper.m_23874002(-1.0E-7, vec3d2.x, vec3d.x);
        double e = MathHelper.m_23874002(-1.0E-7, vec3d2.y, vec3d.y);
        double f = MathHelper.m_23874002(-1.0E-7, vec3d2.z, vec3d.z);
        double g = MathHelper.m_23874002(-1.0E-7, vec3d.x, vec3d2.x);
        double h = MathHelper.m_23874002(-1.0E-7, vec3d.y, vec3d2.y);
        double i = MathHelper.m_23874002(-1.0E-7, vec3d.z, vec3d2.z);
        int j = MathHelper.floor(g);
        int k = MathHelper.floor(h);
        int l = MathHelper.floor(i);
        BlockPos.Mutable mutable = new BlockPos.Mutable(j, k, l);
        T object = biFunction.apply(c_17247191, mutable);
        if (object != null) {
            return object;
        }

        double m = d - g;
        double n = e - h;
        double o = f - i;
        int p = MathHelper.m_06800284(m);
        int q = MathHelper.m_06800284(n);
        int r = MathHelper.m_06800284(o);
        double s = p == 0 ? Double.MAX_VALUE : p / m;
        double t = q == 0 ? Double.MAX_VALUE : q / n;
        double u = r == 0 ? Double.MAX_VALUE : r / o;
        double v = s * (p > 0 ? 1.0 - MathHelper.fractionalPart(g) : MathHelper.fractionalPart(g));
        double w = t * (q > 0 ? 1.0 - MathHelper.fractionalPart(h) : MathHelper.fractionalPart(h));
        double x = u * (r > 0 ? 1.0 - MathHelper.fractionalPart(i) : MathHelper.fractionalPart(i));

        while (v <= 1.0 || w <= 1.0 || x <= 1.0) {
            if (v < w) {
                if (v < x) {
                    j += p;
                    v += s;
                } else {
                    l += r;
                    x += u;
                }
            } else if (w < x) {
                k += q;
                w += t;
            } else {
                l += r;
                x += u;
            }

            T object2 = biFunction.apply(c_17247191, mutable.set(j, k, l));
            if (object2 != null) {
                return object2;
            }
        }

        return function.apply(c_17247191);
    }
}

