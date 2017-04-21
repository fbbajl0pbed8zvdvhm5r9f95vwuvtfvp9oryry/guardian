package net.minecraft.inventory.menu;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EnchantingTableMenu extends InventoryMenu {
    public Inventory inventory = new SimpleInventory("Enchant", true, 2) {
        @Override
        public int getMaxStackSize() {
            return 64;
        }

        @Override
        public void markDirty() {
            super.markDirty();
            EnchantingTableMenu.this.onContentsChanged(this);
        }
    };
    private final World world;
    private final BlockPos pos;
    private final Random random = new Random();
    public int seed;
    public int[] enchantingCosts = new int[3];
    public int[] enchantmentClues = new int[]{-1, -1, -1};
    public int[] levelClues = new int[]{-1, -1, -1};

    @Environment(EnvType.CLIENT)
    public EnchantingTableMenu(PlayerInventory playerInventory, World world) {
        this(playerInventory, world, BlockPos.ORIGIN);
    }

    public EnchantingTableMenu(PlayerInventory playerInventory, World world, BlockPos blockPos) {
        this.world = world;
        this.pos = blockPos;
        this.seed = playerInventory.player.getEnchantingSeed();
        this.addSlot(new InventorySlot(this.inventory, 0, 15, 47) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return true;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        this.addSlot(new InventorySlot(this.inventory, 1, 35, 47) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.getItem() == Items.DYE && DyeColor.byMetadata(itemStack.getMetadata()) == DyeColor.BLUE;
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

    protected void updateListener(InventoryMenuListener inventoryMenuListener) {
        inventoryMenuListener.onDataChanged(this, 0, this.enchantingCosts[0]);
        inventoryMenuListener.onDataChanged(this, 1, this.enchantingCosts[1]);
        inventoryMenuListener.onDataChanged(this, 2, this.enchantingCosts[2]);
        inventoryMenuListener.onDataChanged(this, 3, this.seed & -16);
        inventoryMenuListener.onDataChanged(this, 4, this.enchantmentClues[0]);
        inventoryMenuListener.onDataChanged(this, 5, this.enchantmentClues[1]);
        inventoryMenuListener.onDataChanged(this, 6, this.enchantmentClues[2]);
        inventoryMenuListener.onDataChanged(this, 7, this.levelClues[0]);
        inventoryMenuListener.onDataChanged(this, 8, this.levelClues[1]);
        inventoryMenuListener.onDataChanged(this, 9, this.levelClues[2]);
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
        this.updateListener(inventoryMenuListener);
    }

    @Override
    public void updateListeners() {
        super.updateListeners();

        for (int i = 0; i < this.listeners.size(); i++) {
            InventoryMenuListener inventoryMenuListener = this.listeners.get(i);
            this.updateListener(inventoryMenuListener);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
        if (i >= 0 && i <= 2) {
            this.enchantingCosts[i] = j;
        } else if (i == 3) {
            this.seed = j;
        } else if (i >= 4 && i <= 6) {
            this.enchantmentClues[i - 4] = j;
        } else if (i >= 7 && i <= 9) {
            this.levelClues[i - 7] = j;
        } else {
            super.setData(i, j);
        }
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        if (inventory == this.inventory) {
            ItemStack itemStack = inventory.getItem(0);
            if (!itemStack.isEmpty() && itemStack.isEnchantable()) {
                if (!this.world.isClient) {
                    int j = 0;

                    for (int k = -1; k <= 1; k++) {
                        for (int l = -1; l <= 1; l++) {
                            if ((k != 0 || l != 0) && this.world.isAir(this.pos.add(l, 0, k)) && this.world.isAir(this.pos.add(l, 1, k))) {
                                if (this.world.getBlockState(this.pos.add(l * 2, 0, k * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    j++;
                                }

                                if (this.world.getBlockState(this.pos.add(l * 2, 1, k * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    j++;
                                }

                                if (l != 0 && k != 0) {
                                    if (this.world.getBlockState(this.pos.add(l * 2, 0, k)).getBlock() == Blocks.BOOKSHELF) {
                                        j++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(l * 2, 1, k)).getBlock() == Blocks.BOOKSHELF) {
                                        j++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(l, 0, k * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        j++;
                                    }

                                    if (this.world.getBlockState(this.pos.add(l, 1, k * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        j++;
                                    }
                                }
                            }
                        }
                    }

                    this.random.setSeed(this.seed);

                    for (int m = 0; m < 3; m++) {
                        this.enchantingCosts[m] = EnchantmentHelper.getRequiredXpLevel(this.random, m, j, itemStack);
                        this.enchantmentClues[m] = -1;
                        this.levelClues[m] = -1;
                        if (this.enchantingCosts[m] < m + 1) {
                            this.enchantingCosts[m] = 0;
                        }
                    }

                    for (int n = 0; n < 3; n++) {
                        if (this.enchantingCosts[n] > 0) {
                            List<EnchantmentEntry> list = this.getEnchantments(itemStack, n, this.enchantingCosts[n]);
                            if (list != null && !list.isEmpty()) {
                                EnchantmentEntry enchantmentEntry = list.get(this.random.nextInt(list.size()));
                                this.enchantmentClues[n] = Enchantment.getId(enchantmentEntry.enchantment);
                                this.levelClues[n] = enchantmentEntry.level;
                            }
                        }
                    }

                    this.updateListeners();
                }
            } else {
                for (int i = 0; i < 3; i++) {
                    this.enchantingCosts[i] = 0;
                    this.enchantmentClues[i] = -1;
                    this.levelClues[i] = -1;
                }
            }
        }
    }

    @Override
    public boolean onButtonClick(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = this.inventory.getItem(0);
        ItemStack itemStack2 = this.inventory.getItem(1);
        int j = i + 1;
        if ((itemStack2.isEmpty() || itemStack2.getSize() < j) && !playerEntity.abilities.creativeMode) {
            return false;
        }

        if (this.enchantingCosts[i] > 0
            && !itemStack.isEmpty()
            && (playerEntity.xpLevel >= j && playerEntity.xpLevel >= this.enchantingCosts[i] || playerEntity.abilities.creativeMode)) {
            if (!this.world.isClient) {
                List<EnchantmentEntry> list = this.getEnchantments(itemStack, i, this.enchantingCosts[i]);
                if (!list.isEmpty()) {
                    playerEntity.applyEnchantmentCosts(itemStack, j);
                    boolean bl = itemStack.getItem() == Items.BOOK;
                    if (bl) {
                        itemStack = new ItemStack(Items.ENCHANTED_BOOK);
                        this.inventory.setItem(0, itemStack);
                    }

                    for (int k = 0; k < list.size(); k++) {
                        EnchantmentEntry enchantmentEntry = list.get(k);
                        if (bl) {
                            Items.ENCHANTED_BOOK.addEnchantment(itemStack, enchantmentEntry);
                        } else {
                            itemStack.addEnchantment(enchantmentEntry.enchantment, enchantmentEntry.level);
                        }
                    }

                    if (!playerEntity.abilities.creativeMode) {
                        itemStack2.decrease(j);
                        if (itemStack2.isEmpty()) {
                            this.inventory.setItem(1, ItemStack.EMPTY);
                        }
                    }

                    playerEntity.incrementStat(Stats.ITEMS_ENCHANTED);
                    if (playerEntity instanceof ServerPlayerEntity) {
                        CriterionTriggers.ENCHANTED_ITEM.run((ServerPlayerEntity)playerEntity, itemStack, j);
                    }

                    this.inventory.markDirty();
                    this.seed = playerEntity.getEnchantingSeed();
                    this.onContentsChanged(this.inventory);
                    this.world
                        .playSound(
                            null, this.pos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F
                        );
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private List<EnchantmentEntry> getEnchantments(ItemStack itemStack, int i, int j) {
        this.random.setSeed(this.seed + i);
        List<EnchantmentEntry> list = EnchantmentHelper.getEnchantmentEntries(this.random, itemStack, j, false);
        if (itemStack.getItem() == Items.BOOK && list.size() > 1) {
            list.remove(this.random.nextInt(list.size()));
        }

        return list;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.world.isClient) {
            for (int i = 0; i < this.inventory.getSize(); i++) {
                playerEntity.inventory.offerItem(this.world, this.inventory.removeItemQuietly(i));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public int getLapisCount() {
        ItemStack itemStack = this.inventory.getItem(1);
        return itemStack.isEmpty() ? 0 : itemStack.getSize();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockState(this.pos).getBlock() != Blocks.ENCHANTING_TABLE
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            if (i == 0) {
                if (!this.moveItem(itemStack2, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (i == 1) {
                if (!this.moveItem(itemStack2, 2, 38, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (itemStack2.getItem() == Items.DYE && DyeColor.byMetadata(itemStack2.getMetadata()) == DyeColor.BLUE) {
                if (!this.moveItem(itemStack2, 1, 2, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (this.slots.get(0).hasItem() || !this.slots.get(0).isItemAllowed(itemStack2)) {
                    return ItemStack.EMPTY;
                }

                if (itemStack2.hasNbt() && itemStack2.getSize() == 1) {
                    this.slots.get(0).setItem(itemStack2.copy());
                    itemStack2.setSize(0);
                } else if (!itemStack2.isEmpty()) {
                    this.slots.get(0).setItem(new ItemStack(itemStack2.getItem(), 1, itemStack2.getMetadata()));
                    itemStack2.decrease(1);
                }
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
}

