package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem(int var1) {
        super(var1);
        this.setMaxStackSize(1);
        this.setMaxDamage(238);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean mineBlock(ItemStack var1, World var2, int var3, int var4, int var5, int var6, LivingEntity var7) {
        if (var3 != Block.LEAVES.id && var3 != Block.WEB.id && var3 != Block.TALLGRASS.id && var3 != Block.VINE.id && var3 != Block.TRIPWIRE.id) {
            return super.mineBlock(var1, var2, var3, var4, var5, var6, var7);
        }

        var1.takeDamageAndBreak(1, var7);
        return true;
    }

    @Override
    public boolean canMineBlock(Block var1) {
        return var1.id == Block.WEB.id || var1.id == Block.REDSTONE_WIRE.id || var1.id == Block.TRIPWIRE.id;
    }

    @Override
    public float getMiningSpeed(ItemStack var1, Block var2) {
        if (var2.id == Block.WEB.id || var2.id == Block.LEAVES.id) {
            return 15.0F;
        } else {
            return var2.id == Block.WOOL.id ? 5.0F : super.getMiningSpeed(var1, var2);
        }
    }
}

