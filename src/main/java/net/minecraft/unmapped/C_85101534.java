package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvent;

public class C_85101534 extends BlockItem {
    private final SoundEvent f_79838534;

    public C_85101534(Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(block, properties);
        this.f_79838534 = soundEvent;
    }

    @Override
    protected SoundEvent m_16894458(BlockState blockState) {
        return this.f_79838534;
    }
}

