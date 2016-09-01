package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerBlock;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Nameable;

public class BannerBlockEntity extends BlockEntity implements Nameable {
    private String customName;
    private int baseColor;
    private NbtList patternsNbt;
    private boolean hasPatternData;
    private List<BannerBlockEntity.Pattern> patterns;
    private List<DyeColor> colors;
    private String texture;

    public void set(ItemStack itemStack) {
        this.patternsNbt = null;
        if (itemStack.hasNbt() && itemStack.getNbt().contains("BlockEntityTag", 10)) {
            NbtCompound nbtCompound = itemStack.getNbt().getCompound("BlockEntityTag");
            if (nbtCompound.contains("Patterns")) {
                this.patternsNbt = nbtCompound.getList("Patterns", 10).copy();
            }

            if (nbtCompound.contains("Base", 99)) {
                this.baseColor = nbtCompound.getInt("Base");
            } else {
                this.baseColor = itemStack.getMetadata() & 15;
            }
        } else {
            this.baseColor = itemStack.getMetadata() & 15;
        }

        this.patterns = null;
        this.colors = null;
        this.texture = "";
        this.hasPatternData = true;
        this.customName = itemStack.getHoverName();
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "banner";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    @Override
    public Text getDisplayName() {
        return this.hasCustomName() ? new LiteralText(this.getName()) : new TranslatableText(this.getName());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        writeNbt(nbtCompound, this.baseColor, this.patternsNbt);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    public static void writeNbt(NbtCompound nbtCompound, int i, @Nullable NbtList nbtList) {
        nbtCompound.putInt("Base", i);
        if (nbtList != null) {
            nbtCompound.put("Patterns", nbtList);
        }
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        this.baseColor = nbtCompound.getInt("Base");
        this.patternsNbt = nbtCompound.getList("Patterns", 10);
        this.patterns = null;
        this.colors = null;
        this.texture = null;
        this.hasPatternData = true;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 6, this.toNbt());
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    public int getBase() {
        return this.baseColor;
    }

    public static int getBaseColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        return nbtCompound != null && nbtCompound.contains("Base") ? nbtCompound.getInt("Base") : itemStack.getMetadata();
    }

    public static int getPatternCount(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        return nbtCompound != null && nbtCompound.contains("Patterns") ? nbtCompound.getList("Patterns", 10).size() : 0;
    }

    @Environment(EnvType.CLIENT)
    public List<BannerBlockEntity.Pattern> getPatterns() {
        this.setPatterns();
        return this.patterns;
    }

    public NbtList getPatternsNbt() {
        return this.patternsNbt;
    }

    public static void removeLastPattern(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns", 9)) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);
            if (nbtList.size() > 0) {
                nbtList.removeElement(nbtList.size() - 1);
                if (nbtList.isEmpty()) {
                    itemStack.getNbt().remove("BlockEntityTag");
                    if (itemStack.getNbt().isEmpty()) {
                        itemStack.setNbt(null);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List<DyeColor> getColors() {
        this.setPatterns();
        return this.colors;
    }

    @Environment(EnvType.CLIENT)
    public String getTexture() {
        this.setPatterns();
        return this.texture;
    }

    @Environment(EnvType.CLIENT)
    private void setPatterns() {
        if (this.patterns == null || this.colors == null || this.texture == null) {
            if (!this.hasPatternData) {
                this.texture = "";
            } else {
                this.patterns = Lists.newArrayList();
                this.colors = Lists.newArrayList();
                this.patterns.add(BannerBlockEntity.Pattern.BASE);
                this.colors.add(DyeColor.byMetadata(this.baseColor));
                this.texture = "b" + this.baseColor;
                if (this.patternsNbt != null) {
                    for (int i = 0; i < this.patternsNbt.size(); i++) {
                        NbtCompound nbtCompound = this.patternsNbt.getCompound(i);
                        BannerBlockEntity.Pattern pattern = BannerBlockEntity.Pattern.byHash(nbtCompound.getString("Pattern"));
                        if (pattern != null) {
                            this.patterns.add(pattern);
                            int j = nbtCompound.getInt("Color");
                            this.colors.add(DyeColor.byMetadata(j));
                            this.texture = this.texture + pattern.getHash() + j;
                        }
                    }
                }
            }
        }
    }

    public enum Pattern {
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
        FLOWER("flower", "flo", new ItemStack(Blocks.RED_FLOWER, 1, FlowerBlock.Type.OXEY_DAISY.getId())),
        MOJANG("mojang", "moj", new ItemStack(Items.GOLDEN_APPLE, 1, 1));

        private final String key;
        private final String hash;
        private final String[] patterns = new String[3];
        private ItemStack item = ItemStack.EMPTY;

        Pattern(String string, String string2) {
            this.key = string;
            this.hash = string2;
        }

        Pattern(String string, String string2, ItemStack itemStack) {
            this(string, string2);
            this.item = itemStack;
        }

        Pattern(String string, String string2, String string3, String string4, String string5) {
            this(string, string2);
            this.patterns[0] = string3;
            this.patterns[1] = string4;
            this.patterns[2] = string5;
        }

        @Environment(EnvType.CLIENT)
        public String getKey() {
            return this.key;
        }

        public String getHash() {
            return this.hash;
        }

        public String[] getPatterns() {
            return this.patterns;
        }

        public boolean hasPattern() {
            return !this.item.isEmpty() || this.patterns[0] != null;
        }

        public boolean hasItem() {
            return !this.item.isEmpty();
        }

        public ItemStack getItem() {
            return this.item;
        }

        @Nullable
        @Environment(EnvType.CLIENT)
        public static BannerBlockEntity.Pattern byHash(String string) {
            for (BannerBlockEntity.Pattern pattern : values()) {
                if (pattern.hash.equals(string)) {
                    return pattern;
                }
            }

            return null;
        }
    }
}

