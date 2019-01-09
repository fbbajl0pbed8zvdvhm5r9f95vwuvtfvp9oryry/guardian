package net.minecraft.inventory.menu;

import net.minecraft.text.Text;

public interface NamedMenuProvider extends MenuProvider {
    Text getDisplayName();
}

