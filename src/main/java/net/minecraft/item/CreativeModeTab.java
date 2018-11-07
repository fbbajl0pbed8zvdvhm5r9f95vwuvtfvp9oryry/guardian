package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.EnchantmentCategory;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.registry.Registry;

public abstract class CreativeModeTab {
    public static final CreativeModeTab[] ALL = new CreativeModeTab[12];
    public static final CreativeModeTab BUILDING_BLOCKS = (new CreativeModeTab(0, "buildingBlocks") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Blocks.BRICKS);
        }
    }).setRecipeFolderName("building_blocks");
    public static final CreativeModeTab DECORATIONS = new CreativeModeTab(1, "decorations") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Blocks.PEONY);
        }
    };
    public static final CreativeModeTab REDSTONE = new CreativeModeTab(2, "redstone") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Items.REDSTONE);
        }
    };
    public static final CreativeModeTab TRANSPORTATION = new CreativeModeTab(3, "transportation") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Blocks.POWERED_RAIL);
        }
    };
    public static final CreativeModeTab MISC = new CreativeModeTab(6, "misc") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Items.LAVA_BUCKET);
        }
    };
    public static final CreativeModeTab SEARCH = (new CreativeModeTab(5, "search") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Items.COMPASS);
        }
    }).setTexture("item_search.png");
    public static final CreativeModeTab FOOD = new CreativeModeTab(7, "food") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Items.APPLE);
        }
    };
    public static final CreativeModeTab TOOLS = (new CreativeModeTab(8, "tools") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Items.IRON_AXE);
        }
    }).setEnchantmentCategories(EnchantmentCategory.ALL, EnchantmentCategory.DIGGER, EnchantmentCategory.FISHING_ROD, EnchantmentCategory.BREAKABLE);
    public static final CreativeModeTab COMBAT = (new CreativeModeTab(9, "combat") {
            @Environment(EnvType.CLIENT)
            @Override
            public ItemStack getIconItem() {
                return new ItemStack(Items.GOLDEN_SWORD);
            }
        })
        .setEnchantmentCategories(
            EnchantmentCategory.ALL,
            EnchantmentCategory.ARMOR,
            EnchantmentCategory.ARMOR_FEET,
            EnchantmentCategory.ARMOR_HEAD,
            EnchantmentCategory.ARMOR_LEGS,
            EnchantmentCategory.ARMOR_TORSO,
            EnchantmentCategory.BOW,
            EnchantmentCategory.WEAPON,
            EnchantmentCategory.WEARABLE,
            EnchantmentCategory.BREAKABLE,
            EnchantmentCategory.TRIDENT,
            EnchantmentCategory.f_6371291
        );
    public static final CreativeModeTab BREWING = new CreativeModeTab(10, "brewing") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        }
    };
    public static final CreativeModeTab MATERIALS = MISC;
    public static final CreativeModeTab HOTBAR = new CreativeModeTab(4, "hotbar") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Blocks.BOOKSHELF);
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void addItems(DefaultedList<ItemStack> defaultedList) {
            throw new RuntimeException("Implement exception client-side.");
        }

        @Environment(EnvType.CLIENT)
        @Override
        public boolean isRightAligned() {
            return true;
        }
    };
    public static final CreativeModeTab INVENTORY = (new CreativeModeTab(11, "inventory") {
        @Environment(EnvType.CLIENT)
        @Override
        public ItemStack getIconItem() {
            return new ItemStack(Blocks.CHEST);
        }
    }).setTexture("inventory.png").hideScrollbar().hideTooltips();
    private final int id;
    private final String name;
    private String recipeFolderName;
    private String texture = "items.png";
    private boolean scrollbar = true;
    private boolean tooltips = true;
    private EnchantmentCategory[] categories = new EnchantmentCategory[0];
    private ItemStack item;

    public CreativeModeTab(int i, String string) {
        this.id = i;
        this.name = string;
        this.item = ItemStack.EMPTY;
        ALL[i] = this;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    public String getRecipeFolderName() {
        return this.recipeFolderName == null ? this.name : this.recipeFolderName;
    }

    public CreativeModeTab setTexture(String string) {
        this.texture = string;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return "itemGroup." + this.getName();
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getIcon() {
        if (this.item.isEmpty()) {
            this.item = this.getIconItem();
        }

        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public abstract ItemStack getIconItem();

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return this.texture;
    }

    public CreativeModeTab setRecipeFolderName(String string) {
        this.recipeFolderName = string;
        return this;
    }

    public CreativeModeTab hideTooltips() {
        this.tooltips = false;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasTooltips() {
        return this.tooltips;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasScrollbar() {
        return this.scrollbar;
    }

    public CreativeModeTab hideScrollbar() {
        this.scrollbar = false;
        return this;
    }

    public EnchantmentCategory[] getEnchantmentCategories() {
        return this.categories;
    }

    @Environment(EnvType.CLIENT)
    public int getColumn() {
        return this.id % 6;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTopRow() {
        return this.id < 6;
    }

    @Environment(EnvType.CLIENT)
    public boolean isRightAligned() {
        return this.getColumn() == 5;
    }

    public CreativeModeTab setEnchantmentCategories(EnchantmentCategory... enchantmentCategorys) {
        this.categories = enchantmentCategorys;
        return this;
    }

    public boolean hasEchantmentCategory(@Nullable EnchantmentCategory enchantmentCategory) {
        if (enchantmentCategory != null) {
            for (EnchantmentCategory enchantmentCategory2 : this.categories) {
                if (enchantmentCategory2 == enchantmentCategory) {
                    return true;
                }
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public void addItems(DefaultedList<ItemStack> defaultedList) {
        for (Item item : Registry.ITEM) {
            item.addToCreativeMenu(this, defaultedList);
        }
    }
}

