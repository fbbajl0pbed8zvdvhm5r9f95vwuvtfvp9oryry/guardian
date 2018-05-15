package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtEnd;

public class C_29689164 extends C_78351241 {
    private static final Map<String, Integer> f_13101985 = Maps.newHashMap();

    public C_29689164(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    public static int m_91167426(String string) {
        Integer integer = f_13101985.get(string);
        return integer == null ? 0 : integer;
    }

    private NbtCompound m_81274949(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("minecraft:falling_block".equals(string)) {
            int i;
            if (nbtCompound.contains("Block", 8)) {
                i = m_91167426(nbtCompound.getString("Block"));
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
            nbtCompound.put("BlockState", C_80754635.m_46884624(i << 4 | l));
        } else if ("minecraft:enderman".equals(string)) {
            int m;
            if (nbtCompound.contains("carried", 8)) {
                m = m_91167426(nbtCompound.getString("carried"));
            } else {
                m = nbtCompound.getShort("carried");
            }

            nbtCompound.remove("carried");
            int o = nbtCompound.getShort("carriedData") & 15;
            nbtCompound.remove("carriedData");
            nbtCompound.put("carriedBlockState", C_80754635.m_46884624(m << 4 | o));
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
                    s = m_91167426(nbtCompound.getString("DisplayTile"));
                } else {
                    s = nbtCompound.getInt("DisplayTile");
                }

                nbtCompound.remove("DisplayTile");
                int u = nbtCompound.getInt("DisplayData") & 15;
                nbtCompound.remove("DisplayData");
                nbtCompound.put("DisplayState", C_80754635.m_46884624(s << 4 | u));
            }
        } else {
            int p;
            if (nbtCompound.contains("inTile", 8)) {
                p = m_91167426(nbtCompound.getString("inTile"));
            } else {
                p = nbtCompound.getByte("inTile") & 255;
            }

            nbtCompound.remove("inTile");
            int r = nbtCompound.getByte("inData") & 15;
            nbtCompound.remove("inData");
            nbtCompound.put("inBlockState", C_80754635.m_46884624(p << 4 | r));
        }

        return nbtCompound;
    }

