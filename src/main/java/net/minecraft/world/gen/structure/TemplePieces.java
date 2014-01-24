package net.minecraft.world.gen.structure;

public class TemplePieces {
    public static void register() {
        StructureRegistry.registerPiece(TemplePieces__DesertPyramid.class, "TeDP");
        StructureRegistry.registerPiece(TemplePieces__JungleTemple.class, "TeJP");
        StructureRegistry.registerPiece(TemplePieces__WitchHut.class, "TeSH");
    }
}

