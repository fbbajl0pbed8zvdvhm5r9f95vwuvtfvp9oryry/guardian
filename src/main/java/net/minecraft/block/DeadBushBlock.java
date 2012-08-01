package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class DeadBushBlock extends PlantBlock {
    protected DeadBushBlock(int var1, int var2) {
        super(var1, var2, Material.REPLACEABLE_PLANT);
        float var3 = 0.4F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, 0.8F, 0.5F + var3);
    }

    @Override
    protected boolean canBePlacedOn(int var1) {
        return var1 == Block.SAND.id;
    }

    @Override
    public int getSprite(int var1, int var2) {
        return this.sprite;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return -1;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCKS_MINED[this.id], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Block.DEADBUSH, 1, var6));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }
}

