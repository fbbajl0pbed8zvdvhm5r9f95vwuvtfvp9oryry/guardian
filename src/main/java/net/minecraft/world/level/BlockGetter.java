package net.minecraft.world.level;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface BlockGetter extends LevelHeightAccessor {
    int MAX_BLOCK_ITERATIONS_ALONG_TRAVEL = 16;

    @Nullable
    BlockEntity getBlockEntity(BlockPos pos);

    default <T extends BlockEntity> Optional<T> getBlockEntity(BlockPos pos, BlockEntityType<T> blockEntityType) {
        BlockEntity blockEntity = this.getBlockEntity(pos);
        return blockEntity != null && blockEntity.getType() == blockEntityType ? Optional.of((T)blockEntity) : Optional.empty();
    }

    BlockState getBlockState(BlockPos pos);

    FluidState getFluidState(BlockPos pos);

    default int getLightEmission(BlockPos pos) {
        return this.getBlockState(pos).getLightEmission();
    }

    default Stream<BlockState> getBlockStates(AABB area) {
        return BlockPos.betweenClosedStream(area).map(this::getBlockState);
    }

    default BlockHitResult isBlockInLine(ClipBlockStateContext context) {
        return traverseBlocks(
            context.getFrom(),
            context.getTo(),
            context,
            (traverseContext, traversePos) -> {
                BlockState blockState = this.getBlockState(traversePos);
                Vec3 vec3 = traverseContext.getFrom().subtract(traverseContext.getTo());
                return traverseContext.isTargetBlock().test(blockState)
                    ? new BlockHitResult(
                        traverseContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(traverseContext.getTo()), false
                    )
                    : null;
            },
            failContext -> {
                Vec3 vec3 = failContext.getFrom().subtract(failContext.getTo());
                return BlockHitResult.miss(
                    failContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(failContext.getTo())
                );
            }
        );
    }

    /**
     * Checks if there's block between {@code from} and {@code to} of context.
     * This uses the collision shape of provided block.
     */
    default BlockHitResult clip(ClipContext context) {
        return traverseBlocks(context.getFrom(), context.getTo(), context, (traverseContext, traversePos) -> {
            BlockState blockState = this.getBlockState(traversePos);
            FluidState fluidState = this.getFluidState(traversePos);
            Vec3 vec3 = traverseContext.getFrom();
            Vec3 vec32 = traverseContext.getTo();
            VoxelShape voxelShape = traverseContext.getBlockShape(blockState, this, traversePos);
            BlockHitResult blockHitResult = this.clipWithInteractionOverride(vec3, vec32, traversePos, voxelShape, blockState);
            VoxelShape voxelShape2 = traverseContext.getFluidShape(fluidState, this, traversePos);
            BlockHitResult blockHitResult2 = voxelShape2.clip(vec3, vec32, traversePos);
            double d = blockHitResult == null ? Double.MAX_VALUE : traverseContext.getFrom().distanceToSqr(blockHitResult.getLocation());
            double e = blockHitResult2 == null ? Double.MAX_VALUE : traverseContext.getFrom().distanceToSqr(blockHitResult2.getLocation());
            return d <= e ? blockHitResult : blockHitResult2;
        }, failContext -> {
            Vec3 vec3 = failContext.getFrom().subtract(failContext.getTo());
            return BlockHitResult.miss(failContext.getTo(), Direction.getApproximateNearest(vec3.x, vec3.y, vec3.z), BlockPos.containing(failContext.getTo()));
        });
    }

    @Nullable
    default BlockHitResult clipWithInteractionOverride(Vec3 startVec, Vec3 endVec, BlockPos pos, VoxelShape shape, BlockState state) {
        BlockHitResult blockHitResult = shape.clip(startVec, endVec, pos);
        if (blockHitResult != null) {
            BlockHitResult blockHitResult2 = state.getInteractionShape(this, pos).clip(startVec, endVec, pos);
            if (blockHitResult2 != null
                && blockHitResult2.getLocation().subtract(startVec).lengthSqr() < blockHitResult.getLocation().subtract(startVec).lengthSqr()) {
                return blockHitResult.withDirection(blockHitResult2.getDirection());
            }
        }

        return blockHitResult;
    }

    default double getBlockFloorHeight(VoxelShape shape, Supplier<VoxelShape> belowShapeSupplier) {
        if (!shape.isEmpty()) {
            return shape.max(Direction.Axis.Y);
        }

        double d = belowShapeSupplier.get().max(Direction.Axis.Y);
        return d >= 1.0 ? d - 1.0 : Double.NEGATIVE_INFINITY;
    }

    default double getBlockFloorHeight(BlockPos pos) {
        return this.getBlockFloorHeight(this.getBlockState(pos).getCollisionShape(this, pos), () -> {
            BlockPos blockPos2 = pos.below();
            return this.getBlockState(blockPos2).getCollisionShape(this, blockPos2);
        });
    }

    static <T, C> T traverseBlocks(Vec3 from, Vec3 to, C context, BiFunction<C, BlockPos, T> tester, Function<C, T> onFail) {
        if (from.equals(to)) {
            return onFail.apply(context);
        }

        double d = Mth.lerp(-1.0E-7, to.x, from.x);
        double e = Mth.lerp(-1.0E-7, to.y, from.y);
        double f = Mth.lerp(-1.0E-7, to.z, from.z);
        double g = Mth.lerp(-1.0E-7, from.x, to.x);
        double h = Mth.lerp(-1.0E-7, from.y, to.y);
        double i = Mth.lerp(-1.0E-7, from.z, to.z);
        int j = Mth.floor(g);
        int k = Mth.floor(h);
        int l = Mth.floor(i);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(j, k, l);
        T object = tester.apply(context, mutableBlockPos);
        if (object != null) {
            return object;
        }

        double m = d - g;
        double n = e - h;
        double o = f - i;
        int p = Mth.sign(m);
        int q = Mth.sign(n);
        int r = Mth.sign(o);
        double s = p == 0 ? Double.MAX_VALUE : p / m;
        double t = q == 0 ? Double.MAX_VALUE : q / n;
        double u = r == 0 ? Double.MAX_VALUE : r / o;
        double v = s * (p > 0 ? 1.0 - Mth.frac(g) : Mth.frac(g));
        double w = t * (q > 0 ? 1.0 - Mth.frac(h) : Mth.frac(h));
        double x = u * (r > 0 ? 1.0 - Mth.frac(i) : Mth.frac(i));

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

            T object2 = tester.apply(context, mutableBlockPos.set(j, k, l));
            if (object2 != null) {
                return object2;
            }
        }

        return onFail.apply(context);
    }

    static Iterable<BlockPos> boxTraverseBlocks(Vec3 oldPosition, Vec3 position, AABB boundingBox) {
        Vec3 vec3 = position.subtract(oldPosition);
        Iterable<BlockPos> iterable = BlockPos.betweenClosed(boundingBox);
        if (vec3.lengthSqr() < Mth.square(0.99999F)) {
            return iterable;
        }

        Set<BlockPos> set = new ObjectLinkedOpenHashSet<>();
        Vec3 vec32 = vec3.normalize().scale(1.0E-7);
        Vec3 vec33 = boundingBox.getMinPosition().add(vec32);
        Vec3 vec34 = boundingBox.getMinPosition().subtract(vec3).subtract(vec32);
        addCollisionsAlongTravel(set, vec34, vec33, boundingBox);

        for (BlockPos blockPos : iterable) {
            set.add(blockPos.immutable());
        }

        return set;
    }

    private static void addCollisionsAlongTravel(Set<BlockPos> output, Vec3 start, Vec3 end, AABB boundingBox) {
        Vec3 vec3 = end.subtract(start);
        int i = Mth.floor(start.x);
        int j = Mth.floor(start.y);
        int k = Mth.floor(start.z);
        int l = Mth.sign(vec3.x);
        int m = Mth.sign(vec3.y);
        int n = Mth.sign(vec3.z);
        double d = l == 0 ? Double.MAX_VALUE : l / vec3.x;
        double e = m == 0 ? Double.MAX_VALUE : m / vec3.y;
        double f = n == 0 ? Double.MAX_VALUE : n / vec3.z;
        double g = d * (l > 0 ? 1.0 - Mth.frac(start.x) : Mth.frac(start.x));
        double h = e * (m > 0 ? 1.0 - Mth.frac(start.y) : Mth.frac(start.y));
        double o = f * (n > 0 ? 1.0 - Mth.frac(start.z) : Mth.frac(start.z));
        int p = 0;

        while (g <= 1.0 || h <= 1.0 || o <= 1.0) {
            if (g < h) {
                if (g < o) {
                    i += l;
                    g += d;
                } else {
                    k += n;
                    o += f;
                }
            } else if (h < o) {
                j += m;
                h += e;
            } else {
                k += n;
                o += f;
            }

            if (p++ > 16) {
                break;
            }

            Optional<Vec3> optional = AABB.clip(i, j, k, i + 1, j + 1, k + 1, start, end);
            if (!optional.isEmpty()) {
                Vec3 vec32 = optional.get();
                double q = Mth.clamp(vec32.x, i + 1.0E-5F, i + 1.0 - 1.0E-5F);
                double r = Mth.clamp(vec32.y, j + 1.0E-5F, j + 1.0 - 1.0E-5F);
                double s = Mth.clamp(vec32.z, k + 1.0E-5F, k + 1.0 - 1.0E-5F);
                int t = Mth.floor(q + boundingBox.getXsize());
                int u = Mth.floor(r + boundingBox.getYsize());
                int v = Mth.floor(s + boundingBox.getZsize());

                for (int w = i; w <= t; w++) {
                    for (int x = j; x <= u; x++) {
                        for (int y = k; y <= v; y++) {
                            output.add(new BlockPos(w, x, y));
                        }
                    }
                }
            }
        }
    }
}

