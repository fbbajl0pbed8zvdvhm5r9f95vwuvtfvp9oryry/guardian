package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;

@FunctionalInterface
public interface MenuProvider {
    @Nullable
    InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity);
}

