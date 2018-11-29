package net.minecraft.world.gen.structure;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_5169260;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.structure.template.StructureManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final StructureFeature<?> f_7713891 = registerStart("Mineshaft", Feature.MINESHAFT);
    public static final StructureFeature<?> f_5749948 = registerStart("Village", Feature.VILLAGE);
    public static final StructureFeature<?> f_7140916 = registerStart("Pillager_Outpost", Feature.f_1389645);
    public static final StructureFeature<?> f_5819595 = registerStart("Fortress", Feature.FORTRESS);
    public static final StructureFeature<?> f_2081823 = registerStart("Stronghold", Feature.STRONGHOLD);
    public static final StructureFeature<?> f_7962115 = registerStart("Jungle_Pyramid", Feature.JUNGLE_TEMPLE);
    public static final StructureFeature<?> f_6984469 = registerStart("Ocean_Ruin", Feature.OCEAN_RUIN);
    public static final StructureFeature<?> f_1099077 = registerStart("Desert_Pyramid", Feature.DESERT_TEMPLE);
    public static final StructureFeature<?> f_3165490 = registerStart("Igloo", Feature.IGLOO);
    public static final StructureFeature<?> f_5798455 = registerStart("Swamp_Hut", Feature.WITCH_HUT);
    public static final StructureFeature<?> f_9491647 = registerStart("Monument", Feature.OCEAN_MONUMENT);
    public static final StructureFeature<?> f_5629679 = registerStart("EndCity", Feature.END_CITY);
    public static final StructureFeature<?> f_9561822 = registerStart("Mansion", Feature.MANSION);
    public static final StructureFeature<?> f_2803863 = registerStart("Buried_Treasure", Feature.BURIED_TREASURE);
    public static final StructureFeature<?> f_0631728 = registerStart("Shipwreck", Feature.SHIPWRECK);
    public static final StructureFeature<?> f_3070541 = registerStart("New_Village", Feature.f_3430537);

    private static StructureFeature<?> registerStart(String string, StructureFeature<?> structureFeature) {
        return Registry.register(Registry.f_5714330, string.toLowerCase(Locale.ROOT), structureFeature);
    }

    public static void m_5700793() {
    }

    @Nullable
    public static StructureStart getPieceFromNbt(
        AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, BiomeSource biomeSource, NbtCompound nbtCompound
    ) {
        String string = nbtCompound.getString("id");
        if ("INVALID".equals(string)) {
            return StructureStart.f_6365920;
        }

        StructureFeature<?> structureFeature = Registry.f_5714330.getOrDefault(new Identifier(string.toLowerCase(Locale.ROOT)));
        if (structureFeature == null) {
            LOGGER.error("Unknown feature id: {}", string);
            return null;
        }

        int i = nbtCompound.getInt("ChunkX");
        int j = nbtCompound.getInt("ChunkZ");
        Biome biome = nbtCompound.contains("biome")
            ? Registry.BIOME.getOrDefault(new Identifier(nbtCompound.getString("biome")))
            : biomeSource.getBiome(new BlockPos((i << 4) + 9, 0, (j << 4) + 9));
        StructureBox structureBox = nbtCompound.contains("BB") ? new StructureBox(nbtCompound.getIntArray("BB")) : StructureBox.infinite();
        NbtList nbtList = nbtCompound.getList("Children", 10);

        try {
            StructureStart structureStart = structureFeature.createStructure()
                .create(structureFeature, i, j, biome, structureBox, 0, abstractChunkGenerator.getSeed());

            for (int k = 0; k < nbtList.size(); k++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(k);
                String string2 = nbtCompound2.getString("id");
                C_5169260 c_5169260 = Registry.f_9534225.getOrDefault(new Identifier(string2.toLowerCase(Locale.ROOT)));
                if (c_5169260 == null) {
                    LOGGER.error("Unknown structure piece id: {}", string2);
                } else {
                    try {
                        StructurePiece structurePiece = c_5169260.load(structureManager, nbtCompound2);
                        structureStart.pieces.add(structurePiece);
                    } catch (Exception exception) {
                        LOGGER.error("Exception loading structure piece with id {}", string2, exception);
                    }
                }
            }

            return structureStart;
        } catch (Exception exception2) {
            LOGGER.error("Failed Start with id {}", string, exception2);
            return null;
        }
    }
}

