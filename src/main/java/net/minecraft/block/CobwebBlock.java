package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CobwebBlock extends Block {
    public CobwebBlock(int var1, int var2) {
        super(var1, var2, Material.COBWEB);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.onCobwebCollision();
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 1;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.STRING.id;
    }
}

