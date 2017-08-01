package net.minecraft.server.crafting;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.packet.s2c.play.PlaceRecipeS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RecipePlacementHelper {
    private final Logger logger = LogManager.getLogger();
    private final StackedContents contents = new StackedContents();
    private ServerPlayerEntity player;
    private Recipe recipe;
    private boolean hasShiftDown;
    private ResultInventory resultInventory;
    private CraftingInventory craftingInventory;
    private List<InventorySlot> playerInventory;

    public void clickRecipe(ServerPlayerEntity serverPlayerEntity, @Nullable Recipe recipe, boolean bl) {
        if (recipe != null && serverPlayerEntity.getRecipeBook().contains(recipe)) {
            this.player = serverPlayerEntity;
            this.recipe = recipe;
            this.hasShiftDown = bl;
            this.playerInventory = serverPlayerEntity.menu.slots;
            InventoryMenu inventoryMenu = serverPlayerEntity.menu;
            this.resultInventory = null;
            this.craftingInventory = null;
            if (inventoryMenu instanceof CraftingTableMenu) {
                this.resultInventory = ((CraftingTableMenu)inventoryMenu).resultInventory;
                this.craftingInventory = ((CraftingTableMenu)inventoryMenu).inventory;
            } else if (inventoryMenu instanceof PlayerMenu) {
                this.resultInventory = ((PlayerMenu)inventoryMenu).resultInventory;
                this.craftingInventory = ((PlayerMenu)inventoryMenu).craftingInventory;
            }

            if (this.resultInventory != null && this.craftingInventory != null) {
                if (this.canTakeBackIngredients() || serverPlayerEntity.isCreative()) {
                    this.contents.clear();
                    serverPlayerEntity.inventory.fill(this.contents, false);
                    this.craftingInventory.fill(this.contents);
                    if (this.contents.canCraft(recipe, null)) {
                        this.clickRecipe();
                    } else {
                        this.takeBackIngredients();
                        serverPlayerEntity.networkHandler.sendPacket(new PlaceRecipeS2CPacket(serverPlayerEntity.menu.networkId, recipe));
                    }

                    serverPlayerEntity.inventory.markDirty();
                }
            }
        }
    }

    private void takeBackIngredients() {
        PlayerInventory playerInventory = this.player.inventory;

        for (int i = 0; i < this.craftingInventory.getSize(); i++) {
            ItemStack itemStack = this.craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                for (; itemStack.getSize() > 0; this.craftingInventory.removeItem(i, 1)) {
                    int j = playerInventory.getSlotWithSpace(itemStack);
                    if (j == -1) {
                        j = playerInventory.getEmptySlot();
                    }

                    ItemStack itemStack2 = itemStack.copy();
                    itemStack2.setSize(1);
                    if (playerInventory.addItem(j, itemStack2)) {
                        itemStack2.increase(1);
                    } else {
                        this.logger.error("Can't find any space for item in the inventory");
                    }
                }
            }
        }

        this.craftingInventory.clear();
        this.resultInventory.clear();
    }

    private void clickRecipe() {
        boolean bl = this.recipe.matches(this.craftingInventory, this.player.world);
        int i = this.contents.countCrafts(this.recipe, null);
        if (bl) {
            boolean bl2 = true;

            for (int j = 0; j < this.craftingInventory.getSize(); j++) {
                ItemStack itemStack = this.craftingInventory.getItem(j);
                if (!itemStack.isEmpty() && Math.min(i, itemStack.getMaxSize()) > itemStack.getSize()) {
                    bl2 = false;
                }
            }

            if (bl2) {
                return;
            }
        }

        int k = this.getStackSize(i, bl);
        IntList intList = new IntArrayList();
        if (this.contents.canCraft(this.recipe, intList, k)) {
            int l = k;

            for (int m : intList) {
                int n = StackedContents.fromStackingIndex(m).getMaxSize();
                if (n < l) {
                    l = n;
                }
            }

            k = l;
            if (this.contents.canCraft(this.recipe, intList, k)) {
                this.takeBackIngredients();
                this.placeItemsFromItemIdList(k, intList);
            }
        }
    }

    private int getStackSize(int i, boolean bl) {
        int j = 1;
        if (this.hasShiftDown) {
            j = i;
        } else if (bl) {
            j = 64;

            for (int k = 0; k < this.craftingInventory.getSize(); k++) {
                ItemStack itemStack = this.craftingInventory.getItem(k);
                if (!itemStack.isEmpty() && j > itemStack.getSize()) {
                    j = itemStack.getSize();
                }
            }

            if (j < 64) {
                j++;
            }
        }

        return j;
    }

    private void placeItemsFromItemIdList(int i, IntList intList) {
        int j = this.craftingInventory.getWidth();
        int k = this.craftingInventory.getHeight();
        if (this.recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)this.recipe;
            j = shapedRecipe.getWidth();
            k = shapedRecipe.getHeight();
        }

        int l = 1;
        Iterator<Integer> iterator = intList.iterator();

        for (int m = 0; m < this.craftingInventory.getWidth() && k != m; m++) {
            for (int n = 0; n < this.craftingInventory.getHeight(); n++) {
                if (j == n || !iterator.hasNext()) {
                    l += this.craftingInventory.getWidth() - n;
                    break;
                }

                InventorySlot inventorySlot = this.playerInventory.get(l);
                ItemStack itemStack = StackedContents.fromStackingIndex(iterator.next());
                if (itemStack.isEmpty()) {
                    l++;
                } else {
                    for (int o = 0; o < i; o++) {
                        this.placeItem(inventorySlot, itemStack);
                    }

                    l++;
                }
            }

            if (!iterator.hasNext()) {
                break;
            }
        }
    }

    private void placeItem(InventorySlot inventorySlot, ItemStack itemStack) {
        PlayerInventory playerInventory = this.player.inventory;
        int i = playerInventory.getMatchingSlot(itemStack);
        if (i != -1) {
            ItemStack itemStack2 = playerInventory.getItem(i).copy();
            if (itemStack2.isEmpty()) {
                this.logger.error("Matched: " + itemStack.getTranslationKey() + " with empty item.");
            } else {
                if (itemStack2.getSize() > 1) {
                    playerInventory.removeItem(i, 1);
                } else {
                    playerInventory.removeItemQuietly(i);
                }

                itemStack2.setSize(1);
                if (inventorySlot.getItem().isEmpty()) {
                    inventorySlot.setItem(itemStack2);
                } else {
                    inventorySlot.getItem().increase(1);
                }
            }
        }
    }

    private boolean canTakeBackIngredients() {
        PlayerInventory playerInventory = this.player.inventory;

        for (int i = 0; i < this.craftingInventory.getSize(); i++) {
            ItemStack itemStack = this.craftingInventory.getItem(i);
            if (!itemStack.isEmpty()) {
                int j = playerInventory.getSlotWithSpace(itemStack);
                if (j == -1) {
                    j = playerInventory.getEmptySlot();
                }

                if (j == -1) {
                    return false;
                }
            }
        }

        return true;
    }
}

