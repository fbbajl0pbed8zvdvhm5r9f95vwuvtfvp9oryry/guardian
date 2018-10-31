package net.minecraft.block.entity;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.unmapped.C_8710623;

public class BlastFurnaceBlockEntity extends FurnaceBlockEntity {
    public BlastFurnaceBlockEntity() {
        super(BlockEntityType.BLAST_FURNACE);
    }

    @Override
    public String getMenuType() {
        return "minecraft:blast_furnace";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_8710623(playerInventory, this);
    }
}

