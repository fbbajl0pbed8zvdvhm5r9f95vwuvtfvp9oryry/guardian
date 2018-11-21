package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_16447690;
import net.minecraft.unmapped.C_53712645;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class IglooPiece {
    private static final Identifier IGLOO_STRUCTURE_LOCATION = new Identifier("igloo/top");
    private static final Identifier LADDER_STRUCTURE_LOCATION = new Identifier("igloo/middle");
    private static final Identifier LABORATORY_STRUCTURE_LOCATION = new Identifier("igloo/bottom");
    private static final Map<Identifier, BlockPos> PIVOTS = ImmutableMap.of(
        IGLOO_STRUCTURE_LOCATION, new BlockPos(3, 5, 5), LADDER_STRUCTURE_LOCATION, new BlockPos(1, 3, 1), LABORATORY_STRUCTURE_LOCATION, new BlockPos(3, 6, 7)
    );
    private static final Map<Identifier, BlockPos> OFFSETS = ImmutableMap.of(
        IGLOO_STRUCTURE_LOCATION,
        new BlockPos(0, 0, 0),
        LADDER_STRUCTURE_LOCATION,
        new BlockPos(2, -3, 4),
        LABORATORY_STRUCTURE_LOCATION,
        new BlockPos(0, -3, -2)
    );

    public static void add(
        StructureManager structureManager,
        BlockPos blockPos,
        BlockRotation blockRotation,
        List<StructurePiece> list,
        Random random,
        FlowerConfiguration flowerConfiguration
    ) {
        if (random.nextDouble() < 0.5) {
            int i = random.nextInt(8) + 4;
            list.add(new IglooPiece.Igloo(structureManager, LABORATORY_STRUCTURE_LOCATION, blockPos, blockRotation, i * 3));

            for (int j = 0; j < i - 1; j++) {
                list.add(new IglooPiece.Igloo(structureManager, LADDER_STRUCTURE_LOCATION, blockPos, blockRotation, j * 3));
            }
        }

        list.add(new IglooPiece.Igloo(structureManager, IGLOO_STRUCTURE_LOCATION, blockPos, blockRotation, 0));
    }

    public static class Igloo extends TemplateStructurePiece {
        private final Identifier templateLocation;
        private final BlockRotation rotation;

        public Igloo(StructureManager structureManager, Identifier identifier, BlockPos blockPos, BlockRotation blockRotation, int i) {
            super(C_16447690.f_84119119, 0);
            this.templateLocation = identifier;
            BlockPos blockPos2 = IglooPiece.OFFSETS.get(identifier);
            this.pos = blockPos.add(blockPos2.getX(), blockPos2.getY() - i, blockPos2.getZ());
            this.rotation = blockRotation;
            this.loadTemplate(structureManager);
        }

        public Igloo(StructureManager structureManager, NbtCompound nbtCompound) {
            super(C_16447690.f_84119119, nbtCompound);
            this.templateLocation = new Identifier(nbtCompound.getString("Template"));
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.loadTemplate(structureManager);
        }

        private void loadTemplate(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(this.templateLocation);
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setRotation(this.rotation)
                .setMirror(BlockMirror.NONE)
                .setPivot(IglooPiece.PIVOTS.get(this.templateLocation))
                .m_70285938(C_53712645.f_97884617);
            this.setup(structureTemplate, this.pos, structurePlaceSettings);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.templateLocation.toString());
            nbtCompound.putString("Rot", this.rotation.name());
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox) {
            if ("chest".equals(string)) {
                worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
                BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos.down());
                if (blockEntity instanceof ChestBlockEntity) {
                    ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.IGLOO, random.nextLong());
                }
            }
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setRotation(this.rotation)
                .setMirror(BlockMirror.NONE)
                .setPivot(IglooPiece.PIVOTS.get(this.templateLocation))
                .m_70285938(C_53712645.f_97884617);
            BlockPos blockPos = IglooPiece.OFFSETS.get(this.templateLocation);
            BlockPos blockPos2 = this.pos
                .add(StructureTemplate.calculateRelativePos(structurePlaceSettings, new BlockPos(3 - blockPos.getX(), 0, 0 - blockPos.getZ())));
            int i = worldAccess.getHeight(HeightMap.Type.WORLD_SURFACE_WORLDGEN, blockPos2.getX(), blockPos2.getZ());
            BlockPos blockPos3 = this.pos;
            this.pos = this.pos.add(0, i - 90 - 1, 0);
            boolean bl = super.postProcess(worldAccess, random, structureBox, chunkPos);
            if (this.templateLocation.equals(IglooPiece.IGLOO_STRUCTURE_LOCATION)) {
                BlockPos blockPos4 = this.pos.add(StructureTemplate.calculateRelativePos(structurePlaceSettings, new BlockPos(3, 0, 5)));
                BlockState blockState = worldAccess.getBlockState(blockPos4.down());
                if (!blockState.isAir() && blockState.getBlock() != Blocks.LADDER) {
                    worldAccess.setBlockState(blockPos4, Blocks.SNOW.defaultState(), 3);
                }
            }

            this.pos = blockPos3;
            return bl;
        }
    }
}

