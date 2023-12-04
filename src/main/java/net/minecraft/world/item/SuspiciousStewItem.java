package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SuspiciousEffectHolder;

public class SuspiciousStewItem extends Item {
    public static final String EFFECTS_TAG = "effects";
    public static final int DEFAULT_DURATION = 160;

    public SuspiciousStewItem(Item.Properties properties) {
        super(properties);
    }

    public static void saveMobEffects(ItemStack stack, List<SuspiciousEffectHolder.EffectEntry> effects) {
        CompoundTag compoundTag = stack.getOrCreateTag();
        SuspiciousEffectHolder.EffectEntry.LIST_CODEC.encodeStart(NbtOps.INSTANCE, effects).result().ifPresent(tag -> compoundTag.put("effects", tag));
    }

    public static void appendMobEffects(ItemStack stack, List<SuspiciousEffectHolder.EffectEntry> effects) {
        CompoundTag compoundTag = stack.getOrCreateTag();
        List<SuspiciousEffectHolder.EffectEntry> list = new ArrayList<>();
        listPotionEffects(stack, list::add);
        list.addAll(effects);
        SuspiciousEffectHolder.EffectEntry.LIST_CODEC.encodeStart(NbtOps.INSTANCE, list).result().ifPresent(tag -> compoundTag.put("effects", tag));
    }

    private static void listPotionEffects(ItemStack stack, Consumer<SuspiciousEffectHolder.EffectEntry> output) {
        CompoundTag compoundTag = stack.getTag();
        if (compoundTag != null && compoundTag.contains("effects", 9)) {
            SuspiciousEffectHolder.EffectEntry.LIST_CODEC
                .parse(NbtOps.INSTANCE, compoundTag.getList("effects", 10))
                .result()
                .ifPresent(list -> list.forEach(output));
        }
    }

    /**
     * Allows items to add custom lines of information to the mouseover description.
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        if (isAdvanced.isCreative()) {
            List<MobEffectInstance> list = new ArrayList<>();
            listPotionEffects(stack, effectEntry -> list.add(effectEntry.createEffectInstance()));
            PotionUtils.addPotionTooltip(list, tooltipComponents, 1.0F, level == null ? 20.0F : level.tickRateManager().tickrate());
        }
    }

    /**
     * Called when the player finishes using this Item (E.g. finishes eating.). Not called when the player stops using the Item before the action is complete.
     */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        ItemStack itemStack = super.finishUsingItem(stack, level, entityLiving);
        listPotionEffects(itemStack, effectEntry -> entityLiving.addEffect(effectEntry.createEffectInstance()));
        return entityLiving instanceof Player && ((Player)entityLiving).getAbilities().instabuild ? itemStack : new ItemStack(Items.BOWL);
    }
}

