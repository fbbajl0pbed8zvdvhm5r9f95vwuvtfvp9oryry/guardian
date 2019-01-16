package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldAccess;

public class PlaceableItem extends Item {
    private final BlockState block;
    private final SoundEvent f_67945255;

    public PlaceableItem(Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(properties);
        this.block = block.defaultState();
        this.f_67945255 = soundEvent;
    }

    public PlaceableItem(Block block, Item.Properties properties) {
        this(block, SoundEvents.ITEM_CROP_PLANT, properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        WorldAccess worldAccess = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos().up();
        if (itemUseContext.getFace() == Direction.UP && worldAccess.isAir(blockPos) && this.block.canSurvive(worldAccess, blockPos)) {
            worldAccess.setBlockState(blockPos, this.block, 11);
            worldAccess.playSound(null, blockPos, this.f_67945255, SoundCategory.BLOCKS, 1.0F, 1.0F);
            ItemStack itemStack = itemUseContext.getItem();
            PlayerEntity playerEntity = itemUseContext.getPlayer();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

