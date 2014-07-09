package net.minecraft.block;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AnvilBlock__MenuProvider implements MenuProvider {
    private final World world;
    private final BlockPos pos;

    public AnvilBlock__MenuProvider(World var1, BlockPos var2) {
        this.world = var1;
        this.pos = var2;
    }

    @Override
    public String getName() {
        return "anvil";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText(Blocks.ANVIL.getTranslationKey() + ".name");
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new AnvilMenu(var1, this.world, this.pos, var2);
    }

    @Override
    public String getMenuType() {
        return "minecraft:anvil";
    }
}

