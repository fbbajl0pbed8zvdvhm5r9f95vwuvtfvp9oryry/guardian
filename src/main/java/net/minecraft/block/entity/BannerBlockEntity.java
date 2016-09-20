package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.item.BannerItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.Nameable;

public class BannerBlockEntity extends BlockEntity implements Nameable {
    private String customName;
    private DyeColor baseColor = DyeColor.BLACK;
    private NbtList patternsNbt;
    private boolean hasPatternData;
    private List<BannerPattern> patterns;
    private List<DyeColor> colors;
    private String texture;

    public void set(ItemStack itemStack, boolean bl) {
        this.patternsNbt = null;
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns", 9)) {
            this.patternsNbt = nbtCompound.getList("Patterns", 10).copy();
        }

        this.baseColor = bl ? getBaseColor(itemStack) : BannerItem.getBaseColor(itemStack);
        this.patterns = null;
        this.colors = null;
        this.texture = "";
        this.hasPatternData = true;
        this.customName = itemStack.hasCustomHoverName() ? itemStack.getHoverName() : null;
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
        nbtCompound.putInt("Base", this.baseColor.getMetadata());
        if (this.patternsNbt != null) {
            nbtCompound.put("Patterns", this.patternsNbt);
        }

        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        this.baseColor = DyeColor.byMetadata(nbtCompound.getInt("Base"));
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

    public static int getPatternCount(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        return nbtCompound != null && nbtCompound.contains("Patterns") ? nbtCompound.getList("Patterns", 10).size() : 0;
    }

    @Environment(EnvType.CLIENT)
    public List<BannerPattern> getPatterns() {
        this.setPatterns();
        return this.patterns;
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
                this.patterns.add(BannerPattern.BASE);
                this.colors.add(this.baseColor);
                this.texture = "b" + this.baseColor.getMetadata();
                if (this.patternsNbt != null) {
                    for (int i = 0; i < this.patternsNbt.size(); i++) {
                        NbtCompound nbtCompound = this.patternsNbt.getCompound(i);
                        BannerPattern bannerPattern = BannerPattern.byId(nbtCompound.getString("Pattern"));
                        if (bannerPattern != null) {
                            this.patterns.add(bannerPattern);
                            int j = nbtCompound.getInt("Color");
                            this.colors.add(DyeColor.byMetadata(j));
                            this.texture = this.texture + bannerPattern.getId() + j;
                        }
                    }
                }
            }
        }
    }

    public static void removeLastPattern(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns", 9)) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);
            if (!nbtList.isEmpty()) {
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

    public ItemStack getPickItem() {
        ItemStack itemStack = BannerItem.forColor(this.baseColor, this.patternsNbt);
        if (this.hasCustomName()) {
            itemStack.setHoverName(this.getName());
        }

        return itemStack;
    }

    public static DyeColor getBaseColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        return nbtCompound != null && nbtCompound.contains("Base") ? DyeColor.byMetadata(nbtCompound.getInt("Base")) : DyeColor.BLACK;
    }
}

