package net.minecraft.unmapped;

import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.map.SavedMapData;

public class C_3644595 extends InventoryMenu {
    private final C_3672670 f_5420677;
    private boolean f_3481345;
    public final Inventory f_6105688 = new SimpleInventory(2) {
        @Override
        public void markDirty() {
            C_3644595.this.onContentsChanged(this);
            super.markDirty();
        }
    };
    private final ResultInventory f_9305212 = new ResultInventory() {
        @Override
        public void markDirty() {
            C_3644595.this.onContentsChanged(this);
            super.markDirty();
        }
    };

    public C_3644595(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_3672670.f_4435038);
    }

    public C_3644595(int i, PlayerInventory playerInventory, final C_3672670 c_3672670) {
        super(C_1533903.f_9211856, i);
        this.f_5420677 = c_3672670;
        this.addSlot(new InventorySlot(this.f_6105688, 0, 15, 15) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() == Items.FILLED_MAP;
            }
        });
        this.addSlot(new InventorySlot(this.f_6105688, 1, 15, 52) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                Item item = itemStack.getItem();
                return item == Items.PAPER || item == Items.EMPTY_MAP || item == Items.GLASS_PANE;
            }
        });
        this.addSlot(new InventorySlot(this.f_9305212, 2, 145, 39) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack removeItem(int i) {
                ItemStack itemStack = super.removeItem(i);
                ItemStack itemStack2 = c_3672670.<ItemStack>m_0386374((world, blockPos) -> {
                    if (!C_3644595.this.f_3481345 && C_3644595.this.f_6105688.getItem(1).getItem() == Items.GLASS_PANE) {
                        ItemStack itemStack2x = FilledMapItem.m_9141412(world, C_3644595.this.f_6105688.getItem(0));
                        if (itemStack2x != null) {
                            itemStack2x.setSize(1);
                            return itemStack2x;
                        }
                    }

                    return itemStack;
                }).orElse(itemStack);
                C_3644595.this.f_6105688.removeItem(0, 1);
                C_3644595.this.f_6105688.removeItem(1, 1);
                return itemStack2;
            }

            @Override
            protected void onQuickMoved(ItemStack itemStack, int ix) {
                this.removeItem(ix);
                super.onQuickMoved(itemStack, ix);
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                itemStack.getItem().onResult(itemStack, playerEntity.world, playerEntity);
                c_3672670.m_1622027((world, blockPos) -> world.playSound(null, blockPos, SoundEvents.f_3013288, SoundCategory.BLOCKS, 1.0F, 1.0F));
                return super.onItemRemoved(playerEntity, itemStack);
            }
        });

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
    public boolean isValid(PlayerEntity playerEntity) {
        return m_6513207(this.f_5420677, playerEntity, Blocks.CARTOGRAPHY_TABLE);
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        ItemStack itemStack = this.f_6105688.getItem(0);
        ItemStack itemStack2 = this.f_6105688.getItem(1);
        ItemStack itemStack3 = this.f_9305212.getItem(2);
        if (itemStack3.isEmpty() || !itemStack.isEmpty() && !itemStack2.isEmpty()) {
            if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                this.m_9869203(itemStack, itemStack2, itemStack3);
            }
        } else {
            this.f_9305212.removeItemQuietly(2);
        }
    }

    private void m_9869203(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3) {
        this.f_5420677.m_1622027((world, blockPos) -> {
            Item item = itemStack2.getItem();
            SavedMapData savedMapData = FilledMapItem.loadMapData(itemStack, world);
            if (savedMapData != null) {
                ItemStack itemStack4;
                if (item == Items.PAPER && !savedMapData.f_7296612 && savedMapData.scale < 4) {
                    itemStack4 = itemStack.copy();
                    itemStack4.setSize(1);
                    itemStack4.getOrCreateNbt().putInt("map_scale_direction", 1);
                    this.updateListeners();
                } else if (item == Items.GLASS_PANE && !savedMapData.f_7296612) {
                    itemStack4 = itemStack.copy();
                    itemStack4.setSize(1);
                    this.updateListeners();
                } else {
                    if (item != Items.EMPTY_MAP) {
                        this.f_9305212.removeItemQuietly(2);
                        this.updateListeners();
                        return;
                    }

                    itemStack4 = itemStack.copy();
                    itemStack4.setSize(2);
                    this.updateListeners();
                }

                if (!ItemStack.matches(itemStack4, itemStack3)) {
                    this.f_9305212.setItem(2, itemStack4);
                    this.updateListeners();
                }
            }
        });
    }

    @Override
    public boolean canRemoveForPickupAll(ItemStack itemStack, InventorySlot inventorySlot) {
        return false;
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            ItemStack itemStack3 = itemStack2;
            Item item = itemStack3.getItem();
            itemStack = itemStack3.copy();
            if (i == 2) {
                if (this.f_6105688.getItem(1).getItem() == Items.GLASS_PANE) {
                    itemStack3 = this.f_5420677.<ItemStack>m_0386374((world, blockPos) -> {
                        ItemStack itemStack2x = FilledMapItem.m_9141412(world, this.f_6105688.getItem(0));
                        if (itemStack2x != null) {
                            itemStack2x.setSize(1);
                            return itemStack2x;
                        } else {
                            return itemStack2;
                        }
                    }).orElse(itemStack3);
                }

                item.onResult(itemStack3, playerEntity.world, playerEntity);
                if (!this.moveItem(itemStack3, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack3, itemStack);
            } else if (i != 1 && i != 0) {
                if (item == Items.FILLED_MAP) {
                    if (!this.moveItem(itemStack3, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (item != Items.PAPER && item != Items.EMPTY_MAP && item != Items.GLASS_PANE) {
                    if (i >= 3 && i < 30) {
                        if (!this.moveItem(itemStack3, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (i >= 30 && i < 39 && !this.moveItem(itemStack3, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItem(itemStack3, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItem(itemStack3, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack3.isEmpty()) {
                inventorySlot.setItem(ItemStack.EMPTY);
            }

            inventorySlot.markDirty();
            if (itemStack3.getSize() == itemStack.getSize()) {
                return ItemStack.EMPTY;
            }

            this.f_3481345 = true;
            inventorySlot.onItemRemoved(playerEntity, itemStack3);
            this.f_3481345 = false;
            this.updateListeners();
        }

        return itemStack;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.f_9305212.removeItemQuietly(2);
        this.f_5420677.m_1622027((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.f_6105688));
    }
}

