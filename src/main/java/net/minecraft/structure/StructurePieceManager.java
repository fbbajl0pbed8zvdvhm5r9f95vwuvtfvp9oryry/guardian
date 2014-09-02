package net.minecraft.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.class_2260;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.MineshaftGeneratorConfig;
import net.minecraft.world.gen.class_10;
import net.minecraft.world.gen.class_1260;
import net.minecraft.world.gen.class_3;
import net.minecraft.world.gen.class_38;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructurePieceManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static Map configIdMap = Maps.newHashMap();
    private static Map configClassMap = Maps.newHashMap();
    private static Map pieceIdMap = Maps.newHashMap();
    private static Map pieceClassMap = Maps.newHashMap();

    private static void register(Class var0, String var1) {
        configIdMap.put(var1, var0);
        configClassMap.put(var0, var1);
    }

    static void registerPiece(Class var0, String var1) {
        pieceIdMap.put(var1, var0);
        pieceClassMap.put(var0, var1);
    }

    public static String getId(GeneratorConfig var0) {
        return (String)configClassMap.get(var0.getClass());
    }

    public static String getId(StructurePiece var0) {
        return (String)pieceClassMap.get(var0.getClass());
    }

    public static GeneratorConfig getGeneratorConfigFromNbt(NbtCompound var0, World var1) {
        GeneratorConfig var2 = null;

        try {
            Class var3 = (Class)configIdMap.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (GeneratorConfig)var3.newInstance();
            }
        } catch (Exception var4) {
            LOGGER.warn("Failed Start with id " + var0.getString("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.fromNbt(var1, var0);
        } else {
            LOGGER.warn("Skipping Structure with id " + var0.getString("id"));
        }

        return var2;
    }

    public static StructurePiece getStructurePieceFromNbt(NbtCompound var0, World var1) {
        StructurePiece var2 = null;

        try {
            Class var3 = (Class)pieceIdMap.get(var0.getString("id"));
            if (var3 != null) {
                var2 = (StructurePiece)var3.newInstance();
            }
        } catch (Exception var4) {
            LOGGER.warn("Failed Piece with id " + var0.getString("id"));
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.fromNbt(var1, var0);
        } else {
            LOGGER.warn("Skipping Piece with id " + var0.getString("id"));
        }

        return var2;
    }

    static {
        register(MineshaftGeneratorConfig.class, "Mineshaft");
        register(class_38.class, "Village");
        register(class_1260.class, "Fortress");
        register(class_10.class, "Stronghold");
        register(class_3.class, "Temple");
        register(class_2260.class, "Monument");
        MineshaftPieces.registerPieces();
        VillagePieces.registerPieces();
        NetherFortressPieces.registerPieces();
        StrongholdPieces.registerPieces();
        TemplePieces.registerPieces();
        OceanMonumentPieces.registerPieces();
    }
}

