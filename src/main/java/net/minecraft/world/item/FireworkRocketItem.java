package net.minecraft.world.item;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FireworkRocketItem extends Item {
    public static final String TAG_FIREWORKS = "Fireworks";
    public static final String TAG_EXPLOSION = "Explosion";
    public static final String TAG_EXPLOSIONS = "Explosions";
    public static final String TAG_FLIGHT = "Flight";
    public static final String TAG_EXPLOSION_TYPE = "Type";
    public static final String TAG_EXPLOSION_TRAIL = "Trail";
    public static final String TAG_EXPLOSION_FLICKER = "Flicker";
    public static final String TAG_EXPLOSION_COLORS = "Colors";
    public static final String TAG_EXPLOSION_FADECOLORS = "FadeColors";
    public static final double ROCKET_PLACEMENT_OFFSET = 0.15;

    public FireworkRocketItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Called when this item is used when targetting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            ItemStack itemStack = context.getItemInHand();
            Vec3 vec3 = context.getClickLocation();
            Direction direction = context.getClickedFace();
            FireworkRocketEntity fireworkRocketEntity = new FireworkRocketEntity(
                level,
                context.getPlayer(),
                vec3.x + direction.getStepX() * 0.15,
                vec3.y + direction.getStepY() * 0.15,
                vec3.z + direction.getStepZ() * 0.15,
                itemStack
            );
            level.addFreshEntity(fireworkRocketEntity);
            itemStack.shrink(1);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /**
     * Called to trigger the item's "innate" right click behavior. To handle when this item is used on a Block, see {@link #onItemUse}.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isFallFlying()) {
            ItemStack itemStack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                FireworkRocketEntity fireworkRocketEntity = new FireworkRocketEntity(level, itemStack, player);
                level.addFreshEntity(fireworkRocketEntity);
                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }

                player.awardStat(Stats.ITEM_USED.get(this));
            }

            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        } else {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
    }

    /**
     * allows items to add custom lines of information to the mouseover description
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag compoundTag = stack.getTagElement("Fireworks");
        if (compoundTag != null) {
            if (compoundTag.contains("Flight", 99)) {
                tooltip.add(
                    new TranslatableComponent("item.minecraft.firework_rocket.flight")
                        .append(" ")
                        .append(String.valueOf(compoundTag.getByte("Flight")))
                        .withStyle(ChatFormatting.GRAY)
                );
            }

            ListTag listTag = compoundTag.getList("Explosions", 10);
            if (!listTag.isEmpty()) {
                for (int i = 0; i < listTag.size(); i++) {
                    CompoundTag compoundTag2 = listTag.getCompound(i);
                    List<Component> list = Lists.newArrayList();
                    FireworkStarItem.appendHoverText(compoundTag2, list);
                    if (!list.isEmpty()) {
                        for (int j = 1; j < list.size(); j++) {
                            list.set(j, new TextComponent("  ").append(list.get(j)).withStyle(ChatFormatting.GRAY));
                        }

                        tooltip.addAll(list);
                    }
                }
            }
        }
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack itemStack = new ItemStack(this);
        itemStack.getOrCreateTag().putByte("Flight", (byte)1);
        return itemStack;
    }

    public enum Shape {
        SMALL_BALL(0, "small_ball"),
        LARGE_BALL(1, "large_ball"),
        STAR(2, "star"),
        CREEPER(3, "creeper"),
        BURST(4, "burst");

        private static final FireworkRocketItem.Shape[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(shape -> shape.id))
            .toArray(FireworkRocketItem.Shape[]::new);
        private final int id;
        private final String name;

        Shape(int i, String string) {
            this.id = i;
            this.name = string;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        public static FireworkRocketItem.Shape byId(int index) {
            return index >= 0 && index < BY_ID.length ? BY_ID[index] : SMALL_BALL;
        }
    }
}

