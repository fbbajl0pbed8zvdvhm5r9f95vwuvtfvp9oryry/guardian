package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.server.crafting.RecipePlacementHelper;

public class C_8654054 extends RecipePlacementHelper {
    private boolean f_7781561;

    @Override
    protected void clickRecipe(Recipe recipe, boolean bl) {
        this.f_7781561 = this.recipeMenu.matches(recipe);
        int i = this.contents.countCrafts(recipe, null);
        if (this.f_7781561) {
            ItemStack itemStack = this.recipeMenu.getSlot(0).getItem();
            if (itemStack.isEmpty() || i <= itemStack.getSize()) {
                return;
            }
        }

        int j = this.getStackSize(bl, i, this.f_7781561);
        IntList intList = new IntArrayList();
        if (this.contents.canCraft(recipe, intList, j)) {
            if (!this.f_7781561) {
                this.m_5716343(this.recipeMenu.getCraftingResultSlotIndex());
                this.m_5716343(0);
            }

            this.m_9444121(j, intList);
        }
    }

    @Override
    protected void m_5089313() {
        this.m_5716343(this.recipeMenu.getCraftingResultSlotIndex());
        super.m_5089313();
    }

    protected void m_9444121(int i, IntList intList) {
        Iterator<Integer> iterator = intList.iterator();
        InventorySlot inventorySlot = this.recipeMenu.getSlot(0);
        ItemStack itemStack = StackedContents.fromStackingIndex(iterator.next());
        if (!itemStack.isEmpty()) {
            int j = Math.min(itemStack.getMaxSize(), i);
            if (this.f_7781561) {
                j -= inventorySlot.getItem().getSize();
            }

            for (int k = 0; k < j; k++) {
                this.placeItem(inventorySlot, itemStack);
            }
        }
    }
}

