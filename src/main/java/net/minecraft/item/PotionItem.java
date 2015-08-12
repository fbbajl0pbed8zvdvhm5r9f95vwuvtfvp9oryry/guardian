package net.minecraft.item;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.resource.Identifier;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.util.Pair;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class PotionItem extends Item {
    public PotionItem() {
        this.setMaxStackSize(1);
        this.setHasCustomData(true);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    public static List<StatusEffectInstance> getPotionEffects(ItemStack itemStack) {
        List<StatusEffectInstance> list = Lists.newArrayList();
        list.addAll(getPotion(itemStack).getEffects());
        if (itemStack.hasNbt() && itemStack.getNbt().contains("CustomPotionEffects", 9)) {
            NbtList nbtList = itemStack.getNbt().getList("CustomPotionEffects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound);
                if (statusEffectInstance != null) {
                    list.add(statusEffectInstance);
                }
            }
        }

        return list;
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, LivingEntity livingEntity) {
        PlayerEntity playerEntity = livingEntity instanceof PlayerEntity ? (PlayerEntity)livingEntity : null;
        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        if (!world.isClient) {
            for (StatusEffectInstance statusEffectInstance : getPotionEffects(itemStack)) {
                livingEntity.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
            }
        }

        if (playerEntity != null) {
            playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        }

        if (playerEntity == null || !playerEntity.abilities.creativeMode) {
            if (itemStack.size <= 0) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }

            if (playerEntity != null) {
                playerEntity.inventory.addItem(new ItemStack(Items.GLASS_BOTTLE));
            }
        }

        return itemStack;
    }

    @Override
    public int getUseDuration(ItemStack itemStack) {
        return 32;
    }

    @Override
    public UseAction getUseAction(ItemStack itemStack) {
        return UseAction.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.setHandInUse(interactionHand);
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return i > 0 ? 16777215 : getColor(getPotionEffects(itemStack));
    }

    @Environment(EnvType.CLIENT)
    public static int getColor(Potion potion) {
        return getColor(potion.getEffects());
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

    @Override
    public String getName(ItemStack itemStack) {
        return I18n.translate(getPotion(itemStack).getName());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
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
                    string2 = string2 + " (" + this.m_59939637(statusEffectInstance) + ")";
                }

                if (statusEffect.isHarmful()) {
                    list.add(Formatting.RED + string2);
                } else {
                    list.add(Formatting.GRAY + string2);
                }
            }
        }

        if (!list3.isEmpty()) {
            list.add("");
            list.add(Formatting.DARK_PURPLE + I18n.translate("potion.whenDrank"));

            for (Pair<String, AttributeModifier> pair : list3) {
                AttributeModifier attributeModifier3 = pair.getRight();
                double d = attributeModifier3.get();
                double f;
                if (attributeModifier3.getOperation() != 1 && attributeModifier3.getOperation() != 2) {
                    f = attributeModifier3.get();
                } else {
                    f = attributeModifier3.get() * 100.0;
                }

                if (d > 0.0) {
                    list.add(
                        Formatting.BLUE
                            + I18n.translate(
                                "attribute.modifier.plus." + attributeModifier3.getOperation(),
                                ItemStack.MODIFIER_FORMAT.format(f),
                                I18n.translate("attribute.name." + pair.getLeft())
                            )
                    );
                } else if (d < 0.0) {
                    f *= -1.0;
                    list.add(
                        Formatting.RED
                            + I18n.translate(
                                "attribute.modifier.take." + attributeModifier3.getOperation(),
                                ItemStack.MODIFIER_FORMAT.format(f),
                                I18n.translate("attribute.name." + pair.getLeft())
                            )
                    );
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    protected String m_59939637(StatusEffectInstance statusEffectInstance) {
        return StatusEffect.getDurationString(statusEffectInstance, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return !getPotionEffects(itemStack).isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (Potion potion : Potion.REGISTRY) {
            list.add(setPotion(new ItemStack(item), potion));
        }
    }

    public static Potion getPotion(ItemStack itemStack) {
        return !itemStack.hasNbt() ? Potions.WATER : Potion.get(itemStack.getNbt().getString("Potion"));
    }

    public static ItemStack setPotion(ItemStack itemStack, Potion potion) {
        Identifier identifier = Potion.REGISTRY.getKey(potion);
        if (identifier != null) {
            NbtCompound nbtCompound = itemStack.hasNbt() ? itemStack.getNbt() : new NbtCompound();
            nbtCompound.putString("Potion", identifier.toString());
            itemStack.setNbt(nbtCompound);
        }

        return itemStack;
    }
}

