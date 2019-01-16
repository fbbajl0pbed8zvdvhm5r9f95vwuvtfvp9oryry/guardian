package net.minecraft.unmapped;

import java.util.function.Predicate;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public class C_17247191 {
    private final Vec3d f_88990705;
    private final Vec3d f_60960174;
    private final C_17247191.C_72602206 f_83088086;
    private final C_17247191.C_33598565 f_78051949;
    private final C_76113457 f_47338768;

    public C_17247191(Vec3d vec3d, Vec3d vec3d2, C_17247191.C_72602206 c_72602206, C_17247191.C_33598565 c_33598565, Entity entity) {
        this.f_88990705 = vec3d;
        this.f_60960174 = vec3d2;
        this.f_83088086 = c_72602206;
        this.f_78051949 = c_33598565;
        this.f_47338768 = C_76113457.m_90894710(entity);
    }

    public Vec3d m_64805439() {
        return this.f_60960174;
    }

    public Vec3d m_85740273() {
        return this.f_88990705;
    }

    public VoxelShape m_64173389(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.f_83088086.m_17502706(blockState, blockView, blockPos, this.f_47338768);
    }

    public VoxelShape m_08485694(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return this.f_78051949.m_69553347(fluidState) ? fluidState.m_67091619(blockView, blockPos) : VoxelShapes.empty();
    }

    public interface C_24517563 {
        VoxelShape m_17502706(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457);
    }

    public enum C_33598565 {
        NONE(fluidState -> false),
        SOURCE_ONLY(FluidState::isSource),
        ANY(fluidState -> !fluidState.isEmpty());

        private final Predicate<FluidState> f_38403753;

        C_33598565(Predicate<FluidState> predicate) {
            this.f_38403753 = predicate;
        }

        public boolean m_69553347(FluidState fluidState) {
            return this.f_38403753.test(fluidState);
        }
    }

    public enum C_72602206 implements C_17247191.C_24517563 {
        COLLIDER(BlockState::m_97764628),
        OUTLINE(BlockState::getShape);

        private final C_17247191.C_24517563 f_09604345;

        C_72602206(C_17247191.C_24517563 c_24517563) {
            this.f_09604345 = c_24517563;
        }

        @Override
        public VoxelShape m_17502706(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
            return this.f_09604345.m_17502706(blockState, blockView, blockPos, c_76113457);
        }
    }
}

