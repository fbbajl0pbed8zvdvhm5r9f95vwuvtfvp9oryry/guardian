package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.sound.SoundEvent;

public class C_9414749 extends BlockItem {
    private final SoundEvent f_9464263;

    public C_9414749(Block block, SoundEvent soundEvent, Item.Properties properties) {
        super(block, properties);
        this.f_9464263 = soundEvent;
    }

    @Override
    protected SoundEvent m_2343255(BlockState blockState) {
        return this.f_9464263;
    }
}

