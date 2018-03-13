package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.WorldAccess;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Map<String, Class<? extends StructureStart>> ID_TO_START = Maps.newHashMap();
    private static final Map<Class<? extends StructureStart>, String> START_TO_ID = Maps.newHashMap();
    private static final Map<String, Class<? extends StructurePiece>> ID_TO_PIECE = Maps.newHashMap();
    private static final Map<Class<? extends StructurePiece>, String> PIECE_TO_ID = Maps.newHashMap();

    private static void registerStart(Class<? extends StructureStart> class_, String string) {
        ID_TO_START.put(string, class_);
        START_TO_ID.put(class_, string);
    }

    public static void registerPiece(Class<? extends StructurePiece> class_, String string) {
        ID_TO_PIECE.put(string, class_);
        PIECE_TO_ID.put(class_, string);
    }

    public static String getId(StructureStart structureStart) {
        return START_TO_ID.get(structureStart.getClass());
    }

    public static String getId(StructurePiece structurePiece) {
        return PIECE_TO_ID.get(structurePiece.getClass());
    }

    @Nullable
    public static StructureStart getStartFromNbt(NbtCompound nbtCompound, WorldAccess worldAccess) {
        StructureStart structureStart = null;
        String string = nbtCompound.getString("id");
        if ("INVALID".equals(string)) {
            return StructureFeature.INVALID;
        }

        try {
            Class<? extends StructureStart> class_ = ID_TO_START.get(string);
            if (class_ != null) {
                structureStart = class_.newInstance();
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed Start with id {}", string);
            exception.printStackTrace();
        }

        if (structureStart != null) {
            structureStart.readNbt(worldAccess, nbtCompound);
        } else {
            LOGGER.warn("Skipping Structure with id {}", string);
        }

        return structureStart;
    }

    public static StructurePiece getPieceFromNbt(NbtCompound nbtCompound, WorldAccess worldAccess) {
        StructurePiece structurePiece = null;

        try {
            Class<? extends StructurePiece> class_ = ID_TO_PIECE.get(nbtCompound.getString("id"));
            if (class_ != null) {
                structurePiece = class_.newInstance();
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed Piece with id {}", nbtCompound.getString("id"));
            exception.printStackTrace();
        }

        if (structurePiece != null) {
            structurePiece.readNbt(worldAccess, nbtCompound);
        } else {
            LOGGER.warn("Skipping Piece with id {}", nbtCompound.getString("id"));
        }

        return structurePiece;
    }

    static {
        registerStart(MineshaftStructure.Start.class, "Mineshaft");
        registerStart(VillageStructure.Start.class, "Village");
        registerStart(FortressStructure.Start.class, "Fortress");
        registerStart(StrongholdStructure.Start.class, "Stronghold");
        registerStart(JungleTempleStructure.Start.class, "Jungle_Pyramid");
        registerStart(OceanRuinStructure.Start.class, "Ocean_Ruin");
        registerStart(DesertTempleStructure.Start.class, "Desert_Pyramid");
        registerStart(IglooStructure.Start.class, "Igloo");
        registerStart(WithHutStructure.Start.class, "Swamp_Hut");
        registerStart(OceanMonumentStructure.Start.class, "Monument");
        registerStart(EndCityStructure.Start.class, "EndCity");
        registerStart(MansionStructure.Start.class, "Mansion");
        registerStart(BuriedTreasureStructure.Start.class, "Buried_Treasure");
        registerStart(ShipwreckStructure.Start.class, "Shipwreck");
        MineshaftPieces.register();
        VillagePieces.register();
        FortressPieces.register();
        StrongholdPieces.register();
        JungleTemplePiece.register();
        OceanRuinPieces.register();
        IglooPiece.register();
        SwapHutPiece.register();
        DesertTemplePiece.register();
        OceanMonumentPieces.register();
        EndCityPieces.register();
        MansionPieces.register();
        BuriedTreasurePieces.register();
        ShipwreckPieces.register();
    }
}

