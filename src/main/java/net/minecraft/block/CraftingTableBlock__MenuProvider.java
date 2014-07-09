package net.minecraft.block;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CraftingTableBlock__MenuProvider implements MenuProvider {
    private final World world;
    private final BlockPos pos;

    public CraftingTableBlock__MenuProvider(World var1, BlockPos var2) {
        this.world = var1;
        this.pos = var2;
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText(Blocks.CRAFTING_TABLE.getTranslationKey() + ".name");
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new CraftingTableMenu(var1, this.world, this.pos);
    }

    @Override
    public String getMenuType() {
        return "minecraft:crafting_table";
    }
}

