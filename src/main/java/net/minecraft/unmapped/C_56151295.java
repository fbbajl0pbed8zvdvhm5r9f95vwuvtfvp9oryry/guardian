package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class C_56151295 extends BlockItem {
    private final SoundEvent f_78294488;

    public C_56151295(Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(block, properties);
        this.f_78294488 = soundEvent;
    }

    public C_56151295(Block block, Item.Properties properties) {
        this(block, SoundEvents.ITEM_CROP_PLANT, properties);
    }

    @Override
    protected SoundEvent m_16894458(BlockState blockState) {
        return this.f_78294488;
    }
}

