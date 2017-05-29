package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class FireworksItem extends Item {
    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        if (!world.isClient) {
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            FireworksEntity fireworksEntity = new FireworksEntity(world, blockPos.getX() + f, blockPos.getY() + g, blockPos.getZ() + h, itemStack);
            world.addEntity(fireworksEntity);
            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }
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
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        NbtCompound nbtCompound = itemStack.getNbt("Fireworks");
        if (nbtCompound != null) {
            if (nbtCompound.contains("Flight", 99)) {
                list.add(I18n.translate("item.fireworks.flight") + " " + nbtCompound.getByte("Flight"));
            }

            NbtList nbtList = nbtCompound.getList("Explosions", 10);
            if (!nbtList.isEmpty()) {
                for (int i = 0; i < nbtList.size(); i++) {
                    NbtCompound nbtCompound2 = nbtList.getCompound(i);
                    List<String> list2 = Lists.newArrayList();
                    FireworksChargeItem.addExplosionInfo(nbtCompound2, list2);
                    if (!list2.isEmpty()) {
                        for (int j = 1; j < list2.size(); j++) {
                            list2.set(j, "  " + list2.get(j));
                        }

                        list.addAll(list2);
                    }
                }
            }
        }
    }
}

