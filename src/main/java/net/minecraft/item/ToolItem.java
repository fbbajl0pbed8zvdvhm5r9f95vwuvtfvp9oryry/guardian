package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class ToolItem extends Item {
    private Block[] field_4194;
    protected float miningSpeed = 4.0F;
    private int field_4193;
    protected ToolMaterial field_4192;

    protected ToolItem(int var1, int var2, ToolMaterial var3, Block[] var4) {
        super(var1);
        this.field_4192 = var3;
        this.field_4194 = var4;
        this.maxCount = 1;
        this.setMaxDamage(var3.method_3399());
        this.miningSpeed = var3.method_3400();
        this.field_4193 = var2 + var3.method_3401();
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public float getMiningSpeedMultiplier(ItemStack var1, Block var2) {
        for (int var3 = 0; var3 < this.field_4194.length; var3++) {
            if (this.field_4194[var3] == var2) {
                return this.miningSpeed;
            }
        }

        return 1.0F;
    }

    @Override
    public boolean method_3354(ItemStack var1, MobEntity var2, MobEntity var3) {
        var1.method_3406(2, var3);
        return true;
    }

    @Override
    public boolean method_3356(ItemStack var1, World var2, int var3, int var4, int var5, int var6, MobEntity var7) {
        if (Block.BLOCKS[var3].getHardness(var2, var4, var5, var6) != 0.0) {
            var1.method_3406(1, var7);
        }

        return true;
    }

    @Override
    public int method_3347(Entity var1) {
        return this.field_4193;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Override
    public int getEnchantability() {
        return this.field_4192.method_3403();
    }

    public String getMaterialAsString() {
        return this.field_4192.toString();
    }

    @Override
    public boolean canRepair(ItemStack var1, ItemStack var2) {
        return this.field_4192.method_4617() == var2.id ? true : super.canRepair(var1, var2);
    }
}

