package net.minecraft.inventory.menu;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.unmapped.C_43668050;

public class PlayerMenu extends AbstractRecipeMenu<PlayerMenu> {
    private static final String[] EQUIPMENT_SLOT_TEXTURES = new String[]{
        "item/empty_armor_slot_boots", "item/empty_armor_slot_leggings", "item/empty_armor_slot_chestplate", "item/empty_armor_slot_helmet"
    };
    private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final CraftingInventory craftingInventory = new CraftingInventory(this, 2, 2);
    private final ResultInventory resultInventory = new ResultInventory();
    public final boolean active;
    private final PlayerEntity player;

    public PlayerMenu(PlayerInventory playerInventory, boolean bl, PlayerEntity playerEntity) {
        super(0);
        this.active = bl;
        this.player = playerEntity;
        this.addSlot(new CraftingResultSlot(playerInventory.player, this.craftingInventory, this.resultInventory, 0, 154, 28));

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                this.addSlot(new InventorySlot(this.craftingInventory, j + i * 2, 98 + j * 18, 18 + i * 18));
            }
        }

        for (int k = 0; k < 4; k++) {
            final EquipmentSlot equipmentSlot = EQUIPMENT_SLOTS[k];
            this.addSlot(
                new InventorySlot(playerInventory, 39 - k, 8, 8 + k * 18) {
                    @Override
                    public int getMaxStackSize() {
                        return 1;
                    }

                    @Override
                    public boolean isItemAllowed(ItemStack itemStack) {
                        return equipmentSlot == MobEntity.getEquipmentSlot(itemStack);
                    }

                    @Override
                    public boolean canPickUp(PlayerEntity playerEntity) {
                        ItemStack itemStack = this.getItem();
                        return !itemStack.isEmpty() && !playerEntity.isCreative() && EnchantmentHelper.getBindingCurseLevel(itemStack)
                            ? false
                            : super.canPickUp(playerEntity);
                    }

                    @Nullable
                    @Environment(EnvType.CLIENT)
                    @Override
                    public String getTexture() {
                        return PlayerMenu.EQUIPMENT_SLOT_TEXTURES[equipmentSlot.getId()];
                    }
                }
            );
        }

        for (int l = 0; l < 3; l++) {
            for (int m = 0; m < 9; m++) {
                this.addSlot(new InventorySlot(playerInventory, m + (l + 1) * 9, 8 + m * 18, 84 + l * 18));
            }
        }

        for (int n = 0; n < 9; n++) {
            this.addSlot(new InventorySlot(playerInventory, n, 8 + n * 18, 142));
        }

        this.addSlot(new InventorySlot(playerInventory, 40, 77, 62) {
            @Nullable
            @Environment(EnvType.CLIENT)
            @Override
            public String getTexture() {
                return "item/empty_armor_slot_shield";
            }
        });
    }

    @Override
    public C_43668050<PlayerMenu> m_20734866() {
        throw new UnsupportedOperationException("This menu can't be created in normal way");
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
        this.craftingInventory.fill(stackedContents);
    }

    @Override
    public void clearCraftingSlots() {
        this.resultInventory.clear();
        this.craftingInventory.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return recipe.matches(this.craftingInventory, this.player.world);
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        this.updateCraftingMenuSlot(this.player.world, this.player, this.craftingInventory, this.resultInventory);
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.resultInventory.clear();
        if (!playerEntity.world.isClient) {
            this.dropAll(playerEntity, playerEntity.world, this.craftingInventory);
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return true;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(itemStack);
            if (i == 0) {
                if (!this.moveItem(itemStack2, 9, 45, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i >= 1 && i < 5) {
                if (!this.moveItem(itemStack2, 9, 45, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 5 && i < 9) {
                if (!this.moveItem(itemStack2, 9, 45, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot.getType() == EquipmentSlot.Type.ARMOR && !this.slots.get(8 - equipmentSlot.getId()).hasItem()) {
                int j = 8 - equipmentSlot.getId();
                if (!this.moveItem(itemStack2, j, j + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot == EquipmentSlot.OFF_HAND && !this.slots.get(45).hasItem()) {
                if (!this.moveItem(itemStack2, 45, 46, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 9 && i < 36) {
                if (!this.moveItem(itemStack2, 36, 45, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 36 && i < 45) {
                if (!this.moveItem(itemStack2, 9, 36, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 9, 45, false)) {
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
        return this.craftingInventory.m_20993384();
    }

    @Override
    public int getCraftingHeight() {
        return this.craftingInventory.m_67861874();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getCraftingSlotCount() {
        return 5;
    }
}

