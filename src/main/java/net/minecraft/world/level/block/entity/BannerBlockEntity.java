package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BannerBlockEntity extends BlockEntity implements Nameable {
    public static final int MAX_PATTERNS = 6;
    public static final String TAG_PATTERNS = "Patterns";
    public static final String TAG_PATTERN = "Pattern";
    public static final String TAG_COLOR = "Color";
    @Nullable
    private Component name;
    private DyeColor baseColor;
    /**
     * A list of all the banner patterns.
     */
    @Nullable
    private ListTag itemPatterns;
    private boolean receivedData;
    /**
     * A list of all patterns stored on this banner.
     */
    @Nullable
    private List<Pair<BannerPattern, DyeColor>> patterns;

    public BannerBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.BANNER, blockPos, blockState);
        this.baseColor = ((AbstractBannerBlock)blockState.getBlock()).getColor();
    }

    public BannerBlockEntity(BlockPos blockPos, BlockState blockState, DyeColor dyeColor) {
        this(blockPos, blockState);
        this.baseColor = dyeColor;
    }

    @Nullable
    public static ListTag getItemPatterns(ItemStack stack) {
        ListTag listTag = null;
        CompoundTag compoundTag = stack.getTagElement("BlockEntityTag");
        if (compoundTag != null && compoundTag.contains("Patterns", 9)) {
            listTag = compoundTag.getList("Patterns", 10).copy();
        }

        return listTag;
    }

    public void fromItem(ItemStack stack, DyeColor color) {
        this.itemPatterns = getItemPatterns(stack);
        this.baseColor = color;
        this.patterns = null;
        this.receivedData = true;
        this.name = stack.hasCustomHoverName() ? stack.getHoverName() : null;
    }

    @Override
    public Component getName() {
        return this.name != null ? this.name : new TranslatableComponent("block.minecraft.banner");
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.name;
    }

    public void setCustomName(Component name) {
        this.name = name;
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        if (this.itemPatterns != null) {
            compound.put("Patterns", this.itemPatterns);
        }

        if (this.name != null) {
            compound.putString("CustomName", Component.Serializer.toJson(this.name));
        }

        return compound;
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        if (compoundTag.contains("CustomName", 8)) {
            this.name = Component.Serializer.fromJson(compoundTag.getString("CustomName"));
        }

        this.itemPatterns = compoundTag.getList("Patterns", 10);
        this.patterns = null;
        this.receivedData = true;
    }

    /**
     * Retrieves packet to send to the client whenever this Tile Entity is resynced via World.notifyBlockUpdate. For modded TE's, this packet comes back to you clientside in {@link #onDataPacket}
     */
    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(this.worldPosition, 6, this.getUpdateTag());
    }

    /**
     * Get an NBT compound to sync to the client with SPacketChunkData, used for initial loading of the chunk or when many blocks change at once. This compound comes back to you clientside in {@link handleUpdateTag}
     */
    @Override
    public CompoundTag getUpdateTag() {
        return this.save(new CompoundTag());
    }

    /**
     * Retrieves the amount of patterns stored on an ItemStack. If the tag does not exist this value will be 0.
     */
    public static int getPatternCount(ItemStack stack) {
        CompoundTag compoundTag = stack.getTagElement("BlockEntityTag");
        return compoundTag != null && compoundTag.contains("Patterns") ? compoundTag.getList("Patterns", 10).size() : 0;
    }

    /**
     * Retrieves the list of patterns for this tile entity. The banner data will be initialized/refreshed before this happens.
     */
    public List<Pair<BannerPattern, DyeColor>> getPatterns() {
        if (this.patterns == null && this.receivedData) {
            this.patterns = createPatterns(this.baseColor, this.itemPatterns);
        }

        return this.patterns;
    }

    public static List<Pair<BannerPattern, DyeColor>> createPatterns(DyeColor color, @Nullable ListTag nbtList) {
        List<Pair<BannerPattern, DyeColor>> list = Lists.newArrayList();
        list.add(Pair.of(BannerPattern.BASE, color));
        if (nbtList != null) {
            for (int i = 0; i < nbtList.size(); i++) {
                CompoundTag compoundTag = nbtList.getCompound(i);
                BannerPattern bannerPattern = BannerPattern.byHash(compoundTag.getString("Pattern"));
                if (bannerPattern != null) {
                    int j = compoundTag.getInt("Color");
                    list.add(Pair.of(bannerPattern, DyeColor.byId(j)));
                }
            }
        }

        return list;
    }

    /**
     * Removes all the banner related data from a provided instance of ItemStack.
     */
    public static void removeLastPattern(ItemStack stack) {
        CompoundTag compoundTag = stack.getTagElement("BlockEntityTag");
        if (compoundTag != null && compoundTag.contains("Patterns", 9)) {
            ListTag listTag = compoundTag.getList("Patterns", 10);
            if (!listTag.isEmpty()) {
                listTag.remove(listTag.size() - 1);
                if (listTag.isEmpty()) {
                    stack.removeTagKey("BlockEntityTag");
                }
            }
        }
    }

    public ItemStack getItem() {
        ItemStack itemStack = new ItemStack(BannerBlock.byColor(this.baseColor));
        if (this.itemPatterns != null && !this.itemPatterns.isEmpty()) {
            itemStack.getOrCreateTagElement("BlockEntityTag").put("Patterns", this.itemPatterns.copy());
        }

        if (this.name != null) {
            itemStack.setHoverName(this.name);
        }

        return itemStack;
    }

    public DyeColor getBaseColor() {
        return this.baseColor;
    }
}

