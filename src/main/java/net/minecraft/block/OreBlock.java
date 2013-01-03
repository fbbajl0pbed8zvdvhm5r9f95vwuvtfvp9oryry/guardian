package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class OreBlock extends Block {
    public OreBlock(int var1, int var2) {
        super(var1, var2, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        if (this.id == Block.COAL_ORE.id) {
            return Item.COAL.id;
        } else if (this.id == Block.DIAMOND_ORE.id) {
            return Item.DIAMOND.id;
        } else if (this.id == Block.LAPIS_ORE.id) {
            return Item.DYE.id;
        } else if (this.id == Block.EMERALD_ORE.id) {
            return Item.EMERALD.id;
        } else {
            return this.id == Block.QUARTZ_ORE.id ? Item.QUARTZ.id : this.id;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return this.id == Block.LAPIS_ORE.id ? 4 + var1.nextInt(5) : 1;
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        if (var1 > 0 && this.id != this.getDropItem(0, var2, var1)) {
            int var3 = var2.nextInt(var1 + 2) - 1;
            if (var3 < 0) {
                var3 = 0;
            }

            return this.getBaseDropCount(var2) * (var3 + 1);
        } else {
            return this.getBaseDropCount(var2);
        }
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, var7);
        if (this.getDropItem(var5, var1.random, var7) != this.id) {
            int var8 = 0;
            if (this.id == Block.COAL_ORE.id) {
                var8 = MathHelper.nextInt(var1.random, 0, 2);
            } else if (this.id == Block.DIAMOND_ORE.id) {
                var8 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this.id == Block.EMERALD_ORE.id) {
                var8 = MathHelper.nextInt(var1.random, 3, 7);
            } else if (this.id == Block.LAPIS_ORE.id) {
                var8 = MathHelper.nextInt(var1.random, 2, 5);
            } else if (this.id == Block.QUARTZ_ORE.id) {
                var8 = MathHelper.nextInt(var1.random, 2, 5);
            }

            this.dropXp(var1, var2, var3, var4, var8);
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return this.id == Block.LAPIS_ORE.id ? 4 : 0;
    }
}

