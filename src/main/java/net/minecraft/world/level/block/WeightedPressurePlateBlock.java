package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class WeightedPressurePlateBlock extends BasePressurePlateBlock {
    public static final IntegerProperty POWER;
    private final int maxWeight;
    private final SoundEvent soundOff;
    private final SoundEvent soundOn;

    protected WeightedPressurePlateBlock(int i, BlockBehaviour.Properties properties, SoundEvent soundEvent, SoundEvent soundEvent2) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(POWER, 0));
        this.maxWeight = i;
        this.soundOff = soundEvent;
        this.soundOn = soundEvent2;
    }

    protected int getSignalStrength(Level level, BlockPos blockPos) {
        int i = Math.min(level.getEntitiesOfClass(Entity.class, TOUCH_AABB.move(blockPos)).size(), this.maxWeight);
        if (i > 0) {
            float f = (float)Math.min(this.maxWeight, i) / (float)this.maxWeight;
            return Mth.ceil(f * 15.0F);
        } else {
            return 0;
        }
    }

    protected void playOnSound(LevelAccessor levelAccessor, BlockPos blockPos) {
        levelAccessor.playSound((Player)null, blockPos, this.soundOn, SoundSource.BLOCKS);
    }

    protected void playOffSound(LevelAccessor levelAccessor, BlockPos blockPos) {
        levelAccessor.playSound((Player)null, blockPos, this.soundOff, SoundSource.BLOCKS);
    }

    protected int getSignalForState(BlockState blockState) {
        return (Integer)blockState.getValue(POWER);
    }

    protected BlockState setSignalForState(BlockState blockState, int i) {
        return (BlockState)blockState.setValue(POWER, i);
    }

    protected int getPressedTime() {
        return 10;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER);
    }

    static {
        POWER = BlockStateProperties.POWER;
    }
}

