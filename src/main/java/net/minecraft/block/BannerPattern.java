package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2185;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public enum BannerPattern {
    BASE("base", "b"),
    SQUARE_BOTTOM_LEFT("square_bottom_left", "bl", "   ", "   ", "#  "),
    SQUARE_BOTTOM_RIGHT("square_bottom_right", "br", "   ", "   ", "  #"),
    SQUARE_TOP_LEFT("square_top_left", "tl", "#  ", "   ", "   "),
    SQUARE_TOP_RIGHT("square_top_right", "tr", "  #", "   ", "   "),
    STRIPE_BOTTOM("stripe_bottom", "bs", "   ", "   ", "###"),
    STRIPE_TOP("stripe_top", "ts", "###", "   ", "   "),
    STRIPE_LEFT("stripe_left", "ls", "#  ", "#  ", "#  "),
    STRIPE_RIGHT("stripe_right", "rs", "  #", "  #", "  #"),
    STRIPE_CENTER("stripe_center", "cs", " # ", " # ", " # "),
    STRIPE_MIDDLE("stripe_middle", "ms", "   ", "###", "   "),
    STRIPE_DOWNRIGHT("stripe_downright", "drs", "#  ", " # ", "  #"),
    STRIPE_DOWNLEFT("stripe_downleft", "dls", "  #", " # ", "#  "),
    STRIPE_SMALL("small_stripes", "ss", "# #", "# #", "   "),
    CROSS("cross", "cr", "# #", " # ", "# #"),
    STRAIGHT_CROSS("straight_cross", "sc", " # ", "###", " # "),
    TRIANGLE_BOTTOM("triangle_bottom", "bt", "   ", " # ", "# #"),
    TRIANGLE_TOP("triangle_top", "tt", "# #", " # ", "   "),
    TRIANGLES_BOTTOM("triangles_bottom", "bts", "   ", "# #", " # "),
    TRIANGLES_TOP("triangles_top", "tts", " # ", "# #", "   "),
    DIAGONAL_LEFT("diagonal_left", "ld", "## ", "#  ", "   "),
    DIAGONAL_RIGHT("diagonal_up_right", "rd", "   ", "  #", " ##"),
    DIAGONAL_LEFT_MIRROR("diagonal_up_left", "lud", "   ", "#  ", "## "),
    DIAGONAL_RIGHT_MIRROR("diagonal_right", "rud", " ##", "  #", "   "),
    CIRCLE_MIDDLE("circle", "mc", "   ", " # ", "   "),
    RHOMBUS_MIDDLE("rhombus", "mr", " # ", "# #", " # "),
    HALF_VERTICAL("half_vertical", "vh", "## ", "## ", "## "),
    HALF_HORIZONTAL("half_horizontal", "hh", "###", "###", "   "),
    HALF_VERTICAL_MIRROR("half_vertical_right", "vhr", " ##", " ##", " ##"),
    HALF_HORIZONTAL_MIRROR("half_horizontal_bottom", "hhb", "   ", "###", "###"),
    BORDER("border", "bo", "###", "# #", "###"),
    CURLY_BORDER("curly_border", "cbo", new ItemStack(Blocks.VINE)),
    CREEPER("creeper", "cre", new ItemStack(Items.SKULL, 1, 4)),
    GRADIENT("gradient", "gra", "# #", " # ", " # "),
    GRADIENT_UP("gradient_up", "gru", " # ", " # ", "# #"),
    BRICKS("bricks", "bri", new ItemStack(Blocks.BRICKS)),
    SKULL("skull", "sku", new ItemStack(Items.SKULL, 1, 1)),
    FLOWER("flower", "flo", new ItemStack(Blocks.RED_FLOWER, 1, class_2185.OXEYE_DAISY.method_8786())),
    MOJANG("mojang", "moj", new ItemStack(Items.GOLDEN_APPLE, 1, 1));

    private String name;
    private String id;
    private String[] recipeString = new String[3];
    private ItemStack field_9818;

    BannerPattern(String var3, String var4) {
        this.name = var3;
        this.id = var4;
    }

    BannerPattern(String var3, String var4, ItemStack var5) {
        this(var3, var4);
        this.field_9818 = var5;
    }

    BannerPattern(String var3, String var4, String var5, String var6, String var7) {
        this(var3, var4);
        this.recipeString[0] = var5;
        this.recipeString[1] = var6;
        this.recipeString[2] = var7;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    public String getId() {
        return this.id;
    }

    public String[] getRecipeString() {
        return this.recipeString;
    }

    public boolean hasRecipeOrItem() {
        return this.field_9818 != null || this.recipeString[0] != null;
    }

    public boolean hasRecipeItem() {
        return this.field_9818 != null;
    }

    public ItemStack getRecipeItem() {
        return this.field_9818;
    }

    @Environment(EnvType.CLIENT)
    public static BannerPattern getById(String var0) {
        for (BannerPattern var4 : values()) {
            if (var4.id.equals(var0)) {
                return var4;
            }
        }

        return null;
    }
}

