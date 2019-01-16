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

public class C_8075157 {
    private final Vec3d f_3075590;
    private final Vec3d f_0569254;
    private final C_8075157.C_9353126 f_2093816;
    private final C_8075157.C_2235948 f_6405893;
    private final C_2273071 f_4570815;

    public C_8075157(Vec3d vec3d, Vec3d vec3d2, C_8075157.C_9353126 c_9353126, C_8075157.C_2235948 c_2235948, Entity entity) {
        this.f_3075590 = vec3d;
        this.f_0569254 = vec3d2;
        this.f_2093816 = c_9353126;
        this.f_6405893 = c_2235948;
        this.f_4570815 = C_2273071.m_5299361(entity);
    }

    public Vec3d m_1299127() {
        return this.f_0569254;
    }

    public Vec3d m_8452659() {
        return this.f_3075590;
    }

    public VoxelShape m_8299986(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return this.f_2093816.get(blockState, blockView, blockPos, this.f_4570815);
    }

    public VoxelShape m_0206667(FluidState fluidState, BlockView blockView, BlockPos blockPos) {
        return this.f_6405893.m_2743267(fluidState) ? fluidState.m_3332739(blockView, blockPos) : VoxelShapes.empty();
    }

    public enum C_2235948 {
        f_9620361(fluidState -> false),
        f_5848911(FluidState::isSource),
        f_8837662(fluidState -> !fluidState.isEmpty());

        private final Predicate<FluidState> f_1424125;

        C_2235948(Predicate<FluidState> predicate) {
            this.f_1424125 = predicate;
        }

        public boolean m_2743267(FluidState fluidState) {
            return this.f_1424125.test(fluidState);
        }
    }

    public interface C_7264779 {
        VoxelShape get(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071);
    }

    public enum C_9353126 implements C_8075157.C_7264779 {
        f_6681734(BlockState::m_5027221),
        f_6257370(BlockState::getShape);

        private final C_8075157.C_7264779 f_5963235;

        C_9353126(C_8075157.C_7264779 c_7264779) {
            this.f_5963235 = c_7264779;
        }

        @Override
        public VoxelShape get(BlockState blockState, BlockView blockView, BlockPos blockPos, C_2273071 c_2273071) {
            return this.f_5963235.get(blockState, blockView, blockPos, c_2273071);
        }
    }
}

