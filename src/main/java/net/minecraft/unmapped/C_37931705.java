package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;

public class C_37931705 extends C_78351241 {
    private static final Map<String, String> f_65640279 = Maps.newHashMap();
    private static final Set<String> f_13991146 = f_65640279.keySet()
        .stream()
        .map(string -> string.substring(0, string.indexOf(46)))
        .collect(Collectors.toSet());
    private static final Set<String> f_15672338 = Sets.newHashSet(
        "minecraft:bow",
        "minecraft:carrot_on_a_stick",
        "minecraft:chainmail_boots",
        "minecraft:chainmail_chestplate",
        "minecraft:chainmail_helmet",
        "minecraft:chainmail_leggings",
        "minecraft:diamond_axe",
        "minecraft:diamond_boots",
        "minecraft:diamond_chestplate",
        "minecraft:diamond_helmet",
        "minecraft:diamond_hoe",
        "minecraft:diamond_leggings",
        "minecraft:diamond_pickaxe",
        "minecraft:diamond_shovel",
        "minecraft:diamond_sword",
        "minecraft:elytra",
        "minecraft:fishing_rod",
        "minecraft:flint_and_steel",
        "minecraft:golden_axe",
        "minecraft:golden_boots",
        "minecraft:golden_chestplate",
        "minecraft:golden_helmet",
        "minecraft:golden_hoe",
        "minecraft:golden_leggings",
        "minecraft:golden_pickaxe",
        "minecraft:golden_shovel",
        "minecraft:golden_sword",
        "minecraft:iron_axe",
        "minecraft:iron_boots",
        "minecraft:iron_chestplate",
        "minecraft:iron_helmet",
        "minecraft:iron_hoe",
        "minecraft:iron_leggings",
        "minecraft:iron_pickaxe",
        "minecraft:iron_shovel",
        "minecraft:iron_sword",
        "minecraft:leather_boots",
        "minecraft:leather_chestplate",
        "minecraft:leather_helmet",
        "minecraft:leather_leggings",
        "minecraft:shears",
        "minecraft:shield",
        "minecraft:stone_axe",
        "minecraft:stone_hoe",
        "minecraft:stone_pickaxe",
        "minecraft:stone_shovel",
        "minecraft:stone_sword",
        "minecraft:wooden_axe",
        "minecraft:wooden_hoe",
        "minecraft:wooden_pickaxe",
        "minecraft:wooden_shovel",
        "minecraft:wooden_sword"
    );

    public C_37931705(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        C_16776919 c_16776919 = this.m_72622138();
        C_50967849<?> c_50967849 = c_16776919.m_12844247(C_17592268.f_31537164);
        C_50967849<?> c_509678492 = c_50967849.m_14105428("tag");
        C_82644596<NbtCompound> c_82644596 = C_17592268.m_30097819().m_83153719();
        C_82644596<C_16692459<String, String>> c_826445962 = C_17592268.m_30143339("id", C_17592268.m_65684056("item_name", C_17592268.m_73240577()));
        C_82644596<?> c_826445963 = C_17592268.m_30143339("tag", c_509678492);
        return this.m_72574737("ItemInstanceTheFlatteningFix", c_50967849, c_32811432 -> {
            Optional<C_16692459<String, String>> optional = c_32811432.m_76937684(c_826445962);
            if (!optional.isPresent()) {
                return c_32811432;
            }

            C_32811432<?> c_328114322 = c_32811432;
            NbtCompound nbtCompound = c_32811432.m_13619890(c_82644596);
            int i = nbtCompound.getInt("Damage");
            String string = m_24001424(optional.get().m_43755248(), i);
            if (string != null) {
                c_328114322 = c_328114322.m_57521111(c_826445962, C_16692459.m_80240729("id", string));
            }

            if (f_15672338.contains(optional.get().m_43755248())) {
                C_32811432<?> c_328114323 = c_32811432.m_30808008(c_826445963);
                NbtCompound nbtCompound2 = c_328114323.m_13619890(c_82644596);
                nbtCompound2.putInt("Damage", i);
                c_328114322 = c_328114322.m_95699255(c_826445963, c_328114323.m_57521111(c_82644596, nbtCompound2));
            }

            nbtCompound.remove("Damage");
            return c_328114322.m_57521111(c_82644596, nbtCompound);
        });
    }

