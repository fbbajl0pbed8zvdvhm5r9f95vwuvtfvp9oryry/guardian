package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class ShulkerBoxFix implements DataFix {
    public static final String[] IDS = new String[]{
        "minecraft:white_shulker_box",
        "minecraft:orange_shulker_box",
        "minecraft:magenta_shulker_box",
        "minecraft:light_blue_shulker_box",
        "minecraft:yellow_shulker_box",
        "minecraft:lime_shulker_box",
        "minecraft:pink_shulker_box",
        "minecraft:gray_shulker_box",
        "minecraft:silver_shulker_box",
        "minecraft:cyan_shulker_box",
        "minecraft:purple_shulker_box",
        "minecraft:blue_shulker_box",
        "minecraft:brown_shulker_box",
        "minecraft:green_shulker_box",
        "minecraft:red_shulker_box",
        "minecraft:black_shulker_box"
    };

    @Override
    public int getVersion() {
        return 812;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("minecraft:shulker_box".equals(nbtCompound.getString("id")) && nbtCompound.contains("tag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("BlockEntityTag", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("BlockEntityTag");
                if (nbtCompound3.getList("Items", 10).isEmpty()) {
                    nbtCompound3.remove("Items");
                }

                int i = nbtCompound3.getInt("Color");
                nbtCompound3.remove("Color");
                if (nbtCompound3.isEmpty()) {
                    nbtCompound2.remove("BlockEntityTag");
                }

                if (nbtCompound2.isEmpty()) {
                    nbtCompound.remove("tag");
                }

                nbtCompound.putString("id", IDS[i % 16]);
            }
        }

        return nbtCompound;
    }
}

