package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.text.Text;

public final class EmptyMenuProvider implements NamedMenuProvider {
    private final Text name;
    private final MenuProvider f_57791990;

    public EmptyMenuProvider(MenuProvider menuProvider, Text text) {
        this.f_57791990 = menuProvider;
        this.name = text;
    }

    @Override
    public Text getDisplayName() {
        return this.name;
    }

    @Override
    public InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        return this.f_57791990.m_74002254(i, playerInventory, playerEntity);
    }
}

