package net.minecraft.world.level.block.entity;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    @Nullable
    private Component name;
    @Nullable
    private DyeColor baseColor = DyeColor.WHITE;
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

    public BannerBlockEntity() {
        super(BlockEntityType.BANNER);
    }

    public BannerBlockEntity(DyeColor dyeColor) {
        this();
        this.baseColor = dyeColor;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static ListTag getItemPatterns(ItemStack stack) {
        ListTag listTag = null;
        CompoundTag compoundTag = stack.getTagElement("BlockEntityTag");
        if (compoundTag != null && compoundTag.contains("Patterns", 9)) {
            listTag = compoundTag.getList("Patterns", 10).copy();
        }

        return listTag;
    }

    @Environment(EnvType.CLIENT)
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
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
        if (compoundTag.contains("CustomName", 8)) {
            this.name = Component.Serializer.fromJson(compoundTag.getString("CustomName"));
        }

        if (this.hasLevel()) {
            this.baseColor = ((AbstractBannerBlock)this.getBlockState().getBlock()).getColor();
        } else {
            this.baseColor = null;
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
     * @return the amount of patterns stored in the given ItemStack. Defaults to zero if none are stored.
     */
    public static int getPatternCount(ItemStack stack) {
        CompoundTag compoundTag = stack.getTagElement("BlockEntityTag");
        return compoundTag != null && compoundTag.contains("Patterns") ? compoundTag.getList("Patterns", 10).size() : 0;
    }

    /**
     * @return the patterns for this banner.
     */
    @Environment(EnvType.CLIENT)
    public List<Pair<BannerPattern, DyeColor>> getPatterns() {
        if (this.patterns == null && this.receivedData) {
            this.patterns = createPatterns(this.getBaseColor(this::getBlockState), this.itemPatterns);
        }

        return this.patterns;
    }

    @Environment(EnvType.CLIENT)
    public static List<Pair<BannerPattern, DyeColor>> createPatterns(DyeColor color, @Nullable ListTag listTag) {
        List<Pair<BannerPattern, DyeColor>> list = Lists.newArrayList();
        list.add(Pair.of(BannerPattern.BASE, color));
        if (listTag != null) {
            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag = listTag.getCompound(i);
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
     * Removes all banner data from the given ItemStack.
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

    public DyeColor getBaseColor(Supplier<BlockState> supplier) {
        if (this.baseColor == null) {
            this.baseColor = ((AbstractBannerBlock)supplier.get().getBlock()).getColor();
        }

        return this.baseColor;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem(BlockState blockState) {
        ItemStack itemStack = new ItemStack(BannerBlock.byColor(this.getBaseColor(() -> blockState)));
        if (this.itemPatterns != null && !this.itemPatterns.isEmpty()) {
            itemStack.getOrCreateTagElement("BlockEntityTag").put("Patterns", this.itemPatterns.copy());
        }

        if (this.name != null) {
            itemStack.setHoverName(this.name);
        }

        return itemStack;
    }
}

