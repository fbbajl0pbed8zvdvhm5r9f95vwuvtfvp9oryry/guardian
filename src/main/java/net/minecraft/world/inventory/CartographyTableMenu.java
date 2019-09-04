package net.minecraft.world.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class CartographyTableMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private boolean quickMoved;
    private long lastSoundTime;
    public final Container container;
    private final ResultContainer resultContainer;

    public CartographyTableMenu(int i, Inventory inventory) {
        this(i, inventory, ContainerLevelAccess.NULL);
    }

    public CartographyTableMenu(int i, Inventory inventory, final ContainerLevelAccess containerLevelAccess) {
        super(MenuType.CARTOGRAPHY_TABLE, i);
        this.container = new SimpleContainer(2) {
            public void setChanged() {
                CartographyTableMenu.this.slotsChanged(this);
                super.setChanged();
            }
        };
        this.resultContainer = new ResultContainer() {
            public void setChanged() {
                CartographyTableMenu.this.slotsChanged(this);
                super.setChanged();
            }
        };
        this.access = containerLevelAccess;
        this.addSlot(new Slot(this.container, 0, 15, 15) {
            public boolean mayPlace(ItemStack itemStack) {
                return itemStack.getItem() == Items.FILLED_MAP;
            }
        });
        this.addSlot(new Slot(this.container, 1, 15, 52) {
            public boolean mayPlace(ItemStack itemStack) {
                Item item = itemStack.getItem();
                return item == Items.PAPER || item == Items.MAP || item == Items.GLASS_PANE;
            }
        });
        this.addSlot(new Slot(this.resultContainer, 2, 145, 39) {
            public boolean mayPlace(ItemStack itemStack) {
                return false;
            }

            public ItemStack remove(int i) {
                ItemStack itemStack = super.remove(i);
                ItemStack itemStack2 = (ItemStack)containerLevelAccess.evaluate((level, blockPos) -> {
                    if (!CartographyTableMenu.this.quickMoved && CartographyTableMenu.this.container.getItem(1).getItem() == Items.GLASS_PANE) {
                        ItemStack itemStack2 = MapItem.lockMap(level, CartographyTableMenu.this.container.getItem(0));
                        if (itemStack2 != null) {
                            itemStack2.setCount(1);
                            return itemStack2;
                        }
                    }

                    return itemStack;
                }).orElse(itemStack);
                CartographyTableMenu.this.container.removeItem(0, 1);
                CartographyTableMenu.this.container.removeItem(1, 1);
                return itemStack2;
            }

            protected void onQuickCraft(ItemStack itemStack, int i) {
                this.remove(i);
                super.onQuickCraft(itemStack, i);
            }

            public ItemStack onTake(Player player, ItemStack itemStack) {
                itemStack.getItem().onCraftedBy(itemStack, player.level, player);
                containerLevelAccess.execute((level, blockPos) -> {
                    long l = level.getGameTime();
                    if (CartographyTableMenu.this.lastSoundTime != l) {
                        level.playSound((Player)null, (BlockPos)blockPos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        CartographyTableMenu.this.lastSoundTime = l;
                    }

                });
                return super.onTake(player, itemStack);
            }
        });

        int l;
        for(l = 0; l < 3; ++l) {
            for(int k = 0; k < 9; ++k) {
                this.addSlot(new Slot(inventory, k + l * 9 + 9, 8 + k * 18, 84 + l * 18));
            }
        }

        for(l = 0; l < 9; ++l) {
            this.addSlot(new Slot(inventory, l, 8 + l * 18, 142));
        }

    }

    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.CARTOGRAPHY_TABLE);
    }

    public void slotsChanged(Container container) {
        ItemStack itemStack = this.container.getItem(0);
        ItemStack itemStack2 = this.container.getItem(1);
        ItemStack itemStack3 = this.resultContainer.getItem(2);
        if (itemStack3.isEmpty() || !itemStack.isEmpty() && !itemStack2.isEmpty()) {
            if (!itemStack.isEmpty() && !itemStack2.isEmpty()) {
                this.setupResultSlot(itemStack, itemStack2, itemStack3);
            }
        } else {
            this.resultContainer.removeItemNoUpdate(2);
        }

    }

    private void setupResultSlot(ItemStack itemStack, ItemStack itemStack2, ItemStack itemStack3) {
        this.access.execute((level, blockPos) -> {
            Item item = itemStack2.getItem();
            MapItemSavedData mapItemSavedData = MapItem.getSavedData(itemStack, level);
            if (mapItemSavedData != null) {
                ItemStack itemStack6;
                if (item == Items.PAPER && !mapItemSavedData.locked && mapItemSavedData.scale < 4) {
                    itemStack6 = itemStack.copy();
                    itemStack6.setCount(1);
                    itemStack6.getOrCreateTag().putInt("map_scale_direction", 1);
                    this.broadcastChanges();
                } else if (item == Items.GLASS_PANE && !mapItemSavedData.locked) {
                    itemStack6 = itemStack.copy();
                    itemStack6.setCount(1);
                    this.broadcastChanges();
                } else {
                    if (item != Items.MAP) {
                        this.resultContainer.removeItemNoUpdate(2);
                        this.broadcastChanges();
                        return;
                    }

                    itemStack6 = itemStack.copy();
                    itemStack6.setCount(2);
                    this.broadcastChanges();
                }

                if (!ItemStack.matches(itemStack6, itemStack3)) {
                    this.resultContainer.setItem(2, itemStack6);
                    this.broadcastChanges();
                }

            }
        });
    }

    public boolean canTakeItemForPickAll(ItemStack itemStack, Slot slot) {
        return slot.container != this.resultContainer && super.canTakeItemForPickAll(itemStack, slot);
    }

    public ItemStack quickMoveStack(Player player, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(i);
        if (slot != null && slot.hasItem()) {
            ItemStack itemStack2 = slot.getItem();
            ItemStack itemStack3 = itemStack2;
            Item item = itemStack2.getItem();
            itemStack = itemStack2.copy();
            if (i == 2) {
                if (this.container.getItem(1).getItem() == Items.GLASS_PANE) {
                    itemStack3 = (ItemStack)this.access.evaluate((level, blockPos) -> {
                        ItemStack itemStack2x = MapItem.lockMap(level, this.container.getItem(0));
                        if (itemStack2x != null) {
                            itemStack2x.setCount(1);
                            return itemStack2x;
                        } else {
                            return itemStack2;
                        }
                    }).orElse(itemStack2);
                }

                item.onCraftedBy(itemStack3, player.level, player);
                if (!this.moveItemStackTo(itemStack3, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemStack3, itemStack);
            } else if (i != 1 && i != 0) {
                if (item == Items.FILLED_MAP) {
                    if (!this.moveItemStackTo(itemStack2, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (item != Items.PAPER && item != Items.MAP && item != Items.GLASS_PANE) {
                    if (i >= 3 && i < 30) {
                        if (!this.moveItemStackTo(itemStack2, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (i >= 30 && i < 39 && !this.moveItemStackTo(itemStack2, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(itemStack2, 1, 2, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack2, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack3.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            }

            slot.setChanged();
            if (itemStack3.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            this.quickMoved = true;
            slot.onTake(player, itemStack3);
            this.quickMoved = false;
            this.broadcastChanges();
        }

        return itemStack;
    }

    public void removed(Player player) {
        super.removed(player);
        this.resultContainer.removeItemNoUpdate(2);
        this.access.execute((level, blockPos) -> {
            this.clearContainer(player, player.level, this.container);
        });
    }
}

