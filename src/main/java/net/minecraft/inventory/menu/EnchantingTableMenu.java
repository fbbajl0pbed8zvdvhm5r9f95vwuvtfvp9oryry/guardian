package net.minecraft.inventory.menu;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_43668050;
import net.minecraft.unmapped.C_69568211;
import net.minecraft.unmapped.C_92821142;
import net.minecraft.util.registry.Registry;

public class EnchantingTableMenu extends InventoryMenu {
    private final Inventory inventory = new SimpleInventory(2) {
        @Override
        public void markDirty() {
            super.markDirty();
            EnchantingTableMenu.this.onContentsChanged(this);
        }
    };
    private final C_69568211 pos;
    private final Random random = new Random();
    private final C_92821142 world = C_92821142.m_42940294();
    public final int[] enchantingCosts = new int[3];
    public final int[] enchantmentClues = new int[]{-1, -1, -1};
    public final int[] levelClues = new int[]{-1, -1, -1};

    public EnchantingTableMenu(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_69568211.f_60482895);
    }

    public EnchantingTableMenu(int i, PlayerInventory playerInventory, C_69568211 c_69568211) {
        super(i);
        this.pos = c_69568211;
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
                return itemStack.getItem() == Items.LAPIS_LAZULI;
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

        this.m_87151453(C_92821142.m_20466237(this.enchantingCosts, 0));
        this.m_87151453(C_92821142.m_20466237(this.enchantingCosts, 1));
        this.m_87151453(C_92821142.m_20466237(this.enchantingCosts, 2));
        this.m_87151453(this.world).m_59284026(playerInventory.player.getEnchantingSeed());
        this.m_87151453(C_92821142.m_20466237(this.enchantmentClues, 0));
        this.m_87151453(C_92821142.m_20466237(this.enchantmentClues, 1));
        this.m_87151453(C_92821142.m_20466237(this.enchantmentClues, 2));
        this.m_87151453(C_92821142.m_20466237(this.levelClues, 0));
        this.m_87151453(C_92821142.m_20466237(this.levelClues, 1));
        this.m_87151453(C_92821142.m_20466237(this.levelClues, 2));
    }

    @Override
    public C_43668050<EnchantingTableMenu> m_20734866() {
        return C_43668050.f_80858450;
    }

    @Override
    public void onContentsChanged(Inventory inventory) {
        if (inventory == this.inventory) {
            ItemStack itemStack = inventory.getItem(0);
            if (!itemStack.isEmpty() && itemStack.isEnchantable()) {
                this.pos.m_37657725((world, blockPos) -> {
                    int ix = 0;

                    for (int j = -1; j <= 1; j++) {
                        for (int k = -1; k <= 1; k++) {
                            if ((j != 0 || k != 0) && world.isAir(blockPos.add(k, 0, j)) && world.isAir(blockPos.add(k, 1, j))) {
                                if (world.getBlockState(blockPos.add(k * 2, 0, j * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    ix++;
                                }

                                if (world.getBlockState(blockPos.add(k * 2, 1, j * 2)).getBlock() == Blocks.BOOKSHELF) {
                                    ix++;
                                }

                                if (k != 0 && j != 0) {
                                    if (world.getBlockState(blockPos.add(k * 2, 0, j)).getBlock() == Blocks.BOOKSHELF) {
                                        ix++;
                                    }

                                    if (world.getBlockState(blockPos.add(k * 2, 1, j)).getBlock() == Blocks.BOOKSHELF) {
                                        ix++;
                                    }

                                    if (world.getBlockState(blockPos.add(k, 0, j * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        ix++;
                                    }

                                    if (world.getBlockState(blockPos.add(k, 1, j * 2)).getBlock() == Blocks.BOOKSHELF) {
                                        ix++;
                                    }
                                }
                            }
                        }
                    }

                    this.random.setSeed(this.world.m_76634887());

                    for (int l = 0; l < 3; l++) {
                        this.enchantingCosts[l] = EnchantmentHelper.getRequiredXpLevel(this.random, l, ix, itemStack);
                        this.enchantmentClues[l] = -1;
                        this.levelClues[l] = -1;
                        if (this.enchantingCosts[l] < l + 1) {
                            this.enchantingCosts[l] = 0;
                        }
                    }

                    for (int m = 0; m < 3; m++) {
                        if (this.enchantingCosts[m] > 0) {
                            List<EnchantmentEntry> list = this.getEnchantments(itemStack, m, this.enchantingCosts[m]);
                            if (list != null && !list.isEmpty()) {
                                EnchantmentEntry enchantmentEntry = list.get(this.random.nextInt(list.size()));
                                this.enchantmentClues[m] = Registry.ENCHANTMENT.getId(enchantmentEntry.enchantment);
                                this.levelClues[m] = enchantmentEntry.level;
                            }
                        }
                    }

                    this.updateListeners();
                });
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

        if (this.enchantingCosts[i] <= 0
            || itemStack.isEmpty()
            || (playerEntity.xpLevel < j || playerEntity.xpLevel < this.enchantingCosts[i]) && !playerEntity.abilities.creativeMode) {
            return false;
        }

        this.pos.m_37657725((world, blockPos) -> {
            ItemStack itemStack3 = itemStack;
            List<EnchantmentEntry> list = this.getEnchantments(itemStack3, i, this.enchantingCosts[i]);
            if (!list.isEmpty()) {
                playerEntity.applyEnchantmentCosts(itemStack3, j);
                boolean bl = itemStack3.getItem() == Items.BOOK;
                if (bl) {
                    itemStack3 = new ItemStack(Items.ENCHANTED_BOOK);
                    this.inventory.setItem(0, itemStack3);
                }

                for (int k = 0; k < list.size(); k++) {
                    EnchantmentEntry enchantmentEntry = list.get(k);
                    if (bl) {
                        EnchantedBookItem.addEnchantment(itemStack3, enchantmentEntry);
                    } else {
                        itemStack3.addEnchantment(enchantmentEntry.enchantment, enchantmentEntry.level);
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
                    CriterionTriggers.ENCHANTED_ITEM.run((ServerPlayerEntity)playerEntity, itemStack3, j);
                }

                this.inventory.markDirty();
                this.world.m_59284026(playerEntity.getEnchantingSeed());
                this.onContentsChanged(this.inventory);
                world.playSound(null, blockPos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F, world.random.nextFloat() * 0.1F + 0.9F);
            }
        });
        return true;
    }

    private List<EnchantmentEntry> getEnchantments(ItemStack itemStack, int i, int j) {
        this.random.setSeed(this.world.m_76634887() + i);
        List<EnchantmentEntry> list = EnchantmentHelper.getEnchantmentEntries(this.random, itemStack, j, false);
        if (itemStack.getItem() == Items.BOOK && list.size() > 1) {
            list.remove(this.random.nextInt(list.size()));
        }

        return list;
    }

    @Environment(EnvType.CLIENT)
    public int getLapisCount() {
        ItemStack itemStack = this.inventory.getItem(1);
        return itemStack.isEmpty() ? 0 : itemStack.getSize();
    }

    @Environment(EnvType.CLIENT)
    public int m_22552635() {
        return this.world.m_76634887();
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.pos.m_37657725((world, blockPos) -> this.dropAll(playerEntity, playerEntity.world, this.inventory));
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.pos
            .m_16477879(
                (world, blockPos) -> world.getBlockState(blockPos).getBlock() != Blocks.ENCHANTING_TABLE
                    ? false
                    : playerEntity.squaredDistanceTo(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5) <= 64.0,
                true
            );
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
            } else if (itemStack2.getItem() == Items.LAPIS_LAZULI) {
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
                    this.slots.get(0).setItem(new ItemStack(itemStack2.getItem()));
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

