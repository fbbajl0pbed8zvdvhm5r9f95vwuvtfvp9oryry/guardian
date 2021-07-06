package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.block.Blocks;

public abstract class CreativeModeTab {
    public static final CreativeModeTab[] TABS = new CreativeModeTab[12];
    public static final CreativeModeTab TAB_BUILDING_BLOCKS = (new CreativeModeTab(0, "buildingBlocks") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.BRICKS);
        }
    }).setRecipeFolderName("building_blocks");
    public static final CreativeModeTab TAB_DECORATIONS = new CreativeModeTab(1, "decorations") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.PEONY);
        }
    };
    public static final CreativeModeTab TAB_REDSTONE = new CreativeModeTab(2, "redstone") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.REDSTONE);
        }
    };
    public static final CreativeModeTab TAB_TRANSPORTATION = new CreativeModeTab(3, "transportation") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.POWERED_RAIL);
        }
    };
    public static final CreativeModeTab TAB_MISC = new CreativeModeTab(6, "misc") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.LAVA_BUCKET);
        }
    };
    public static final CreativeModeTab TAB_SEARCH = (new CreativeModeTab(5, "search") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.COMPASS);
        }
    }).setBackgroundSuffix("item_search.png");
    public static final CreativeModeTab TAB_FOOD = new CreativeModeTab(7, "food") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.APPLE);
        }
    };
    public static final CreativeModeTab TAB_TOOLS = (new CreativeModeTab(8, "tools") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.IRON_AXE);
        }
    }).setEnchantmentCategories(EnchantmentCategory.VANISHABLE, EnchantmentCategory.DIGGER, EnchantmentCategory.FISHING_ROD, EnchantmentCategory.BREAKABLE);
    public static final CreativeModeTab TAB_COMBAT = (new CreativeModeTab(9, "combat") {
            @Override
            public ItemStack makeIcon() {
                return new ItemStack(Items.GOLDEN_SWORD);
            }
        })
        .setEnchantmentCategories(
            EnchantmentCategory.VANISHABLE,
            EnchantmentCategory.ARMOR,
            EnchantmentCategory.ARMOR_FEET,
            EnchantmentCategory.ARMOR_HEAD,
            EnchantmentCategory.ARMOR_LEGS,
            EnchantmentCategory.ARMOR_CHEST,
            EnchantmentCategory.BOW,
            EnchantmentCategory.WEAPON,
            EnchantmentCategory.WEARABLE,
            EnchantmentCategory.BREAKABLE,
            EnchantmentCategory.TRIDENT,
            EnchantmentCategory.CROSSBOW
        );
    public static final CreativeModeTab TAB_BREWING = new CreativeModeTab(10, "brewing") {
        @Override
        public ItemStack makeIcon() {
            return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        }
    };
    public static final CreativeModeTab TAB_MATERIALS = TAB_MISC;
    public static final CreativeModeTab TAB_HOTBAR = new CreativeModeTab(4, "hotbar") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.BOOKSHELF);
        }

        /**
         * Fills {@code items} with all items that are in this group.
         */
        @Override
        public void fillItemList(NonNullList<ItemStack> items) {
            throw new RuntimeException("Implement exception client-side.");
        }

        @Override
        public boolean isAlignedRight() {
            return true;
        }
    };
    public static final CreativeModeTab TAB_INVENTORY = (new CreativeModeTab(11, "inventory") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Blocks.CHEST);
        }
    }).setBackgroundSuffix("inventory.png").hideScroll().hideTitle();
    private final int id;
    private final String langId;
    private final Component displayName;
    private String recipeFolderName;
    private String backgroundSuffix = "items.png";
    private boolean canScroll = true;
    private boolean showTitle = true;
    private EnchantmentCategory[] enchantmentCategories = new EnchantmentCategory[0];
    private ItemStack iconItemStack;

    public CreativeModeTab(int id, String langId) {
        this.id = id;
        this.langId = langId;
        this.displayName = new TranslatableComponent("itemGroup." + langId);
        this.iconItemStack = ItemStack.EMPTY;
        TABS[id] = this;
    }

    public int getId() {
        return this.id;
    }

    /**
     * Gets the name that's valid for use in a ResourceLocation's path. This should be set if the tabLabel contains illegal characters.
     */
    public String getRecipeFolderName() {
        return this.recipeFolderName == null ? this.langId : this.recipeFolderName;
    }

    public Component getDisplayName() {
        return this.displayName;
    }

    public ItemStack getIconItem() {
        if (this.iconItemStack.isEmpty()) {
            this.iconItemStack = this.makeIcon();
        }

        return this.iconItemStack;
    }

    public abstract ItemStack makeIcon();

    public String getBackgroundSuffix() {
        return this.backgroundSuffix;
    }

    public CreativeModeTab setBackgroundSuffix(String backgroundSuffix) {
        this.backgroundSuffix = backgroundSuffix;
        return this;
    }

    public CreativeModeTab setRecipeFolderName(String recipeFolderName) {
        this.recipeFolderName = recipeFolderName;
        return this;
    }

    public boolean showTitle() {
        return this.showTitle;
    }

    public CreativeModeTab hideTitle() {
        this.showTitle = false;
        return this;
    }

    public boolean canScroll() {
        return this.canScroll;
    }

    public CreativeModeTab hideScroll() {
        this.canScroll = false;
        return this;
    }

    /**
     * returns index % 6
     */
    public int getColumn() {
        return this.id % 6;
    }

    /**
     * returns tabIndex < 6
     */
    public boolean isTopRow() {
        return this.id < 6;
    }

    public boolean isAlignedRight() {
        return this.getColumn() == 5;
    }

    /**
     * Returns the enchantment types relevant to this tab
     */
    public EnchantmentCategory[] getEnchantmentCategories() {
        return this.enchantmentCategories;
    }

    /**
     * Sets the enchantment types for populating this tab with enchanting books
     */
    public CreativeModeTab setEnchantmentCategories(EnchantmentCategory... enchantmentCategories) {
        this.enchantmentCategories = enchantmentCategories;
        return this;
    }

    public boolean hasEnchantmentCategory(@Nullable EnchantmentCategory category) {
        if (category != null) {
            for (EnchantmentCategory enchantmentCategory : this.enchantmentCategories) {
                if (enchantmentCategory == category) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Fills {@code items} with all items that are in this group.
     */
    public void fillItemList(NonNullList<ItemStack> items) {
        for (Item item : Registry.ITEM) {
            item.fillItemCategory(this, items);
        }
    }
}

