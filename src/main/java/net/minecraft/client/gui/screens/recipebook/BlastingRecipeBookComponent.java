package net.minecraft.client.gui.screens.recipebook;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

@Environment(EnvType.CLIENT)
public class BlastingRecipeBookComponent extends AbstractFurnaceRecipeBookComponent {
    protected boolean getFilteringCraftable() {
        return this.book.isBlastingFurnaceFilteringCraftable();
    }

    protected void setFilteringCraftable(boolean bl) {
        this.book.setBlastingFurnaceFilteringCraftable(bl);
    }

    protected boolean isGuiOpen() {
        return this.book.isBlastingFurnaceGuiOpen();
    }

    protected void setGuiOpen(boolean bl) {
        this.book.setBlastingFurnaceGuiOpen(bl);
    }

    protected String getRecipeFilterName() {
        return "gui.recipebook.toggleRecipes.blastable";
    }

    protected Set<Item> getFuelItems() {
        return AbstractFurnaceBlockEntity.getFuel().keySet();
    }
}

