package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class EmptyMenuProvider implements MenuProvider {
    private String type;
    private Text name;

    public EmptyMenuProvider(String var1, Text var2) {
        this.type = var1;
        this.name = var2;
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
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

