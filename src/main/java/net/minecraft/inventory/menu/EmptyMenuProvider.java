package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class EmptyMenuProvider implements MenuProvider {
    private final String type;
    private final Text name;

    public EmptyMenuProvider(String string, Text text) {
        this.type = string;
        this.name = text;
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getName() {
        return this.name.getString();
    }

    @Override
    public boolean hasCustomName() {
        return true;
    }

    @Override
    public String getMenuType() {
        return this.type;
    }

    @Override
    public Text getDisplayName() {
        return this.name;
    }
}

