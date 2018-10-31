package net.minecraft.block.entity;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.unmapped.C_85402711;

public class SmokerBlockEntity extends FurnaceBlockEntity {
    public SmokerBlockEntity() {
        super(BlockEntityType.SMOKER);
    }

    @Override
    public String getMenuType() {
        return "minecraft:smoker";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return new C_85402711(playerInventory, this);
    }
}

