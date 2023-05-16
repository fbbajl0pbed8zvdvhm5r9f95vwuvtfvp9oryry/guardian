package net.minecraft.server.commands;

import com.google.common.collect.Maps;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.armortrim.TrimPatterns;
import net.minecraft.world.level.Level;

public class SpawnArmorTrimsCommand {
    private static final Map<Pair<ArmorMaterial, EquipmentSlot>, Item> MATERIAL_AND_SLOT_TO_ITEM = (Map)Util.make(Maps.newHashMap(), (hashMap) -> {
        hashMap.put(Pair.of(ArmorMaterials.CHAIN, EquipmentSlot.HEAD), Items.CHAINMAIL_HELMET);
        hashMap.put(Pair.of(ArmorMaterials.CHAIN, EquipmentSlot.CHEST), Items.CHAINMAIL_CHESTPLATE);
        hashMap.put(Pair.of(ArmorMaterials.CHAIN, EquipmentSlot.LEGS), Items.CHAINMAIL_LEGGINGS);
        hashMap.put(Pair.of(ArmorMaterials.CHAIN, EquipmentSlot.FEET), Items.CHAINMAIL_BOOTS);
        hashMap.put(Pair.of(ArmorMaterials.IRON, EquipmentSlot.HEAD), Items.IRON_HELMET);
        hashMap.put(Pair.of(ArmorMaterials.IRON, EquipmentSlot.CHEST), Items.IRON_CHESTPLATE);
        hashMap.put(Pair.of(ArmorMaterials.IRON, EquipmentSlot.LEGS), Items.IRON_LEGGINGS);
        hashMap.put(Pair.of(ArmorMaterials.IRON, EquipmentSlot.FEET), Items.IRON_BOOTS);
        hashMap.put(Pair.of(ArmorMaterials.GOLD, EquipmentSlot.HEAD), Items.GOLDEN_HELMET);
        hashMap.put(Pair.of(ArmorMaterials.GOLD, EquipmentSlot.CHEST), Items.GOLDEN_CHESTPLATE);
        hashMap.put(Pair.of(ArmorMaterials.GOLD, EquipmentSlot.LEGS), Items.GOLDEN_LEGGINGS);
        hashMap.put(Pair.of(ArmorMaterials.GOLD, EquipmentSlot.FEET), Items.GOLDEN_BOOTS);
        hashMap.put(Pair.of(ArmorMaterials.NETHERITE, EquipmentSlot.HEAD), Items.NETHERITE_HELMET);
        hashMap.put(Pair.of(ArmorMaterials.NETHERITE, EquipmentSlot.CHEST), Items.NETHERITE_CHESTPLATE);
        hashMap.put(Pair.of(ArmorMaterials.NETHERITE, EquipmentSlot.LEGS), Items.NETHERITE_LEGGINGS);
        hashMap.put(Pair.of(ArmorMaterials.NETHERITE, EquipmentSlot.FEET), Items.NETHERITE_BOOTS);
        hashMap.put(Pair.of(ArmorMaterials.DIAMOND, EquipmentSlot.HEAD), Items.DIAMOND_HELMET);
        hashMap.put(Pair.of(ArmorMaterials.DIAMOND, EquipmentSlot.CHEST), Items.DIAMOND_CHESTPLATE);
        hashMap.put(Pair.of(ArmorMaterials.DIAMOND, EquipmentSlot.LEGS), Items.DIAMOND_LEGGINGS);
        hashMap.put(Pair.of(ArmorMaterials.DIAMOND, EquipmentSlot.FEET), Items.DIAMOND_BOOTS);
        hashMap.put(Pair.of(ArmorMaterials.TURTLE, EquipmentSlot.HEAD), Items.TURTLE_HELMET);
    });
    private static final List<ResourceKey<TrimPattern>> VANILLA_TRIM_PATTERNS;
    private static final List<ResourceKey<TrimMaterial>> VANILLA_TRIM_MATERIALS;
    private static final ToIntFunction<ResourceKey<TrimPattern>> TRIM_PATTERN_ORDER;
    private static final ToIntFunction<ResourceKey<TrimMaterial>> TRIM_MATERIAL_ORDER;

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("spawn_armor_trims").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).executes((commandContext) -> {
            return spawnArmorTrims((CommandSourceStack)commandContext.getSource(), ((CommandSourceStack)commandContext.getSource()).getPlayerOrException());
        }));
    }

    private static int spawnArmorTrims(CommandSourceStack commandSourceStack, Player player) {
        Level level = player.level();
        NonNullList<ArmorTrim> nonNullList = NonNullList.create();
        Registry<TrimPattern> registry = level.registryAccess().registryOrThrow(Registries.TRIM_PATTERN);
        Registry<TrimMaterial> registry2 = level.registryAccess().registryOrThrow(Registries.TRIM_MATERIAL);
        registry.stream().sorted(Comparator.comparing((trimPattern) -> {
            return TRIM_PATTERN_ORDER.applyAsInt((ResourceKey)registry.getResourceKey(trimPattern).orElse((Object)null));
        })).forEachOrdered((trimPattern) -> {
            registry2.stream().sorted(Comparator.comparing((trimMaterial) -> {
                return TRIM_MATERIAL_ORDER.applyAsInt((ResourceKey)registry2.getResourceKey(trimMaterial).orElse((Object)null));
            })).forEachOrdered((trimMaterial) -> {
                nonNullList.add(new ArmorTrim(registry2.wrapAsHolder(trimMaterial), registry.wrapAsHolder(trimPattern)));
            });
        });
        BlockPos blockPos = player.blockPosition().relative((Direction)player.getDirection(), 5);
        int i = ArmorMaterials.values().length - 1;
        double d = 3.0;
        int j = 0;
        int k = 0;

        for(Iterator var12 = nonNullList.iterator(); var12.hasNext(); ++j) {
            ArmorTrim armorTrim = (ArmorTrim)var12.next();
            ArmorMaterials[] var14 = ArmorMaterials.values();
            int var15 = var14.length;

            for(int var16 = 0; var16 < var15; ++var16) {
                ArmorMaterial armorMaterial = var14[var16];
                if (armorMaterial != ArmorMaterials.LEATHER) {
                    double e = (double)blockPos.getX() + 0.5 - (double)(j % registry2.size()) * 3.0;
                    double f = (double)blockPos.getY() + 0.5 + (double)(k % i) * 3.0;
                    double g = (double)blockPos.getZ() + 0.5 + (double)(j / registry2.size() * 10);
                    ArmorStand armorStand = new ArmorStand(level, e, f, g);
                    armorStand.setYRot(180.0F);
                    armorStand.setNoGravity(true);
                    EquipmentSlot[] var25 = EquipmentSlot.values();
                    int var26 = var25.length;

                    for(int var27 = 0; var27 < var26; ++var27) {
                        EquipmentSlot equipmentSlot = var25[var27];
                        Item item = (Item)MATERIAL_AND_SLOT_TO_ITEM.get(Pair.of(armorMaterial, equipmentSlot));
                        if (item != null) {
                            ItemStack itemStack = new ItemStack(item);
                            ArmorTrim.setTrim(level.registryAccess(), itemStack, armorTrim);
                            armorStand.setItemSlot(equipmentSlot, itemStack);
                            if (item instanceof ArmorItem) {
                                ArmorItem armorItem = (ArmorItem)item;
                                if (armorItem.getMaterial() == ArmorMaterials.TURTLE) {
                                    armorStand.setCustomName(((TrimPattern)armorTrim.pattern().value()).copyWithStyle(armorTrim.material()).copy().append(" ").append(((TrimMaterial)armorTrim.material().value()).description()));
                                    armorStand.setCustomNameVisible(true);
                                    continue;
                                }
                            }

                            armorStand.setInvisible(true);
                        }
                    }

                    level.addFreshEntity(armorStand);
                    ++k;
                }
            }
        }

        commandSourceStack.sendSuccess(() -> {
            return Component.literal("Armorstands with trimmed armor spawned around you");
        }, true);
        return 1;
    }

    static {
        VANILLA_TRIM_PATTERNS = List.of(TrimPatterns.SENTRY, TrimPatterns.DUNE, TrimPatterns.COAST, TrimPatterns.WILD, TrimPatterns.WARD, TrimPatterns.EYE, TrimPatterns.VEX, TrimPatterns.TIDE, TrimPatterns.SNOUT, TrimPatterns.RIB, TrimPatterns.SPIRE, TrimPatterns.WAYFINDER, TrimPatterns.SHAPER, TrimPatterns.SILENCE, TrimPatterns.RAISER, TrimPatterns.HOST);
        VANILLA_TRIM_MATERIALS = List.of(TrimMaterials.QUARTZ, TrimMaterials.IRON, TrimMaterials.NETHERITE, TrimMaterials.REDSTONE, TrimMaterials.COPPER, TrimMaterials.GOLD, TrimMaterials.EMERALD, TrimMaterials.DIAMOND, TrimMaterials.LAPIS, TrimMaterials.AMETHYST);
        TRIM_PATTERN_ORDER = Util.createIndexLookup(VANILLA_TRIM_PATTERNS);
        TRIM_MATERIAL_ORDER = Util.createIndexLookup(VANILLA_TRIM_MATERIALS);
    }
}

