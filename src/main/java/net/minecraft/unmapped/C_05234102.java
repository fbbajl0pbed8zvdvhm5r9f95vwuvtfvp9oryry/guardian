package net.minecraft.unmapped;

import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ResultInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class C_05234102 extends InventoryMenu {
    private final Inventory f_06905944 = new ResultInventory();
    private final Inventory f_54462477 = new SimpleInventory(2) {
        @Override
        public void markDirty() {
            super.markDirty();
            C_05234102.this.onContentsChanged(this);
        }
    };
    private final C_69568211 f_88852236;

    public C_05234102(int i, PlayerInventory playerInventory) {
        this(i, playerInventory, C_69568211.f_60482895);
    }

    public C_05234102(int i, PlayerInventory playerInventory, final C_69568211 c_69568211) {
        super(C_43668050.f_06529399, i);
        this.f_88852236 = c_69568211;
        this.addSlot(new InventorySlot(this.f_54462477, 0, 49, 19) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.isDamageable() || itemStack.getItem() == Items.ENCHANTED_BOOK || itemStack.hasEnchantments();
            }
        });
        this.addSlot(new InventorySlot(this.f_54462477, 1, 49, 40) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return itemStack.isDamageable() || itemStack.getItem() == Items.ENCHANTED_BOOK || itemStack.hasEnchantments();
            }
        });
        this.addSlot(new InventorySlot(this.f_06905944, 2, 129, 34) {
            @Override
            public boolean isItemAllowed(ItemStack itemStack) {
                return false;
            }

            @Override
            public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
                c_69568211.m_37657725((world, blockPos) -> {
                    int ix = this.m_12570381(world);

                    while (ix > 0) {
                        int j = ExperienceOrbEntity.roundSize(ix);
                        ix -= j;
                        world.addEntity(new ExperienceOrbEntity(world, blockPos.getX(), blockPos.getY() + 0.5, blockPos.getZ() + 0.5, j));
                    }

                    world.m_19194712(1042, blockPos, 0);
                });
                C_05234102.this.f_54462477.setItem(0, ItemStack.EMPTY);
                C_05234102.this.f_54462477.setItem(1, ItemStack.EMPTY);
                return itemStack;
            }

            private int m_12570381(World world) {
                int ix = 0;
                ix += this.m_91683054(C_05234102.this.f_54462477.getItem(0));
                ix += this.m_91683054(C_05234102.this.f_54462477.getItem(1));
                if (ix > 0) {
                    int j = (int)Math.ceil(ix / 2.0);
                    return j + world.random.nextInt(j);
                } else {
                    return 0;
                }
            }

            private int m_91683054(ItemStack itemStack) {
                int ix = 0;
                Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack);

                for (Entry<Enchantment, Integer> entry : map.entrySet()) {
                    Enchantment enchantment = entry.getKey();
                    Integer integer = entry.getValue();
                    if (!enchantment.isCurse()) {
                        ix += enchantment.getMinXpRequirement(integer);
                    }
                }

                return ix;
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
    public void onContentsChanged(Inventory inventory) {
        super.onContentsChanged(inventory);
        if (inventory == this.f_54462477) {
            this.m_48664559();
        }
    }

    private void m_48664559() {
        ItemStack itemStack = this.f_54462477.getItem(0);
        ItemStack itemStack2 = this.f_54462477.getItem(1);
        boolean bl = !itemStack.isEmpty() || !itemStack2.isEmpty();
        boolean bl2 = !itemStack.isEmpty() && !itemStack2.isEmpty();
        if (!bl) {
            this.f_06905944.setItem(0, ItemStack.EMPTY);
        } else {
            boolean bl3 = !itemStack.isEmpty() && itemStack.getItem() != Items.ENCHANTED_BOOK && !itemStack.hasEnchantments()
                || !itemStack2.isEmpty() && itemStack2.getItem() != Items.ENCHANTED_BOOK && !itemStack2.hasEnchantments();
            if (itemStack.getSize() > 1 || itemStack2.getSize() > 1 || !bl2 && bl3) {
                this.f_06905944.setItem(0, ItemStack.EMPTY);
                this.updateListeners();
                return;
            }

            int i = 1;
            int m;
            ItemStack itemStack3;
            if (bl2) {
                if (itemStack.getItem() != itemStack2.getItem()) {
                    this.f_06905944.setItem(0, ItemStack.EMPTY);
                    this.updateListeners();
                    return;
                }

                Item item = itemStack.getItem();
                int j = item.getMaxDamage() - itemStack.getDamage();
                int k = item.getMaxDamage() - itemStack2.getDamage();
                int l = j + k + item.getMaxDamage() * 5 / 100;
                m = Math.max(item.getMaxDamage() - l, 0);
                itemStack3 = this.m_32387368(itemStack, itemStack2);
                if (!itemStack3.isDamageable()) {
                    if (!ItemStack.matches(itemStack, itemStack2)) {
                        this.f_06905944.setItem(0, ItemStack.EMPTY);
                        this.updateListeners();
                        return;
                    }

                    i = 2;
                }
            } else {
                boolean bl4 = !itemStack.isEmpty();
                m = bl4 ? itemStack.getDamage() : itemStack2.getDamage();
                itemStack3 = bl4 ? itemStack : itemStack2;
            }

            this.f_06905944.setItem(0, this.m_83330083(itemStack3, m, i));
        }

        this.updateListeners();
    }

    private ItemStack m_32387368(ItemStack itemStack, ItemStack itemStack2) {
        ItemStack itemStack3 = itemStack.copy();
        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack2);

        for (Entry<Enchantment, Integer> entry : map.entrySet()) {
            Enchantment enchantment = entry.getKey();
            if (!enchantment.isCurse() || EnchantmentHelper.getLevel(enchantment, itemStack3) == 0) {
                itemStack3.addEnchantment(enchantment, entry.getValue());
            }
        }

        return itemStack3;
    }

    private ItemStack m_83330083(ItemStack itemStack, int i, int j) {
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.removeNbt("Enchantments");
        itemStack2.removeNbt("StoredEnchantments");
        if (i > 0) {
            itemStack2.setDamage(i);
        } else {
            itemStack2.removeNbt("Damage");
        }

        itemStack2.setSize(j);
        Map<Enchantment, Integer> map = EnchantmentHelper.getEnchantments(itemStack)
            .entrySet()
            .stream()
            .filter(entry -> entry.getKey().isCurse())
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
        EnchantmentHelper.setEnchantments(map, itemStack2);
        itemStack2.setRepairCost(0);
        if (itemStack2.getItem() == Items.ENCHANTED_BOOK && map.size() == 0) {
            itemStack2 = new ItemStack(Items.BOOK);
            if (itemStack.hasCustomHoverName()) {
                itemStack2.setHoverName(itemStack.getHoverName());
            }
        }

        for (int k = 0; k < map.size(); k++) {
            itemStack2.setRepairCost(AnvilMenu.m_65188531(itemStack2.getRepairCost()));
        }

        return itemStack2;
    }

    @Override
    public void close(PlayerEntity playerEntity) {
        super.close(playerEntity);
        this.f_88852236.m_37657725((world, blockPos) -> this.dropAll(playerEntity, world, this.f_54462477));
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return m_14973128(this.f_88852236, playerEntity, Blocks.GRINDSTONE);
    }

    @Override
    public ItemStack quickMoveItem(PlayerEntity playerEntity, int i) {
        ItemStack itemStack = ItemStack.EMPTY;
        InventorySlot inventorySlot = this.slots.get(i);
        if (inventorySlot != null && inventorySlot.hasItem()) {
            ItemStack itemStack2 = inventorySlot.getItem();
            itemStack = itemStack2.copy();
            ItemStack itemStack3 = this.f_54462477.getItem(0);
            ItemStack itemStack4 = this.f_54462477.getItem(1);
            if (i == 2) {
                if (!this.moveItem(itemStack2, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }

                inventorySlot.onQuickMoved(itemStack2, itemStack);
            } else if (i != 0 && i != 1) {
                if (!itemStack3.isEmpty() && !itemStack4.isEmpty()) {
                    if (i >= 3 && i < 30) {
                        if (!this.moveItem(itemStack2, 30, 39, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (i >= 30 && i < 39 && !this.moveItem(itemStack2, 3, 30, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItem(itemStack2, 0, 2, false)) {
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
}

