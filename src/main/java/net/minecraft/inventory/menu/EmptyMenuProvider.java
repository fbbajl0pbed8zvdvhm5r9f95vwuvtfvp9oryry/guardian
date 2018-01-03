package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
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
    public Text getName() {
        return this.name;
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public String getMenuType() {
        return this.type;
    }

    @Nullable
    @Override
    public Text getCustomName() {
        return this.name;
    }
}

