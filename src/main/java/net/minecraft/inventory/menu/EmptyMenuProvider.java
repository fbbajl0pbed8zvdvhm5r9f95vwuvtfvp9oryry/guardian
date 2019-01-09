package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.text.Text;

public final class EmptyMenuProvider implements NamedMenuProvider {
    private final Text name;
    private final MenuProvider f_4919526;

    public EmptyMenuProvider(MenuProvider menuProvider, Text text) {
        this.f_4919526 = menuProvider;
        this.name = text;
    }

    @Override
    public Text getDisplayName() {
        return this.name;
    }

    @Override
    public InventoryMenu createMenu(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return this.f_4919526.createMenu(i, playerInventory, playerEntity);
    }
}

