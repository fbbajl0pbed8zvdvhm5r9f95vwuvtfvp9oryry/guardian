package net.minecraft.world.item.alchemy;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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
    private static final Component NO_EFFECT;

    public static List<MobEffectInstance> getMobEffects(ItemStack itemStack) {
        return getAllEffects(itemStack.getTag());
    }

    public static List<MobEffectInstance> getAllEffects(Potion potion, Collection<MobEffectInstance> collection) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(potion.getEffects());
        list.addAll(collection);
        return list;
    }

    public static List<MobEffectInstance> getAllEffects(@Nullable CompoundTag compoundTag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        list.addAll(getPotion(compoundTag).getEffects());
        getCustomEffects(compoundTag, list);
        return list;
    }

    public static List<MobEffectInstance> getCustomEffects(ItemStack itemStack) {
        return getCustomEffects(itemStack.getTag());
    }

    public static List<MobEffectInstance> getCustomEffects(@Nullable CompoundTag compoundTag) {
        List<MobEffectInstance> list = Lists.newArrayList();
        getCustomEffects(compoundTag, list);
        return list;
    }

    public static void getCustomEffects(@Nullable CompoundTag compoundTag, List<MobEffectInstance> list) {
        if (compoundTag != null && compoundTag.contains("CustomPotionEffects", 9)) {
            ListTag listTag = compoundTag.getList("CustomPotionEffects", 10);

            for(int i = 0; i < listTag.size(); ++i) {
                CompoundTag compoundTag2 = listTag.getCompound(i);
                MobEffectInstance mobEffectInstance = MobEffectInstance.load(compoundTag2);
                if (mobEffectInstance != null) {
                    list.add(mobEffectInstance);
                }
            }
        }

    }

    public static int getColor(ItemStack itemStack) {
        CompoundTag compoundTag = itemStack.getTag();
        if (compoundTag != null && compoundTag.contains("CustomPotionColor", 99)) {
            return compoundTag.getInt("CustomPotionColor");
        } else {
            return getPotion(itemStack) == Potions.EMPTY ? 16253176 : getColor((Collection)getMobEffects(itemStack));
        }
    }

    public static int getColor(Potion potion) {
        return potion == Potions.EMPTY ? 16253176 : getColor((Collection)potion.getEffects());
    }

    public static int getColor(Collection<MobEffectInstance> collection) {
        int i = 3694022;
        if (collection.isEmpty()) {
            return 3694022;
        } else {
            float f = 0.0F;
            float g = 0.0F;
            float h = 0.0F;
            int j = 0;
            Iterator var6 = collection.iterator();

            while(var6.hasNext()) {
                MobEffectInstance mobEffectInstance = (MobEffectInstance)var6.next();
                if (mobEffectInstance.isVisible()) {
                    int k = mobEffectInstance.getEffect().getColor();
                    int l = mobEffectInstance.getAmplifier() + 1;
                    f += (float)(l * (k >> 16 & 255)) / 255.0F;
                    g += (float)(l * (k >> 8 & 255)) / 255.0F;
                    h += (float)(l * (k >> 0 & 255)) / 255.0F;
                    j += l;
                }
            }

            if (j == 0) {
                return 0;
            } else {
                f = f / (float)j * 255.0F;
                g = g / (float)j * 255.0F;
                h = h / (float)j * 255.0F;
                return (int)f << 16 | (int)g << 8 | (int)h;
            }
        }
    }

    public static Potion getPotion(ItemStack itemStack) {
        return getPotion(itemStack.getTag());
    }

    public static Potion getPotion(@Nullable CompoundTag compoundTag) {
        return compoundTag == null ? Potions.EMPTY : Potion.byName(compoundTag.getString("Potion"));
    }

    public static ItemStack setPotion(ItemStack itemStack, Potion potion) {
        ResourceLocation resourceLocation = BuiltInRegistries.POTION.getKey(potion);
        if (potion == Potions.EMPTY) {
            itemStack.removeTagKey("Potion");
        } else {
            itemStack.getOrCreateTag().putString("Potion", resourceLocation.toString());
        }

        return itemStack;
    }

    public static ItemStack setCustomEffects(ItemStack itemStack, Collection<MobEffectInstance> collection) {
        if (collection.isEmpty()) {
            return itemStack;
        } else {
            CompoundTag compoundTag = itemStack.getOrCreateTag();
            ListTag listTag = compoundTag.getList("CustomPotionEffects", 9);
            Iterator var4 = collection.iterator();

            while(var4.hasNext()) {
                MobEffectInstance mobEffectInstance = (MobEffectInstance)var4.next();
                listTag.add(mobEffectInstance.save(new CompoundTag()));
            }

            compoundTag.put("CustomPotionEffects", listTag);
            return itemStack;
        }
    }

    public static void addPotionTooltip(ItemStack itemStack, List<Component> list, float f) {
        addPotionTooltip(getMobEffects(itemStack), list, f);
    }

    public static void addPotionTooltip(List<MobEffectInstance> list, List<Component> list2, float f) {
        List<Pair<Attribute, AttributeModifier>> list3 = Lists.newArrayList();
        Iterator var4;
        MutableComponent mutableComponent;
        MobEffect mobEffect;
        if (list.isEmpty()) {
            list2.add(NO_EFFECT);
        } else {
            for(var4 = list.iterator(); var4.hasNext(); list2.add(mutableComponent.withStyle(mobEffect.getCategory().getTooltipFormatting()))) {
                MobEffectInstance mobEffectInstance = (MobEffectInstance)var4.next();
                mutableComponent = Component.translatable(mobEffectInstance.getDescriptionId());
                mobEffect = mobEffectInstance.getEffect();
                Map<Attribute, AttributeModifier> map = mobEffect.getAttributeModifiers();
                if (!map.isEmpty()) {
                    Iterator var9 = map.entrySet().iterator();

                    while(var9.hasNext()) {
                        Map.Entry<Attribute, AttributeModifier> entry = (Map.Entry)var9.next();
                        AttributeModifier attributeModifier = (AttributeModifier)entry.getValue();
                        AttributeModifier attributeModifier2 = new AttributeModifier(attributeModifier.getName(), mobEffect.getAttributeModifierValue(mobEffectInstance.getAmplifier(), attributeModifier), attributeModifier.getOperation());
                        list3.add(new Pair((Attribute)entry.getKey(), attributeModifier2));
                    }
                }

                if (mobEffectInstance.getAmplifier() > 0) {
                    mutableComponent = Component.translatable("potion.withAmplifier", mutableComponent, Component.translatable("potion.potency." + mobEffectInstance.getAmplifier()));
                }

                if (mobEffectInstance.getDuration() > 20) {
                    mutableComponent = Component.translatable("potion.withDuration", mutableComponent, MobEffectUtil.formatDuration(mobEffectInstance, f));
                }
            }
        }

        if (!list3.isEmpty()) {
            list2.add(CommonComponents.EMPTY);
            list2.add(Component.translatable("potion.whenDrank").withStyle(ChatFormatting.DARK_PURPLE));
            var4 = list3.iterator();

            while(var4.hasNext()) {
                Pair<Attribute, AttributeModifier> pair = (Pair)var4.next();
                AttributeModifier attributeModifier3 = (AttributeModifier)pair.getSecond();
                double d = attributeModifier3.getAmount();
                double g;
                if (attributeModifier3.getOperation() != AttributeModifier.Operation.MULTIPLY_BASE && attributeModifier3.getOperation() != AttributeModifier.Operation.MULTIPLY_TOTAL) {
                    g = attributeModifier3.getAmount();
                } else {
                    g = attributeModifier3.getAmount() * 100.0;
                }

                if (d > 0.0) {
                    list2.add(Component.translatable("attribute.modifier.plus." + attributeModifier3.getOperation().toValue(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(g), Component.translatable(((Attribute)pair.getFirst()).getDescriptionId())).withStyle(ChatFormatting.BLUE));
                } else if (d < 0.0) {
                    g *= -1.0;
                    list2.add(Component.translatable("attribute.modifier.take." + attributeModifier3.getOperation().toValue(), ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(g), Component.translatable(((Attribute)pair.getFirst()).getDescriptionId())).withStyle(ChatFormatting.RED));
                }
            }
        }

    }

    static {
        NO_EFFECT = Component.translatable("effect.none").withStyle(ChatFormatting.GRAY);
    }
}

