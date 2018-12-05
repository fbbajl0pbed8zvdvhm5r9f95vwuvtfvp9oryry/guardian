package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.StandingBannerBlock;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.DyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_95557247;
import net.minecraft.world.Nameable;

public class BannerBlockEntity extends BlockEntity implements Nameable {
    private Text customName;
    private DyeColor baseColor = DyeColor.WHITE;
    private NbtList patternsNbt;
    private boolean hasPatternData;
    private List<BannerPattern> patterns;
    private List<DyeColor> colors;
    private String texture;

    public BannerBlockEntity() {
        super(BlockEntityType.BANNER);
    }

    public BannerBlockEntity(DyeColor dyeColor) {
        this();
        this.baseColor = dyeColor;
    }

    @Environment(EnvType.CLIENT)
    public void set(ItemStack itemStack, DyeColor dyeColor) {
        this.patternsNbt = null;
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns", 9)) {
            this.patternsNbt = nbtCompound.getList("Patterns", 10).copy();
        }

        this.baseColor = dyeColor;
        this.patterns = null;
        this.colors = null;
        this.texture = "";
        this.hasPatternData = true;
        this.customName = itemStack.hasCustomHoverName() ? itemStack.getHoverName() : null;
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("block.minecraft.banner");
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    @Nullable
    public Text m_08308950() {
        return this.customName;
    }

    public void m_28243108(Text text) {
        this.customName = text;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.patternsNbt != null) {
            nbtCompound.put("Patterns", this.patternsNbt);
        }

        if (this.customName != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(this.customName));
        }

        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
        }

        if (this.hasWorld()) {
            this.baseColor = ((C_95557247)this.getBlockState().getBlock()).m_34214788();
        } else {
            this.baseColor = null;
        }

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

    public static void removeLastPattern(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns", 9)) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);
            if (!nbtList.isEmpty()) {
                nbtList.remove(nbtList.size() - 1);
                if (nbtList.isEmpty()) {
                    itemStack.removeNbt("BlockEntityTag");
                }
            }
        }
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
                DyeColor dyeColor = this.getBaseColor(this::getBlockState);
                if (dyeColor == null) {
                    this.texture = "banner_missing";
                } else {
                    this.patterns.add(BannerPattern.BASE);
                    this.colors.add(dyeColor);
                    this.texture = "b" + dyeColor.getId();
                    if (this.patternsNbt != null) {
                        for (int i = 0; i < this.patternsNbt.size(); i++) {
                            NbtCompound nbtCompound = this.patternsNbt.getCompound(i);
                            BannerPattern bannerPattern = BannerPattern.byId(nbtCompound.getString("Pattern"));
                            if (bannerPattern != null) {
                                this.patterns.add(bannerPattern);
                                int j = nbtCompound.getInt("Color");
                                this.colors.add(DyeColor.byId(j));
                                this.texture = this.texture + bannerPattern.getId() + j;
                            }
                        }
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getPickItem(BlockState blockState) {
        ItemStack itemStack = new ItemStack(StandingBannerBlock.byColor(this.getBaseColor(() -> blockState)));
        if (this.patternsNbt != null && !this.patternsNbt.isEmpty()) {
            itemStack.getOrCreateNbt("BlockEntityTag").put("Patterns", this.patternsNbt.copy());
        }

        if (this.customName != null) {
            itemStack.setHoverName(this.customName);
        }

        return itemStack;
    }

    public DyeColor getBaseColor(Supplier<BlockState> supplier) {
        if (this.baseColor == null) {
            this.baseColor = ((C_95557247)supplier.get().getBlock()).m_34214788();
        }

        return this.baseColor;
    }
}

