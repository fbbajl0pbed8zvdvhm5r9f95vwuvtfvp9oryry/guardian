package net.minecraft.inventory.menu;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.crafting.recipe.CraftingRecipe;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.world.World;

public class CraftingTableMenu extends AbstractRecipeMenu<CraftingInventory> {
    private final CraftingInventory inventory = new CraftingInventory(this, 3, 3);
    private final ResultInventory resultInventory = new ResultInventory();
    private final C_69568211 world;
    private final PlayerEntity player;

    public CraftingTableMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_69568211.f_60482895);
    }

    public CraftingTableMenu(int i, PlayerInventory playerInventory, C_69568211 c_69568211) {
        super(C_43668050.f_59305305, i);
        this.world = c_69568211;
        this.player = playerInventory.player;
        this.addSlot(new CraftingResultSlot(playerInventory.player, this.inventory, this.resultInventory, 0, 124, 35));

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 3; k++) {
                this.addSlot(new InventorySlot(this.inventory, k + j * 3, 30 + k * 18, 17 + j * 18));
            }
        }

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(playerInventory, m + l * 9 + 9, 8 + m * 18, 84 + l * 18));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(playerInventory, n, 8 + n * 18, 142));
        }
    }

    protected static void m_93520313(int i, World world, PlayerEntity playerEntity, CraftingInventory craftingInventory, ResultInventory resultInventory) {
        if (!world.isClient) {
            ServerPlayerEntity serverPlayerEntity = (ServerPlayerEntity)playerEntity;
            ItemStack itemStack = ItemStack.EMPTY;
            Optional<CraftingRecipe> optional = world.getServer().getCraftingManager().findRecipe(RecipeType.CRAFTING, craftingInventory, world);
            if (optional.isPresent()) {
                CraftingRecipe craftingRecipe = optional.get();
                if (resultInventory.shouldCraftRecipe(world, serverPlayerEntity, craftingRecipe)) {
                    itemStack = craftingRecipe.getResult(craftingInventory);
                }
            }

            resultInventory.setItem(0, itemStack);
            serverPlayerEntity.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(i, 0, itemStack));
        }
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.world.m_37657725((world, blockPos) -> m_93520313(this.networkId, world, this.player, this.inventory, this.resultInventory));
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
        this.inventory.fill(stackedContents);
    }

    @Override
    public void clearCraftingSlots() {
        this.inventory.clear();
        this.resultInventory.clear();
    }

    @Override
    public boolean matches(Recipe<? super CraftingInventory> recipe) {
        return recipe.matches(this.inventory, this.player.world);
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.world.m_37657725((world, blockPos) -> this.dropAll(playerEntity, world, this.inventory));
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return m_14973128(this.world, playerEntity, Blocks.CRAFTING_TABLE);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                this.world.m_37657725((world, blockPos) -> itemStack2.getItem().onResult(itemStack2, world, playerEntity));
                if (!this.moveItem(itemStack2, 10, 46, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i >= 10 && i < 37) {
                if (!this.moveItem(itemStack2, 37, 46, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 37 && i < 46) {
                if (!this.moveItem(itemStack2, 10, 37, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 10, 46, false)) {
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

            ItemStack itemStack3 = inventorySlot.onItemRemoved(playerEntity, itemStack2);
            if (i == 0) {
                playerEntity.dropItem(itemStack3, false);
            }
        }

        return itemStack;
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return inventorySlot.inventory != this.resultInventory && super.canRemoveForPickupAll(itemStack, inventorySlot);
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return 0;
    }

    @Override
    public int getCraftingWidth() {
        return this.inventory.m_20993384();
    }

    @Override
    public int getCraftingHeight() {
        return this.inventory.m_67861874();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getCraftingSlotCount() {
        return 10;
    }
}

