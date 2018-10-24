package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.BannerItem;
import net.minecraft.item.BannerPatternItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class C_50530478 extends AbstractRecipeMenu {
    private final World f_50530461;
    private final BlockPos f_81128571;
    private int f_04816265;
    public Inventory f_17853645 = new SimpleInventory(new LiteralText("Loom"), 4) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_50530478.this.onContentsChanged(this);
        }

        @Override
        public void setData(int i, int j) {
            C_50530478.this.setData(i, j);
        }
    };

    public C_50530478(PlayerInventory playerInventory, final BlockPos blockPos) {
        this.f_50530461 = playerInventory.player.world;
        this.f_81128571 = blockPos;
        this.addSlot(new InventorySlot(this.f_17853645, 0, 13, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerItem;
            }
        });
        this.addSlot(new InventorySlot(this.f_17853645, 1, 33, 26) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof DyeItem;
            }
        });
        this.addSlot(new InventorySlot(this.f_17853645, 2, 23, 45) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() instanceof BannerPatternItem;
            }
        });
        this.addSlot(new InventorySlot(this.f_17853645, 3, 143, 58) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                this.inventory.removeItem(0, 1);
                this.inventory.removeItem(1, 1);
                this.inventory.removeItem(0, 1);
                this.inventory.setData(1, 0);
                if (blockPos != null) {
                    C_50530478.this.f_50530461.playSound(null, blockPos, SoundEvents.UI_LOOM_TAKE_RESULT, SoundCategory.BLOCKS, 1.0F, 1.0F);
                }

                return super.onItemRemoved(playerEntity, itemStack);
            }
        });

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new InventorySlot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for (int k = 0; k < 9; k++) {
            this.addSlot(new InventorySlot(playerInventory, k, 8 + k * 18, 142));
        }
    }

    @Override
    public int getCraftingResultSlotIndex() {
        return 3;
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
    public void updateListeners() {
        for (InventoryMenuListener inventoryMenuListener : this.listeners) {
            inventoryMenuListener.onDataChanged(this, 1, this.f_04816265);
        }

        super.updateListeners();
    }

    @Override
    public void populateRecipeFinder(StackedContents stackedContents) {
    }

    @Override
    public void setData(int i, int j) {
        if (i == 1) {
            this.f_04816265 = j;
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.f_50530461.getBlockState(this.f_81128571).getBlock() != Blocks.LOOM
            ? false
            : playerEntity.squaredDistanceTo(this.f_81128571.getX() + 0.5, this.f_81128571.getY() + 0.5, this.f_81128571.getZ() + 0.5) <= 64.0;
    }

    @Environment(EnvType.CLIENT)
    public int m_16310859() {
        return this.f_04816265;
    }

    @Override
    public void clearCraftingSlots() {
        this.f_17853645.clear();
    }

    @Override
    public boolean matches(Recipe recipe) {
        return false;
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        this.setData(1, i);
        this.m_22464663();
        return true;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_17853645.getItem(0);
        ItemStack itemStack2 = this.f_17853645.getItem(1);
        ItemStack itemStack3 = this.f_17853645.getItem(2);
        ItemStack itemStack4 = this.f_17853645.getItem(3);
        if (itemStack4.isEmpty()
            || !itemStack.isEmpty()
                && !itemStack2.isEmpty()
                && this.f_04816265 > 0
                && (this.f_04816265 < BannerPattern.f_35818285 - 4 || !itemStack3.isEmpty())) {
            if (!itemStack3.isEmpty() && itemStack3.getItem() instanceof BannerPatternItem) {
                NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
                boolean bl = nbtCompound.contains("Patterns", 9) && !itemStack.isEmpty() && nbtCompound.getList("Patterns", 10).size() >= 6;
                if (!bl) {
                    this.f_04816265 = ((BannerPatternItem)itemStack3.getItem()).getPattern().ordinal();
                    this.m_22464663();
                } else {
                    this.f_04816265 = 0;
                }

                this.updateListeners();
            }
        } else {
            this.f_17853645.setItem(3, ItemStack.EMPTY);
            this.f_04816265 = 0;
            this.updateListeners();
        }
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 3) {
                if (!this.moveItem(itemStack2, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 1 && i != 0) {
                if (itemStack2.getItem() instanceof BannerItem) {
                    if (!this.moveItem(itemStack2, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof DyeItem) {
                    if (!this.moveItem(itemStack2, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (itemStack2.getItem() instanceof BannerPatternItem) {
                    if (!this.moveItem(itemStack2, 2, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 4 && i < 31) {
                    if (!this.moveItem(itemStack2, 31, 40, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (i >= 31 && i < 40 && !this.moveItem(itemStack2, 4, 31, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack2, 4, 40, false)) {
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

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.f_50530461.isClient) {
            this.f_17853645.removeItemQuietly(3);
            this.dropAll(playerEntity, playerEntity.world, this.f_17853645);
        }
    }

    private void m_22464663() {
        if (!this.f_50530461.isClient && this.f_04816265 > 0) {
            ItemStack itemStack = this.f_17853645.getItem(0);
            ItemStack itemStack2 = this.f_17853645.getItem(1);
            ItemStack itemStack3 = ItemStack.EMPTY;
            if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                itemStack3 = itemStack.copy();
                itemStack3.setSize(1);
                BannerPattern bannerPattern = BannerPattern.values()[this.f_04816265];
                DyeColor dyeColor = ((DyeItem)itemStack2.getItem()).getColor();
                NbtCompound nbtCompound = itemStack3.getOrCreateNbt("BlockEntityTag");
                NbtList nbtList;
                if (nbtCompound.contains("Patterns", 9)) {
                    nbtList = nbtCompound.getList("Patterns", 10);
                } else {
                    nbtList = new NbtList();
                    nbtCompound.put("Patterns", nbtList);
                }

                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putString("Pattern", bannerPattern.getId());
                nbtCompound2.putInt("Color", dyeColor.getId());
                nbtList.add(nbtCompound2);
            }

            if (!ItemStack.matches(itemStack3, this.f_17853645.getItem(3))) {
                this.f_17853645.setItem(3, itemStack3);
            }
        }
    }
}

