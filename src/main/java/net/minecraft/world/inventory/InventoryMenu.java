package net.minecraft.world.inventory;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.PlayerUnlocks;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class InventoryMenu extends AbstractCraftingMenu {
    public static final int CONTAINER_ID = 0;
    public static final int RESULT_SLOT = 0;
    private static final int CRAFTING_GRID_WIDTH = 3;
    private static final int CRAFTING_GRID_HEIGHT = 3;
    public static final int CRAFT_SLOT_START = 1;
    public static final int CRAFT_SLOT_COUNT = 9;
    public static final int CRAFT_SLOT_END = 10;
    public static final int ARMOR_SLOT_START = 10;
    public static final int ARMOR_SLOT_COUNT = 4;
    public static final int ARMOR_SLOT_END = 14;
    public static final int INV_SLOT_START = 14;
    public static final int INV_SLOT_END = 41;
    public static final int USE_ROW_SLOT_START = 41;
    public static final int USE_ROW_SLOT_END = 50;
    public static final int SHIELD_SLOT = 50;
    public static final ResourceLocation EMPTY_ARMOR_SLOT_HELMET = ResourceLocation.withDefaultNamespace("container/slot/helmet");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_CHESTPLATE = ResourceLocation.withDefaultNamespace("container/slot/chestplate");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_LEGGINGS = ResourceLocation.withDefaultNamespace("container/slot/leggings");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_BOOTS = ResourceLocation.withDefaultNamespace("container/slot/boots");
    public static final ResourceLocation EMPTY_ARMOR_SLOT_SHIELD = ResourceLocation.withDefaultNamespace("container/slot/shield");
    private static final Map<EquipmentSlot, ResourceLocation> TEXTURE_EMPTY_SLOTS = Map.of(
        EquipmentSlot.FEET,
        EMPTY_ARMOR_SLOT_BOOTS,
        EquipmentSlot.LEGS,
        EMPTY_ARMOR_SLOT_LEGGINGS,
        EquipmentSlot.CHEST,
        EMPTY_ARMOR_SLOT_CHESTPLATE,
        EquipmentSlot.HEAD,
        EMPTY_ARMOR_SLOT_HELMET
    );
    private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public final boolean active;
    private final Player owner;

    public InventoryMenu(Inventory inventory, boolean bl, final Player player) {
        super(null, 0, 3, 3);
        this.active = bl;
        this.owner = player;
        this.addResultSlot(player, 154, 28);
        this.addCraftingGridSlots(player, 98, 18);

        for (int i = 0; i < 4; i++) {
            final EquipmentSlot equipmentSlot = SLOT_IDS[i];
            ResourceLocation resourceLocation = TEXTURE_EMPTY_SLOTS.get(equipmentSlot);
            this.addSlot(new ArmorSlot(inventory, player, equipmentSlot, 39 - i, 8, 8 + i * 18, resourceLocation) {
                @Override
                public boolean mayPlace(ItemStack itemStack) {
                    return player.isActive(PlayerUnlocks.ARMAMENTS) && player.isEquippableInSlot(itemStack, equipmentSlot);
                }

                @Override
                public boolean isActive() {
                    return player.isActive(PlayerUnlocks.ARMAMENTS) && player.canUseSlot(equipmentSlot);
                }
            });
        }

        this.addStandardInventorySlots(inventory, 8, 84);
        this.addSlot(new Slot(inventory, 40, 77, 62) {
            @Override
            public void setByPlayer(ItemStack itemStack, ItemStack itemStack2) {
                player.onEquipItem(EquipmentSlot.OFFHAND, itemStack2, itemStack);
                super.setByPlayer(itemStack, itemStack2);
            }

            @Override
            public ResourceLocation getNoItemIcon() {
                return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
            }
        });
    }

    public void menuTick(Player player) {
        if (player.isActive(PlayerUnlocks.INVENTORY_CRAFTING_3X3)) {
            this.adjustCraftingGridSlotsPosition(1, 85, 11);

            for (Slot slot : this.getInputGridSlots()) {
                slot.setActive(true);
            }

            this.getResultSlot().setActive(true);
        } else if (player.isActive(PlayerUnlocks.INVENTORY_CRAFTING)) {
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (j < 2 && i < 2) {
                        this.getSlot(1 + j + i * 3).setActive(true);
                    } else {
                        this.getSlot(1 + j + i * 3).setActive(false);
                    }
                }
            }

            this.getResultSlot().setActive(true);
        } else {
            for (Slot slot2 : this.getInputGridSlots()) {
                slot2.setActive(false);
            }

            this.getResultSlot().setActive(false);
        }
    }

    @Override
    public int getGridHeight(Player player) {
        return player.isActive(PlayerUnlocks.INVENTORY_CRAFTING_3X3) ? 3 : 2;
    }

    @Override
    public int getGridWidth(Player player) {
        return player.isActive(PlayerUnlocks.INVENTORY_CRAFTING_3X3) ? 3 : 2;
    }

    public static boolean isHotbarSlot(int i) {
        return i >= 41 && i < 50 || i == 50;
    }

    @Override
    public void slotsChanged(Container container) {
        if (this.owner.level() instanceof ServerLevel serverLevel) {
            CraftingMenu.slotChangedCraftingGrid(this, serverLevel, this.owner, this.craftSlots, this.resultSlots, null);
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultSlots.clearContent();
        if (!player.level().isClientSide) {
            this.clearContainer(player, this.craftSlots);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(i);
        if (slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            itemStack = itemStack2.copy();
            EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(itemStack);
            if (i == 0) {
                if (!this.moveItemStackTo(itemStack2, 14, 50, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemStack2, itemStack);
            } else if (i >= 1 && i < 10) {
                if (!this.moveItemStackTo(itemStack2, 14, 50, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 10 && i < 14) {
                if (!this.moveItemStackTo(itemStack2, 14, 50, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !this.slots.get(13 - equipmentSlot.getIndex()).hasItem()) {
                int j = 13 - equipmentSlot.getIndex();
                if (!this.owner.isActive(PlayerUnlocks.ARMAMENTS) || !this.moveItemStackTo(itemStack2, j, j + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot == EquipmentSlot.OFFHAND && !this.slots.get(50).hasItem()) {
                if (!this.owner.isActive(PlayerUnlocks.ARMAMENTS) || !this.moveItemStackTo(itemStack2, 50, 51, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 14 && i < 41) {
                if (!this.moveItemStackTo(itemStack2, 41, 50, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (i >= 41 && i < 50) {
                if (!this.moveItemStackTo(itemStack2, 14, 41, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 14, 50, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack2.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY, itemStack);
            } else {
                slot.setChanged();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack2);
            if (i == 0) {
                player.drop(itemStack2, false);
            }
        }

        return itemStack;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack itemStack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(itemStack, slot);
    }

    @Override
    public Slot getResultSlot() {
        return this.slots.get(0);
    }

    @Override
    public List<Slot> getInputGridSlots() {
        return this.slots.subList(1, 10);
    }

    public CraftingContainer getCraftSlots() {
        return this.craftSlots;
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }

    @Override
    protected Player owner() {
        return this.owner;
    }
}

