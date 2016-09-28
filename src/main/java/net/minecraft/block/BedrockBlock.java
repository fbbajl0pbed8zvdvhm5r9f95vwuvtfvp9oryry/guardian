package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.Items;

public class BedrockBlock extends Block {
    public BedrockBlock(Material material) {
        super(material);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 0;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.AIR;
    }
}

