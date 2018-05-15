package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;

public class C_0029341 extends C_2182729 {
    private static final Map<String, Integer> f_2585231 = Maps.newHashMap();

    public C_0029341(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    public static int m_6113505(String string) {
        Integer integer = f_2585231.get(string);
        return integer == null ? 0 : integer;
    }

    private NbtCompound m_4289616(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:falling_block".equals(string)) {
            int i;
            if (nbtCompound.contains("Block", 8)) {
                i = m_6113505(nbtCompound.getString("Block"));
                nbtCompound.remove("Block");
            } else if (nbtCompound.contains("TileID", 99)) {
                i = nbtCompound.getInt("TileID");
                nbtCompound.remove("TileID");
            } else {
                i = nbtCompound.getByte("Tile") & 255;
                nbtCompound.remove("Tile");
            }

            int l = nbtCompound.getByte("Data") & 15;
            nbtCompound.remove("Data");
            nbtCompound.put("BlockState", C_2770879.m_4384087(i << 4 | l));
        } else if ("minecraft:enderman".equals(string)) {
            int m;
            if (nbtCompound.contains("carried", 8)) {
                m = m_6113505(nbtCompound.getString("carried"));
            } else {
                m = nbtCompound.getShort("carried");
            }

            nbtCompound.remove("carried");
            int o = nbtCompound.getShort("carriedData") & 15;
            nbtCompound.remove("carriedData");
            nbtCompound.put("carriedBlockState", C_2770879.m_4384087(m << 4 | o));
        } else if (!"minecraft:arrow".equals(string) && !"minecraft:spectral_arrow".equals(string)) {
            if ((
                    "minecraft:commandblock_minecart".equals(string)
                        || "minecraft:minecart".equals(string)
                        || "minecraft:chest_minecart".equals(string)
                        || "minecraft:furnace_minecart".equals(string)
                        || "minecraft:tnt_minecart".equals(string)
                        || "minecraft:hopper_minecart".equals(string)
                        || "minecraft:spawner_minecart".equals(string)
                )
                && nbtCompound.getBoolean("CustomDisplayTile")) {
                int s;
                if (nbtCompound.contains("DisplayTile", 8)) {
                    s = m_6113505(nbtCompound.getString("DisplayTile"));
                } else {
                    s = nbtCompound.getInt("DisplayTile");
                }

                nbtCompound.remove("DisplayTile");
                int u = nbtCompound.getInt("DisplayData") & 15;
                nbtCompound.remove("DisplayData");
                nbtCompound.put("DisplayState", C_2770879.m_4384087(s << 4 | u));
            }
        } else {
            int p;
            if (nbtCompound.contains("inTile", 8)) {
                p = m_6113505(nbtCompound.getString("inTile"));
            } else {
                p = nbtCompound.getByte("inTile") & 255;
            }

            nbtCompound.remove("inTile");
            int r = nbtCompound.getByte("inData") & 15;
            nbtCompound.remove("inData");
            nbtCompound.put("inBlockState", C_2770879.m_4384087(p << 4 | r));
        }

        return nbtCompound;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_1648932);
        C_9475358<?> c_94753582 = this.m_5723448().m_2073957(C_3580359.f_1648932);
        return this.m_0921830(
            "EntityBlockStateFix",
            c_9475358,
            c_94753582,
            c_2062529 -> c_94753582.m_9921340(this.m_4289616((NbtCompound)c_2062529.m_0909115(new NbtEnd())))
                .m_2074969()
                .orElseThrow(() -> new IllegalStateException("Could not parse new entity"))
        );
    }

    static {
        f_2585231.put("minecraft:air", 0);
        f_2585231.put("minecraft:stone", 1);
        f_2585231.put("minecraft:grass", 2);
        f_2585231.put("minecraft:dirt", 3);
        f_2585231.put("minecraft:cobblestone", 4);
        f_2585231.put("minecraft:planks", 5);
        f_2585231.put("minecraft:sapling", 6);
        f_2585231.put("minecraft:bedrock", 7);
        f_2585231.put("minecraft:flowing_water", 8);
        f_2585231.put("minecraft:water", 9);
        f_2585231.put("minecraft:flowing_lava", 10);
        f_2585231.put("minecraft:lava", 11);
        f_2585231.put("minecraft:sand", 12);
        f_2585231.put("minecraft:gravel", 13);
        f_2585231.put("minecraft:gold_ore", 14);
        f_2585231.put("minecraft:iron_ore", 15);
        f_2585231.put("minecraft:coal_ore", 16);
        f_2585231.put("minecraft:log", 17);
        f_2585231.put("minecraft:leaves", 18);
        f_2585231.put("minecraft:sponge", 19);
        f_2585231.put("minecraft:glass", 20);
        f_2585231.put("minecraft:lapis_ore", 21);
        f_2585231.put("minecraft:lapis_block", 22);
        f_2585231.put("minecraft:dispenser", 23);
        f_2585231.put("minecraft:sandstone", 24);
        f_2585231.put("minecraft:noteblock", 25);
        f_2585231.put("minecraft:bed", 26);
        f_2585231.put("minecraft:golden_rail", 27);
        f_2585231.put("minecraft:detector_rail", 28);
        f_2585231.put("minecraft:sticky_piston", 29);
        f_2585231.put("minecraft:web", 30);
        f_2585231.put("minecraft:tallgrass", 31);
        f_2585231.put("minecraft:deadbush", 32);
        f_2585231.put("minecraft:piston", 33);
        f_2585231.put("minecraft:piston_head", 34);
        f_2585231.put("minecraft:wool", 35);
        f_2585231.put("minecraft:piston_extension", 36);
        f_2585231.put("minecraft:yellow_flower", 37);
        f_2585231.put("minecraft:red_flower", 38);
        f_2585231.put("minecraft:brown_mushroom", 39);
        f_2585231.put("minecraft:red_mushroom", 40);
        f_2585231.put("minecraft:gold_block", 41);
        f_2585231.put("minecraft:iron_block", 42);
        f_2585231.put("minecraft:double_stone_slab", 43);
        f_2585231.put("minecraft:stone_slab", 44);
        f_2585231.put("minecraft:brick_block", 45);
        f_2585231.put("minecraft:tnt", 46);
        f_2585231.put("minecraft:bookshelf", 47);
        f_2585231.put("minecraft:mossy_cobblestone", 48);
        f_2585231.put("minecraft:obsidian", 49);
        f_2585231.put("minecraft:torch", 50);
        f_2585231.put("minecraft:fire", 51);
        f_2585231.put("minecraft:mob_spawner", 52);
        f_2585231.put("minecraft:oak_stairs", 53);
        f_2585231.put("minecraft:chest", 54);
        f_2585231.put("minecraft:redstone_wire", 55);
        f_2585231.put("minecraft:diamond_ore", 56);
        f_2585231.put("minecraft:diamond_block", 57);
        f_2585231.put("minecraft:crafting_table", 58);
        f_2585231.put("minecraft:wheat", 59);
        f_2585231.put("minecraft:farmland", 60);
        f_2585231.put("minecraft:furnace", 61);
        f_2585231.put("minecraft:lit_furnace", 62);
        f_2585231.put("minecraft:standing_sign", 63);
        f_2585231.put("minecraft:wooden_door", 64);
        f_2585231.put("minecraft:ladder", 65);
        f_2585231.put("minecraft:rail", 66);
        f_2585231.put("minecraft:stone_stairs", 67);
        f_2585231.put("minecraft:wall_sign", 68);
        f_2585231.put("minecraft:lever", 69);
        f_2585231.put("minecraft:stone_pressure_plate", 70);
        f_2585231.put("minecraft:iron_door", 71);
        f_2585231.put("minecraft:wooden_pressure_plate", 72);
        f_2585231.put("minecraft:redstone_ore", 73);
        f_2585231.put("minecraft:lit_redstone_ore", 74);
        f_2585231.put("minecraft:unlit_redstone_torch", 75);
        f_2585231.put("minecraft:redstone_torch", 76);
        f_2585231.put("minecraft:stone_button", 77);
        f_2585231.put("minecraft:snow_layer", 78);
        f_2585231.put("minecraft:ice", 79);
        f_2585231.put("minecraft:snow", 80);
        f_2585231.put("minecraft:cactus", 81);
        f_2585231.put("minecraft:clay", 82);
        f_2585231.put("minecraft:reeds", 83);
        f_2585231.put("minecraft:jukebox", 84);
        f_2585231.put("minecraft:fence", 85);
        f_2585231.put("minecraft:pumpkin", 86);
        f_2585231.put("minecraft:netherrack", 87);
        f_2585231.put("minecraft:soul_sand", 88);
        f_2585231.put("minecraft:glowstone", 89);
        f_2585231.put("minecraft:portal", 90);
        f_2585231.put("minecraft:lit_pumpkin", 91);
        f_2585231.put("minecraft:cake", 92);
        f_2585231.put("minecraft:unpowered_repeater", 93);
        f_2585231.put("minecraft:powered_repeater", 94);
        f_2585231.put("minecraft:stained_glass", 95);
        f_2585231.put("minecraft:trapdoor", 96);
        f_2585231.put("minecraft:monster_egg", 97);
        f_2585231.put("minecraft:stonebrick", 98);
        f_2585231.put("minecraft:brown_mushroom_block", 99);
        f_2585231.put("minecraft:red_mushroom_block", 100);
        f_2585231.put("minecraft:iron_bars", 101);
        f_2585231.put("minecraft:glass_pane", 102);
        f_2585231.put("minecraft:melon_block", 103);
        f_2585231.put("minecraft:pumpkin_stem", 104);
        f_2585231.put("minecraft:melon_stem", 105);
        f_2585231.put("minecraft:vine", 106);
        f_2585231.put("minecraft:fence_gate", 107);
        f_2585231.put("minecraft:brick_stairs", 108);
        f_2585231.put("minecraft:stone_brick_stairs", 109);
        f_2585231.put("minecraft:mycelium", 110);
        f_2585231.put("minecraft:waterlily", 111);
        f_2585231.put("minecraft:nether_brick", 112);
        f_2585231.put("minecraft:nether_brick_fence", 113);
        f_2585231.put("minecraft:nether_brick_stairs", 114);
        f_2585231.put("minecraft:nether_wart", 115);
        f_2585231.put("minecraft:enchanting_table", 116);
        f_2585231.put("minecraft:brewing_stand", 117);
        f_2585231.put("minecraft:cauldron", 118);
        f_2585231.put("minecraft:end_portal", 119);
        f_2585231.put("minecraft:end_portal_frame", 120);
        f_2585231.put("minecraft:end_stone", 121);
        f_2585231.put("minecraft:dragon_egg", 122);
        f_2585231.put("minecraft:redstone_lamp", 123);
        f_2585231.put("minecraft:lit_redstone_lamp", 124);
        f_2585231.put("minecraft:double_wooden_slab", 125);
        f_2585231.put("minecraft:wooden_slab", 126);
        f_2585231.put("minecraft:cocoa", 127);
        f_2585231.put("minecraft:sandstone_stairs", 128);
        f_2585231.put("minecraft:emerald_ore", 129);
        f_2585231.put("minecraft:ender_chest", 130);
        f_2585231.put("minecraft:tripwire_hook", 131);
        f_2585231.put("minecraft:tripwire", 132);
        f_2585231.put("minecraft:emerald_block", 133);
        f_2585231.put("minecraft:spruce_stairs", 134);
        f_2585231.put("minecraft:birch_stairs", 135);
        f_2585231.put("minecraft:jungle_stairs", 136);
        f_2585231.put("minecraft:command_block", 137);
        f_2585231.put("minecraft:beacon", 138);
        f_2585231.put("minecraft:cobblestone_wall", 139);
        f_2585231.put("minecraft:flower_pot", 140);
        f_2585231.put("minecraft:carrots", 141);
        f_2585231.put("minecraft:potatoes", 142);
        f_2585231.put("minecraft:wooden_button", 143);
        f_2585231.put("minecraft:skull", 144);
        f_2585231.put("minecraft:anvil", 145);
        f_2585231.put("minecraft:trapped_chest", 146);
        f_2585231.put("minecraft:light_weighted_pressure_plate", 147);
        f_2585231.put("minecraft:heavy_weighted_pressure_plate", 148);
        f_2585231.put("minecraft:unpowered_comparator", 149);
        f_2585231.put("minecraft:powered_comparator", 150);
        f_2585231.put("minecraft:daylight_detector", 151);
        f_2585231.put("minecraft:redstone_block", 152);
        f_2585231.put("minecraft:quartz_ore", 153);
        f_2585231.put("minecraft:hopper", 154);
        f_2585231.put("minecraft:quartz_block", 155);
        f_2585231.put("minecraft:quartz_stairs", 156);
        f_2585231.put("minecraft:activator_rail", 157);
        f_2585231.put("minecraft:dropper", 158);
        f_2585231.put("minecraft:stained_hardened_clay", 159);
        f_2585231.put("minecraft:stained_glass_pane", 160);
        f_2585231.put("minecraft:leaves2", 161);
        f_2585231.put("minecraft:log2", 162);
        f_2585231.put("minecraft:acacia_stairs", 163);
        f_2585231.put("minecraft:dark_oak_stairs", 164);
        f_2585231.put("minecraft:slime", 165);
        f_2585231.put("minecraft:barrier", 166);
        f_2585231.put("minecraft:iron_trapdoor", 167);
        f_2585231.put("minecraft:prismarine", 168);
        f_2585231.put("minecraft:sea_lantern", 169);
        f_2585231.put("minecraft:hay_block", 170);
        f_2585231.put("minecraft:carpet", 171);
        f_2585231.put("minecraft:hardened_clay", 172);
        f_2585231.put("minecraft:coal_block", 173);
        f_2585231.put("minecraft:packed_ice", 174);
        f_2585231.put("minecraft:double_plant", 175);
        f_2585231.put("minecraft:standing_banner", 176);
        f_2585231.put("minecraft:wall_banner", 177);
        f_2585231.put("minecraft:daylight_detector_inverted", 178);
        f_2585231.put("minecraft:red_sandstone", 179);
        f_2585231.put("minecraft:red_sandstone_stairs", 180);
        f_2585231.put("minecraft:double_stone_slab2", 181);
        f_2585231.put("minecraft:stone_slab2", 182);
        f_2585231.put("minecraft:spruce_fence_gate", 183);
        f_2585231.put("minecraft:birch_fence_gate", 184);
        f_2585231.put("minecraft:jungle_fence_gate", 185);
        f_2585231.put("minecraft:dark_oak_fence_gate", 186);
        f_2585231.put("minecraft:acacia_fence_gate", 187);
        f_2585231.put("minecraft:spruce_fence", 188);
        f_2585231.put("minecraft:birch_fence", 189);
        f_2585231.put("minecraft:jungle_fence", 190);
        f_2585231.put("minecraft:dark_oak_fence", 191);
        f_2585231.put("minecraft:acacia_fence", 192);
        f_2585231.put("minecraft:spruce_door", 193);
        f_2585231.put("minecraft:birch_door", 194);
        f_2585231.put("minecraft:jungle_door", 195);
        f_2585231.put("minecraft:acacia_door", 196);
        f_2585231.put("minecraft:dark_oak_door", 197);
        f_2585231.put("minecraft:end_rod", 198);
        f_2585231.put("minecraft:chorus_plant", 199);
        f_2585231.put("minecraft:chorus_flower", 200);
        f_2585231.put("minecraft:purpur_block", 201);
        f_2585231.put("minecraft:purpur_pillar", 202);
        f_2585231.put("minecraft:purpur_stairs", 203);
        f_2585231.put("minecraft:purpur_double_slab", 204);
        f_2585231.put("minecraft:purpur_slab", 205);
        f_2585231.put("minecraft:end_bricks", 206);
        f_2585231.put("minecraft:beetroots", 207);
        f_2585231.put("minecraft:grass_path", 208);
        f_2585231.put("minecraft:end_gateway", 209);
        f_2585231.put("minecraft:repeating_command_block", 210);
        f_2585231.put("minecraft:chain_command_block", 211);
        f_2585231.put("minecraft:frosted_ice", 212);
        f_2585231.put("minecraft:magma", 213);
        f_2585231.put("minecraft:nether_wart_block", 214);
        f_2585231.put("minecraft:red_nether_brick", 215);
        f_2585231.put("minecraft:bone_block", 216);
        f_2585231.put("minecraft:structure_void", 217);
        f_2585231.put("minecraft:observer", 218);
        f_2585231.put("minecraft:white_shulker_box", 219);
        f_2585231.put("minecraft:orange_shulker_box", 220);
        f_2585231.put("minecraft:magenta_shulker_box", 221);
        f_2585231.put("minecraft:light_blue_shulker_box", 222);
        f_2585231.put("minecraft:yellow_shulker_box", 223);
        f_2585231.put("minecraft:lime_shulker_box", 224);
        f_2585231.put("minecraft:pink_shulker_box", 225);
        f_2585231.put("minecraft:gray_shulker_box", 226);
        f_2585231.put("minecraft:silver_shulker_box", 227);
        f_2585231.put("minecraft:cyan_shulker_box", 228);
        f_2585231.put("minecraft:purple_shulker_box", 229);
        f_2585231.put("minecraft:blue_shulker_box", 230);
        f_2585231.put("minecraft:brown_shulker_box", 231);
        f_2585231.put("minecraft:green_shulker_box", 232);
        f_2585231.put("minecraft:red_shulker_box", 233);
        f_2585231.put("minecraft:black_shulker_box", 234);
        f_2585231.put("minecraft:structure_block", 255);
    }
}

