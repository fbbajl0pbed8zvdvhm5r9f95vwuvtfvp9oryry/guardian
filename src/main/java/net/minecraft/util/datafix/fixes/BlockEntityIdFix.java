package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class BlockEntityIdFix implements DataFix {
    private static final Map<String, String> IDS = Maps.newHashMap();

    @Override
    public int getVersion() {
        return 704;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = IDS.get(nbtCompound.getString("id"));
        if (string != null) {
            nbtCompound.putString("id", string);
        }

        return nbtCompound;
    }

    static {
        IDS.put("Airportal", "minecraft:end_portal");
        IDS.put("Banner", "minecraft:banner");
        IDS.put("Beacon", "minecraft:beacon");
        IDS.put("Cauldron", "minecraft:brewing_stand");
        IDS.put("Chest", "minecraft:chest");
        IDS.put("Comparator", "minecraft:comparator");
        IDS.put("Control", "minecraft:command_block");
        IDS.put("DLDetector", "minecraft:daylight_detector");
        IDS.put("Dropper", "minecraft:dropper");
        IDS.put("EnchantTable", "minecraft:enchanting_table");
        IDS.put("EndGateway", "minecraft:end_gateway");
        IDS.put("EnderChest", "minecraft:ender_chest");
        IDS.put("FlowerPot", "minecraft:flower_pot");
        IDS.put("Furnace", "minecraft:furnace");
        IDS.put("Hopper", "minecraft:hopper");
        IDS.put("MobSpawner", "minecraft:mob_spawner");
        IDS.put("Music", "minecraft:noteblock");
        IDS.put("Piston", "minecraft:piston");
        IDS.put("RecordPlayer", "minecraft:jukebox");
        IDS.put("Sign", "minecraft:sign");
        IDS.put("Skull", "minecraft:skull");
        IDS.put("Structure", "minecraft:structure_block");
        IDS.put("Trap", "minecraft:dispenser");
    }
}

