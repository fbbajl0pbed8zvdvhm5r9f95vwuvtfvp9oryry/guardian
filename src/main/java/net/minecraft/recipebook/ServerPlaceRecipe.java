package net.minecraft.recipebook;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlaceRecipe<C extends Container> implements PlaceRecipe<Integer> {
    protected static final Logger LOGGER = LogManager.getLogger();
    protected final StackedContents stackedContents = new StackedContents();
    protected Inventory inventory;
    protected RecipeBookMenu<C> menu;

    public ServerPlaceRecipe(RecipeBookMenu<C> recipeBookMenu) {
        this.menu = recipeBookMenu;
    }

    public void recipeClicked(ServerPlayer player, @Nullable Recipe<C> recipe, boolean placeAll) {
        if (recipe != null && player.getRecipeBook().contains(recipe)) {
            this.inventory = player.inventory;
            if (this.testClearGrid() || player.isCreative()) {
                this.stackedContents.clear();
                player.inventory.fillStackedContents(this.stackedContents);
                this.menu.fillCraftSlotsStackedContents(this.stackedContents);
                if (this.stackedContents.canCraft(recipe, null)) {
                    this.handleRecipeClicked(recipe, placeAll);
                } else {
                    this.clearGrid();
                    player.connection.send(new ClientboundPlaceGhostRecipePacket(player.containerMenu.containerId, recipe));
                }

                player.inventory.setChanged();
            }
        }
    }

    protected void clearGrid() {
        for (int i = 0; i < this.menu.getGridWidth() * this.menu.getGridHeight() + 1; i++) {
            if (i != this.menu.getResultSlotIndex() || !(this.menu instanceof CraftingMenu) && !(this.menu instanceof InventoryMenu)) {
                this.moveItemToInventory(i);
            }
        }

        this.menu.clearCraftingContent();
    }

    protected void moveItemToInventory(int i) {
        ItemStack itemStack = this.menu.getSlot(i).getItem();
        if (!itemStack.isEmpty()) {
            for (; itemStack.getCount() > 0; this.menu.getSlot(i).remove(1)) {
                int j = this.inventory.getSlotWithRemainingSpace(itemStack);
                if (j == -1) {
                    j = this.inventory.getFreeSlot();
                }

                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setCount(1);
                if (!this.inventory.add(j, itemStack2)) {
                    LOGGER.error("Can't find any space for item in the inventory");
                }
            }
        }
    }

    protected void handleRecipeClicked(Recipe<C> recipe, boolean placeAll) {
        boolean bl = this.menu.recipeMatches(recipe);
        int i = this.stackedContents.getBiggestCraftableStack(recipe, null);
        if (bl) {
            for (int j = 0; j < this.menu.getGridHeight() * this.menu.getGridWidth() + 1; j++) {
                if (j != this.menu.getResultSlotIndex()) {
                    ItemStack itemStack = this.menu.getSlot(j).getItem();
                    if (!itemStack.isEmpty() && Math.min(i, itemStack.getMaxStackSize()) < itemStack.getCount() + 1) {
                        return;
                    }
                }
            }
        }

        int k = this.getStackSize(placeAll, i, bl);
        IntList intList = new IntArrayList();
        if (this.stackedContents.canCraft(recipe, intList, k)) {
            int l = k;

            for (int m : intList) {
                int n = StackedContents.fromStackingIndex(m).getMaxStackSize();
                if (n < l) {
                    l = n;
                }
            }

            k = l;
            if (this.stackedContents.canCraft(recipe, intList, k)) {
                this.clearGrid();
                this.placeRecipe(this.menu.getGridWidth(), this.menu.getGridHeight(), this.menu.getResultSlotIndex(), recipe, intList.iterator(), k);
            }
        }
    }

    @Override
    public void addItemToSlot(Iterator<Integer> ingredients, int slot, int maxAmount, int y, int x) {
        Slot slot2 = this.menu.getSlot(slot);
        ItemStack itemStack = StackedContents.fromStackingIndex(ingredients.next());
        if (!itemStack.isEmpty()) {
            for (int i = 0; i < maxAmount; i++) {
                this.moveItemToGrid(slot2, itemStack);
            }
        }
    }

    protected int getStackSize(boolean placeAll, int maxPossible, boolean recipeMatches) {
        int i = 1;
        if (placeAll) {
            i = maxPossible;
        } else if (recipeMatches) {
            i = 64;

            for (int j = 0; j < this.menu.getGridWidth() * this.menu.getGridHeight() + 1; j++) {
                if (j != this.menu.getResultSlotIndex()) {
                    ItemStack itemStack = this.menu.getSlot(j).getItem();
                    if (!itemStack.isEmpty() && i > itemStack.getCount()) {
                        i = itemStack.getCount();
                    }
                }
            }

            if (i < 64) {
                i++;
            }
        }

        return i;
    }

    protected void moveItemToGrid(Slot slotToFill, ItemStack ingredient) {
        int i = this.inventory.findSlotMatchingUnusedItem(ingredient);
        if (i != -1) {
            ItemStack itemStack = this.inventory.getItem(i).copy();
            if (!itemStack.isEmpty()) {
                if (itemStack.getCount() > 1) {
                    this.inventory.removeItem(i, 1);
                } else {
                    this.inventory.removeItemNoUpdate(i);
                }

                itemStack.setCount(1);
                if (slotToFill.getItem().isEmpty()) {
                    slotToFill.set(itemStack);
                } else {
                    slotToFill.getItem().grow(1);
                }
            }
        }
    }

    /**
     * Places the output of the recipe into the player's inventory.
     */
    private boolean testClearGrid() {
        List<ItemStack> list = Lists.newArrayList();
        int i = this.getAmountOfFreeSlotsInInventory();

        for (int j = 0; j < this.menu.getGridWidth() * this.menu.getGridHeight() + 1; j++) {
            if (j != this.menu.getResultSlotIndex()) {
                ItemStack itemStack = this.menu.getSlot(j).getItem().copy();
                if (!itemStack.isEmpty()) {
                    int k = this.inventory.getSlotWithRemainingSpace(itemStack);
                    if (k == -1 && list.size() <= i) {
                        for (ItemStack itemStack2 : list) {
                            if (itemStack2.sameItem(itemStack)
                                && itemStack2.getCount() != itemStack2.getMaxStackSize()
                                && itemStack2.getCount() + itemStack.getCount() <= itemStack2.getMaxStackSize()) {
                                itemStack2.grow(itemStack.getCount());
                                itemStack.setCount(0);
                                break;
                            }
                        }

                        if (!itemStack.isEmpty()) {
                            if (list.size() >= i) {
                                return false;
                            }

                            list.add(itemStack);
                        }
                    } else if (k == -1) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private int getAmountOfFreeSlotsInInventory() {
        int i = 0;

        for (ItemStack itemStack : this.inventory.items) {
            if (itemStack.isEmpty()) {
                i++;
            }
        }

        return i;
    }
}

