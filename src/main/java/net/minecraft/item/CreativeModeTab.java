package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentCategory;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.locale.Language;

public class CreativeModeTab {
    public static final CreativeModeTab[] ALL = new CreativeModeTab[12];
    public static final CreativeModeTab BUILDING_BLOCKS = new CreativeModeTab__27543685(0, "buildingBlocks");
    public static final CreativeModeTab DECORATIONS = new CreativeModeTab__35315259(1, "decorations");
    public static final CreativeModeTab REDSTONE = new CreativeModeTab__26539849(2, "redstone");
    public static final CreativeModeTab TRANSPORTATION = new CreativeModeTab__98745988(3, "transportation");
    public static final CreativeModeTab MISC = new CreativeModeTab__37574280(4, "misc").setEnchantmentCategories(EnchantmentCategory.ALL);
    public static final CreativeModeTab SEARCH = new CreativeModeTab__28820288(5, "search").setTexture("search.png");
    public static final CreativeModeTab FOOD = new CreativeModeTab__79676865(6, "food");
    public static final CreativeModeTab TOOLS = new CreativeModeTab__13019306(7, "tools").setEnchantmentCategories(EnchantmentCategory.DIGGER);
    public static final CreativeModeTab COMBAT = new CreativeModeTab__98228739(8, "combat")
        .setEnchantmentCategories(
            EnchantmentCategory.ARMOR,
            EnchantmentCategory.ARMOR_FEET,
            EnchantmentCategory.ARMOR_HEAD,
            EnchantmentCategory.ARMOR_LEGS,
            EnchantmentCategory.ARMOR_TORSO,
            EnchantmentCategory.BOW,
            EnchantmentCategory.WEAPON
        );
    public static final CreativeModeTab BREWING = new CreativeModeTab__56430816(9, "brewing");
    public static final CreativeModeTab MATERIALS = new CreativeModeTab__69967569(10, "materials");
    public static final CreativeModeTab INVENTORY = new CreativeModeTab__33060003(11, "inventory")
        .setTexture("survival_inv.png")
        .hideScrollbar()
        .hideTooltips();
    private final int id;
    private final String name;
    private String texture = "list_items.png";
    private boolean scrollbar = true;
    private boolean tooltips = true;
    private EnchantmentCategory[] categories = null;

    public CreativeModeTab(int var1, String var2) {
        this.id = var1;
        this.name = var2;
        ALL[var1] = this;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public String getDisplayName() {
        return Language.getInstance().translate("itemGroup." + this.getName());
    }

    @Environment(EnvType.CLIENT)
    public Item getIcon() {
        return Item.BY_ID[this.getIconItem()];
    }

    @Environment(EnvType.CLIENT)
    public int getIconItem() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        return this.texture;
    }

    public CreativeModeTab setTexture(String var1) {
        this.texture = var1;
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

    public CreativeModeTab setEnchantmentCategories(EnchantmentCategory... var1) {
        this.categories = var1;
        return this;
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
    public EnchantmentCategory[] getEnchantmentCategories() {
        return this.categories;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasEchantmentCategory(EnchantmentCategory var1) {
        if (this.categories == null) {
            return false;
        }

        for (EnchantmentCategory var5 : this.categories) {
            if (var5 == var1) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public void addItems(List var1) {
        for (Item var5 : Item.BY_ID) {
            if (var5 != null && var5.getCreativeModeTab() == this) {
                var5.addToCreativeMenu(var5.id, this, var1);
            }
        }

        if (this.getEnchantmentCategories() != null) {
            this.addEnchantedBooks(var1, this.getEnchantmentCategories());
        }
    }

    @Environment(EnvType.CLIENT)
    public void addEnchantedBooks(List var1, EnchantmentCategory... var2) {
        for (Enchantment var6 : Enchantment.BY_ID) {
            if (var6 != null && var6.category != null) {
                boolean var7 = false;

                for (int var8 = 0; var8 < var2.length && !var7; var8++) {
                    if (var6.category == var2[var8]) {
                        var7 = true;
                    }
                }

                if (var7) {
                    var1.add(Item.ENCHANTED_BOOK.withEnchantment(new EnchantmentEntry(var6, var6.getMaxLevel())));
                }
            }
        }
    }
}

