package net.minecraft.world.inventory;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.LegacyUpgradeRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Deprecated(forRemoval = true)
public class LegacySmithingMenu extends ItemCombinerMenu {
    private final Level level;
    public static final int INPUT_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    private static final int INPUT_SLOT_X_PLACEMENT = 27;
    private static final int ADDITIONAL_SLOT_X_PLACEMENT = 76;
    private static final int RESULT_SLOT_X_PLACEMENT = 134;
    private static final int SLOT_Y_PLACEMENT = 47;
    @Nullable
    private LegacyUpgradeRecipe selectedRecipe;
    private final List<LegacyUpgradeRecipe> recipes;

    public LegacySmithingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    public LegacySmithingMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(MenuType.LEGACY_SMITHING, containerId, inventory, access);
        this.level = inventory.player.level;
        this.recipes = this.level
            .getRecipeManager()
            .<Container, SmithingRecipe>getAllRecipesFor(RecipeType.SMITHING)
            .stream()
            .filter(smithingRecipe -> smithingRecipe instanceof LegacyUpgradeRecipe)
            .map(smithingRecipe -> (LegacyUpgradeRecipe)smithingRecipe)
            .toList();
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
            .withSlot(0, 27, 47, itemStack -> true)
            .withSlot(1, 76, 47, itemStack -> true)
            .withResultSlot(2, 134, 47)
            .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(Blocks.SMITHING_TABLE);
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        return this.selectedRecipe != null && this.selectedRecipe.matches(this.inputSlots, this.level);
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        stack.onCraftedBy(player.level, player, stack.getCount());
        this.resultSlots.awardUsedRecipes(player);
        this.shrinkStackInSlot(0);
        this.shrinkStackInSlot(1);
        this.access.execute((level, blockPos) -> level.levelEvent(1044, blockPos, 0));
    }

    private void shrinkStackInSlot(int slotIndex) {
        ItemStack itemStack = this.inputSlots.getItem(slotIndex);
        itemStack.shrink(1);
        this.inputSlots.setItem(slotIndex, itemStack);
    }

    /**
     * Called when the Anvil Input Slot changes, calculates the new result and puts it in the output slot.
     */
    @Override
    public void createResult() {
        List<LegacyUpgradeRecipe> list = this.level
            .getRecipeManager()
            .getRecipesFor(RecipeType.SMITHING, this.inputSlots, this.level)
            .stream()
            .filter(smithingRecipe -> smithingRecipe instanceof LegacyUpgradeRecipe)
            .map(smithingRecipe -> (LegacyUpgradeRecipe)smithingRecipe)
            .toList();
        if (list.isEmpty()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
        } else {
            LegacyUpgradeRecipe legacyUpgradeRecipe = list.get(0);
            ItemStack itemStack = legacyUpgradeRecipe.assemble(this.inputSlots, this.level.registryAccess());
            if (itemStack.isItemEnabled(this.level.enabledFeatures())) {
                this.selectedRecipe = legacyUpgradeRecipe;
                this.resultSlots.setRecipeUsed(legacyUpgradeRecipe);
                this.resultSlots.setItem(0, itemStack);
            }
        }
    }

    @Override
    public int getSlotToQuickMoveTo(ItemStack stack) {
        return this.shouldQuickMoveToAdditionalSlot(stack) ? 1 : 0;
    }

    protected boolean shouldQuickMoveToAdditionalSlot(ItemStack stack) {
        return this.recipes.stream().anyMatch(legacyUpgradeRecipe -> legacyUpgradeRecipe.isAdditionIngredient(stack));
    }

    /**
     * Called to determine if the current slot is valid for the stack merging (double-click) code. The stack passed in is null for the initial slot that was double-clicked.
     */
    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }
}

