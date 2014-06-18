package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureRegistry {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map ID_TO_START = Maps.newHashMap();
    private static Map START_TO_ID = Maps.newHashMap();
    private static Map ID_TO_PIECE = Maps.newHashMap();
    private static Map PIECE_TO_ID = Maps.newHashMap();

    private static void registerStart(Class var0, String var1) {
        ID_TO_START.put(var1, var0);
        START_TO_ID.put(var0, var1);
    }

    static void registerPiece(Class var0, String var1) {
        ID_TO_PIECE.put(var1, var0);
        PIECE_TO_ID.put(var0, var1);
    }

    public static String getId(StructureStart var0) {
        return (String)START_TO_ID.get(var0.getClass());
    }

    public static String getId(StructurePiece var0) {
        return (String)PIECE_TO_ID.get(var0.getClass());
    }

    public static StructureStart getStartFromNbt(NbtCompound var0, World var1) {
        StructureStart var2 = null;

        try {
            Class var3 = (Class)ID_TO_START.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (StructureStart)var3.newInstance();
            }
        } catch (Exception var4) {
            LOGGER.warn("Failed Start with id " + var0.getString("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.readNbt(var1, var0);
        } else {
            LOGGER.warn("Skipping Structure with id " + var0.getString("id"));
        }

        return var2;
    }

    public static StructurePiece getPieceFromNbt(NbtCompound var0, World var1) {
        StructurePiece var2 = null;

        try {
            Class var3 = (Class)ID_TO_PIECE.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (StructurePiece)var3.newInstance();
            }
        } catch (Exception var4) {
            LOGGER.warn("Failed Piece with id " + var0.getString("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.readNbt(var1, var0);
        } else {
            LOGGER.warn("Skipping Piece with id " + var0.getString("id"));
        }

        return var2;
    }

    static {
        registerStart(MineshaftStart.class, "Mineshaft");
        registerStart(VillageStructure__Start.class, "Village");
        registerStart(FortressStructure__Start.class, "Fortress");
        registerStart(StrongholdStructure__Start.class, "Stronghold");
        registerStart(TempleStructure__Start.class, "Temple");
        registerStart(OceanMonumentStructure__Start.class, "Monument");
        MineshaftPieces.register();
        VillagePieces.register();
        FortressPieces.register();
        StrongholdPieces.register();
        TemplePieces.register();
        OceanMonumentPieces.register();
    }
}

