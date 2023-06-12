package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.apache.commons.lang3.Validate;

public class BannerItem extends StandingAndWallBlockItem {
    private static final String PATTERN_PREFIX = "block.minecraft.banner.";

    public BannerItem(Block block, Block wallBlock, Item.Properties properties) {
        super(block, wallBlock, properties, Direction.DOWN);
        Validate.isInstanceOf(AbstractBannerBlock.class, block);
        Validate.isInstanceOf(AbstractBannerBlock.class, wallBlock);
    }

    public static void appendHoverTextFromBannerBlockEntityTag(ItemStack stack, List<Component> tooltipComponents) {
        CompoundTag compoundTag = BlockItem.getBlockEntityData(stack);
        if (compoundTag != null && compoundTag.contains("Patterns")) {
            ListTag listTag = compoundTag.getList("Patterns", 10);

            for (int i = 0; i < listTag.size() && i < 6; i++) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                DyeColor dyeColor = DyeColor.byId(compoundTag2.getInt("Color"));
                Holder<BannerPattern> holder = BannerPattern.byHash(compoundTag2.getString("Pattern"));
                if (holder != null) {
                    holder.unwrapKey()
                        .map(resourceKey -> resourceKey.location().toShortLanguageKey())
                        .ifPresent(
                            string -> tooltipComponents.add(
                                Component.translatable("block.minecraft.banner." + string + "." + dyeColor.getName()).withStyle(ChatFormatting.GRAY)
                            )
                        );
                }
            }
        }
    }

    public DyeColor getColor() {
        return ((AbstractBannerBlock)this.getBlock()).getColor();
    }

    /**
     * Allows items to add custom lines of information to the mouseover description.
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        appendHoverTextFromBannerBlockEntityTag(stack, tooltip);
    }
}

