package net.minecraft.server.crafting;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.packet.s2c.play.PlaceRecipeS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_60019681;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class RecipePlacementHelper<C extends Inventory> implements C_60019681<Integer> {
    protected static final Logger logger = LogManager.getLogger();
    protected final StackedContents contents = new StackedContents();
    protected PlayerInventory inventory;
    protected AbstractRecipeMenu<C> recipeMenu;

    public RecipePlacementHelper(AbstractRecipeMenu<C> abstractRecipeMenu) {
        this.recipeMenu = abstractRecipeMenu;
    }

    public void clickRecipe(ServerPlayerEntity serverPlayerEntity, @Nullable Recipe<C> recipe, boolean bl) {
        if (recipe != null && serverPlayerEntity.getRecipeBook().contains(recipe)) {
            this.inventory = serverPlayerEntity.inventory;
            if (this.canTakeBackIngredients() || serverPlayerEntity.isCreative()) {
                this.contents.clear();
                serverPlayerEntity.inventory.fill(this.contents);
                this.recipeMenu.populateRecipeFinder(this.contents);
                if (this.contents.canCraft(recipe, null)) {
                    this.clickRecipe(recipe, bl);
                } else {
                    this.m_80716994();
                    serverPlayerEntity.networkHandler.sendPacket(new PlaceRecipeS2CPacket(serverPlayerEntity.menu.networkId, recipe));
                }

                serverPlayerEntity.inventory.markDirty();
            }
        }
    }

    protected void m_80716994() {
        for (int i = 0; i < this.recipeMenu.getCraftingWidth() * this.recipeMenu.getCraftingHeight() + 1; i++) {
            if (i != this.recipeMenu.getCraftingResultSlotIndex()
                || !(this.recipeMenu instanceof CraftingTableMenu) && !(this.recipeMenu instanceof PlayerMenu)) {
                this.m_11663900(i);
            }
        }

        this.recipeMenu.clearCraftingSlots();
    }

    protected void m_11663900(int i) {
        ItemStack itemStack = this.recipeMenu.getSlot(i).getItem();
        if (!itemStack.isEmpty()) {
            for (; itemStack.getSize() > 0; this.recipeMenu.getSlot(i).removeItem(1)) {
                int j = this.inventory.getSlotWithSpace(itemStack);
                if (j == -1) {
                    j = this.inventory.getEmptySlot();
                }

                ItemStack itemStack2 = itemStack.copy();
                itemStack2.setSize(1);
                if (!this.inventory.addItem(j, itemStack2)) {
                    logger.error("Can't find any space for item in the inventory");
                }
            }
        }
    }

    protected void clickRecipe(Recipe<C> recipe, boolean bl) {
        boolean bl2 = this.recipeMenu.matches(recipe);
        int i = this.contents.countCrafts(recipe, null);
        if (bl2) {
            for (int j = 0; j < this.recipeMenu.getCraftingHeight() * this.recipeMenu.getCraftingWidth() + 1; j++) {
                if (j != this.recipeMenu.getCraftingResultSlotIndex()) {
                    ItemStack itemStack = this.recipeMenu.getSlot(j).getItem();
                    if (!itemStack.isEmpty() && Math.min(i, itemStack.getMaxSize()) < itemStack.getSize() + 1) {
                        return;
                    }
                }
            }
        }

        int k = this.getStackSize(bl, i, bl2);
        IntList intList = new IntArrayList();
        if (this.contents.canCraft(recipe, intList, k)) {
            int l = k;

            for (int m : intList) {
                int n = StackedContents.fromStackingIndex(m).getMaxSize();
                if (n < l) {
                    l = n;
                }
            }

            k = l;
            if (this.contents.canCraft(recipe, intList, k)) {
                this.m_80716994();
                this.m_13659771(
                    this.recipeMenu.getCraftingWidth(),
                    this.recipeMenu.getCraftingHeight(),
                    this.recipeMenu.getCraftingResultSlotIndex(),
                    recipe,
                    intList.iterator(),
                    k
                );
            }
        }
    }

    @Override
    public void m_77335540(Iterator<Integer> iterator, int i, int j, int k, int l) {
        InventorySlot inventorySlot = this.recipeMenu.getSlot(i);
        ItemStack itemStack = StackedContents.fromStackingIndex(iterator.next());
        if (!itemStack.isEmpty()) {
            for (int m = 0; m < j; m++) {
                this.placeItem(inventorySlot, itemStack);
            }
        }
    }

    protected int getStackSize(boolean bl, int i, boolean bl2) {
        int j = 1;
        if (bl) {
            j = i;
        } else if (bl2) {
            j = 64;

            for (int k = 0; k < this.recipeMenu.getCraftingWidth() * this.recipeMenu.getCraftingHeight() + 1; k++) {
                if (k != this.recipeMenu.getCraftingResultSlotIndex()) {
                    ItemStack itemStack = this.recipeMenu.getSlot(k).getItem();
                    if (!itemStack.isEmpty() && j > itemStack.getSize()) {
                        j = itemStack.getSize();
                    }
                }
            }

            if (j < 64) {
                j++;
            }
        }

        return j;
    }

    protected void placeItem(InventorySlot inventorySlot, ItemStack itemStack) {
        int i = this.inventory.getMatchingSlot(itemStack);
        if (i != -1) {
            ItemStack itemStack2 = this.inventory.getItem(i).copy();
            if (!itemStack2.isEmpty()) {
                if (itemStack2.getSize() > 1) {
                    this.inventory.removeItem(i, 1);
                } else {
                    this.inventory.removeItemQuietly(i);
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
        List<ItemStack> list = Lists.newArrayList();
        int i = this.m_64430662();

        for (int j = 0; j < this.recipeMenu.getCraftingWidth() * this.recipeMenu.getCraftingHeight() + 1; j++) {
            if (j != this.recipeMenu.getCraftingResultSlotIndex()) {
                ItemStack itemStack = this.recipeMenu.getSlot(j).getItem().copy();
                if (!itemStack.isEmpty()) {
                    int k = this.inventory.getSlotWithSpace(itemStack);
                    if (k == -1 && list.size() <= i) {
                        for (ItemStack itemStack2 : list) {
                            if (itemStack2.matchesItem(itemStack)
                                && itemStack2.getSize() != itemStack2.getMaxSize()
                                && itemStack2.getSize() + itemStack.getSize() <= itemStack2.getMaxSize()) {
                                itemStack2.increase(itemStack.getSize());
                                itemStack.setSize(0);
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

    private int m_64430662() {
        int i = 0;

        for (ItemStack itemStack : this.inventory.items) {
            if (itemStack.isEmpty()) {
                i++;
            }
        }

        return i;
    }
}