    @Override
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_12844247(C_17592268.f_06849254);
        C_50967849<?> c_509678492 = this.m_25473915().m_12844247(C_17592268.f_06849254);
        return this.m_17688254(
            "EntityBlockStateFix",
            c_50967849,
            c_509678492,
            c_32811432 -> c_509678492.m_85950793(this.m_81274949((NbtCompound)c_32811432.m_48961936(new NbtEnd())))
                .m_43755248()
                .orElseThrow(() -> new IllegalStateException("Could not parse new entity"))
        );
    }

    static {
        f_13101985.put("minecraft:air", 0);
        f_13101985.put("minecraft:stone", 1);
        f_13101985.put("minecraft:grass", 2);
        f_13101985.put("minecraft:dirt", 3);
        f_13101985.put("minecraft:cobblestone", 4);
        f_13101985.put("minecraft:planks", 5);
        f_13101985.put("minecraft:sapling", 6);
        f_13101985.put("minecraft:bedrock", 7);
        f_13101985.put("minecraft:flowing_water", 8);
        f_13101985.put("minecraft:water", 9);
        f_13101985.put("minecraft:flowing_lava", 10);
        f_13101985.put("minecraft:lava", 11);
        f_13101985.put("minecraft:sand", 12);
        f_13101985.put("minecraft:gravel", 13);
        f_13101985.put("minecraft:gold_ore", 14);
        f_13101985.put("minecraft:iron_ore", 15);
        f_13101985.put("minecraft:coal_ore", 16);
        f_13101985.put("minecraft:log", 17);
        f_13101985.put("minecraft:leaves", 18);
        f_13101985.put("minecraft:sponge", 19);
        f_13101985.put("minecraft:glass", 20);
        f_13101985.put("minecraft:lapis_ore", 21);
        f_13101985.put("minecraft:lapis_block", 22);
        f_13101985.put("minecraft:dispenser", 23);
        f_13101985.put("minecraft:sandstone", 24);
        f_13101985.put("minecraft:noteblock", 25);
        f_13101985.put("minecraft:bed", 26);
        f_13101985.put("minecraft:golden_rail", 27);
        f_13101985.put("minecraft:detector_rail", 28);
        f_13101985.put("minecraft:sticky_piston", 29);
        f_13101985.put("minecraft:web", 30);
        f_13101985.put("minecraft:tallgrass", 31);
        f_13101985.put("minecraft:deadbush", 32);
        f_13101985.put("minecraft:piston", 33);
        f_13101985.put("minecraft:piston_head", 34);
        f_13101985.put("minecraft:wool", 35);
        f_13101985.put("minecraft:piston_extension", 36);
        f_13101985.put("minecraft:yellow_flower", 37);
        f_13101985.put("minecraft:red_flower", 38);
        f_13101985.put("minecraft:brown_mushroom", 39);
        f_13101985.put("minecraft:red_mushroom", 40);
        f_13101985.put("minecraft:gold_block", 41);
        f_13101985.put("minecraft:iron_block", 42);
        f_13101985.put("minecraft:double_stone_slab", 43);
        f_13101985.put("minecraft:stone_slab", 44);
        f_13101985.put("minecraft:brick_block", 45);
        f_13101985.put("minecraft:tnt", 46);
        f_13101985.put("minecraft:bookshelf", 47);
        f_13101985.put("minecraft:mossy_cobblestone", 48);
        f_13101985.put("minecraft:obsidian", 49);
        f_13101985.put("minecraft:torch", 50);
        f_13101985.put("minecraft:fire", 51);
        f_13101985.put("minecraft:mob_spawner", 52);
        f_13101985.put("minecraft:oak_stairs", 53);
        f_13101985.put("minecraft:chest", 54);
        f_13101985.put("minecraft:redstone_wire", 55);
        f_13101985.put("minecraft:diamond_ore", 56);
        f_13101985.put("minecraft:diamond_block", 57);
        f_13101985.put("minecraft:crafting_table", 58);
        f_13101985.put("minecraft:wheat", 59);
        f_13101985.put("minecraft:farmland", 60);
        f_13101985.put("minecraft:furnace", 61);
        f_13101985.put("minecraft:lit_furnace", 62);
        f_13101985.put("minecraft:standing_sign", 63);
        f_13101985.put("minecraft:wooden_door", 64);
        f_13101985.put("minecraft:ladder", 65);
        f_13101985.put("minecraft:rail", 66);
        f_13101985.put("minecraft:stone_stairs", 67);
        f_13101985.put("minecraft:wall_sign", 68);
        f_13101985.put("minecraft:lever", 69);
        f_13101985.put("minecraft:stone_pressure_plate", 70);
        f_13101985.put("minecraft:iron_door", 71);
        f_13101985.put("minecraft:wooden_pressure_plate", 72);
        f_13101985.put("minecraft:redstone_ore", 73);
        f_13101985.put("minecraft:lit_redstone_ore", 74);
        f_13101985.put("minecraft:unlit_redstone_torch", 75);
        f_13101985.put("minecraft:redstone_torch", 76);
        f_13101985.put("minecraft:stone_button", 77);
        f_13101985.put("minecraft:snow_layer", 78);
        f_13101985.put("minecraft:ice", 79);
        f_13101985.put("minecraft:snow", 80);
        f_13101985.put("minecraft:cactus", 81);
        f_13101985.put("minecraft:clay", 82);
        f_13101985.put("minecraft:reeds", 83);
        f_13101985.put("minecraft:jukebox", 84);
        f_13101985.put("minecraft:fence", 85);
        f_13101985.put("minecraft:pumpkin", 86);
        f_13101985.put("minecraft:netherrack", 87);
        f_13101985.put("minecraft:soul_sand", 88);
        f_13101985.put("minecraft:glowstone", 89);
        f_13101985.put("minecraft:portal", 90);
        f_13101985.put("minecraft:lit_pumpkin", 91);
        f_13101985.put("minecraft:cake", 92);
        f_13101985.put("minecraft:unpowered_repeater", 93);
        f_13101985.put("minecraft:powered_repeater", 94);
        f_13101985.put("minecraft:stained_glass", 95);
        f_13101985.put("minecraft:trapdoor", 96);
        f_13101985.put("minecraft:monster_egg", 97);
        f_13101985.put("minecraft:stonebrick", 98);
        f_13101985.put("minecraft:brown_mushroom_block", 99);
        f_13101985.put("minecraft:red_mushroom_block", 100);
        f_13101985.put("minecraft:iron_bars", 101);
        f_13101985.put("minecraft:glass_pane", 102);
        f_13101985.put("minecraft:melon_block", 103);
        f_13101985.put("minecraft:pumpkin_stem", 104);
        f_13101985.put("minecraft:melon_stem", 105);
        f_13101985.put("minecraft:vine", 106);
        f_13101985.put("minecraft:fence_gate", 107);
        f_13101985.put("minecraft:brick_stairs", 108);
        f_13101985.put("minecraft:stone_brick_stairs", 109);
        f_13101985.put("minecraft:mycelium", 110);
        f_13101985.put("minecraft:waterlily", 111);
        f_13101985.put("minecraft:nether_brick", 112);
        f_13101985.put("minecraft:nether_brick_fence", 113);
        f_13101985.put("minecraft:nether_brick_stairs", 114);
        f_13101985.put("minecraft:nether_wart", 115);
        f_13101985.put("minecraft:enchanting_table", 116);
        f_13101985.put("minecraft:brewing_stand", 117);
        f_13101985.put("minecraft:cauldron", 118);
        f_13101985.put("minecraft:end_portal", 119);
        f_13101985.put("minecraft:end_portal_frame", 120);
        f_13101985.put("minecraft:end_stone", 121);
        f_13101985.put("minecraft:dragon_egg", 122);
        f_13101985.put("minecraft:redstone_lamp", 123);
        f_13101985.put("minecraft:lit_redstone_lamp", 124);
        f_13101985.put("minecraft:double_wooden_slab", 125);
        f_13101985.put("minecraft:wooden_slab", 126);
        f_13101985.put("minecraft:cocoa", 127);
        f_13101985.put("minecraft:sandstone_stairs", 128);
        f_13101985.put("minecraft:emerald_ore", 129);
        f_13101985.put("minecraft:ender_chest", 130);
        f_13101985.put("minecraft:tripwire_hook", 131);
        f_13101985.put("minecraft:tripwire", 132);
        f_13101985.put("minecraft:emerald_block", 133);
        f_13101985.put("minecraft:spruce_stairs", 134);
        f_13101985.put("minecraft:birch_stairs", 135);
        f_13101985.put("minecraft:jungle_stairs", 136);
        f_13101985.put("minecraft:command_block", 137);
        f_13101985.put("minecraft:beacon", 138);
        f_13101985.put("minecraft:cobblestone_wall", 139);
        f_13101985.put("minecraft:flower_pot", 140);
        f_13101985.put("minecraft:carrots", 141);
        f_13101985.put("minecraft:potatoes", 142);
        f_13101985.put("minecraft:wooden_button", 143);
        f_13101985.put("minecraft:skull", 144);
        f_13101985.put("minecraft:anvil", 145);
        f_13101985.put("minecraft:trapped_chest", 146);
        f_13101985.put("minecraft:light_weighted_pressure_plate", 147);
        f_13101985.put("minecraft:heavy_weighted_pressure_plate", 148);
        f_13101985.put("minecraft:unpowered_comparator", 149);
        f_13101985.put("minecraft:powered_comparator", 150);
        f_13101985.put("minecraft:daylight_detector", 151);
        f_13101985.put("minecraft:redstone_block", 152);
        f_13101985.put("minecraft:quartz_ore", 153);
        f_13101985.put("minecraft:hopper", 154);
        f_13101985.put("minecraft:quartz_block", 155);
        f_13101985.put("minecraft:quartz_stairs", 156);
        f_13101985.put("minecraft:activator_rail", 157);
        f_13101985.put("minecraft:dropper", 158);
        f_13101985.put("minecraft:stained_hardened_clay", 159);
        f_13101985.put("minecraft:stained_glass_pane", 160);
        f_13101985.put("minecraft:leaves2", 161);
        f_13101985.put("minecraft:log2", 162);
        f_13101985.put("minecraft:acacia_stairs", 163);
        f_13101985.put("minecraft:dark_oak_stairs", 164);
        f_13101985.put("minecraft:slime", 165);
        f_13101985.put("minecraft:barrier", 166);
        f_13101985.put("minecraft:iron_trapdoor", 167);
        f_13101985.put("minecraft:prismarine", 168);
        f_13101985.put("minecraft:sea_lantern", 169);
        f_13101985.put("minecraft:hay_block", 170);
        f_13101985.put("minecraft:carpet", 171);
        f_13101985.put("minecraft:hardened_clay", 172);
        f_13101985.put("minecraft:coal_block", 173);
        f_13101985.put("minecraft:packed_ice", 174);
        f_13101985.put("minecraft:double_plant", 175);
        f_13101985.put("minecraft:standing_banner", 176);
        f_13101985.put("minecraft:wall_banner", 177);
        f_13101985.put("minecraft:daylight_detector_inverted", 178);
        f_13101985.put("minecraft:red_sandstone", 179);
        f_13101985.put("minecraft:red_sandstone_stairs", 180);
        f_13101985.put("minecraft:double_stone_slab2", 181);
        f_13101985.put("minecraft:stone_slab2", 182);
        f_13101985.put("minecraft:spruce_fence_gate", 183);
        f_13101985.put("minecraft:birch_fence_gate", 184);
        f_13101985.put("minecraft:jungle_fence_gate", 185);
        f_13101985.put("minecraft:dark_oak_fence_gate", 186);
        f_13101985.put("minecraft:acacia_fence_gate", 187);
        f_13101985.put("minecraft:spruce_fence", 188);
        f_13101985.put("minecraft:birch_fence", 189);
        f_13101985.put("minecraft:jungle_fence", 190);
        f_13101985.put("minecraft:dark_oak_fence", 191);
        f_13101985.put("minecraft:acacia_fence", 192);
        f_13101985.put("minecraft:spruce_door", 193);
        f_13101985.put("minecraft:birch_door", 194);
        f_13101985.put("minecraft:jungle_door", 195);
        f_13101985.put("minecraft:acacia_door", 196);
        f_13101985.put("minecraft:dark_oak_door", 197);
        f_13101985.put("minecraft:end_rod", 198);
        f_13101985.put("minecraft:chorus_plant", 199);
        f_13101985.put("minecraft:chorus_flower", 200);
        f_13101985.put("minecraft:purpur_block", 201);
        f_13101985.put("minecraft:purpur_pillar", 202);
        f_13101985.put("minecraft:purpur_stairs", 203);
        f_13101985.put("minecraft:purpur_double_slab", 204);
        f_13101985.put("minecraft:purpur_slab", 205);
        f_13101985.put("minecraft:end_bricks", 206);
        f_13101985.put("minecraft:beetroots", 207);
        f_13101985.put("minecraft:grass_path", 208);
        f_13101985.put("minecraft:end_gateway", 209);
        f_13101985.put("minecraft:repeating_command_block", 210);
        f_13101985.put("minecraft:chain_command_block", 211);
        f_13101985.put("minecraft:frosted_ice", 212);
        f_13101985.put("minecraft:magma", 213);
        f_13101985.put("minecraft:nether_wart_block", 214);
        f_13101985.put("minecraft:red_nether_brick", 215);
        f_13101985.put("minecraft:bone_block", 216);
        f_13101985.put("minecraft:structure_void", 217);
        f_13101985.put("minecraft:observer", 218);
        f_13101985.put("minecraft:white_shulker_box", 219);
        f_13101985.put("minecraft:orange_shulker_box", 220);
        f_13101985.put("minecraft:magenta_shulker_box", 221);
        f_13101985.put("minecraft:light_blue_shulker_box", 222);
        f_13101985.put("minecraft:yellow_shulker_box", 223);
        f_13101985.put("minecraft:lime_shulker_box", 224);
        f_13101985.put("minecraft:pink_shulker_box", 225);
        f_13101985.put("minecraft:gray_shulker_box", 226);
        f_13101985.put("minecraft:silver_shulker_box", 227);
        f_13101985.put("minecraft:cyan_shulker_box", 228);
        f_13101985.put("minecraft:purple_shulker_box", 229);
        f_13101985.put("minecraft:blue_shulker_box", 230);
        f_13101985.put("minecraft:brown_shulker_box", 231);
        f_13101985.put("minecraft:green_shulker_box", 232);
        f_13101985.put("minecraft:red_shulker_box", 233);
        f_13101985.put("minecraft:black_shulker_box", 234);
        f_13101985.put("minecraft:structure_block", 255);
    }
}

