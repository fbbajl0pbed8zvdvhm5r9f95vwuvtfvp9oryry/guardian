package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class C_6173046 extends BlockItem {
    private final SoundEvent f_4636591;

    public C_6173046(Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(block, properties);
        this.f_4636591 = soundEvent;
    }

    public C_6173046(Block block, Item.Properties properties) {
        this(block, SoundEvents.ITEM_CROP_PLANT, properties);
    }

    @Override
    protected SoundEvent m_2343255(BlockState blockState) {
        return this.f_4636591;
    }
}

