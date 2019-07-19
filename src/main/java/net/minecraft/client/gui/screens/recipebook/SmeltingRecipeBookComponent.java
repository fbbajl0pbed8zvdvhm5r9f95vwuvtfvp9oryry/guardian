package net.minecraft.client.gui.screens.recipebook;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

@Environment(EnvType.CLIENT)
public class SmeltingRecipeBookComponent extends AbstractFurnaceRecipeBookComponent {
    protected boolean getFilteringCraftable() {
        return this.book.isFurnaceFilteringCraftable();
    }

    protected void setFilteringCraftable(boolean bl) {
        this.book.setFurnaceFilteringCraftable(bl);
    }

    protected boolean isGuiOpen() {
        return this.book.isFurnaceGuiOpen();
    }

    protected void setGuiOpen(boolean bl) {
        this.book.setFurnaceGuiOpen(bl);
    }

    protected String getRecipeFilterName() {
        return "gui.recipebook.toggleRecipes.smeltable";
    }

    protected Set<Item> getFuelItems() {
        return AbstractFurnaceBlockEntity.getFuel().keySet();
    }
}

