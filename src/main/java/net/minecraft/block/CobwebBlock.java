package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CobwebBlock extends Block {
    public CobwebBlock() {
        super(Material.COBWEB);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        var4.setInWeb();
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public Box getCollisionBox(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.STRING;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }
}

