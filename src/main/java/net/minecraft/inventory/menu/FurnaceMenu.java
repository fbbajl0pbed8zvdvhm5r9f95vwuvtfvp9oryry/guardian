package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeInputProvider;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.FurnaceFuelSlot;
import net.minecraft.inventory.slot.FurnaceResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_05353703;
import net.minecraft.unmapped.C_14823103;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_45135695;
import net.minecraft.world.World;

public abstract class FurnaceMenu extends AbstractRecipeMenu<Inventory> {
    private final Inventory inventory;
    private final C_45135695 f_15606730;
    protected final World world;
    private final RecipeType<? extends SmeltingRecipe> f_56017849;

    protected FurnaceMenu(C_43668050<?> c_43668050, RecipeType<? extends SmeltingRecipe> recipeType, int i, PlayerInventory playerInventory) {
        this(c_43668050, recipeType, i, playerInventory, new SimpleInventory(3), new C_14823103(4));
    }

    protected FurnaceMenu(
        C_43668050<?> c_43668050,
        RecipeType<? extends SmeltingRecipe> recipeType,
        int i,
        PlayerInventory playerInventory,
        Inventory inventory,
        C_45135695 c_45135695
    ) {
        super(c_43668050, i);
        this.f_56017849 = recipeType;
        m_81676992(inventory, 3);
        m_82975971(c_45135695, 4);
        this.inventory = inventory;
        this.f_15606730 = c_45135695;
        this.world = playerInventory.player.world;
        this.addSlot(new InventorySlot(inventory, 0, 56, 17));
        this.addSlot(new FurnaceFuelSlot(this, inventory, 1, 56, 53));
        this.addSlot(new FurnaceResultSlot(playerInventory.player, inventory, 2, 116, 35));

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(playerInventory, k + j * 9 + 9, 8 + k * 18, 84 + j * 18));
            }
        }

        for (int l = 0; l < 9; l++) {
            this.addSlot(new InventorySlot(playerInventory, l, 8 + l * 18, 142));
        }

        this.m_73887176(c_45135695);
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
        if (this.inventory instanceof RecipeInputProvider) {
            ((RecipeInputProvider)this.inventory).fill(stackedContents);
        }
    }

    @Override
    public void clearCraftingSlots() {
        this.inventory.clear();
    }

    @Override
    public void m_69974222(boolean bl, Recipe<?> recipe, ServerPlayerEntity serverPlayerEntity) {
        new C_05353703<>(this).clickRecipe(serverPlayerEntity, (Recipe<Inventory>)recipe, bl);
    }

    @Override
    public boolean matches(Recipe<? super Inventory> recipe) {
        return recipe.matches(this.inventory, this.world);
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return 2;
    }

    @Override
    public int getCraftingWidth() {
        return 1;
    }

    @Override
    public int getCraftingHeight() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getCraftingSlotCount() {
        return 3;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.inventory.isValid(playerEntity);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 1 && i != 0) {
                if (this.isSmeltable(itemStack2)) {
                    if (!this.moveItem(itemStack2, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.m_50080364(itemStack2)) {
                    if (!this.moveItem(itemStack2, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 3 && i < 30) {
                    if (!this.moveItem(itemStack2, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            } else {
                inventorySlot.markDirty();
            }

            if (itemStack2.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            inventorySlot.onItemRemoved(playerEntity, itemStack2);
        }

        return itemStack;
    }

    protected boolean isSmeltable(ItemStack itemStack) {
        return this.world.getCraftingManager().findRecipe(this.f_56017849, new SimpleInventory(itemStack), this.world).isPresent();
    }

    protected boolean m_50080364(ItemStack itemStack) {
        return FurnaceBlockEntity.isFuel(itemStack);
    }

    @Environment(EnvType.CLIENT)
    public int m_75077146() {
        int i = this.f_15606730.m_23397347(2);
        int j = this.f_15606730.m_23397347(3);
        return j != 0 && i != 0 ? i * 24 / j : 0;
    }

    @Environment(EnvType.CLIENT)
    public int m_22082923() {
        int i = this.f_15606730.m_23397347(1);
        if (i == 0) {
            i = 200;
        }

        return this.f_15606730.m_23397347(0) * 13 / i;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_17653497() {
        return this.f_15606730.m_23397347(0) > 0;
    }
}

