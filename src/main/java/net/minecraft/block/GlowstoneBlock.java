package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

public class GlowstoneBlock extends Block {
    public GlowstoneBlock(Material material) {
        super(material);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropCount(int i, Random random) {
        return MathHelper.clamp(this.getBaseDropCount(random) + random.nextInt(i + 1), 1, 4);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return 2 + random.nextInt(3);
    }

    @Nullable
    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Items.GLOWSTONE_DUST;
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return MapColor.SAND;
    }
}

