package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class ShearsItem extends Item {
    public ShearsItem(int var1) {
        super(var1);
        this.setMaxCount(1);
        this.setMaxDamage(238);
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean method_3356(ItemStack var1, World var2, int var3, int var4, int var5, int var6, MobEntity var7) {
        if (var3 != Block.LEAVES.id && var3 != Block.COBWEB.id && var3 != Block.TALLGRASS.id && var3 != Block.VINE.id && var3 != Block.TRIPWIRE.id) {
            return super.method_3356(var1, var2, var3, var4, var5, var6, var7);
        }

        var1.method_3406(1, var7);
        return true;
    }

    @Override
    public boolean isEffectiveOn(Block var1) {
        return var1.id == Block.COBWEB.id || var1.id == Block.REDSTONE_WIRE.id || var1.id == Block.TRIPWIRE.id;
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        if (var2.id == Block.COBWEB.id || var2.id == Block.LEAVES.id) {
            return 15.0F;
        } else {
            return var2.id == Block.WOOL.id ? 5.0F : super.getMiningSpeedMultiplier(var1, var2);
        }
    }
}

