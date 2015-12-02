package net.minecraft.block;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StoneButtonBlock extends ButtonBlock {
    protected StoneButtonBlock() {
        super(false);
    }

    @Override
    protected void playPressSound(PlayerEntity playerEntity, World world, BlockPos blockPos) {
        world.playSound(playerEntity, blockPos, SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON, 0.3F, 0.6F);
    }

    @Override
    protected void playUnpressSound(World world, BlockPos blockPos) {
        world.playSound(null, blockPos, SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF, 0.3F, 0.5F);
    }
}

