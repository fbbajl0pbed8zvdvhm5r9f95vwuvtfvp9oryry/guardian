package net.minecraft.enchantment;

import net.minecraft.block.BannerBlock;
import net.minecraft.block.Block;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.MinerItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.unmapped.C_83676245;

public enum EnchantmentCategory {
    ALL {
        @Override
        public boolean canEnchant(Item item) {
            for (EnchantmentCategory enchantmentCategory : EnchantmentCategory.values()) {
                if (enchantmentCategory != EnchantmentCategory.ALL && enchantmentCategory.canEnchant(item)) {
                    return true;
                }
            }

            return false;
        }
    },
    ARMOR {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem;
        }
    },
    ARMOR_FEET {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.FEET;
        }
    },
    ARMOR_LEGS {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.LEGS;
        }
    },
    ARMOR_TORSO {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.CHEST;
        }
    },
    ARMOR_HEAD {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.HEAD;
        }
    },
    WEAPON {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof SwordItem;
        }
    },
    DIGGER {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof MinerItem;
        }
    },
    FISHING_ROD {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof FishingRodItem;
        }
    },
    TRIDENT {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof TridentItem;
        }
    },
    BREAKABLE {
        @Override
        public boolean canEnchant(Item item) {
            return item.isDamageable();
        }
    },
    BOW {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof BowItem;
        }
    },
    WEARABLE {
        @Override
        public boolean canEnchant(Item item) {
            Block block = Block.byItem(item);
            return item instanceof ArmorItem || item instanceof ElytraItem || block instanceof BannerBlock || block instanceof PumpkinBlock;
        }
    },
    CROSSBOW {
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof C_83676245;
        }
    };

    EnchantmentCategory() {
    }

    public abstract boolean canEnchant(Item item);
}

