package net.minecraft.world;

import java.util.function.Predicate;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public class RayTraceContext {
    private final Vec3d start;
    private final Vec3d end;
    private final RayTraceContext.ShapeType shapeType;
    private final RayTraceContext.FluidHandling fluid;
    private final ShapeContext entityPosition;

    public RayTraceContext(Vec3d start, Vec3d end, RayTraceContext.ShapeType shapeType, RayTraceContext.FluidHandling fluidHandling, Entity entity) {
        this.start = start;
        this.end = end;
        this.shapeType = shapeType;
        this.fluid = fluidHandling;
        this.entityPosition = ShapeContext.of(entity);
    }

    public Vec3d getEnd() {
        return this.end;
    }

    public Vec3d getStart() {
        return this.start;
    }

    public VoxelShape getBlockShape(BlockState state, BlockView world, BlockPos pos) {
        return this.shapeType.get(state, world, pos, this.entityPosition);
    }

    public VoxelShape getFluidShape(FluidState state, BlockView world, BlockPos pos) {
        return this.fluid.handled(state) ? state.getShape(world, pos) : VoxelShapes.empty();
    }

    public enum FluidHandling {
        NONE(fluidState -> false),
        SOURCE_ONLY(FluidState::isStill),
        ANY(fluidState -> !fluidState.isEmpty());

        private final Predicate<FluidState> predicate;

        FluidHandling(Predicate<FluidState> predicate) {
            this.predicate = predicate;
        }

        public boolean handled(FluidState state) {
            return this.predicate.test(state);
        }
    }

    public interface ShapeProvider {
        VoxelShape get(BlockState state, BlockView world, BlockPos pos, ShapeContext context);
    }

    public enum ShapeType implements RayTraceContext.ShapeProvider {
        COLLIDER(AbstractBlock.AbstractBlockState::getCollisionShape),
        OUTLINE(AbstractBlock.AbstractBlockState::getOutlineShape),
        VISUAL(AbstractBlock.AbstractBlockState::getVisualShape);

        private final RayTraceContext.ShapeProvider provider;

        ShapeType(RayTraceContext.ShapeProvider provider) {
            this.provider = provider;
        }

        @Override
        public VoxelShape get(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
            return this.provider.get(state, world, pos, context);
        }
    }
}

