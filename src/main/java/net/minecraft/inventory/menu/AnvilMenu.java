package net.minecraft.inventory.menu;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.NameTagItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilMenu extends InventoryMenu {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Inventory resultInventory = new ResultInventory();
    private final Inventory repairInventory = new SimpleInventory("Repair", true, 2) {
        @Override
        public void markDirty() {
            super.markDirty();
            AnvilMenu.this.onContentsChanged(this);
        }
    };
    private final World world;
    private final BlockPos pos;
    public int repairCost;
    private int minRepairItemCount;
    private String itemName;
    private final PlayerEntity player;

    @Environment(EnvType.CLIENT)
    public AnvilMenu(PlayerInventory playerInventory, World world, PlayerEntity playerEntity) {
        this(playerInventory, world, BlockPos.ORIGIN, playerEntity);
    }

    public AnvilMenu(PlayerInventory playerInventory, final World world, final BlockPos blockPos, PlayerEntity playerEntity) {
        this.pos = blockPos;
        this.world = world;
        this.player = playerEntity;
        this.addSlot(new InventorySlot(this.repairInventory, 0, 27, 47));
        this.addSlot(new InventorySlot(this.repairInventory, 1, 76, 47));
        this.addSlot(
            new InventorySlot(this.resultInventory, 2, 134, 47) {
                @Override
                public boolean isItemAllowed(ItemStack itemStack) {
                    return false;
                }

                @Override
                public boolean canPickUp(PlayerEntity playerEntity) {
                    return (playerEntity.abilities.creativeMode || playerEntity.xpLevel >= AnvilMenu.this.repairCost)
                        && AnvilMenu.this.repairCost > 0
                        && this.hasItem();
                }

                @Override
                public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                    if (!playerEntity.abilities.creativeMode) {
                        playerEntity.addXp(-AnvilMenu.this.repairCost);
                    }

                    ItemStack itemStack2 = AnvilMenu.this.repairInventory.getItem(0);
                    if (itemStack2.getSize() != 1 && !playerEntity.abilities.creativeMode && !(itemStack2.getItem() instanceof NameTagItem)) {
                        itemStack2.setSize(itemStack2.getSize() - 1);
                    } else {
                        AnvilMenu.this.repairInventory.setItem(0, ItemStack.EMPTY);
                    }

                    if (AnvilMenu.this.minRepairItemCount > 0) {
                        ItemStack itemStack3 = AnvilMenu.this.repairInventory.getItem(1);
                        if (!itemStack3.isEmpty() && itemStack3.getSize() > AnvilMenu.this.minRepairItemCount) {
                            itemStack3.decrease(AnvilMenu.this.minRepairItemCount);
                            AnvilMenu.this.repairInventory.setItem(1, itemStack3);
                        } else {
                            AnvilMenu.this.repairInventory.setItem(1, ItemStack.EMPTY);
                        }
                    } else {
                        AnvilMenu.this.repairInventory.setItem(1, ItemStack.EMPTY);
                    }

                    AnvilMenu.this.repairCost = 0;
                    BlockState blockState = world.getBlockState(blockPos);
                    if (!playerEntity.abilities.creativeMode
                        && !world.isClient
                        && blockState.getBlock() == Blocks.ANVIL
                        && playerEntity.getRandom().nextFloat() < 0.12F) {
                        int i = blockState.get(AnvilBlock.DAMAGE);
                        if (++i > 2) {
                            world.removeBlock(blockPos);
                            world.doEvent(1029, blockPos, 0);
                        } else {
                            world.setBlockState(blockPos, blockState.set(AnvilBlock.DAMAGE, i), 2);
                            world.doEvent(1030, blockPos, 0);
                        }
                    } else if (!world.isClient) {
                        world.doEvent(1030, blockPos, 0);
                    }

                    return itemStack;
                }
            }
        );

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
    public void onContentsChanged(Inventory inventory) {
        super.onContentsChanged(inventory);
        if (inventory == this.repairInventory) {
            this.updateResult();
        }
    }

    public void updateResult() {
        ItemStack itemStack = this.repairInventory.getItem(0);
        this.repairCost = 1;
        int i = 0;
        int j = 0;
        int k = 0;
        if (itemStack.isEmpty()) {
            this.resultInventory.setItem(0, ItemStack.EMPTY);
            this.repairCost = 0;
        } else {
            ItemStack itemStack2 = itemStack.copy();
            if (itemStack2.getSize() > 1 && !this.player.abilities.creativeMode && !(itemStack2.getItem() instanceof NameTagItem)) {
                itemStack2.setSize(1);
            }

            ItemStack itemStack3 = this.repairInventory.getItem(1);
            Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack2);
            j += itemStack.getRepairCost() + (itemStack3.isEmpty() ? 0 : itemStack3.getRepairCost());
            this.minRepairItemCount = 0;
            if (!itemStack3.isEmpty()) {
                boolean bl = itemStack3.getItem() == Items.ENCHANTED_BOOK && !Items.ENCHANTED_BOOK.getStoredEnchantments(itemStack3).isEmpty();
                if (itemStack2.isDamageable() && itemStack2.getItem().isRepairable(itemStack, itemStack3)) {
                    int l = Math.min(itemStack2.getDamage(), itemStack2.getMaxDamage() / 4);
                    if (l <= 0) {
                        this.resultInventory.setItem(0, ItemStack.EMPTY);
                        this.repairCost = 0;
                        return;
                    }

                    int m;
                    for (m = 0; l > 0 && m < itemStack3.getSize(); m++) {
                        int n = itemStack2.getDamage() - l;
                        itemStack2.setDamage(n);
                        i++;
                        l = Math.min(itemStack2.getDamage(), itemStack2.getMaxDamage() / 4);
                    }

                    this.minRepairItemCount = m;
                } else {
                    if (!bl && (itemStack2.getItem() != itemStack3.getItem() || !itemStack2.isDamageable())) {
                        this.resultInventory.setItem(0, ItemStack.EMPTY);
                        this.repairCost = 0;
                        return;
                    }

                    if (itemStack2.isDamageable() && !bl) {
                        int o = itemStack.getMaxDamage() - itemStack.getDamage();
                        int p = itemStack3.getMaxDamage() - itemStack3.getDamage();
                        int q = p + itemStack2.getMaxDamage() * 12 / 100;
                        int r = o + q;
                        int s = itemStack2.getMaxDamage() - r;
                        if (s < 0) {
                            s = 0;
                        }

                        if (s < itemStack2.getMetadata()) {
                            itemStack2.setDamage(s);
                            i += 2;
                        }
                    }

                    Map<Enchantment, Integer> map2 = EnchantmentHelper.getEnchantments(itemStack3);
                    boolean bl2 = false;
                    boolean bl3 = false;

                    for (Enchantment enchantment : map2.keySet()) {
                        if (enchantment != null) {
                            int t = map.containsKey(enchantment) ? map.get(enchantment) : 0;
                            int u = map2.get(enchantment);
                            u = t == u ? u + 1 : Math.max(u, t);
                            boolean bl4 = enchantment.canEnchant(itemStack);
                            if (this.player.abilities.creativeMode || itemStack.getItem() == Items.ENCHANTED_BOOK) {
                                bl4 = true;
                            }

                            for (Enchantment enchantment2 : map.keySet()) {
                                if (enchantment2 != enchantment && !enchantment.isCompatibleWith(enchantment2)) {
                                    bl4 = false;
                                    i++;
                                }
                            }

                            if (!bl4) {
                                bl3 = true;
                            } else {
                                bl2 = true;
                                if (u > enchantment.getMaxLevel()) {
                                    u = enchantment.getMaxLevel();
                                }

                                map.put(enchantment, u);
                                int v = 0;
                                switch (enchantment.getRarity()) {
                                    case COMMON:
                                        v = 1;
                                        break;
                                    case UNCOMMON:
                                        v = 2;
                                        break;
                                    case RARE:
                                        v = 4;
                                        break;
                                    case VERY_RARE:
                                        v = 8;
                                }

                                if (bl) {
                                    v = Math.max(1, v / 2);
                                }

                                i += v * u;
                            }
                        }
                    }

                    if (bl3 && !bl2) {
                        this.resultInventory.setItem(0, ItemStack.EMPTY);
                        this.repairCost = 0;
                        return;
                    }
                }
            }

            if (StringUtils.isBlank(this.itemName)) {
                if (itemStack.hasCustomHoverName()) {
                    k = 1;
                    i += k;
                    itemStack2.resetHoverName();
                }
            } else if (!this.itemName.equals(itemStack.getHoverName())) {
                k = 1;
                i += k;
                itemStack2.setHoverName(this.itemName);
            }

            this.repairCost = j + i;
            if (i <= 0) {
                itemStack2 = ItemStack.EMPTY;
            }

            if (k == i && k > 0 && this.repairCost >= 40) {
                this.repairCost = 39;
            }

            if (this.repairCost >= 40 && !this.player.abilities.creativeMode) {
                itemStack2 = ItemStack.EMPTY;
            }

            if (!itemStack2.isEmpty()) {
                int w = itemStack2.getRepairCost();
                if (!itemStack3.isEmpty() && w < itemStack3.getRepairCost()) {
                    w = itemStack3.getRepairCost();
                }

                if (k != i || k == 0) {
                    w = w * 2 + 1;
                }

                itemStack2.setRepairCost(w);
                EnchantmentHelper.setEnchantments(map, itemStack2);
            }

            this.resultInventory.setItem(0, itemStack2);
            this.updateListeners();
        }
    }

    @Override
    public void addListener(InventoryMenuListener inventoryMenuListener) {
        super.addListener(inventoryMenuListener);
        inventoryMenuListener.onDataChanged(this, 0, this.repairCost);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void setData(int i, int j) {
        if (i == 0) {
            this.repairCost = j;
        }
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        if (!this.world.isClient) {
            for (int i = 0; i < this.repairInventory.getSize(); i++) {
                ItemStack itemStack = this.repairInventory.removeItemQuietly(i);
                if (!itemStack.isEmpty()) {
                    playerEntity.dropItem(itemStack, false);
                }
            }
        }
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockState(this.pos).getBlock() != Blocks.ANVIL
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
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (i >= 3 && i < 39 && !this.moveItem(itemStack2, 0, 2, false)) {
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

    public void setItemName(String string) {
        this.itemName = string;
        if (this.getSlot(2).hasItem()) {
            ItemStack itemStack = this.getSlot(2).getItem();
            if (StringUtils.isBlank(string)) {
                itemStack.resetHoverName();
            } else {
                itemStack.setHoverName(this.itemName);
            }
        }

        this.updateResult();
    }
}

