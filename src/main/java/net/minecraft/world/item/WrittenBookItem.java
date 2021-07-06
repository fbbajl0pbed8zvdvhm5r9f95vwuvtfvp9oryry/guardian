package net.minecraft.world.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

public class WrittenBookItem extends Item {
    public static final int TITLE_LENGTH = 16;
    public static final int TITLE_MAX_LENGTH = 32;
    public static final int PAGE_EDIT_LENGTH = 1024;
    public static final int PAGE_LENGTH = 32767;
    public static final int MAX_PAGES = 100;
    public static final int MAX_GENERATION = 2;
    public static final String TAG_TITLE = "title";
    public static final String TAG_FILTERED_TITLE = "filtered_title";
    public static final String TAG_AUTHOR = "author";
    public static final String TAG_PAGES = "pages";
    public static final String TAG_FILTERED_PAGES = "filtered_pages";
    public static final String TAG_GENERATION = "generation";
    public static final String TAG_RESOLVED = "resolved";

    public WrittenBookItem(Item.Properties properties) {
        super(properties);
    }

    public static boolean makeSureTagIsValid(@Nullable CompoundTag compoundTag) {
        if (!WritableBookItem.makeSureTagIsValid(compoundTag)) {
            return false;
        }

        if (!compoundTag.contains("title", 8)) {
            return false;
        }

        String string = compoundTag.getString("title");
        return string.length() > 32 ? false : compoundTag.contains("author", 8);
    }

    /**
     * Gets the generation of the book (how many times it has been cloned)
     */
    public static int getGeneration(ItemStack bookStack) {
        return bookStack.getTag().getInt("generation");
    }

    /**
     * Gets the page count of the book
     */
    public static int getPageCount(ItemStack bookSTack) {
        CompoundTag compoundTag = bookSTack.getTag();
        return compoundTag != null ? compoundTag.getList("pages", 8).size() : 0;
    }

    /**
     * Gets the title name of the book
     */
    @Override
    public Component getName(ItemStack stack) {
        CompoundTag compoundTag = stack.getTag();
        if (compoundTag != null) {
            String string = compoundTag.getString("title");
            if (!StringUtil.isNullOrEmpty(string)) {
                return new TextComponent(string);
            }
        }

        return super.getName(stack);
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag()) {
            CompoundTag compoundTag = stack.getTag();
            String string = compoundTag.getString("author");
            if (!StringUtil.isNullOrEmpty(string)) {
                tooltip.add(new TranslatableComponent("book.byAuthor", string).withStyle(ChatFormatting.GRAY));
            }

            tooltip.add(new TranslatableComponent("book.generation." + compoundTag.getInt("generation")).withStyle(ChatFormatting.GRAY));
        }
    }

    /**
     * Called when this item is used when targetting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos blockPos = context.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.is(Blocks.LECTERN)) {
            return LecternBlock.tryPlaceBook(context.getPlayer(), level, blockPos, blockState, context.getItemInHand())
                ? InteractionResult.sidedSuccess(level.isClientSide)
                : InteractionResult.PASS;
        } else {
            return InteractionResult.PASS;
        }
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see {@link #onItemUse}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        player.openItemGui(itemStack, hand);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
    }

    public static boolean resolveBookComponents(ItemStack bookStack, @Nullable CommandSourceStack resolvingSource, @Nullable Player resolvingPlayer) {
        CompoundTag compoundTag = bookStack.getTag();
        if (compoundTag != null && !compoundTag.getBoolean("resolved")) {
            compoundTag.putBoolean("resolved", true);
            if (!makeSureTagIsValid(compoundTag)) {
                return false;
            }

            ListTag listTag = compoundTag.getList("pages", 8);

            for (int i = 0; i < listTag.size(); i++) {
                listTag.set(i, StringTag.valueOf(resolvePage(resolvingSource, resolvingPlayer, listTag.getString(i))));
            }

            if (compoundTag.contains("filtered_pages", 10)) {
                CompoundTag compoundTag2 = compoundTag.getCompound("filtered_pages");

                for (String string : compoundTag2.getAllKeys()) {
                    compoundTag2.putString(string, resolvePage(resolvingSource, resolvingPlayer, compoundTag2.getString(string)));
                }
            }

            return true;
        } else {
            return false;
        }
    }

    private static String resolvePage(@Nullable CommandSourceStack resolvingSource, @Nullable Player resolvingPlayer, String resolvingPageContents) {
        Component component2;
        try {
            component2 = Component.Serializer.fromJsonLenient(resolvingPageContents);
            component2 = ComponentUtils.updateForEntity(resolvingSource, component2, resolvingPlayer, 0);
        } catch (Exception exception) {
            component2 = new TextComponent(resolvingPageContents);
        }

        return Component.Serializer.toJson(component2);
    }

    /**
     * Returns true if this item has an enchantment glint. By default, this returns <code>stack.isItemEnchanted()</code>, but other items can override it (for instance, written books always return true).
     * 
     * Note that if you override this method, you generally want to also call the super version (on {@link Item}) to get the glint for enchanted items. Of course, that is unnecessary if the overwritten version always returns true.
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}

