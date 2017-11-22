package net.minecraft.block;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class StoneButtonBlock extends ButtonBlock {
    protected StoneButtonBlock() {
        super(false);
    }

    @Override
    protected SoundEvent getPressSound(boolean bl) {
        return bl ? SoundEvents.BLOCK_STONE_BUTTON_CLICK_ON : SoundEvents.BLOCK_STONE_BUTTON_CLICK_OFF;
    }
}

