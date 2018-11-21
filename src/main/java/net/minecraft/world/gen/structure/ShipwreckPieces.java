package net.minecraft.world.gen.structure;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.entity.LootInventoryBlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_5169260;
import net.minecraft.unmapped.C_5922123;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class ShipwreckPieces {
    private static final BlockPos PIVOT = new BlockPos(4, 0, 15);
    private static final Identifier[] STRUCTURE_LOCATIONS_BEACHED = new Identifier[]{
        new Identifier("shipwreck/with_mast"),
        new Identifier("shipwreck/sideways_full"),
        new Identifier("shipwreck/sideways_fronthalf"),
        new Identifier("shipwreck/sideways_backhalf"),
        new Identifier("shipwreck/rightsideup_full"),
        new Identifier("shipwreck/rightsideup_fronthalf"),
        new Identifier("shipwreck/rightsideup_backhalf"),
        new Identifier("shipwreck/with_mast_degraded"),
        new Identifier("shipwreck/rightsideup_full_degraded"),
        new Identifier("shipwreck/rightsideup_fronthalf_degraded"),
        new Identifier("shipwreck/rightsideup_backhalf_degraded")
    };
    private static final Identifier[] STRUCTURE_LOCATIONS_OCEAN = new Identifier[]{
        new Identifier("shipwreck/with_mast"),
        new Identifier("shipwreck/upsidedown_full"),
        new Identifier("shipwreck/upsidedown_fronthalf"),
        new Identifier("shipwreck/upsidedown_backhalf"),
        new Identifier("shipwreck/sideways_full"),
        new Identifier("shipwreck/sideways_fronthalf"),
        new Identifier("shipwreck/sideways_backhalf"),
        new Identifier("shipwreck/rightsideup_full"),
        new Identifier("shipwreck/rightsideup_fronthalf"),
        new Identifier("shipwreck/rightsideup_backhalf"),
        new Identifier("shipwreck/with_mast_degraded"),
        new Identifier("shipwreck/upsidedown_full_degraded"),
        new Identifier("shipwreck/upsidedown_fronthalf_degraded"),
        new Identifier("shipwreck/upsidedown_backhalf_degraded"),
        new Identifier("shipwreck/sideways_full_degraded"),
        new Identifier("shipwreck/sideways_fronthalf_degraded"),
        new Identifier("shipwreck/sideways_backhalf_degraded"),
        new Identifier("shipwreck/rightsideup_full_degraded"),
        new Identifier("shipwreck/rightsideup_fronthalf_degraded"),
        new Identifier("shipwreck/rightsideup_backhalf_degraded")
    };

    public static void addPieces(
        StructureManager structureManager,
        BlockPos blockPos,
        BlockRotation blockRotation,
        List<StructurePiece> list,
        Random random,
        ShipwreckConfiguration shipwreckConfiguration
    ) {
        Identifier identifier = shipwreckConfiguration.beached
            ? STRUCTURE_LOCATIONS_BEACHED[random.nextInt(STRUCTURE_LOCATIONS_BEACHED.length)]
            : STRUCTURE_LOCATIONS_OCEAN[random.nextInt(STRUCTURE_LOCATIONS_OCEAN.length)];
        list.add(new ShipwreckPieces.Shipwreck(structureManager, identifier, blockPos, blockRotation, shipwreckConfiguration.beached));
    }

    public static class Shipwreck extends TemplateStructurePiece {
        private final BlockRotation rotation;
        private final Identifier templateLocation;
        private final boolean beached;

        public Shipwreck(StructureManager structureManager, Identifier identifier, BlockPos blockPos, BlockRotation blockRotation, boolean bl) {
            super(C_5169260.SHIPWRECK_PIECE, 0);
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.templateLocation = identifier;
            this.beached = bl;
            this.loadTemplate(structureManager);
        }

        public Shipwreck(StructureManager structureManager, NbtCompound nbtCompound) {
            super(C_5169260.SHIPWRECK_PIECE, nbtCompound);
            this.templateLocation = new Identifier(nbtCompound.getString("Template"));
            this.beached = nbtCompound.getBoolean("isBeached");
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.loadTemplate(structureManager);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.templateLocation.toString());
            nbtCompound.putBoolean("isBeached", this.beached);
            nbtCompound.putString("Rot", this.rotation.name());
        }

        private void loadTemplate(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(this.templateLocation);
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setRotation(this.rotation)
                .setMirror(BlockMirror.NONE)
                .setPivot(ShipwreckPieces.PIVOT)
                .m_7252936(C_5922123.f_6656145);
            this.setup(structureTemplate, this.pos, structurePlaceSettings);
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox) {
            if ("map_chest".equals(string)) {
                LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos.down(), BuiltInLootTables.SHIPWRECK_MAP);
            } else if ("treasure_chest".equals(string)) {
                LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos.down(), BuiltInLootTables.SHIPWRECK_TREASURE);
            } else if ("supply_chest".equals(string)) {
                LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos.down(), BuiltInLootTables.SHIPWRECK_SUPPLY);
            }
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            int i = 256;
            int j = 0;
            BlockPos blockPos = this.pos.add(this.template.getSize().getX() - 1, 0, this.template.getSize().getZ() - 1);

            for (BlockPos blockPos2 : BlockPos.iterateRegion(this.pos, blockPos)) {
                int k = worldAccess.getHeight(
                    this.beached ? HeightMap.Type.WORLD_SURFACE_WORLDGEN : HeightMap.Type.OCEAN_FLOOR_WORLDGEN, blockPos2.getX(), blockPos2.getZ()
                );
                j += k;
                i = Math.min(i, k);
            }

            j /= this.template.getSize().getX() * this.template.getSize().getZ();
            int l = this.beached ? i - this.template.getSize().getY() / 2 - random.nextInt(3) : j;
            this.pos = new BlockPos(this.pos.getX(), l, this.pos.getZ());
            return super.postProcess(worldAccess, random, structureBox, chunkPos);
        }
    }
}

