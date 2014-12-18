package net.minecraft.block;

import net.minecraft.class_2179;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class CraftingTableBlock extends Block {
    protected CraftingTableBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        var4.openHandledScreen(new class_2179(var1, var2));
        var4.incrementStat(Stats.INTERACT_WITH_CRAFTING_TABLE);
        return true;
    }
}

