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
     * Creates a List of PotionEffect from data on the passed ItemStack's NBTTagCompound.
     */
    public static List<MobEffectInstance> getMobEffects(ItemStack stack) {
        return getAllEffects(stack.getTag());
    }

    public static List<MobEffectInstance> getAllEffects(Potion potion, Collection<MobEffectInstance> effects) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(potion.getEffects());
        list.addAll(effects);
        return list;
    }

    /**
     * Creates a list of PotionEffect from data on a NBTTagCompound.
     */
    public static List<MobEffectInstance> getAllEffects(@Nullable CompoundTag tag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(getPotion(tag).getEffects());
        getCustomEffects(tag, list);
        return list;
    }

    public static List<MobEffectInstance> getCustomEffects(ItemStack item) {
        return getCustomEffects(item.getTag());
    }

    public static List<MobEffectInstance> getCustomEffects(@Nullable CompoundTag tag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        getCustomEffects(tag, list);
        return list;
    }

    public static void getCustomEffects(@Nullable CompoundTag tag, List<MobEffectInstance> effectList) {
        if (tag != null && tag.contains("CustomPotionEffects", 9)) {
            ListTag listTag = tag.getList("CustomPotionEffects", 10);

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag = listTag.getCompound(i);
                MobEffectInstance mobEffectInstance = MobEffectInstance.load(compoundTag);
                if (mobEffectInstance != null) {
                    effectList.add(mobEffectInstance);
                }
            }
        }
    }

    public static int getColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains("CustomPotionColor", 99)) {
            return compoundTag.getInt("CustomPotionColor");
        } else {
            return getPotion(itemStack) == Potions.EMPTY ? 16253176 : getColor(getMobEffects(itemStack));
        }
    }

    public static int getColor(Potion potion) {
        return potion == Potions.EMPTY ? 16253176 : getColor(potion.getEffects());
    }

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

    public static Potion getPotion(ItemStack item) {
        return getPotion(item.getTag());
    }

    /**
     * If no correct potion is found, returns the default one : PotionTypes.water
     */
    public static Potion getPotion(@Nullable CompoundTag tag) {
        return tag == null ? Potions.EMPTY : Potion.byName(tag.getString("Potion"));
    }

    public static ItemStack setPotion(ItemStack item, Potion potion) {
        ResourceLocation resourceLocation = Registry.POTION.getKey(potion);
        if (potion == Potions.EMPTY) {
            item.removeTagKey("Potion");
        } else {
            item.getOrCreateTag().putString("Potion", resourceLocation.toString());
        }

        return item;
    }

    public static ItemStack setCustomEffects(ItemStack item, Collection<MobEffectInstance> effects) {
        if (effects.isEmpty()) {
            return item;
        }

        CompoundTag compoundTag = item.getOrCreateTag();
        ListTag listTag = compoundTag.getList("CustomPotionEffects", 9);

        for (MobEffectInstance mobEffectInstance : effects) {
            listTag.add(mobEffectInstance.save(new CompoundTag()));
        }

        compoundTag.put("CustomPotionEffects", listTag);
        return item;
    }

    public static void addPotionTooltip(ItemStack item, List<Component> lores, float durationFactor) {
        List<MobEffectInstance> list = getMobEffects(item);
        List<Pair<Attribute, AttributeModifier>> list2 = Lists.newArrayList();
        if (list.isEmpty()) {
            lores.add(NO_EFFECT);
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

                lores.add(mutableComponent.withStyle(mobEffect.getCategory().getTooltipFormatting()));
            }
        }

        if (!list2.isEmpty()) {
            lores.add(TextComponent.EMPTY);
            lores.add(new TranslatableComponent("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));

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
                    lores.add(
                        new TranslatableComponent(
                                "attribute.modifier.plus." + attributeModifier3.getOperation().toValue(),
                                ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(f),
                                new TranslatableComponent(pair.getFirst().getDescriptionId())
                            )
                            .withStyle(ChatFormatting.BLUE)
                    );
                } else if (d < 0.0) {
                    f *= -1.0;
                    lores.add(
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

