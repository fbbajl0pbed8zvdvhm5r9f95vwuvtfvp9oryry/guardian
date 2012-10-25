package net.minecraft.block;

import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithEntity {
    public BeaconBlock(int var1) {
        super(var1, 41, Material.GLASS);
        this.setStrength(3.0F);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public BlockEntity method_309(World var1) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        BeaconBlockEntity var10 = (BeaconBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_4571(var10);
        }

        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 34;
    }
}

