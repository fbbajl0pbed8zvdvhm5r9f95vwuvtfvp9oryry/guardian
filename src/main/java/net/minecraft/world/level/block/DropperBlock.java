package net.minecraft.world.level.block;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class DropperBlock extends DispenserBlock {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<DropperBlock> CODEC = simpleCodec(DropperBlock::new);
    private static final DispenseItemBehavior DISPENSE_BEHAVIOUR = new DefaultDispenseItemBehavior();

    public MapCodec<DropperBlock> codec() {
        return CODEC;
    }

    public DropperBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected DispenseItemBehavior getDispenseMethod(ItemStack itemStack) {
        return DISPENSE_BEHAVIOUR;
    }

    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new DropperBlockEntity(blockPos, blockState);
    }

    protected void dispenseFrom(ServerLevel serverLevel, BlockState blockState, BlockPos blockPos) {
        DispenserBlockEntity dispenserBlockEntity = (DispenserBlockEntity)serverLevel.getBlockEntity(blockPos, BlockEntityType.DROPPER).orElse((Object)null);
        if (dispenserBlockEntity == null) {
            LOGGER.warn((String)"Ignoring dispensing attempt for Dropper without matching block entity at {}", (Object)blockPos);
        } else {
            BlockSource blockSource = new BlockSource(serverLevel, blockPos, blockState, dispenserBlockEntity);
            int i = dispenserBlockEntity.getRandomSlot(serverLevel.random);
            if (i < 0) {
                serverLevel.levelEvent(1001, blockPos, 0);
            } else {
                ItemStack itemStack = dispenserBlockEntity.getItem(i);
                if (!itemStack.isEmpty()) {
                    Direction direction = (Direction)serverLevel.getBlockState(blockPos).getValue(FACING);
                    Container container = HopperBlockEntity.getContainerAt(serverLevel, blockPos.relative(direction));
                    ItemStack itemStack3;
                    if (container == null) {
                        itemStack3 = DISPENSE_BEHAVIOUR.dispense(blockSource, itemStack);
                    } else {
                        itemStack3 = HopperBlockEntity.addItem(dispenserBlockEntity, container, itemStack.copy().split(1), direction.getOpposite());
                        if (itemStack3.isEmpty()) {
                            itemStack3 = itemStack.copy();
                            itemStack3.shrink(1);
                        } else {
                            itemStack3 = itemStack.copy();
                        }
                    }

                    dispenserBlockEntity.setItem(i, itemStack3);
                }
            }
        }
    }
}

