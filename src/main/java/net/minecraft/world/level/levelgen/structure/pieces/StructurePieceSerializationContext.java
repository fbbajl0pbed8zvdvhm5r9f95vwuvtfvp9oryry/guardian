package net.minecraft.world.level.levelgen.structure.pieces;

import net.minecraft.core.RegistryAccess;
import net.minecraft.server.TheGame;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public record StructurePieceSerializationContext(
    ResourceManager resourceManager, RegistryAccess registryAccess, StructureTemplateManager structureTemplateManager
) {
    public static StructurePieceSerializationContext fromLevel(ServerLevel serverLevel) {
        TheGame theGame = serverLevel.theGame();
        return new StructurePieceSerializationContext(theGame.getResourceManager(), theGame.registryAccess(), theGame.getStructureManager());
    }
}

