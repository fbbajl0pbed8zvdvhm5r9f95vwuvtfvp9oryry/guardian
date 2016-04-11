package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemBlockEntityTagFix implements Schema {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, String> OLD_IDS = Maps.newHashMap();

    @Nullable
    private static String convert(String string) {
        return OLD_IDS.get(new Identifier(string).toString());
    }

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        if (!nbtCompound.contains("tag", 10)) {
            return nbtCompound;
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
        if (nbtCompound2.contains("BlockEntityTag", 10)) {
            NbtCompound nbtCompound3 = nbtCompound2.getCompound("BlockEntityTag");
            String string = nbtCompound.getString("id");
            String string2 = convert(string);
            boolean bl;
            if (string2 == null) {
                LOGGER.warn("Unable to resolve BlockEntity for ItemInstance: {}", new Object[]{string});
                bl = false;
            } else {
                bl = !nbtCompound3.contains("id");
                nbtCompound3.putString("id", string2);
            }

            dataFixer.run(References.BLOCK_ENTITY, nbtCompound3, i);
            if (bl) {
                nbtCompound3.remove("id");
            }
        }

        return nbtCompound;
    }

    static {
        Map<String, String> map = OLD_IDS;
        map.put("minecraft:furnace", "Furnace");
        map.put("minecraft:lit_furnace", "Furnace");
        map.put("minecraft:chest", "Chest");
        map.put("minecraft:trapped_chest", "Chest");
        map.put("minecraft:ender_chest", "EnderChest");
        map.put("minecraft:jukebox", "RecordPlayer");
        map.put("minecraft:dispenser", "Trap");
        map.put("minecraft:dropper", "Dropper");
        map.put("minecraft:sign", "Sign");
        map.put("minecraft:mob_spawner", "MobSpawner");
        map.put("minecraft:noteblock", "Music");
        map.put("minecraft:brewing_stand", "Cauldron");
        map.put("minecraft:enhanting_table", "EnchantTable");
        map.put("minecraft:command_block", "CommandBlock");
        map.put("minecraft:beacon", "Beacon");
        map.put("minecraft:skull", "Skull");
        map.put("minecraft:daylight_detector", "DLDetector");
        map.put("minecraft:hopper", "Hopper");
        map.put("minecraft:banner", "Banner");
        map.put("minecraft:flower_pot", "FlowerPot");
        map.put("minecraft:repeating_command_block", "CommandBlock");
        map.put("minecraft:chain_command_block", "CommandBlock");
        map.put("minecraft:standing_sign", "Sign");
        map.put("minecraft:wall_sign", "Sign");
        map.put("minecraft:piston_head", "Piston");
        map.put("minecraft:daylight_detector_inverted", "DLDetector");
        map.put("minecraft:unpowered_comparator", "Comparator");
        map.put("minecraft:powered_comparator", "Comparator");
        map.put("minecraft:wall_banner", "Banner");
        map.put("minecraft:standing_banner", "Banner");
        map.put("minecraft:structure_block", "Structure");
        map.put("minecraft:end_portal", "Airportal");
        map.put("minecraft:end_gateway", "EndGateway");
        map.put("minecraft:shield", "Shield");
    }
}

