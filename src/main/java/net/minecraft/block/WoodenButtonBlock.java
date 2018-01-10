package net.minecraft.block;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class WoodenButtonBlock extends ButtonBlock {
    protected WoodenButtonBlock(Block.Properties properties) {
        super(true, properties);
    }

    @Override
    protected SoundEvent getPressSound(boolean bl) {
        return bl ? SoundEvents.BLOCK_WOOD_BUTTON_CLICK_ON : SoundEvents.BLOCK_WOOD_BUTTON_CLICK_OFF;
    }
}

