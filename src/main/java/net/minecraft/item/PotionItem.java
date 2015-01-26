package net.minecraft.item;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttribute;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.world.World;

public class PotionItem extends Item {
    private Map<Integer, List<StatusEffectInstance>> potionEffectsByMetadataCache = Maps.newHashMap();
    private static final Map<List<StatusEffectInstance>, Integer> ITEM_STACKS = Maps.newLinkedHashMap();

    public PotionItem() {
        this.setMaxStackSize(1);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.BREWING);
    }

    public List<StatusEffectInstance> getPotionEffects(ItemStack itemStack) {
        if (itemStack.hasNbt() && itemStack.getNbt().contains("CustomPotionEffects", 9)) {
            List<StatusEffectInstance> list2 = Lists.newArrayList();
            NbtList nbtList = itemStack.getNbt().getList("CustomPotionEffects", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound = nbtList.getCompound(i);
                StatusEffectInstance statusEffectInstance = StatusEffectInstance.fromNbt(nbtCompound);
                if (statusEffectInstance != null) {
                    list2.add(statusEffectInstance);
                }
            }

            return list2;
        } else {
            List<StatusEffectInstance> list = this.potionEffectsByMetadataCache.get(itemStack.getMetadata());
            if (list == null) {
                list = PotionHelper.getStatusEffects(itemStack.getMetadata(), false);
                this.potionEffectsByMetadataCache.put(itemStack.getMetadata(), list);
            }

            return list;
        }
    }

    public List<StatusEffectInstance> getPotionEffects(int i) {
        List<StatusEffectInstance> list = this.potionEffectsByMetadataCache.get(i);
        if (list == null) {
            list = PotionHelper.getStatusEffects(i, false);
            this.potionEffectsByMetadataCache.put(i, list);
        }

        return list;
    }

    @Override
    public ItemStack finishUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (!playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        if (!world.isClient) {
            List<StatusEffectInstance> list = this.getPotionEffects(itemStack);
            if (list != null) {
                for (StatusEffectInstance statusEffectInstance : list) {
                    playerEntity.addStatusEffect(new StatusEffectInstance(statusEffectInstance));
                }
            }
        }

        playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
        if (!playerEntity.abilities.creativeMode) {
            if (itemStack.size <= 0) {
                return new ItemStack(Items.GLASS_BOTTLE);
            }

            playerEntity.inventory.addItem(new ItemStack(Items.GLASS_BOTTLE));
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
    public ItemStack startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        if (isSplashPotion(itemStack.getMetadata())) {
            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            world.playSound((Entity)playerEntity, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
            if (!world.isClient) {
                world.addEntity(new PotionEntity(world, playerEntity, itemStack));
            }

            playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            return itemStack;
        } else {
            playerEntity.setItemInUse(itemStack, this.getUseDuration(itemStack));
            return itemStack;
        }
    }

    public static boolean isSplashPotion(int i) {
        return (i & 16384) != 0;
    }

    @Environment(EnvType.CLIENT)
    public int getPotionColor(int i) {
        return PotionHelper.getColor(i, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return i > 0 ? 16777215 : this.getPotionColor(itemStack.getMetadata());
    }

    @Environment(EnvType.CLIENT)
    public boolean hasInstantPotionEffect(int i) {
        List<StatusEffectInstance> list = this.getPotionEffects(i);
        if (list != null && !list.isEmpty()) {
            for (StatusEffectInstance statusEffectInstance : list) {
                if (StatusEffect.BY_ID[statusEffectInstance.getId()].isInstant()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Override
    public String getName(ItemStack itemStack) {
        if (itemStack.getMetadata() == 0) {
            return I18n.translate("item.emptyPotion.name").trim();
        }

        String string = "";
        if (isSplashPotion(itemStack.getMetadata())) {
            string = I18n.translate("potion.prefix.grenade").trim() + " ";
        }

        List<StatusEffectInstance> list = Items.POTION.getPotionEffects(itemStack);
        if (list != null && !list.isEmpty()) {
            String string2 = list.get(0).getName();
            string2 = string2 + ".postfix";
            return string + I18n.translate(string2).trim();
        } else {
            String string3 = PotionHelper.getPrefix(itemStack.getMetadata());
            return I18n.translate(string3).trim() + " " + super.getName(itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        if (itemStack.getMetadata() != 0) {
            List<StatusEffectInstance> list2 = Items.POTION.getPotionEffects(itemStack);
            Multimap<String, AttributeModifier> multimap = HashMultimap.create();
            if (list2 != null && !list2.isEmpty()) {
                for (StatusEffectInstance statusEffectInstance : list2) {
                    String string = I18n.translate(statusEffectInstance.getName()).trim();
                    StatusEffect statusEffect = StatusEffect.BY_ID[statusEffectInstance.getId()];
                    Map<EntityAttribute, AttributeModifier> map = statusEffect.getModifiers();
                    if (map != null && map.size() > 0) {
                        for (Entry<EntityAttribute, AttributeModifier> entry : map.entrySet()) {
                            AttributeModifier attributeModifier = entry.getValue();
                            AttributeModifier attributeModifier2 = new AttributeModifier(
                                attributeModifier.getName(),
                                statusEffect.getModifier(statusEffectInstance.getAmplifier(), attributeModifier),
                                attributeModifier.getOperation()
                            );
                            multimap.put(entry.getKey().getName(), attributeModifier2);
                        }
                    }

                    if (statusEffectInstance.getAmplifier() > 0) {
                        string = string + " " + I18n.translate("potion.potency." + statusEffectInstance.getAmplifier()).trim();
                    }

                    if (statusEffectInstance.getDuration() > 20) {
                        string = string + " (" + StatusEffect.getDurationString(statusEffectInstance) + ")";
                    }

                    if (statusEffect.isHarmful()) {
                        list.add(Formatting.RED + string);
                    } else {
                        list.add(Formatting.GRAY + string);
                    }
                }
            } else {
                String string2 = I18n.translate("potion.empty").trim();
                list.add(Formatting.GRAY + string2);
            }

            if (!multimap.isEmpty()) {
                list.add("");
                list.add(Formatting.DARK_PURPLE + I18n.translate("potion.effects.whenDrank"));

                for (Entry<String, AttributeModifier> entry2 : multimap.entries()) {
                    AttributeModifier attributeModifier3 = entry2.getValue();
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
                                    I18n.translate("attribute.name." + entry2.getKey())
                                )
                        );
                    } else if (d < 0.0) {
                        f *= -1.0;
                        list.add(
                            Formatting.RED
                                + I18n.translate(
                                    "attribute.modifier.take." + attributeModifier3.getOperation(),
                                    ItemStack.MODIFIER_FORMAT.format(f),
                                    I18n.translate("attribute.name." + entry2.getKey())
                                )
                        );
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        List<StatusEffectInstance> list = this.getPotionEffects(itemStack);
        return list != null && !list.isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        super.addToCreativeMenu(item, creativeModeTab, list);
        if (ITEM_STACKS.isEmpty()) {
            for (int i = 0; i <= 15; i++) {
                for (int j = 0; j <= 1; j++) {
                    int k = i;
                    if (j == 0) {
                        k |= 8192;
                    } else {
                        k |= 16384;
                    }

                    for (int l = 0; l <= 2; l++) {
                        int m = k;
                        if (l != 0) {
                            if (l == 1) {
                                m |= 32;
                            } else if (l == 2) {
                                m |= 64;
                            }
                        }

                        List<StatusEffectInstance> list2 = PotionHelper.getStatusEffects(m, false);
                        if (list2 != null && !list2.isEmpty()) {
                            ITEM_STACKS.put(list2, m);
                        }
                    }
                }
            }
        }

        for (int n : ITEM_STACKS.values()) {
            list.add(new ItemStack(item, 1, n));
        }
    }
}

