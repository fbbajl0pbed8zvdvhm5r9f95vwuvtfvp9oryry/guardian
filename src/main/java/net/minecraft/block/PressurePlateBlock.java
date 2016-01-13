package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class PressurePlateBlock extends AbstractPressurePlateBlock {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private final PressurePlateBlock.ActivationRule rule;

    protected PressurePlateBlock(Material material, PressurePlateBlock.ActivationRule activationRule) {
        super(material);
        this.setDefaultState(this.stateDefinition.any().set(POWERED, false));
        this.rule = activationRule;
    }

    @Override
    protected int getOutputSignal(BlockState blockState) {
        return blockState.get(POWERED) ? 15 : 0;
    }

    @Override
    protected BlockState setOutputSignal(BlockState blockState, int i) {
        return blockState.set(POWERED, i > 0);
    }

    @Override
    protected void playPressSound(World world, BlockPos blockPos) {
        if (this.material == Material.WOOD) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_WOOD_PRESSUREPLATE_CLICK_ON, SoundCategory.BLOCKS, 0.3F, 0.8F);
        } else {
            world.playSound(null, blockPos, SoundEvents.BLOCK_STONE_PRESSUREPLATE_CLICK_ON, SoundCategory.BLOCKS, 0.3F, 0.6F);
        }
    }

    @Override
    protected void playUnpressSound(World world, BlockPos blockPos) {
        if (this.material == Material.WOOD) {
            world.playSound(null, blockPos, SoundEvents.BLOCK_WOOD_PRESSUREPLATE_CLICK_OFF, SoundCategory.BLOCKS, 0.3F, 0.7F);
        } else {
            world.playSound(null, blockPos, SoundEvents.BLOCK_STONE_PRESSUREPLATE_CLICK_OFF, SoundCategory.BLOCKS, 0.3F, 0.5F);
        }
    }

    @Override
    protected int calculateOutputSignal(World world, BlockPos blockPos) {
        Box box = COLLISION_SHAPE.move(blockPos);
        List<? extends Entity> list;
        switch (this.rule) {
            case EVERYTHING:
                list = world.getEntities(null, box);
                break;
            case MOBS:
                list = world.getEntitiesOfType(LivingEntity.class, box);
                break;
            default:
                return 0;
        }

        if (!list.isEmpty()) {
            for (Entity entity : list) {
                if (!entity.canAvoidTraps()) {
                    return 15;
                }
            }
        }

        return 0;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(POWERED, i == 1);
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(POWERED) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, POWERED);
    }

    public enum ActivationRule {
        EVERYTHING,
        MOBS;
    }
}

