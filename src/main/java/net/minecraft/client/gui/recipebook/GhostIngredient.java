package net.minecraft.client.gui.recipebook;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class GhostIngredient {
    public ItemStack item;
    public int x;
    public int y;
    private boolean f_36680166;

    public GhostIngredient(ItemStack itemStack, int i, int j, boolean bl) {
        this.item = itemStack;
        this.x = i;
        this.y = j;
        this.f_36680166 = bl;
    }
}

