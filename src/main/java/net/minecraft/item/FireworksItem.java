package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class FireworksItem extends Item {
    public FireworksItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        if (!world.isClient) {
            BlockPos blockPos = itemUseContext.getPos();
            ItemStack itemStack = itemUseContext.getItem();
            FireworksEntity fireworksEntity = new FireworksEntity(
                world,
                blockPos.getX() + itemUseContext.getFaceX(),
                blockPos.getY() + itemUseContext.getFaceY(),
                blockPos.getZ() + itemUseContext.getFaceZ(),
                itemStack
            );
            world.addEntity(fireworksEntity);
            itemStack.decrease(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (playerEntity.isFallFlying()) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (!world.isClient) {
                FireworksEntity fireworksEntity = new FireworksEntity(world, itemStack, playerEntity);
                world.addEntity(fireworksEntity);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }
            }

            return new InteractionResultHolder<>(InteractionResult.SUCCESS, playerEntity.getItemInHand(interactionHand));
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, playerEntity.getItemInHand(interactionHand));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        NbtCompound nbtCompound = itemStack.getNbt("Fireworks");
        if (nbtCompound != null) {
            if (nbtCompound.contains("Flight", 99)) {
                list.add(
                    new TranslatableText("item.minecraft.firework_rocket.flight")
                        .append(" ")
                        .append(String.valueOf(nbtCompound.getByte("Flight")))
                        .setFormatting(Formatting.GRAY)
                );
            }

            NbtList nbtList = nbtCompound.getList("Explosions", 10);
            if (!nbtList.isEmpty()) {
                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    List<Text> list2 = Lists.newArrayList();
                    FireworksChargeItem.addExplosionInfo(nbtCompound2, list2);
                    if (!list2.isEmpty()) {
                        for (int j = 1; j < list2.size(); j++) {
                            list2.set(j, new LiteralText("  ").append(list2.get(j)).setFormatting(Formatting.GRAY));
                        }

                        list.addAll(list2);
                    }
                }
            }
        }
    }

    public enum Shape {
        SMALL_BALL(0, "small_ball"),
        LARGE_BALL(1, "large_ball"),
        STAR(2, "star"),
        CREEPER(3, "creeper"),
        BURST(4, "burst");

        private static final FireworksItem.Shape[] BY_ID = Arrays.stream(values())
            .sorted(Comparator.comparingInt(shape -> shape.id))
            .toArray(FireworksItem.Shape[]::new);
        private final int id;
        private final String key;

        Shape(int i, String string) {
            this.id = i;
            this.key = string;
        }

        public int getId() {
            return this.id;
        }

        @Environment(EnvType.CLIENT)
        public String getKey() {
            return this.key;
        }

        @Environment(EnvType.CLIENT)
        public static FireworksItem.Shape byIdOrDefault(int i) {
            return i >= 0 && i < BY_ID.length ? BY_ID[i] : SMALL_BALL;
        }
    }
}

