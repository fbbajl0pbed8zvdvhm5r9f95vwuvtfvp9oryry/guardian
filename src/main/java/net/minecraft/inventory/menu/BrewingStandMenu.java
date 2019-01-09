package net.minecraft.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.unmapped.C_14823103;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_45135695;

public class BrewingStandMenu extends InventoryMenu {
    private final Inventory inventory;
    private final C_45135695 f_45855510;
    private final InventorySlot ingredientSlot;

    public BrewingStandMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, new SimpleInventory(5), new C_14823103(2));
    }

    public BrewingStandMenu(int i, PlayerInventory playerInventory, Inventory inventory, C_45135695 c_45135695) {
        super(i);
        m_81676992(inventory, 5);
        m_82975971(c_45135695, 2);
        this.inventory = inventory;
        this.f_45855510 = c_45135695;
        this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 0, 56, 51));
        this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 1, 79, 58));
        this.addSlot(new BrewingStandMenu.PotionSlot(inventory, 2, 102, 51));
        this.ingredientSlot = this.addSlot(new BrewingStandMenu.IngredientSlot(inventory, 3, 79, 17));
        this.addSlot(new BrewingStandMenu.FuelSlot(inventory, 4, 17, 17));
        this.m_73887176(c_45135695);

        for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 9; k++) {
                this.addSlot(new InventorySlot(playerInventory, k + j * 9 + 9, 8 + k * 18, 84 + j * 18));
            }
        }

        for (int l = 0; l < 9; l++) {
            this.addSlot(new InventorySlot(playerInventory, l, 8 + l * 18, 142));
        }
    }

    @Override
    public C_43668050<BrewingStandMenu> m_20734866() {
        return C_43668050.f_16610469;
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
            if ((i < 0 || i > 2) && i != 3 && i != 4) {
                if (this.ingredientSlot.isItemAllowed(itemStack2)) {
                    if (!this.moveItem(itemStack2, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (BrewingStandMenu.PotionSlot.matches(itemStack) && itemStack.getSize() == 1) {
                    if (!this.moveItem(itemStack2, 0, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (BrewingStandMenu.FuelSlot.isFuel(itemStack)) {
                    if (!this.moveItem(itemStack2, 4, 5, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 5 && i < 32) {
                    if (!this.moveItem(itemStack2, 32, 41, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 32 && i < 41) {
                    if (!this.moveItem(itemStack2, 5, 32, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItem(itemStack2, 5, 41, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItem(itemStack2, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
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

    @Environment(EnvType.CLIENT)
    public int m_15178116() {
        return this.f_45855510.m_23397347(1);
    }

    @Environment(EnvType.CLIENT)
    public int m_69188950() {
        return this.f_45855510.m_23397347(0);
    }

    static class FuelSlot extends InventorySlot {
        public FuelSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean isItemAllowed(ItemStack itemStack) {
            return isFuel(itemStack);
        }

        public static boolean isFuel(ItemStack itemStack) {
            return itemStack.getItem() == Items.BLAZE_POWDER;
        }

        @Override
        public int getMaxStackSize() {
            return 64;
        }
    }

    static class IngredientSlot extends InventorySlot {
        public IngredientSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean isItemAllowed(ItemStack itemStack) {
            return BrewingRecipes.isIngredient(itemStack);
        }

        @Override
        public int getMaxStackSize() {
            return 64;
        }
    }

    static class PotionSlot extends InventorySlot {
        public PotionSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        @Override
        public boolean isItemAllowed(ItemStack itemStack) {
            return matches(itemStack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
            Potion potion = PotionUtils.getPotion(itemStack);
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.BREWED_POTION.run((ServerPlayerEntity)playerEntity, potion);
            }

            super.onItemRemoved(playerEntity, itemStack);
            return itemStack;
        }

        public static boolean matches(ItemStack itemStack) {
            Item item = itemStack.getItem();
            return item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION || item == Items.GLASS_BOTTLE;
        }
    }
}

