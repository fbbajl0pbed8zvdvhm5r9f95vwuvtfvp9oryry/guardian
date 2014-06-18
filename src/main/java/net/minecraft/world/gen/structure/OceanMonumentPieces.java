package net.minecraft.world.gen.structure;

public class OceanMonumentPieces {
    public static void register() {
        StructureRegistry.registerPiece(OceanMonumentPieces__OceanMonument.class, "OMB");
        StructureRegistry.registerPiece(OceanMonumentPieces__CoreRoom.class, "OMCR");
        StructureRegistry.registerPiece(OceanMonumentPieces__DoubleWidthXRoom.class, "OMDXR");
        StructureRegistry.registerPiece(OceanMonumentPieces__DoubleHeightWidthXRoom.class, "OMDXYR");
        StructureRegistry.registerPiece(OceanMonumentPieces__DoubleHeightRoom.class, "OMDYR");
        StructureRegistry.registerPiece(OceanMonumentPieces__DoubleHeightWidthZRoom.class, "OMDYZR");
        StructureRegistry.registerPiece(OceanMonumentPieces__DoubleWidthZRoom.class, "OMDZR");
        StructureRegistry.registerPiece(OceanMonumentPieces__MonumentEntry.class, "OMEntry");
        StructureRegistry.registerPiece(OceanMonumentPieces__Penthouse.class, "OMPenthouse");
        StructureRegistry.registerPiece(OceanMonumentPieces__SimpleRoom.class, "OMSimple");
        StructureRegistry.registerPiece(OceanMonumentPieces__SimpleTopRoom.class, "OMSimpleT");
    }
}

