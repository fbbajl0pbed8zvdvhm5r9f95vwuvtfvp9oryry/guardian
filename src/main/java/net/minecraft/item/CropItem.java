package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldAccess;

public class CropItem extends FoodItem {
    protected final BlockState plant;
    protected final SoundEvent f_03939027;

    public CropItem(int i, float f, Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(i, f, false, properties);
        this.plant = block.defaultState();
        this.f_03939027 = soundEvent;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        WorldAccess worldAccess = itemUseContext.getWorld();
        BlockPos blockPos = itemUseContext.getPos().up();
        if (itemUseContext.getFace() == Direction.UP && worldAccess.isAir(blockPos) && this.plant.canSurvive(worldAccess, blockPos)) {
            worldAccess.setBlockState(blockPos, this.plant, 11);
            worldAccess.playSound(null, blockPos, this.f_03939027, SoundCategory.BLOCKS, 1.0F, 1.0F);
            PlayerEntity playerEntity = itemUseContext.getPlayer();
            ItemStack itemStack = itemUseContext.getItem();
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.PASS;
        }
    }
}