    @Nullable
    public static String m_24001424(@Nullable String string, int i) {
        if (f_13991146.contains(string)) {
            String string2 = f_65640279.get(string + '.' + i);
            return string2 == null ? f_65640279.get(string + ".0") : string2;
        } else {
            return null;
        }
    }

    static {
        f_65640279.put("minecraft:stone.0", "minecraft:stone");
        f_65640279.put("minecraft:stone.1", "minecraft:granite");
        f_65640279.put("minecraft:stone.2", "minecraft:polished_granite");
        f_65640279.put("minecraft:stone.3", "minecraft:diorite");
        f_65640279.put("minecraft:stone.4", "minecraft:polished_diorite");
        f_65640279.put("minecraft:stone.5", "minecraft:andesite");
        f_65640279.put("minecraft:stone.6", "minecraft:polished_andesite");
        f_65640279.put("minecraft:dirt.0", "minecraft:dirt");
        f_65640279.put("minecraft:dirt.1", "minecraft:coarse_dirt");
        f_65640279.put("minecraft:dirt.2", "minecraft:podzol");
        f_65640279.put("minecraft:leaves.0", "minecraft:oak_leaves");
        f_65640279.put("minecraft:leaves.1", "minecraft:spruce_leaves");
        f_65640279.put("minecraft:leaves.2", "minecraft:birch_leaves");
        f_65640279.put("minecraft:leaves.3", "minecraft:jungle_leaves");
        f_65640279.put("minecraft:leaves2.0", "minecraft:acacia_leaves");
        f_65640279.put("minecraft:leaves2.1", "minecraft:dark_oak_leaves");
        f_65640279.put("minecraft:log.0", "minecraft:oak_log");
        f_65640279.put("minecraft:log.1", "minecraft:spruce_log");
        f_65640279.put("minecraft:log.2", "minecraft:birch_log");
        f_65640279.put("minecraft:log.3", "minecraft:jungle_log");
        f_65640279.put("minecraft:log2.0", "minecraft:acacia_log");
        f_65640279.put("minecraft:log2.1", "minecraft:dark_oak_log");
        f_65640279.put("minecraft:sapling.0", "minecraft:oak_sapling");
        f_65640279.put("minecraft:sapling.1", "minecraft:spruce_sapling");
        f_65640279.put("minecraft:sapling.2", "minecraft:birch_sapling");
        f_65640279.put("minecraft:sapling.3", "minecraft:jungle_sapling");
        f_65640279.put("minecraft:sapling.4", "minecraft:acacia_sapling");
        f_65640279.put("minecraft:sapling.5", "minecraft:dark_oak_sapling");
        f_65640279.put("minecraft:planks.0", "minecraft:oak_planks");
        f_65640279.put("minecraft:planks.1", "minecraft:spruce_planks");
        f_65640279.put("minecraft:planks.2", "minecraft:birch_planks");
        f_65640279.put("minecraft:planks.3", "minecraft:jungle_planks");
        f_65640279.put("minecraft:planks.4", "minecraft:acacia_planks");
        f_65640279.put("minecraft:planks.5", "minecraft:dark_oak_planks");
        f_65640279.put("minecraft:sand.0", "minecraft:sand");
        f_65640279.put("minecraft:sand.1", "minecraft:red_sand");
        f_65640279.put("minecraft:quartz_block.0", "minecraft:quartz_block");
        f_65640279.put("minecraft:quartz_block.1", "minecraft:chiseled_quartz_block");
        f_65640279.put("minecraft:quartz_block.2", "minecraft:quartz_pillar");
        f_65640279.put("minecraft:anvil.0", "minecraft:anvil");
        f_65640279.put("minecraft:anvil.1", "minecraft:chipped_anvil");
        f_65640279.put("minecraft:anvil.2", "minecraft:damaged_anvil");
        f_65640279.put("minecraft:wool.0", "minecraft:white_wool");
        f_65640279.put("minecraft:wool.1", "minecraft:orange_wool");
        f_65640279.put("minecraft:wool.2", "minecraft:magenta_wool");
        f_65640279.put("minecraft:wool.3", "minecraft:light_blue_wool");
        f_65640279.put("minecraft:wool.4", "minecraft:yellow_wool");
        f_65640279.put("minecraft:wool.5", "minecraft:lime_wool");
        f_65640279.put("minecraft:wool.6", "minecraft:pink_wool");
        f_65640279.put("minecraft:wool.7", "minecraft:gray_wool");
        f_65640279.put("minecraft:wool.8", "minecraft:light_gray_wool");
        f_65640279.put("minecraft:wool.9", "minecraft:cyan_wool");
        f_65640279.put("minecraft:wool.10", "minecraft:purple_wool");
        f_65640279.put("minecraft:wool.11", "minecraft:blue_wool");
        f_65640279.put("minecraft:wool.12", "minecraft:brown_wool");
        f_65640279.put("minecraft:wool.13", "minecraft:green_wool");
        f_65640279.put("minecraft:wool.14", "minecraft:red_wool");
        f_65640279.put("minecraft:wool.15", "minecraft:black_wool");
        f_65640279.put("minecraft:carpet.0", "minecraft:white_carpet");
        f_65640279.put("minecraft:carpet.1", "minecraft:orange_carpet");
        f_65640279.put("minecraft:carpet.2", "minecraft:magenta_carpet");
        f_65640279.put("minecraft:carpet.3", "minecraft:light_blue_carpet");
        f_65640279.put("minecraft:carpet.4", "minecraft:yellow_carpet");
        f_65640279.put("minecraft:carpet.5", "minecraft:lime_carpet");
        f_65640279.put("minecraft:carpet.6", "minecraft:pink_carpet");
        f_65640279.put("minecraft:carpet.7", "minecraft:gray_carpet");
        f_65640279.put("minecraft:carpet.8", "minecraft:light_gray_carpet");
        f_65640279.put("minecraft:carpet.9", "minecraft:cyan_carpet");
        f_65640279.put("minecraft:carpet.10", "minecraft:purple_carpet");
        f_65640279.put("minecraft:carpet.11", "minecraft:blue_carpet");
        f_65640279.put("minecraft:carpet.12", "minecraft:brown_carpet");
        f_65640279.put("minecraft:carpet.13", "minecraft:green_carpet");
        f_65640279.put("minecraft:carpet.14", "minecraft:red_carpet");
        f_65640279.put("minecraft:carpet.15", "minecraft:black_carpet");
        f_65640279.put("minecraft:stained_hardened_clay.0", "minecraft:white_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.1", "minecraft:orange_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.2", "minecraft:magenta_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.3", "minecraft:light_blue_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.4", "minecraft:yellow_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.5", "minecraft:lime_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.6", "minecraft:pink_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.7", "minecraft:gray_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.8", "minecraft:light_gray_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.9", "minecraft:cyan_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.10", "minecraft:purple_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.11", "minecraft:blue_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.12", "minecraft:brown_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.13", "minecraft:green_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.14", "minecraft:red_terracotta");
        f_65640279.put("minecraft:stained_hardened_clay.15", "minecraft:black_terracotta");
        f_65640279.put("minecraft:silver_glazed_terracotta.0", "minecraft:light_gray_glazed_terracotta");
        f_65640279.put("minecraft:stained_glass.0", "minecraft:white_stained_glass");
        f_65640279.put("minecraft:stained_glass.1", "minecraft:orange_stained_glass");
        f_65640279.put("minecraft:stained_glass.2", "minecraft:magenta_stained_glass");
        f_65640279.put("minecraft:stained_glass.3", "minecraft:light_blue_stained_glass");
        f_65640279.put("minecraft:stained_glass.4", "minecraft:yellow_stained_glass");
        f_65640279.put("minecraft:stained_glass.5", "minecraft:lime_stained_glass");
        f_65640279.put("minecraft:stained_glass.6", "minecraft:pink_stained_glass");
        f_65640279.put("minecraft:stained_glass.7", "minecraft:gray_stained_glass");
        f_65640279.put("minecraft:stained_glass.8", "minecraft:light_gray_stained_glass");
        f_65640279.put("minecraft:stained_glass.9", "minecraft:cyan_stained_glass");
        f_65640279.put("minecraft:stained_glass.10", "minecraft:purple_stained_glass");
        f_65640279.put("minecraft:stained_glass.11", "minecraft:blue_stained_glass");
        f_65640279.put("minecraft:stained_glass.12", "minecraft:brown_stained_glass");
        f_65640279.put("minecraft:stained_glass.13", "minecraft:green_stained_glass");
        f_65640279.put("minecraft:stained_glass.14", "minecraft:red_stained_glass");
        f_65640279.put("minecraft:stained_glass.15", "minecraft:black_stained_glass");
        f_65640279.put("minecraft:stained_glass_pane.0", "minecraft:white_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.1", "minecraft:orange_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.2", "minecraft:magenta_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.3", "minecraft:light_blue_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.4", "minecraft:yellow_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.5", "minecraft:lime_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.6", "minecraft:pink_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.7", "minecraft:gray_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.8", "minecraft:light_gray_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.9", "minecraft:cyan_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.10", "minecraft:purple_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.11", "minecraft:blue_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.12", "minecraft:brown_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.13", "minecraft:green_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.14", "minecraft:red_stained_glass_pane");
        f_65640279.put("minecraft:stained_glass_pane.15", "minecraft:black_stained_glass_pane");
        f_65640279.put("minecraft:prismarine.0", "minecraft:prismarine");
        f_65640279.put("minecraft:prismarine.1", "minecraft:prismarine_bricks");
        f_65640279.put("minecraft:prismarine.2", "minecraft:dark_prismarine");
        f_65640279.put("minecraft:concrete.0", "minecraft:white_concrete");
        f_65640279.put("minecraft:concrete.1", "minecraft:orange_concrete");
        f_65640279.put("minecraft:concrete.2", "minecraft:magenta_concrete");
        f_65640279.put("minecraft:concrete.3", "minecraft:light_blue_concrete");
        f_65640279.put("minecraft:concrete.4", "minecraft:yellow_concrete");
        f_65640279.put("minecraft:concrete.5", "minecraft:lime_concrete");
        f_65640279.put("minecraft:concrete.6", "minecraft:pink_concrete");
        f_65640279.put("minecraft:concrete.7", "minecraft:gray_concrete");
        f_65640279.put("minecraft:concrete.8", "minecraft:light_gray_concrete");
        f_65640279.put("minecraft:concrete.9", "minecraft:cyan_concrete");
        f_65640279.put("minecraft:concrete.10", "minecraft:purple_concrete");
        f_65640279.put("minecraft:concrete.11", "minecraft:blue_concrete");
        f_65640279.put("minecraft:concrete.12", "minecraft:brown_concrete");
        f_65640279.put("minecraft:concrete.13", "minecraft:green_concrete");
        f_65640279.put("minecraft:concrete.14", "minecraft:red_concrete");
        f_65640279.put("minecraft:concrete.15", "minecraft:black_concrete");
        f_65640279.put("minecraft:concrete_powder.0", "minecraft:white_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.1", "minecraft:orange_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.2", "minecraft:magenta_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.3", "minecraft:light_blue_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.4", "minecraft:yellow_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.5", "minecraft:lime_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.6", "minecraft:pink_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.7", "minecraft:gray_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.8", "minecraft:light_gray_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.9", "minecraft:cyan_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.10", "minecraft:purple_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.11", "minecraft:blue_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.12", "minecraft:brown_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.13", "minecraft:green_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.14", "minecraft:red_concrete_powder");
        f_65640279.put("minecraft:concrete_powder.15", "minecraft:black_concrete_powder");
        f_65640279.put("minecraft:cobblestone_wall.0", "minecraft:cobblestone_wall");
        f_65640279.put("minecraft:cobblestone_wall.1", "minecraft:mossy_cobblestone_wall");
        f_65640279.put("minecraft:sandstone.0", "minecraft:sandstone");
        f_65640279.put("minecraft:sandstone.1", "minecraft:chiseled_sandstone");
        f_65640279.put("minecraft:sandstone.2", "minecraft:cut_sandstone");
        f_65640279.put("minecraft:red_sandstone.0", "minecraft:red_sandstone");
        f_65640279.put("minecraft:red_sandstone.1", "minecraft:chiseled_red_sandstone");
        f_65640279.put("minecraft:red_sandstone.2", "minecraft:cut_red_sandstone");
        f_65640279.put("minecraft:stonebrick.0", "minecraft:stone_bricks");
        f_65640279.put("minecraft:stonebrick.1", "minecraft:mossy_stone_bricks");
        f_65640279.put("minecraft:stonebrick.2", "minecraft:cracked_stone_bricks");
        f_65640279.put("minecraft:stonebrick.3", "minecraft:chiseled_stone_bricks");
        f_65640279.put("minecraft:monster_egg.0", "minecraft:infested_stone");
        f_65640279.put("minecraft:monster_egg.1", "minecraft:infested_cobblestone");
        f_65640279.put("minecraft:monster_egg.2", "minecraft:infested_stone_bricks");
        f_65640279.put("minecraft:monster_egg.3", "minecraft:infested_mossy_stone_bricks");
        f_65640279.put("minecraft:monster_egg.4", "minecraft:infested_cracked_stone_bricks");
        f_65640279.put("minecraft:monster_egg.5", "minecraft:infested_chiseled_stone_bricks");
        f_65640279.put("minecraft:yellow_flower.0", "minecraft:dandelion");
        f_65640279.put("minecraft:red_flower.0", "minecraft:poppy");
        f_65640279.put("minecraft:red_flower.1", "minecraft:blue_orchid");
        f_65640279.put("minecraft:red_flower.2", "minecraft:allium");
        f_65640279.put("minecraft:red_flower.3", "minecraft:azure_bluet");
        f_65640279.put("minecraft:red_flower.4", "minecraft:red_tulip");
        f_65640279.put("minecraft:red_flower.5", "minecraft:orange_tulip");
        f_65640279.put("minecraft:red_flower.6", "minecraft:white_tulip");
        f_65640279.put("minecraft:red_flower.7", "minecraft:pink_tulip");
        f_65640279.put("minecraft:red_flower.8", "minecraft:oxeye_daisy");
        f_65640279.put("minecraft:double_plant.0", "minecraft:sunflower");
        f_65640279.put("minecraft:double_plant.1", "minecraft:lilac");
        f_65640279.put("minecraft:double_plant.2", "minecraft:tall_grass");
        f_65640279.put("minecraft:double_plant.3", "minecraft:large_fern");
        f_65640279.put("minecraft:double_plant.4", "minecraft:rose_bush");
        f_65640279.put("minecraft:double_plant.5", "minecraft:peony");
        f_65640279.put("minecraft:deadbush.0", "minecraft:dead_bush");
        f_65640279.put("minecraft:tallgrass.0", "minecraft:dead_bush");
        f_65640279.put("minecraft:tallgrass.1", "minecraft:grass");
        f_65640279.put("minecraft:tallgrass.2", "minecraft:fern");
        f_65640279.put("minecraft:sponge.0", "minecraft:sponge");
        f_65640279.put("minecraft:sponge.1", "minecraft:wet_sponge");
        f_65640279.put("minecraft:purpur_slab.0", "minecraft:purpur_slab");
        f_65640279.put("minecraft:stone_slab.0", "minecraft:stone_slab");
        f_65640279.put("minecraft:stone_slab.1", "minecraft:sandstone_slab");
        f_65640279.put("minecraft:stone_slab.2", "minecraft:petrified_oak_slab");
        f_65640279.put("minecraft:stone_slab.3", "minecraft:cobblestone_slab");
        f_65640279.put("minecraft:stone_slab.4", "minecraft:brick_slab");
        f_65640279.put("minecraft:stone_slab.5", "minecraft:stone_brick_slab");
        f_65640279.put("minecraft:stone_slab.6", "minecraft:nether_brick_slab");
        f_65640279.put("minecraft:stone_slab.7", "minecraft:quartz_slab");
        f_65640279.put("minecraft:stone_slab2.0", "minecraft:red_sandstone_slab");
        f_65640279.put("minecraft:wooden_slab.0", "minecraft:oak_slab");
        f_65640279.put("minecraft:wooden_slab.1", "minecraft:spruce_slab");
        f_65640279.put("minecraft:wooden_slab.2", "minecraft:birch_slab");
        f_65640279.put("minecraft:wooden_slab.3", "minecraft:jungle_slab");
        f_65640279.put("minecraft:wooden_slab.4", "minecraft:acacia_slab");
        f_65640279.put("minecraft:wooden_slab.5", "minecraft:dark_oak_slab");
        f_65640279.put("minecraft:coal.0", "minecraft:coal");
        f_65640279.put("minecraft:coal.1", "minecraft:charcoal");
        f_65640279.put("minecraft:fish.0", "minecraft:cod");
        f_65640279.put("minecraft:fish.1", "minecraft:salmon");
        f_65640279.put("minecraft:fish.2", "minecraft:clownfish");
        f_65640279.put("minecraft:fish.3", "minecraft:pufferfish");
        f_65640279.put("minecraft:cooked_fish.0", "minecraft:cooked_cod");
        f_65640279.put("minecraft:cooked_fish.1", "minecraft:cooked_salmon");
        f_65640279.put("minecraft:skull.0", "minecraft:skeleton_skull");
        f_65640279.put("minecraft:skull.1", "minecraft:wither_skeleton_skull");
        f_65640279.put("minecraft:skull.2", "minecraft:zombie_head");
        f_65640279.put("minecraft:skull.3", "minecraft:player_head");
        f_65640279.put("minecraft:skull.4", "minecraft:creeper_head");
        f_65640279.put("minecraft:skull.5", "minecraft:dragon_head");
        f_65640279.put("minecraft:golden_apple.0", "minecraft:golden_apple");
        f_65640279.put("minecraft:golden_apple.1", "minecraft:enchanted_golden_apple");
        f_65640279.put("minecraft:fireworks.0", "minecraft:firework_rocket");
        f_65640279.put("minecraft:firework_charge.0", "minecraft:firework_star");
        f_65640279.put("minecraft:dye.0", "minecraft:ink_sac");
        f_65640279.put("minecraft:dye.1", "minecraft:rose_red");
        f_65640279.put("minecraft:dye.2", "minecraft:cactus_green");
        f_65640279.put("minecraft:dye.3", "minecraft:cocoa_beans");
        f_65640279.put("minecraft:dye.4", "minecraft:lapis_lazuli");
        f_65640279.put("minecraft:dye.5", "minecraft:purple_dye");
        f_65640279.put("minecraft:dye.6", "minecraft:cyan_dye");
        f_65640279.put("minecraft:dye.7", "minecraft:light_gray_dye");
        f_65640279.put("minecraft:dye.8", "minecraft:gray_dye");
        f_65640279.put("minecraft:dye.9", "minecraft:pink_dye");
        f_65640279.put("minecraft:dye.10", "minecraft:lime_dye");
        f_65640279.put("minecraft:dye.11", "minecraft:dandelion_yellow");
        f_65640279.put("minecraft:dye.12", "minecraft:light_blue_dye");
        f_65640279.put("minecraft:dye.13", "minecraft:magenta_dye");
        f_65640279.put("minecraft:dye.14", "minecraft:orange_dye");
        f_65640279.put("minecraft:dye.15", "minecraft:bone_meal");
        f_65640279.put("minecraft:silver_shulker_box.0", "minecraft:light_gray_shulker_box");
        f_65640279.put("minecraft:fence.0", "minecraft:oak_fence");
        f_65640279.put("minecraft:fence_gate.0", "minecraft:oak_fence_gate");
        f_65640279.put("minecraft:wooden_door.0", "minecraft:oak_door");
        f_65640279.put("minecraft:boat.0", "minecraft:oak_boat");
        f_65640279.put("minecraft:lit_pumpkin.0", "minecraft:jack_o_lantern");
        f_65640279.put("minecraft:pumpkin.0", "minecraft:carved_pumpkin");
        f_65640279.put("minecraft:trapdoor.0", "minecraft:oak_trapdoor");
        f_65640279.put("minecraft:nether_brick.0", "minecraft:nether_bricks");
        f_65640279.put("minecraft:red_nether_brick.0", "minecraft:red_nether_bricks");
        f_65640279.put("minecraft:netherbrick.0", "minecraft:nether_brick");
        f_65640279.put("minecraft:wooden_button.0", "minecraft:oak_button");
        f_65640279.put("minecraft:wooden_pressure_plate.0", "minecraft:oak_pressure_plate");
        f_65640279.put("minecraft:noteblock.0", "minecraft:note_block");
        f_65640279.put("minecraft:bed.0", "minecraft:white_bed");
        f_65640279.put("minecraft:bed.1", "minecraft:orange_bed");
        f_65640279.put("minecraft:bed.2", "minecraft:magenta_bed");
        f_65640279.put("minecraft:bed.3", "minecraft:light_blue_bed");
        f_65640279.put("minecraft:bed.4", "minecraft:yellow_bed");
        f_65640279.put("minecraft:bed.5", "minecraft:lime_bed");
        f_65640279.put("minecraft:bed.6", "minecraft:pink_bed");
        f_65640279.put("minecraft:bed.7", "minecraft:gray_bed");
        f_65640279.put("minecraft:bed.8", "minecraft:light_gray_bed");
        f_65640279.put("minecraft:bed.9", "minecraft:cyan_bed");
        f_65640279.put("minecraft:bed.10", "minecraft:purple_bed");
        f_65640279.put("minecraft:bed.11", "minecraft:blue_bed");
        f_65640279.put("minecraft:bed.12", "minecraft:brown_bed");
        f_65640279.put("minecraft:bed.13", "minecraft:green_bed");
        f_65640279.put("minecraft:bed.14", "minecraft:red_bed");
        f_65640279.put("minecraft:bed.15", "minecraft:black_bed");
        f_65640279.put("minecraft:banner.15", "minecraft:white_banner");
        f_65640279.put("minecraft:banner.14", "minecraft:orange_banner");
        f_65640279.put("minecraft:banner.13", "minecraft:magenta_banner");
        f_65640279.put("minecraft:banner.12", "minecraft:light_blue_banner");
        f_65640279.put("minecraft:banner.11", "minecraft:yellow_banner");
        f_65640279.put("minecraft:banner.10", "minecraft:lime_banner");
        f_65640279.put("minecraft:banner.9", "minecraft:pink_banner");
        f_65640279.put("minecraft:banner.8", "minecraft:gray_banner");
        f_65640279.put("minecraft:banner.7", "minecraft:light_gray_banner");
        f_65640279.put("minecraft:banner.6", "minecraft:cyan_banner");
        f_65640279.put("minecraft:banner.5", "minecraft:purple_banner");
        f_65640279.put("minecraft:banner.4", "minecraft:blue_banner");
        f_65640279.put("minecraft:banner.3", "minecraft:brown_banner");
        f_65640279.put("minecraft:banner.2", "minecraft:green_banner");
        f_65640279.put("minecraft:banner.1", "minecraft:red_banner");
        f_65640279.put("minecraft:banner.0", "minecraft:black_banner");
        f_65640279.put("minecraft:grass.0", "minecraft:grass_block");
        f_65640279.put("minecraft:brick_block.0", "minecraft:bricks");
        f_65640279.put("minecraft:end_bricks.0", "minecraft:end_stone_bricks");
        f_65640279.put("minecraft:golden_rail.0", "minecraft:powered_rail");
        f_65640279.put("minecraft:magma.0", "minecraft:magma_block");
        f_65640279.put("minecraft:quartz_ore.0", "minecraft:nether_quartz_ore");
        f_65640279.put("minecraft:reeds.0", "minecraft:sugar_cane");
        f_65640279.put("minecraft:slime.0", "minecraft:slime_block");
        f_65640279.put("minecraft:stone_stairs.0", "minecraft:cobblestone_stairs");
        f_65640279.put("minecraft:waterlily.0", "minecraft:lily_pad");
        f_65640279.put("minecraft:web.0", "minecraft:cobweb");
        f_65640279.put("minecraft:snow.0", "minecraft:snow_block");
        f_65640279.put("minecraft:snow_layer.0", "minecraft:snow");
        f_65640279.put("minecraft:record_11.0", "minecraft:music_disc_11");
        f_65640279.put("minecraft:record_13.0", "minecraft:music_disc_13");
        f_65640279.put("minecraft:record_blocks.0", "minecraft:music_disc_blocks");
        f_65640279.put("minecraft:record_cat.0", "minecraft:music_disc_cat");
        f_65640279.put("minecraft:record_chirp.0", "minecraft:music_disc_chirp");
        f_65640279.put("minecraft:record_far.0", "minecraft:music_disc_far");
        f_65640279.put("minecraft:record_mall.0", "minecraft:music_disc_mall");
        f_65640279.put("minecraft:record_mellohi.0", "minecraft:music_disc_mellohi");
        f_65640279.put("minecraft:record_stal.0", "minecraft:music_disc_stal");
        f_65640279.put("minecraft:record_strad.0", "minecraft:music_disc_strad");
        f_65640279.put("minecraft:record_wait.0", "minecraft:music_disc_wait");
        f_65640279.put("minecraft:record_ward.0", "minecraft:music_disc_ward");
    }
}

