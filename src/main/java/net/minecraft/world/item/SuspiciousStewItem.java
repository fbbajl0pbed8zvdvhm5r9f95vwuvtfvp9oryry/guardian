package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;

public class SuspiciousStewItem extends Item {
    public static final String EFFECTS_TAG = "Effects";
    public static final String EFFECT_ID_TAG = "EffectId";
    public static final String EFFECT_DURATION_TAG = "EffectDuration";
    public static final int DEFAULT_DURATION = 160;

    public SuspiciousStewItem(Item.Properties properties) {
        super(properties);
    }

    public static void saveMobEffect(ItemStack bowlStack, MobEffect effect, int effectDuration) {
        CompoundTag compoundTag = bowlStack.getOrCreateTag();
        ListTag listTag = compoundTag.getList("Effects", 9);
        CompoundTag compoundTag2 = new CompoundTag();
        compoundTag2.putInt("EffectId", MobEffect.getId(effect));
        compoundTag2.putInt("EffectDuration", effectDuration);
        listTag.add(compoundTag2);
        compoundTag.put("Effects", listTag);
    }

    private static void listPotionEffects(ItemStack itemStack, Consumer<MobEffectInstance> consumer) {
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains("Effects", 9)) {
            ListTag listTag = compoundTag.getList("Effects", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                int j;
                if (compoundTag2.contains("EffectDuration", 3)) {
                    j = compoundTag2.getInt("EffectDuration");
                } else {
                    j = 160;
                }

                MobEffect mobEffect = MobEffect.byId(compoundTag2.getInt("EffectId"));
                if (mobEffect != null) {
                    consumer.accept(new MobEffectInstance(mobEffect, j));
                }
            }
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
            listPotionEffects(stack, list::add);
            PotionUtils.addPotionTooltip(list, tooltipComponents, 1.0F);
        }
    }

    /**
     * Called when the player finishes using this Item (E.g. finishes eating.). Not called when the player stops using the Item before the action is complete.
     */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entityLiving) {
        ItemStack itemStack = super.finishUsingItem(stack, level, entityLiving);
        listPotionEffects(itemStack, entityLiving::addEffect);
        return entityLiving instanceof Player && ((Player)entityLiving).getAbilities().instabuild ? itemStack : new ItemStack(Items.BOWL);
    }
}

