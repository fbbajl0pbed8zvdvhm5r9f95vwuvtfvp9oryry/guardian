package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.locale.I18n;
import net.minecraft.potion.PotionUtils;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class LingeringPotionItem extends PotionItem {
    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(PotionUtils.getPotion(itemStack).getName("lingering_potion.effect."));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        PotionUtils.buildTooltip(itemStack, list, 0.25F);
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        ItemStack itemStack2 = playerEntity.abilities.creativeMode ? itemStack.copy() : itemStack.split(1);
        world.playSound(
            null,
            playerEntity.x,
            playerEntity.y,
            playerEntity.z,
            SoundEvents.ENTITY_LINGERINGPOTION_THROW,
            SoundCategory.ANIMALS,
            0.5F,
            0.4F / (random.nextFloat() * 0.4F + 0.8F)
        );
        if (!world.isClient) {
            PotionEntity potionEntity = new PotionEntity(world, playerEntity, itemStack2);
            potionEntity.thrown(playerEntity, playerEntity.pitch, playerEntity.yaw, -20.0F, 0.5F, 1.0F);
            world.addEntity(potionEntity);
        }

        playerEntity.incrementStat(Stats.itemUsed(this));
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }
}

