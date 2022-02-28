package net.minecraft.world.item.alchemy;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

public class PotionUtils {
    public static final String TAG_CUSTOM_POTION_EFFECTS = "CustomPotionEffects";
    public static final String TAG_CUSTOM_POTION_COLOR = "CustomPotionColor";
    public static final String TAG_POTION = "Potion";
    private static final int EMPTY_COLOR = 16253176;
    private static final Component NO_EFFECT = new TranslatableComponent("effect.none").withStyle(ChatFormatting.GRAY);

    /**
     * Creates a list of {@code MobEffectInstance} from data on the passed {@code ItemStack} {@code CompoundTag}.
     * 
     * @param stack The passed {@code ItemStack}
     */
    public static List<MobEffectInstance> getMobEffects(ItemStack stack) {
        return getAllEffects(stack.getTag());
    }

    /**
     * Creates a list of {@code MobEffectInstance} from a {@code Potion} as well as a {@code Collection} of {@code MobEffectInstance}
     * 
     * @param potion the {@code Potion} being passed in
     * @param effects a collection of various {@code MobEffectInstance}
     */
    public static List<MobEffectInstance> getAllEffects(Potion potion, Collection<MobEffectInstance> effects) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(potion.getEffects());
        list.addAll(effects);
        return list;
    }

    /**
     * Creates a list of {@code MobEffectInstance}s from data on a {@code CompoundTag}.
     * 
     * @param compoundTag the passed {@code CompoundTag}
     */
    public static List<MobEffectInstance> getAllEffects(@Nullable CompoundTag compoundTag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(getPotion(compoundTag).getEffects());
        getCustomEffects(compoundTag, list);
        return list;
    }

    /**
     * Creates a list of {@code MobEffectInstance}s from data on the passed {@code {@code ItemStack}}
     * 
     * @param stack the passed {@code ItemStack}
     */
    public static List<MobEffectInstance> getCustomEffects(ItemStack stack) {
        return getCustomEffects(stack.getTag());
    }

    /**
     * Creates a list of {@code MobEffectInstance} from data on the passed {@code CompoundTag}
     * 
     * @param compoundTag the passed {@code CompoundTag}
     */
    public static List<MobEffectInstance> getCustomEffects(@Nullable CompoundTag compoundTag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        getCustomEffects(compoundTag, list);
        return list;
    }

    /**
     * Fills a predefined list with {@code MobEffectInstance} from a {@code CompoundTag}
     * 
     * @param compoundTag the passed {@code CompoundTag}
     * @param effectList the predefined List holding {@code MobEffectInstance}
     */
    public static void getCustomEffects(@Nullable CompoundTag compoundTag, List<MobEffectInstance> effectList) {
        if (compoundTag != null && compoundTag.contains("CustomPotionEffects", 9)) {
            ListTag listTag = compoundTag.getList("CustomPotionEffects", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                MobEffectInstance mobEffectInstance = MobEffectInstance.load(compoundTag2);
                if (mobEffectInstance != null) {
                    effectList.add(mobEffectInstance);
                }
            }
        }
    }

    /**
     * Gets the integer color of an {@code ItemStack} as defined by it's stored potion color tag
     * 
     * @param stack the passed {@code ItemStack}
     */
    public static int getColor(ItemStack stack) {
        CompoundTag compoundTag = stack.getTag();
        if (compoundTag != null && compoundTag.contains("CustomPotionColor", 99)) {
            return compoundTag.getInt("CustomPotionColor");
        } else {
            return getPotion(stack) == Potions.EMPTY ? 16253176 : getColor(getMobEffects(stack));
        }
    }

    /**
     * Gets the integer color of an {@code Potion}
     * 
     * @param potion the passed {@code Potion}
     */
    public static int getColor(Potion potion) {
        return potion == Potions.EMPTY ? 16253176 : getColor(potion.getEffects());
    }

    /**
     * Gets the merged integer color based from a {@code Collection} of {@code MobEffectInstance}
     * 
     * @param effects the passed {@code Collection} of {@code MobEffectInstance}
     */
    public static int getColor(Collection<MobEffectInstance> effects) {
        int i = 3694022;
        if (effects.isEmpty()) {
            return 3694022;
        }

        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        int j = 0;

        for (MobEffectInstance mobEffectInstance : effects) {
            if (mobEffectInstance.isVisible()) {
                int k = mobEffectInstance.getEffect().getColor();
                int l = mobEffectInstance.getAmplifier() + 1;
                f += l * (k >> 16 & 0xFF) / 255.0F;
                g += l * (k >> 8 & 0xFF) / 255.0F;
                h += l * (k >> 0 & 0xFF) / 255.0F;
                j += l;
            }
        }

        if (j == 0) {
            return 0;
        }

        f = f / j * 255.0F;
        g = g / j * 255.0F;
        h = h / j * 255.0F;
        return (int)f << 16 | (int)g << 8 | (int)h;
    }

    /**
     * Attempts to get the {@link net.minecraft.world.item.alchemy.Potion Potion} from an {@link net.minecraft.world.item.ItemStack ItemStack}.
     * If it fails, returns {@link net.minecraft.world.item.alchemy.Potions#EMPTY Potions#EMPTY}.
     * 
     * @param stack the passed {@link net.minecraft.world.item.ItemStack ItemStack}
     */
    public static Potion getPotion(ItemStack stack) {
        return getPotion(stack.getTag());
    }

    /**
     * Attempts to get the {@link net.minecraft.world.item.alchemy.Potion Potion} from a {@link net.minecraft.nbt.CompoundTag CompoundTag}.
     * If it fails, returns {@code net.minecraft.world.item.alchemy.Potions#EMPTY Potions#EMPTY}.
     * 
     * @param compoundTag the passed {@code net.minecraft.nbt.CompoundTag CompoundTag}
     */
    public static Potion getPotion(@Nullable CompoundTag compoundTag) {
        return compoundTag == null ? Potions.EMPTY : Potion.byName(compoundTag.getString("Potion"));
    }

    /**
     * Sets the {@code Potion} type to the {@code ItemStack}
     * 
     * @param stack the passed {@code ItemStack} to apply to
     * @param potion the passed {@code Potion} to use to apply to the {@code ItemStack}
     */
    public static ItemStack setPotion(ItemStack stack, Potion potion) {
        ResourceLocation resourceLocation = Registry.POTION.getKey(potion);
        if (potion == Potions.EMPTY) {
            stack.removeTagKey("Potion");
        } else {
            stack.getOrCreateTag().putString("Potion", resourceLocation.toString());
        }

        return stack;
    }

    /**
     * Sets a {@code Collection} of {@code MobEffectInstance} to a provided {@code ItemStack}'s NBT
     * 
     * @param stack the passed {@code ItemStack}
     * @param effects the passed {@code Collection} of {@code MobEffectInstance}
     */
    public static ItemStack setCustomEffects(ItemStack stack, Collection<MobEffectInstance> effects) {
        if (effects.isEmpty()) {
            return stack;
        }

        CompoundTag compoundTag = stack.getOrCreateTag();
        ListTag listTag = compoundTag.getList("CustomPotionEffects", 9);

        for (MobEffectInstance mobEffectInstance : effects) {
            listTag.add(mobEffectInstance.save(new CompoundTag()));
        }

        compoundTag.put("CustomPotionEffects", listTag);
        return stack;
    }

    /**
     * Adds the tooltip of the {@code Potion} stored on the {@code ItemStack} along a "durationFactor"
     * 
     * @param stack the passed {@code ItemStack}
     * @param tooltips the passed list of current {@code Component} tooltips
     * @param durationFactor the passed durationFactor of the {@code Potion}
     */
    public static void addPotionTooltip(ItemStack stack, List<Component> tooltips, float durationFactor) {
        List<MobEffectInstance> list = getMobEffects(stack);
        List<Pair<Attribute, AttributeModifier>> list2 = Lists.newArrayList();
        if (list.isEmpty()) {
            tooltips.add(NO_EFFECT);
        } else {
            for (MobEffectInstance mobEffectInstance : list) {
                MutableComponent mutableComponent = new TranslatableComponent(mobEffectInstance.getDescriptionId());
                MobEffect mobEffect = mobEffectInstance.getEffect();
                Map<Attribute, AttributeModifier> map = mobEffect.getAttributeModifiers();
                if (!map.isEmpty()) {
                    for (Entry<Attribute, AttributeModifier> entry : map.entrySet()) {
                        AttributeModifier attributeModifier = entry.getValue();
                        AttributeModifier attributeModifier2 = new AttributeModifier(
                            attributeModifier.getName(),
                            mobEffect.getAttributeModifierValue(mobEffectInstance.getAmplifier(), attributeModifier),
                            attributeModifier.getOperation()
                        );
                        list2.add(new Pair<>(entry.getKey(), attributeModifier2));
                    }
                }

                if (mobEffectInstance.getAmplifier() > 0) {
                    mutableComponent = new TranslatableComponent(
                        "potion.withAmplifier", mutableComponent, new TranslatableComponent("potion.potency." + mobEffectInstance.getAmplifier())
                    );
                }

                if (mobEffectInstance.getDuration() > 20) {
                    mutableComponent = new TranslatableComponent(
                        "potion.withDuration", mutableComponent, MobEffectUtil.formatDuration(mobEffectInstance, durationFactor)
                    );
                }

                tooltips.add(mutableComponent.withStyle(mobEffect.getCategory().getTooltipFormatting()));
            }
        }

        if (!list2.isEmpty()) {
            tooltips.add(TextComponent.EMPTY);
            tooltips.add(new TranslatableComponent("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

            for (Pair<Attribute, AttributeModifier> pair : list2) {
                AttributeModifier attributeModifier3 = pair.getSecond();
                double d = attributeModifier3.getAmount();
                double f;
                if (attributeModifier3.getOperation() != AttributeModifier.Operation.MULTIPLY_BASE
                    && attributeModifier3.getOperation() != AttributeModifier.Operation.MULTIPLY_TOTAL) {
                    f = attributeModifier3.getAmount();
                } else {
                    f = attributeModifier3.getAmount() * 100.0;
                }

                if (d > 0.0) {
                    tooltips.add(
                        new TranslatableComponent(
                                "attribute.modifier.plus." + attributeModifier3.getOperation().toValue(),
                                ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(f),
                                new TranslatableComponent(pair.getFirst().getDescriptionId())
                            )
                            .withStyle(ChatFormatting.BLUE)
                    );
                } else if (d < 0.0) {
                    f *= -1.0;
                    tooltips.add(
                        new TranslatableComponent(
                                "attribute.modifier.take." + attributeModifier3.getOperation().toValue(),
                                ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(f),
                                new TranslatableComponent(pair.getFirst().getDescriptionId())
                            )
                            .withStyle(ChatFormatting.RED)
                    );
                }
            }
        }
    }
}

