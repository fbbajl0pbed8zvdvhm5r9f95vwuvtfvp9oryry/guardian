package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.feature.configurations.PlaceTemplateConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class PlaceTemplateFeature extends Feature<PlaceTemplateConfiguration> {
    public PlaceTemplateFeature(Codec<PlaceTemplateConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<PlaceTemplateConfiguration> featurePlaceContext) {
        RandomSource randomSource = featurePlaceContext.random();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();
        PlaceTemplateConfiguration placeTemplateConfiguration = featurePlaceContext.config();
        Rotation rotation = placeTemplateConfiguration.forcedRotation().orElseGet(() -> Rotation.getRandom(randomSource));
        ResourceLocation resourceLocation = Util.getRandom(placeTemplateConfiguration.templates(), randomSource);
        StructureTemplateManager structureTemplateManager = worldGenLevel.getLevel().theGame().getStructureManager();
        StructureTemplate structureTemplate = structureTemplateManager.getOrCreate(resourceLocation);
        ChunkPos chunkPos = new ChunkPos(blockPos);
        BoundingBox boundingBox = new BoundingBox(
            chunkPos.getMinBlockX() - 16,
            worldGenLevel.getMinY(),
            chunkPos.getMinBlockZ() - 16,
            chunkPos.getMaxBlockX() + 16,
            worldGenLevel.getMaxY(),
            chunkPos.getMaxBlockZ() + 16
        );
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
            .setRotation(rotation)
            .setBoundingBox(boundingBox)
            .setRandom(randomSource)
            .setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        Vec3i vec3i = structureTemplate.getSize(rotation);
        BlockPos blockPos2 = blockPos.offset(-vec3i.getX() / 2, 0, -vec3i.getZ() / 2);
        BlockPos blockPos3 = structureTemplate.getZeroPositionWithTransform(blockPos2, Mirror.NONE, rotation);
        structureTemplate.placeInWorld(worldGenLevel, blockPos3, blockPos3, structurePlaceSettings, randomSource, 3);
        return true;
    }
}

