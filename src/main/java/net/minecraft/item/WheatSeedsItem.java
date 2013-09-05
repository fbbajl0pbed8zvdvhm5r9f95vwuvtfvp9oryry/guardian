package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class WheatSeedsItem extends Item {
    private Block plantBlock;
    private Block soilBlock;

    public WheatSeedsItem(Block var1, Block var2) {
        this.plantBlock = var1;
        this.soilBlock = var2;
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var7 != 1) {
            return false;
        } else if (!var2.canUseItemOn(var4, var5, var6, var7, var1) || !var2.canUseItemOn(var4, var5 + 1, var6, var7, var1)) {
            return false;
        } else if (var3.getBlock(var4, var5, var6) == this.soilBlock && var3.isAir(var4, var5 + 1, var6)) {
            var3.setBlock(var4, var5 + 1, var6, this.plantBlock);
            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}

