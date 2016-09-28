package net.minecraft.potion;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.Pair;

public class PotionUtils {
    public static List<StatusEffectInstance> getPotionEffects(ItemStack itemStack) {
        return getPotionEffects(itemStack.getNbt());
    }

    public static List<StatusEffectInstance> getPotionEffects(Potion potion, Collection<StatusEffectInstance> collection) {
        List<StatusEffectInstance> list = Lists.newArrayList();
        list.addAll(potion.getEffects());
        list.addAll(collection);
        return list;
    }

    public static List<StatusEffectInstance> getPotionEffects(@Nullable NbtCompound nbtCompound) {
        List<StatusEffectInstance> list = Lists.newArrayList();
        list.addAll(getPotion(nbtCompound).getEffects());
        getPotionEffects(nbtCompound, list);
        return list;
    }

    public static List<StatusEffectInstance> getCustomPotionEffects(ItemStack itemStack) {
        return getCustomPotionEffects(itemStack.getNbt());
    }

    public static List<StatusEffectInstance> getCustomPotionEffects(@Nullable NbtCompound nbtCompound) {
        List<StatusEffectInstance> list = Lists.newArrayList();
        getPotionEffects(nbtCompound, list);
        return list;
    }

    public static void getPotionEffects(@Nullable NbtCompound nbtCompound, List<StatusEffectInstance> list) {
        if (nbtCompound != null && nbtCompound.contains("CustomPotionEffects", 9)) {
            NbtList nbtList = nbtCompound.getList("CustomPotionEffects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound2);
                if (statusEffectInstance != null) {
                    list.add(statusEffectInstance);
                }
            }
        }
    }

    public static int getColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null && nbtCompound.contains("CustomPotionColor", 99)) {
            return nbtCompound.getInt("CustomPotionColor");
        } else {
            return getPotion(itemStack) == Potions.EMPTY ? 16253176 : getColor(getPotionEffects(itemStack));
        }
    }

    public static int getColor(Potion potion) {
        return potion == Potions.EMPTY ? 16253176 : getColor(potion.getEffects());
    }

    public static int getColor(Collection<StatusEffectInstance> collection) {
        int i = 3694022;
        if (collection.isEmpty()) {
            return 3694022;
        }

        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        int j = 0;

        for (StatusEffectInstance statusEffectInstance : collection) {
            if (statusEffectInstance.hasParticles()) {
                int k = statusEffectInstance.getEffect().getPotionColor();
                int l = statusEffectInstance.getAmplifier() + 1;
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

    public static Potion getPotion(ItemStack itemStack) {
        return getPotion(itemStack.getNbt());
    }

    public static Potion getPotion(@Nullable NbtCompound nbtCompound) {
        return nbtCompound == null ? Potions.EMPTY : Potion.get(nbtCompound.getString("Potion"));
    }

    public static ItemStack setPotion(ItemStack itemStack, Potion potion) {
        Identifier identifier = Potion.REGISTRY.getKey(potion);
        if (potion == Potions.EMPTY) {
            if (itemStack.hasNbt()) {
                NbtCompound nbtCompound = itemStack.getNbt();
                nbtCompound.remove("Potion");
                if (nbtCompound.isEmpty()) {
                    itemStack.setNbt(null);
                }
            }
        } else {
            NbtCompound nbtCompound2 = itemStack.hasNbt() ? itemStack.getNbt() : new NbtCompound();
            nbtCompound2.putString("Potion", identifier.toString());
            itemStack.setNbt(nbtCompound2);
        }

        return itemStack;
    }

    public static ItemStack setCustomPotionEffects(ItemStack itemStack, Collection<StatusEffectInstance> collection) {
        if (collection.isEmpty()) {
            return itemStack;
        }

        NbtCompound nbtCompound = (NbtCompound)Objects.firstNonNull(itemStack.getNbt(), new NbtCompound());
        NbtList nbtList = nbtCompound.getList("CustomPotionEffects", 9);

        for (StatusEffectInstance statusEffectInstance : collection) {
            nbtList.addElement(statusEffectInstance.toNbt(new NbtCompound()));
        }

        nbtCompound.put("CustomPotionEffects", nbtList);
        itemStack.setNbt(nbtCompound);
        return itemStack;
    }

    @Environment(EnvType.CLIENT)
    public static void buildTooltip(ItemStack itemStack, List<String> list, float f) {
        List<StatusEffectInstance> list2 = getPotionEffects(itemStack);
        List<Pair<String, AttributeModifier>> list3 = Lists.newArrayList();
        if (list2.isEmpty()) {
            String string = I18n.translate("effect.none").trim();
            list.add(Formatting.GRAY + string);
        } else {
            for (StatusEffectInstance statusEffectInstance : list2) {
                String string2 = I18n.translate(statusEffectInstance.getName()).trim();
                StatusEffect statusEffect = statusEffectInstance.getEffect();
                Map<EntityAttribute, AttributeModifier> map = statusEffect.getModifiers();
                if (!map.isEmpty()) {
                    for (Entry<EntityAttribute, AttributeModifier> entry : map.entrySet()) {
                        AttributeModifier attributeModifier = entry.getValue();
                        AttributeModifier attributeModifier2 = new AttributeModifier(
                            attributeModifier.getName(),
                            statusEffect.getModifier(statusEffectInstance.getAmplifier(), attributeModifier),
                            attributeModifier.getOperation()
                        );
                        list3.add(new Pair<>(entry.getKey().getName(), attributeModifier2));
                    }
                }

                if (statusEffectInstance.getAmplifier() > 0) {
                    string2 = string2 + " " + I18n.translate("potion.potency." + statusEffectInstance.getAmplifier()).trim();
                }

                if (statusEffectInstance.getDuration() > 20) {
                    string2 = string2 + " (" + StatusEffect.getDurationString(statusEffectInstance, f) + ")";
                }

                if (statusEffect.isHarmful()) {
                    list.add(Formatting.RED + string2);
                } else {
                    list.add(Formatting.BLUE + string2);
                }
            }
        }

        if (!list3.isEmpty()) {
            list.add("");
            list.add(Formatting.DARK_PURPLE + I18n.translate("potion.whenDrank"));

            for (Pair<String, AttributeModifier> pair : list3) {
                AttributeModifier attributeModifier3 = pair.getRight();
                double d = attributeModifier3.get();
                double g;
                if (attributeModifier3.getOperation() != 1 && attributeModifier3.getOperation() != 2) {
                    g = attributeModifier3.get();
                } else {
                    g = attributeModifier3.get() * 100.0;
                }

                if (d > 0.0) {
                    list.add(
                        Formatting.BLUE
                            + I18n.translate(
                                "attribute.modifier.plus." + attributeModifier3.getOperation(),
                                ItemStack.MODIFIER_FORMAT.format(g),
                                I18n.translate("attribute.name." + pair.getLeft())
                            )
                    );
                } else if (d < 0.0) {
                    g *= -1.0;
                    list.add(
                        Formatting.RED
                            + I18n.translate(
                                "attribute.modifier.take." + attributeModifier3.getOperation(),
                                ItemStack.MODIFIER_FORMAT.format(g),
                                I18n.translate("attribute.name." + pair.getLeft())
                            )
                    );
                }
            }
        }
    }
}

