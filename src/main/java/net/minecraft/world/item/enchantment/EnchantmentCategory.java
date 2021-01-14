package net.minecraft.world.item.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.item.Wearable;
import net.minecraft.world.level.block.Block;

public enum EnchantmentCategory {
    ARMOR {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem;
        }
    },
    ARMOR_FEET {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.FEET;
        }
    },
    ARMOR_LEGS {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.LEGS;
        }
    },
    ARMOR_CHEST {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.CHEST;
        }
    },
    ARMOR_HEAD {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof ArmorItem && ((ArmorItem)item).getSlot() == EquipmentSlot.HEAD;
        }
    },
    WEAPON {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof SwordItem;
        }
    },
    DIGGER {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof DiggerItem;
        }
    },
    FISHING_ROD {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof FishingRodItem;
        }
    },
    TRIDENT {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof TridentItem;
        }
    },
    BREAKABLE {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item.canBeDepleted();
        }
    },
    BOW {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof BowItem;
        }
    },
    WEARABLE {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof Wearable || Block.byItem(item) instanceof Wearable;
        }
    },
    CROSSBOW {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof CrossbowItem;
        }
    },
    VANISHABLE {
        /**
         * Return true if the item passed can be enchanted by a enchantment of this type.
         */
        @Override
        public boolean canEnchant(Item item) {
            return item instanceof Vanishable || Block.byItem(item) instanceof Vanishable || BREAKABLE.canEnchant(item);
        }
    };

    EnchantmentCategory() {
    }

    /**
     * Return true if the item passed can be enchanted by a enchantment of this type.
     */
    public abstract boolean canEnchant(Item item);
}

