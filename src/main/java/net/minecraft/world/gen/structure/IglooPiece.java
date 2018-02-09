package net.minecraft.world.gen.structure;

import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class IglooPiece extends TemplePiece {
    private static final Identifier IGLOO_STRUCTURE_LOCATION = new Identifier("igloo/igloo_top");
    private static final Identifier LADDER_STRUCTURE_LOCATION = new Identifier("igloo/igloo_middle");
    private static final Identifier LABORATORY_STRUCTURE_LOCATION = new Identifier("igloo/igloo_bottom");

    public static void register() {
        StructureRegistry.registerPiece(IglooPiece.class, "Iglu");
    }

    public IglooPiece() {
    }

    public IglooPiece(Random random, int i, int j) {
        super(random, i, 64, j, 7, 5, 8);
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox) {
        if (!this.updateHPos(worldAccess, structureBox, -1)) {
            return false;
        }

        StructureBox structureBox2 = this.getBounds();
        BlockPos blockPos = new BlockPos(structureBox2.minX, structureBox2.minY, structureBox2.minZ);
        BlockRotation[] blockRotations = BlockRotation.values();
        MinecraftServer minecraftServer = worldAccess.getServer();
        StructureManager structureManager = worldAccess.getStorage().getStructureManager();
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
            .setRotation(blockRotations[random.nextInt(blockRotations.length)])
            .setIgnoredBlock(Blocks.STRUCTURE_VOID)
            .setBox(structureBox2);
        StructureTemplate structureTemplate = structureManager.getOrCreate(IGLOO_STRUCTURE_LOCATION);
        structureTemplate.placeInChunk(worldAccess, blockPos, structurePlaceSettings);
        if (random.nextDouble() < 0.5) {
            StructureTemplate structureTemplate2 = structureManager.getOrCreate(LADDER_STRUCTURE_LOCATION);
            StructureTemplate structureTemplate3 = structureManager.getOrCreate(LABORATORY_STRUCTURE_LOCATION);
            int i = random.nextInt(8) + 4;

            for (int j = 0; j < i; j++) {
                BlockPos blockPos2 = structureTemplate.findConnectionPos(
                    structurePlaceSettings, new BlockPos(3, -1 - j * 3, 5), structurePlaceSettings, new BlockPos(1, 2, 1)
                );
                structureTemplate2.placeInChunk(worldAccess, blockPos.add(blockPos2), structurePlaceSettings);
            }

            BlockPos blockPos3 = blockPos.add(
                structureTemplate.findConnectionPos(structurePlaceSettings, new BlockPos(3, -1 - i * 3, 5), structurePlaceSettings, new BlockPos(3, 5, 7))
            );
            structureTemplate3.placeInChunk(worldAccess, blockPos3, structurePlaceSettings);
            Map<BlockPos, String> map = structureTemplate3.filterBlocks(blockPos3, structurePlaceSettings);

            for (Entry<BlockPos, String> entry : map.entrySet()) {
                if ("chest".equals(entry.getValue())) {
                    BlockPos blockPos4 = entry.getKey();
                    worldAccess.setBlockState(blockPos4, Blocks.AIR.defaultState(), 3);
                    BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos4.down());
                    if (blockEntity instanceof ChestBlockEntity) {
                        ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.IGLOO, random.nextLong());
                    }
                }
            }
        } else {
            BlockPos blockPos5 = StructureTemplate.calculateRelativePos(structurePlaceSettings, new BlockPos(3, 0, 5));
            worldAccess.setBlockState(blockPos.add(blockPos5), Blocks.SNOW.defaultState(), 3);
        }

        return true;
    }
}

