package net.minecraft.world.item;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.Level;

public class BundleItem extends Item {
    private static final String TAG_ITEMS = "Items";
    public static final int MAX_WEIGHT = 64;
    private static final int BUNDLE_IN_BUNDLE_WEIGHT = 4;
    private static final int BAR_COLOR = Mth.color(0.4F, 0.4F, 1.0F);

    public BundleItem(Item.Properties properties) {
        super(properties);
    }

    public static float getFullnessDisplay(ItemStack stack) {
        return getContentWeight(stack) / 64.0F;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }

        ItemStack itemStack = slot.getItem();
        if (itemStack.isEmpty()) {
            this.playRemoveOneSound(player);
            removeOne(stack).ifPresent(insertedStack -> add(stack, slot.safeInsert(insertedStack)));
        } else if (itemStack.getItem().canFitInsideContainerItems()) {
            int i = (64 - getContentWeight(stack)) / getWeight(itemStack);
            int j = add(stack, slot.safeTake(itemStack.getCount(), i, player));
            if (j > 0) {
                this.playInsertSound(player);
            }
        }

        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action == ClickAction.SECONDARY && slot.allowModification(player)) {
            if (other.isEmpty()) {
                removeOne(stack).ifPresent(itemStack -> {
                    this.playRemoveOneSound(player);
                    access.set(itemStack);
                });
            } else {
                int i = add(stack, other);
                if (i > 0) {
                    this.playInsertSound(player);
                    other.shrink(i);
                }
            }

            return true;
        } else {
            return false;
        }
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see {@link net.minecraft.world.item.Item#useOn}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemStack = player.getItemInHand(usedHand);
        if (dropContents(itemStack, player)) {
            this.playDropContentsSound(player);
            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide());
        } else {
            return InteractionResultHolder.fail(itemStack);
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getContentWeight(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(1 + 12 * getContentWeight(stack) / 64, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    private static int add(ItemStack bundleStack, ItemStack insertedStack) {
        if (!insertedStack.isEmpty() && insertedStack.getItem().canFitInsideContainerItems()) {
            CompoundTag compoundTag = bundleStack.getOrCreateTag();
            if (!compoundTag.contains("Items")) {
                compoundTag.put("Items", new ListTag());
            }

            int i = getContentWeight(bundleStack);
            int j = getWeight(insertedStack);
            int k = Math.min(insertedStack.getCount(), (64 - i) / j);
            if (k == 0) {
                return 0;
            }

            ListTag listTag = compoundTag.getList("Items", 10);
            Optional<CompoundTag> optional = getMatchingItem(insertedStack, listTag);
            if (optional.isPresent()) {
                CompoundTag compoundTag2 = optional.get();
                ItemStack itemStack = ItemStack.of(compoundTag2);
                itemStack.grow(k);
                itemStack.save(compoundTag2);
                listTag.remove(compoundTag2);
                listTag.add(0, compoundTag2);
            } else {
                ItemStack itemStack2 = insertedStack.copy();
                itemStack2.setCount(k);
                CompoundTag compoundTag3 = new CompoundTag();
                itemStack2.save(compoundTag3);
                listTag.add(0, compoundTag3);
            }

            return k;
        } else {
            return 0;
        }
    }

    private static Optional<CompoundTag> getMatchingItem(ItemStack stack, ListTag list) {
        return stack.is(Items.BUNDLE)
            ? Optional.empty()
            : list.stream()
                .filter(CompoundTag.class::isInstance)
                .map(CompoundTag.class::cast)
                .filter(compoundTag -> ItemStack.isSameItemSameTags(ItemStack.of(compoundTag), stack))
                .findFirst();
    }

    private static int getWeight(ItemStack stack) {
        if (stack.is(Items.BUNDLE)) {
            return 4 + getContentWeight(stack);
        }

        if ((stack.is(Items.BEEHIVE) || stack.is(Items.BEE_NEST)) && stack.hasTag()) {
            CompoundTag compoundTag = BlockItem.getBlockEntityData(stack);
            if (compoundTag != null && !compoundTag.getList("Bees", 10).isEmpty()) {
                return 64;
            }
        }

        return 64 / stack.getMaxStackSize();
    }

    private static int getContentWeight(ItemStack stack) {
        return getContents(stack).mapToInt(itemStack -> getWeight(itemStack) * itemStack.getCount()).sum();
    }

    private static Optional<ItemStack> removeOne(ItemStack stack) {
        CompoundTag compoundTag = stack.getOrCreateTag();
        if (!compoundTag.contains("Items")) {
            return Optional.empty();
        }

        ListTag listTag = compoundTag.getList("Items", 10);
        if (listTag.isEmpty()) {
            return Optional.empty();
        }

        int i = 0;
        CompoundTag compoundTag2 = listTag.getCompound(0);
        ItemStack itemStack = ItemStack.of(compoundTag2);
        listTag.remove(0);
        if (listTag.isEmpty()) {
            stack.removeTagKey("Items");
        }

        return Optional.of(itemStack);
    }

    private static boolean dropContents(ItemStack stack, Player player) {
        CompoundTag compoundTag = stack.getOrCreateTag();
        if (!compoundTag.contains("Items")) {
            return false;
        }

        if (player instanceof ServerPlayer) {
            ListTag listTag = compoundTag.getList("Items", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                ItemStack itemStack = ItemStack.of(compoundTag2);
                player.drop(itemStack, true);
            }
        }

        stack.removeTagKey("Items");
        return true;
    }

    private static Stream<ItemStack> getContents(ItemStack stack) {
        CompoundTag compoundTag = stack.getTag();
        if (compoundTag == null) {
            return Stream.empty();
        }

        ListTag listTag = compoundTag.getList("Items", 10);
        return listTag.stream().map(CompoundTag.class::cast).map(ItemStack::of);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        NonNullList<ItemStack> nonNullList = NonNullList.create();
        getContents(stack).forEach(nonNullList::add);
        return Optional.of(new BundleTooltip(nonNullList, getContentWeight(stack)));
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        tooltipComponents.add(new TranslatableComponent("item.minecraft.bundle.fullness", getContentWeight(stack), 64).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void onDestroyed(ItemEntity itemEntity) {
        ItemUtils.onContainerDestroyed(itemEntity, getContents(itemEntity.getItem()));
    }

    private void playRemoveOneSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.getLevel().getRandom().nextFloat() * 0.4F);
    }

    private void playInsertSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.getLevel().getRandom().nextFloat() * 0.4F);
    }

    private void playDropContentsSound(Entity entity) {
        entity.playSound(SoundEvents.BUNDLE_DROP_CONTENTS, 0.8F, 0.8F + entity.getLevel().getRandom().nextFloat() * 0.4F);
    }
}

