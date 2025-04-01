package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;

public class ShimmeringDoorBlock extends DoorBlock {
    public static final MapCodec<ShimmeringDoorBlock> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(DoorBlock::type), propertiesCodec())
            .apply(instance, ShimmeringDoorBlock::new)
    );
    private static final MutableComponent REJECT = Component.translatable("door.say_the_thing");

    @Override
    public MapCodec<? extends ShimmeringDoorBlock> codec() {
        return CODEC;
    }

    protected ShimmeringDoorBlock(BlockSetType blockSetType, BlockBehaviour.Properties properties) {
        super(blockSetType, properties);
    }

    @Override
    protected InteractionResult useItemOn(
        ItemStack itemStack,
        BlockState blockState,
        Level level,
        BlockPos blockPos,
        Player player,
        InteractionHand interactionHand,
        BlockHitResult blockHitResult
    ) {
        if (!itemStack.is(Items.TRIAL_KEY) && !itemStack.is(Items.OMINOUS_TRIAL_KEY)) {
            return super.useItemOn(itemStack, blockState, level, blockPos, player, interactionHand, blockHitResult);
        }

        player.getInventory().add(TrophyBlock.createTrophy(TrophyType.NO_MEDAL));
        return InteractionResult.FAIL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState blockState, Level level, BlockPos blockPos, Player player, BlockHitResult blockHitResult) {
        player.displayClientMessage(REJECT, true);
        return InteractionResult.PASS;
    }
}

