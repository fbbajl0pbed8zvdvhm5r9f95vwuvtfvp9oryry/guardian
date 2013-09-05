package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class DeadBushBlock extends PlantBlock {
    protected DeadBushBlock() {
        super(Material.REPLACEABLE_PLANT);
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.SAND || var1 == Blocks.HARDENED_CLAY || var1 == Blocks.STAINED_HARDENED_CLAY || var1 == Blocks.DIRT;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Blocks.DEADBUSH, 1, var6));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }
}

