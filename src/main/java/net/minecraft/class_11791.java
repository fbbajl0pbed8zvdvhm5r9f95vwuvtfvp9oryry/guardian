package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.EmptyBlockRenderView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.ColorResolver;
import net.minecraft.world.chunk.light.LightingProvider;

@Environment(EnvType.CLIENT)
public class class_11791 implements BlockRenderView {
    public BlockPos field_62245 = BlockPos.ORIGIN;
    public BlockPos field_62246 = BlockPos.ORIGIN;
    public BlockState field_62247 = Blocks.AIR.getDefaultState();
    @Nullable
    public RegistryEntry<Biome> field_62248;
    public BlockRenderView field_62249 = EmptyBlockRenderView.INSTANCE;

    @Override
    public float getBrightness(Direction direction, boolean shaded) {
        return this.field_62249.getBrightness(direction, shaded);
    }

    @Override
    public LightingProvider getLightingProvider() {
        return this.field_62249.getLightingProvider();
    }

    @Override
    public int getColor(BlockPos pos, ColorResolver colorResolver) {
        return this.field_62248 == null ? -1 : colorResolver.getColor(this.field_62248.value(), pos.getX(), pos.getZ());
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        return pos.equals(this.field_62246) ? this.field_62247 : Blocks.AIR.getDefaultState();
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public int getHeight() {
        return 1;
    }

    @Override
    public int getBottomY() {
        return this.field_62246.getY();
    }
}

