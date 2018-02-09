package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class FossilFeature extends Feature<FeatureConfiguration> {
    private static final Identifier SPINE_1 = new Identifier("fossils/fossil_spine_01");
    private static final Identifier SPINE_2 = new Identifier("fossils/fossil_spine_02");
    private static final Identifier SPINE_3 = new Identifier("fossils/fossil_spine_03");
    private static final Identifier SPINE_4 = new Identifier("fossils/fossil_spine_04");
    private static final Identifier COAL_SPINE_1 = new Identifier("fossils/fossil_spine_01_coal");
    private static final Identifier COAL_SPINE_2 = new Identifier("fossils/fossil_spine_02_coal");
    private static final Identifier COAL_SPINE_3 = new Identifier("fossils/fossil_spine_03_coal");
    private static final Identifier COAL_SPINE_4 = new Identifier("fossils/fossil_spine_04_coal");
    private static final Identifier SKULL_1 = new Identifier("fossils/fossil_skull_01");
    private static final Identifier SKULL_2 = new Identifier("fossils/fossil_skull_02");
    private static final Identifier SKULL_3 = new Identifier("fossils/fossil_skull_03");
    private static final Identifier SKULL_4 = new Identifier("fossils/fossil_skull_04");
    private static final Identifier COAL_SKULL_1 = new Identifier("fossils/fossil_skull_01_coal");
    private static final Identifier COAL_SKULL_2 = new Identifier("fossils/fossil_skull_02_coal");
    private static final Identifier COAL_SKULL_3 = new Identifier("fossils/fossil_skull_03_coal");
    private static final Identifier COAL_SKULL_4 = new Identifier("fossils/fossil_skull_04_coal");
    private static final Identifier[] FOSSILS = new Identifier[]{SPINE_1, SPINE_2, SPINE_3, SPINE_4, SKULL_1, SKULL_2, SKULL_3, SKULL_4};
    private static final Identifier[] COAL_FOSSILS = new Identifier[]{
        COAL_SPINE_1, COAL_SPINE_2, COAL_SPINE_3, COAL_SPINE_4, COAL_SKULL_1, COAL_SKULL_2, COAL_SKULL_3, COAL_SKULL_4
    };

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        Random random2 = worldAccess.getRandom();
        MinecraftServer minecraftServer = worldAccess.getServer();
        BlockRotation[] blockRotations = BlockRotation.values();
        BlockRotation blockRotation = blockRotations[random2.nextInt(blockRotations.length)];
        int i = random2.nextInt(FOSSILS.length);
        StructureManager structureManager = worldAccess.getStorage().getStructureManager();
        StructureTemplate structureTemplate = structureManager.getOrCreate(FOSSILS[i]);
        StructureTemplate structureTemplate2 = structureManager.getOrCreate(COAL_FOSSILS[i]);
        ChunkPos chunkPos = new ChunkPos(blockPos);
        StructureBox structureBox = new StructureBox(
            chunkPos.getMinBlockPosX(), 0, chunkPos.getMinBlockPosZ(), chunkPos.getMaxBlockPosX(), 256, chunkPos.getMaxBlockPosZ()
        );
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings().setRotation(blockRotation).setBox(structureBox).setRandom(random2);
        BlockPos blockPos2 = structureTemplate.getSize(blockRotation);
        int j = random2.nextInt(16 - blockPos2.getX());
        int k = random2.nextInt(16 - blockPos2.getZ());
        int l = 256;

        for (int m = 0; m < blockPos2.getX(); m++) {
            for (int n = 0; n < blockPos2.getX(); n++) {
                l = Math.min(l, worldAccess.getHeight(blockPos.getX() + m + j, blockPos.getZ() + n + k));
            }
        }

        int o = Math.max(l - 15 - random2.nextInt(10), 10);
        BlockPos blockPos3 = structureTemplate.getZeroPositionWithTransform(blockPos.add(j, o, k), BlockMirror.NONE, blockRotation);
        structurePlaceSettings.setIntegrity(0.9F);
        structureTemplate.place(worldAccess, blockPos3, structurePlaceSettings, 4);
        structurePlaceSettings.setIntegrity(0.1F);
        structureTemplate2.place(worldAccess, blockPos3, structurePlaceSettings, 4);
        return true;
    }
}

