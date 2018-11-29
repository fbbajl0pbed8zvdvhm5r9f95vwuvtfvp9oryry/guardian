package net.minecraft.world.gen.structure;

import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16447690;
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
    public static final StructureFeature<?> MINESHAFT = registerStart("Mineshaft", Feature.MINESHAFT);
    public static final StructureFeature<?> VILLAGE = registerStart("Village", Feature.VILLAGE);
    public static final StructureFeature<?> PILLAGER_OUTPOST = registerStart("Pillager_Outpost", Feature.f_43553886);
    public static final StructureFeature<?> FORTRESS = registerStart("Fortress", Feature.FORTRESS);
    public static final StructureFeature<?> STRONGHOLD = registerStart("Stronghold", Feature.STRONGHOLD);
    public static final StructureFeature<?> JUNGLE_PYRAMID = registerStart("Jungle_Pyramid", Feature.JUNGLE_TEMPLE);
    public static final StructureFeature<?> OCEAN_RUIN = registerStart("Ocean_Ruin", Feature.OCEAN_RUIN);
    public static final StructureFeature<?> DESERT_PYRAMID = registerStart("Desert_Pyramid", Feature.DESERT_TEMPLE);
    public static final StructureFeature<?> IGLOO = registerStart("Igloo", Feature.IGLOO);
    public static final StructureFeature<?> SWAMP_HUT = registerStart("Swamp_Hut", Feature.WITCH_HUT);
    public static final StructureFeature<?> MONUMENT = registerStart("Monument", Feature.OCEAN_MONUMENT);
    public static final StructureFeature<?> END_CITY = registerStart("EndCity", Feature.END_CITY);
    public static final StructureFeature<?> MANSION = registerStart("Mansion", Feature.MANSION);
    public static final StructureFeature<?> BURIED_TREASURE = registerStart("Buried_Treasure", Feature.BURIED_TREASURE);
    public static final StructureFeature<?> SHIPWRECK = registerStart("Shipwreck", Feature.SHIPWRECK);
    public static final StructureFeature<?> NEW_VILLAGE = registerStart("New_Village", Feature.f_47228604);

    private static StructureFeature<?> registerStart(String string, StructureFeature<?> structureFeature) {
        return Registry.register(Registry.STRUCTURE_FEATURE, string.toLowerCase(Locale.ROOT), structureFeature);
    }

    public static void m_36321022() {
    }

    @Nullable
    public static StructureStart getPieceFromNbt(
        AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, BiomeSource biomeSource, NbtCompound nbtCompound
    ) {
        String string = nbtCompound.getString("id");
        if ("INVALID".equals(string)) {
            return StructureStart.f_36001486;
        }

        StructureFeature<?> structureFeature = Registry.STRUCTURE_FEATURE.getOrDefault(new Identifier(string.toLowerCase(Locale.ROOT)));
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
                .m_06989558(structureFeature, i, j, biome, structureBox, 0, abstractChunkGenerator.getSeed());

            for (int k = 0; k < nbtList.size(); k++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(k);
                String string2 = nbtCompound2.getString("id");
                C_16447690 c_16447690 = Registry.STRUCTURE_PIECE.getOrDefault(new Identifier(string2.toLowerCase(Locale.ROOT)));
                if (c_16447690 == null) {
                    LOGGER.error("Unknown structure piece id: {}", string2);
                } else {
                    try {
                        StructurePiece structurePiece = c_16447690.m_71535421(structureManager, nbtCompound2);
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

