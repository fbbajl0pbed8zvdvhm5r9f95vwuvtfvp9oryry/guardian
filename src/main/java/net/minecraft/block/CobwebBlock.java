package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CobwebBlock extends Block {
    public CobwebBlock() {
        super(Material.COBWEB);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.setInWeb();
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public int getBlockType() {
        return 1;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }
}

