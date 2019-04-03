package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_53712645;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.BlockRotProcessor;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class FossilFeature extends Feature<FlowerConfiguration> {
    private static final Identifier SPINE_1 = new Identifier("fossil/spine_1");
    private static final Identifier SPINE_2 = new Identifier("fossil/spine_2");
    private static final Identifier SPINE_3 = new Identifier("fossil/spine_3");
    private static final Identifier SPINE_4 = new Identifier("fossil/spine_4");
    private static final Identifier COAL_SPINE_1 = new Identifier("fossil/spine_1_coal");
    private static final Identifier COAL_SPINE_2 = new Identifier("fossil/spine_2_coal");
    private static final Identifier COAL_SPINE_3 = new Identifier("fossil/spine_3_coal");
    private static final Identifier COAL_SPINE_4 = new Identifier("fossil/spine_4_coal");
    private static final Identifier SKULL_1 = new Identifier("fossil/skull_1");
    private static final Identifier SKULL_2 = new Identifier("fossil/skull_2");
    private static final Identifier SKULL_3 = new Identifier("fossil/skull_3");
    private static final Identifier SKULL_4 = new Identifier("fossil/skull_4");
    private static final Identifier COAL_SKULL_1 = new Identifier("fossil/skull_1_coal");
    private static final Identifier COAL_SKULL_2 = new Identifier("fossil/skull_2_coal");
    private static final Identifier COAL_SKULL_3 = new Identifier("fossil/skull_3_coal");
    private static final Identifier COAL_SKULL_4 = new Identifier("fossil/skull_4_coal");
    private static final Identifier[] FOSSILS = new Identifier[]{SPINE_1, SPINE_2, SPINE_3, SPINE_4, SKULL_1, SKULL_2, SKULL_3, SKULL_4};
    private static final Identifier[] COAL_FOSSILS = new Identifier[]{
        COAL_SPINE_1, COAL_SPINE_2, COAL_SPINE_3, COAL_SPINE_4, COAL_SKULL_1, COAL_SKULL_2, COAL_SKULL_3, COAL_SKULL_4
    };

    public FossilFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        Random random2 = worldAccess.getRandom();
        BlockRotation[] blockRotations = BlockRotation.values();
        BlockRotation blockRotation = blockRotations[random2.nextInt(blockRotations.length)];
        int i = random2.nextInt(FOSSILS.length);
        StructureManager structureManager = ((ServerWorld)worldAccess.getWorld()).m_73575718().m_86365275();
        StructureTemplate structureTemplate = structureManager.getOrCreate(FOSSILS[i]);
        StructureTemplate structureTemplate2 = structureManager.getOrCreate(COAL_FOSSILS[i]);
        ChunkPos chunkPos = new ChunkPos(blockPos);
        StructureBox structureBox = new StructureBox(
            chunkPos.getMinBlockPosX(), 0, chunkPos.getMinBlockPosZ(), chunkPos.getMaxBlockPosX(), 256, chunkPos.getMaxBlockPosZ()
        );
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
            .setRotation(blockRotation)
            .setBox(structureBox)
            .setRandom(random2)
            .m_70285938(C_53712645.f_50724789);
        BlockPos blockPos2 = structureTemplate.getSize(blockRotation);
        int j = random2.nextInt(16 - blockPos2.getX());
        int k = random2.nextInt(16 - blockPos2.getZ());
        int l = 256;

        for (int m = 0; m < blockPos2.getX(); m++) {
            for (int n = 0; n < blockPos2.getZ(); n++) {
                l = Math.min(l, worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, blockPos.getX() + m + j, blockPos.getZ() + n + k));
            }
        }

        int o = Math.max(l - 15 - random2.nextInt(10), 10);
        BlockPos blockPos3 = structureTemplate.getZeroPositionWithTransform(blockPos.add(j, o, k), BlockMirror.NONE, blockRotation);
        BlockRotProcessor blockRotProcessor = new BlockRotProcessor(0.9F);
        structurePlaceSettings.m_48218271().m_70285938(blockRotProcessor);
        structureTemplate.place(worldAccess, blockPos3, structurePlaceSettings, 4);
        structurePlaceSettings.m_88566111(blockRotProcessor);
        BlockRotProcessor blockRotProcessor2 = new BlockRotProcessor(0.1F);
        structurePlaceSettings.m_48218271().m_70285938(blockRotProcessor2);
        structureTemplate2.place(worldAccess, blockPos3, structurePlaceSettings, 4);
        return true;
    }
}

