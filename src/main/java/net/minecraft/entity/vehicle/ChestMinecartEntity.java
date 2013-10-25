package net.minecraft.entity.vehicle;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.Item;
import net.minecraft.world.World;

public class ChestMinecartEntity extends StorageMinecartEntity {
    public ChestMinecartEntity(World var1) {
        super(var1);
    }

    public ChestMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        this.dropItem(Item.fromBlock(Blocks.CHEST), 1, 0.0F);
    }

    @Override
    public int getInvSize() {
        return 27;
    }

    @Override
    public int method_5417() {
        return 1;
    }

    @Override
    public Block method_5421() {
        return Blocks.CHEST;
    }

    @Override
    public int getDefaultBlockOffset() {
        return 8;
    }
}

