package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

public class TrophyBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<TrophyBlock> CODEC = simpleCodec(TrophyBlock::new);
    public static final EnumProperty<TrophyType> TYPE = BlockStateProperties.TROPHY_TYPE;

    @Override
    protected MapCodec<TrophyBlock> codec() {
        return CODEC;
    }

    public TrophyBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TYPE, TrophyType.GOLD));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.TROPHY_TYPE, FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        TrophyType trophyType = blockPlaceContext.getItemInHand().getOrDefault(DataComponents.TROPHY_TYPE, TrophyType.GOLD);
        return this.defaultBlockState().setValue(FACING, blockPlaceContext.getHorizontalDirection().getOpposite()).setValue(TYPE, trophyType);
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader levelReader, BlockPos blockPos, BlockState blockState, boolean bl) {
        ItemStack itemStack = super.getCloneItemStack(levelReader, blockPos, blockState, bl);
        itemStack.set(DataComponents.TROPHY_TYPE, blockState.getValue(TYPE));
        return itemStack;
    }

    public static ItemStack createTrophy(TrophyType trophyType) {
        ItemStack itemStack = new ItemStack(Items.TROPHY);
        itemStack.set(DataComponents.TROPHY_TYPE, trophyType);
        return itemStack;
    }
}

