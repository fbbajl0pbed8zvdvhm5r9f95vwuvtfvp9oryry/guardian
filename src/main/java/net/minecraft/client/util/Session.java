package net.minecraft.client.util;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

@Environment(EnvType.CLIENT)
public class Session {
    public static List field_1046 = new ArrayList();
    public String username;
    public String field_1048;

    public Session(String var1, String var2) {
        this.username = var1;
        this.field_1048 = var2;
    }

    static {
        field_1046.add(Block.STONE_BLOCK);
        field_1046.add(Block.STONE_BRICKS);
        field_1046.add(Block.BRICKS);
        field_1046.add(Block.DIRT);
        field_1046.add(Block.PLANKS);
        field_1046.add(Block.LOG);
        field_1046.add(Block.LEAVES);
        field_1046.add(Block.TORCH);
        field_1046.add(Block.STONE_SLAB);
        field_1046.add(Block.GLASS_BLOCK);
        field_1046.add(Block.MOSSY_COBBLESTONE);
        field_1046.add(Block.SAPLING);
        field_1046.add(Block.YELLOW_FLOWER);
        field_1046.add(Block.RED_FLOWER);
        field_1046.add(Block.BROWN_MUSHROOM);
        field_1046.add(Block.RED_MUSHROOM);
        field_1046.add(Block.SAND_BLOCK);
        field_1046.add(Block.GRAVEL_BLOCK);
        field_1046.add(Block.SPONGE);
        field_1046.add(Block.WOOL);
        field_1046.add(Block.COAL_ORE);
        field_1046.add(Block.IRON_ORE);
        field_1046.add(Block.GOLD_ORE);
        field_1046.add(Block.IRON_BLOCK);
        field_1046.add(Block.GOLD_BLOCK);
        field_1046.add(Block.BOOKSHELF);
        field_1046.add(Block.TNT);
        field_1046.add(Block.OBSIDIAN);
    }
}

