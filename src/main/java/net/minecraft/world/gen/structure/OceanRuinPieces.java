package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import net.minecraft.world.gen.structure.template.TemplateStructurePiece;

public class OceanRuinPieces {
    private static final Identifier[] WARM_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/warm_1"),
        new Identifier("underwater_ruin/warm_2"),
        new Identifier("underwater_ruin/warm_3"),
        new Identifier("underwater_ruin/warm_4"),
        new Identifier("underwater_ruin/warm_5"),
        new Identifier("underwater_ruin/warm_6"),
        new Identifier("underwater_ruin/warm_7"),
        new Identifier("underwater_ruin/warm_8")
    };
    private static final Identifier[] BRICK_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/brick_1"),
        new Identifier("underwater_ruin/brick_2"),
        new Identifier("underwater_ruin/brick_3"),
        new Identifier("underwater_ruin/brick_4"),
        new Identifier("underwater_ruin/brick_5"),
        new Identifier("underwater_ruin/brick_6"),
        new Identifier("underwater_ruin/brick_7"),
        new Identifier("underwater_ruin/brick_8")
    };
    private static final Identifier[] CRACKED_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/cracked_1"),
        new Identifier("underwater_ruin/cracked_2"),
        new Identifier("underwater_ruin/cracked_3"),
        new Identifier("underwater_ruin/cracked_4"),
        new Identifier("underwater_ruin/cracked_5"),
        new Identifier("underwater_ruin/cracked_6"),
        new Identifier("underwater_ruin/cracked_7"),
        new Identifier("underwater_ruin/cracked_8")
    };
    private static final Identifier[] MOSSY_LOCATION = new Identifier[]{
        new Identifier("underwater_ruin/mossy_1"),
        new Identifier("underwater_ruin/mossy_2"),
        new Identifier("underwater_ruin/mossy_3"),
        new Identifier("underwater_ruin/mossy_4"),
        new Identifier("underwater_ruin/mossy_5"),
        new Identifier("underwater_ruin/mossy_6"),
        new Identifier("underwater_ruin/mossy_7"),
        new Identifier("underwater_ruin/mossy_8")
    };
    private static final Identifier[] BIG_BRICK_LOCATION = new Identifier[]{
        new Identifier("underwater_ruin/big_brick_1"),
        new Identifier("underwater_ruin/big_brick_2"),
        new Identifier("underwater_ruin/big_brick_3"),
        new Identifier("underwater_ruin/big_brick_8")
    };
    private static final Identifier[] BIG_MOSSY_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/big_mossy_1"),
        new Identifier("underwater_ruin/big_mossy_2"),
        new Identifier("underwater_ruin/big_mossy_3"),
        new Identifier("underwater_ruin/big_mossy_8")
    };
    private static final Identifier[] BIG_CRACKED_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/big_cracked_1"),
        new Identifier("underwater_ruin/big_cracked_2"),
        new Identifier("underwater_ruin/big_cracked_3"),
        new Identifier("underwater_ruin/big_cracked_8")
    };
    private static final Identifier[] BIG_WARM_LOCATIONS = new Identifier[]{
        new Identifier("underwater_ruin/big_warm_4"),
        new Identifier("underwater_ruin/big_warm_5"),
        new Identifier("underwater_ruin/big_warm_6"),
        new Identifier("underwater_ruin/big_warm_7")
    };

    public static void register() {
        StructureRegistry.registerPiece(OceanRuinPieces.OceanRuin.class, "ORP");
    }

    private static Identifier pickWarmPiece(Random random) {
        return WARM_LOCATIONS[random.nextInt(WARM_LOCATIONS.length)];
    }

    private static Identifier pickBigWarmPiece(Random random) {
        return BIG_WARM_LOCATIONS[random.nextInt(BIG_WARM_LOCATIONS.length)];
    }

    public static void addPieces(
        StructureManager structureManager,
        BlockPos blockPos,
        BlockRotation blockRotation,
        List<StructurePiece> list,
        Random random,
        OceanRuinConfiguration oceanRuinConfiguration
    ) {
        boolean bl = random.nextFloat() <= oceanRuinConfiguration.largeProbability;
        float f = bl ? 0.9F : 0.8F;
        addPieces(structureManager, blockPos, blockRotation, list, random, oceanRuinConfiguration, bl, f);
        if (bl && random.nextFloat() <= oceanRuinConfiguration.clusterProbability) {
            addClusterPiece(structureManager, random, blockRotation, blockPos, oceanRuinConfiguration, list);
        }
    }

    private static void addClusterPiece(
        StructureManager structureManager,
        Random random,
        BlockRotation blockRotation,
        BlockPos blockPos,
        OceanRuinConfiguration oceanRuinConfiguration,
        List<StructurePiece> list
    ) {
        int i = blockPos.getX();
        int j = blockPos.getZ();
        BlockPos blockPos2 = StructureTemplate.transform(new BlockPos(15, 0, 15), BlockMirror.NONE, blockRotation, new BlockPos(0, 0, 0)).add(i, 0, j);
        StructureBox structureBox = StructureBox.of(i, 0, j, blockPos2.getX(), 0, blockPos2.getZ());
        BlockPos blockPos3 = new BlockPos(Math.min(i, blockPos2.getX()), 0, Math.min(j, blockPos2.getZ()));
        List<BlockPos> list2 = allPositions(random, blockPos3.getX(), blockPos3.getZ());
        int k = MathHelper.nextInt(random, 4, 8);

        for (int l = 0; l < k; l++) {
            if (!list2.isEmpty()) {
                int m = random.nextInt(list2.size());
                BlockPos blockPos4 = list2.remove(m);
                int n = blockPos4.getX();
                int o = blockPos4.getZ();
                BlockRotation blockRotation2 = BlockRotation.values()[random.nextInt(BlockRotation.values().length)];
                BlockPos blockPos5 = StructureTemplate.transform(new BlockPos(5, 0, 6), BlockMirror.NONE, blockRotation2, new BlockPos(0, 0, 0)).add(n, 0, o);
                StructureBox structureBox2 = StructureBox.of(n, 0, o, blockPos5.getX(), 0, blockPos5.getZ());
                if (!structureBox2.intersects(structureBox)) {
                    addPieces(structureManager, blockPos4, blockRotation2, list, random, oceanRuinConfiguration, false, 0.8F);
                }
            }
        }
    }

    private static List<BlockPos> allPositions(Random random, int i, int j) {
        List<BlockPos> list = Lists.newArrayList();
        list.add(new BlockPos(i - 16 + MathHelper.nextInt(random, 1, 8), 90, j + 16 + MathHelper.nextInt(random, 1, 7)));
        list.add(new BlockPos(i - 16 + MathHelper.nextInt(random, 1, 8), 90, j + MathHelper.nextInt(random, 1, 7)));
        list.add(new BlockPos(i - 16 + MathHelper.nextInt(random, 1, 8), 90, j - 16 + MathHelper.nextInt(random, 4, 8)));
        list.add(new BlockPos(i + MathHelper.nextInt(random, 1, 7), 90, j + 16 + MathHelper.nextInt(random, 1, 7)));
        list.add(new BlockPos(i + MathHelper.nextInt(random, 1, 7), 90, j - 16 + MathHelper.nextInt(random, 4, 6)));
        list.add(new BlockPos(i + 16 + MathHelper.nextInt(random, 1, 7), 90, j + 16 + MathHelper.nextInt(random, 3, 8)));
        list.add(new BlockPos(i + 16 + MathHelper.nextInt(random, 1, 7), 90, j + MathHelper.nextInt(random, 1, 7)));
        list.add(new BlockPos(i + 16 + MathHelper.nextInt(random, 1, 7), 90, j - 16 + MathHelper.nextInt(random, 4, 8)));
        return list;
    }

    private static void addPieces(
        StructureManager structureManager,
        BlockPos blockPos,
        BlockRotation blockRotation,
        List<StructurePiece> list,
        Random random,
        OceanRuinConfiguration oceanRuinConfiguration,
        boolean bl,
        float f
    ) {
        if (oceanRuinConfiguration.type == OceanRuinStructure.Type.WARM) {
            Identifier identifier = bl ? pickBigWarmPiece(random) : pickWarmPiece(random);
            list.add(new OceanRuinPieces.OceanRuin(structureManager, identifier, blockPos, blockRotation, f, oceanRuinConfiguration.type, bl));
        } else if (oceanRuinConfiguration.type == OceanRuinStructure.Type.COLD) {
            Identifier[] identifiers = bl ? BIG_BRICK_LOCATION : BRICK_LOCATIONS;
            Identifier[] identifiers2 = bl ? BIG_CRACKED_LOCATIONS : CRACKED_LOCATIONS;
            Identifier[] identifiers3 = bl ? BIG_MOSSY_LOCATIONS : MOSSY_LOCATION;
            int i = random.nextInt(identifiers.length);
            list.add(new OceanRuinPieces.OceanRuin(structureManager, identifiers[i], blockPos, blockRotation, f, oceanRuinConfiguration.type, bl));
            list.add(new OceanRuinPieces.OceanRuin(structureManager, identifiers2[i], blockPos, blockRotation, 0.7F, oceanRuinConfiguration.type, bl));
            list.add(new OceanRuinPieces.OceanRuin(structureManager, identifiers3[i], blockPos, blockRotation, 0.5F, oceanRuinConfiguration.type, bl));
        }
    }

    public static class OceanRuin extends TemplateStructurePiece {
        private OceanRuinStructure.Type type;
        private float integrity;
        private Identifier templateLocation;
        private BlockRotation rotation;
        private boolean large;

        public OceanRuin() {
        }

        public OceanRuin(
            StructureManager structureManager,
            Identifier identifier,
            BlockPos blockPos,
            BlockRotation blockRotation,
            float f,
            OceanRuinStructure.Type type,
            boolean bl
        ) {
            super(0);
            this.templateLocation = identifier;
            this.pos = blockPos;
            this.rotation = blockRotation;
            this.integrity = f;
            this.type = type;
            this.large = bl;
            this.loadTemplate(structureManager);
        }

        private void loadTemplate(StructureManager structureManager) {
            StructureTemplate structureTemplate = structureManager.getOrCreate(this.templateLocation);
            StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings()
                .setRotation(this.rotation)
                .setMirror(BlockMirror.NONE)
                .setIgnoredBlock(Blocks.AIR);
            this.setup(structureTemplate, this.pos, structurePlaceSettings);
        }

        @Override
        protected void writeNbt(NbtCompound nbtCompound) {
            super.writeNbt(nbtCompound);
            nbtCompound.putString("Template", this.templateLocation.toString());
            nbtCompound.putString("Rot", this.rotation.name());
            nbtCompound.putFloat("Integrity", this.integrity);
            nbtCompound.putString("BiomeType", this.type.toString());
            nbtCompound.putBoolean("IsLarge", this.large);
        }

        @Override
        protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
            super.readNbt(nbtCompound, structureManager);
            this.templateLocation = new Identifier(nbtCompound.getString("Template"));
            this.rotation = BlockRotation.valueOf(nbtCompound.getString("Rot"));
            this.integrity = nbtCompound.getFloat("Integrity");
            this.type = OceanRuinStructure.Type.valueOf(nbtCompound.getString("BiomeType"));
            this.large = nbtCompound.getBoolean("IsLarge");
            this.loadTemplate(structureManager);
        }

        @Override
        protected void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox) {
            if ("chest".equals(string)) {
                BlockState blockState = Blocks.CHEST.defaultState();
                if (worldAccess.getFluidState(blockPos).is(FluidTags.WATER)) {
                    blockState = blockState.set(ChestBlock.WATERLOGGED, true);
                }

                worldAccess.setBlockState(blockPos, blockState, 2);
                BlockEntity blockEntity = worldAccess.getBlockEntity(blockPos);
                if (blockEntity instanceof ChestBlockEntity) {
                    ((ChestBlockEntity)blockEntity)
                        .setLootTable(this.large ? BuiltInLootTables.UNDERWATER_RUIN_BIG : BuiltInLootTables.UNDERWATER_RUIN_SMALL, random.nextLong());
                }

                if (blockPos.getY() < worldAccess.getSeaLevel()) {
                    DolphinEntity.m_30313033(blockPos, worldAccess, random);
                }
            } else if ("drowned".equals(string)) {
                DrownedEntity drownedEntity = new DrownedEntity(worldAccess.getWorld());
                drownedEntity.setPersistent();
                drownedEntity.refreshPositionAndAngles(blockPos, 0.0F, 0.0F);
                worldAccess.addEntity(drownedEntity);
                if (blockPos.getY() > worldAccess.getSeaLevel()) {
                    worldAccess.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
                } else {
                    worldAccess.setBlockState(blockPos, Blocks.WATER.defaultState(), 2);
                }
            }
        }

        @Override
        public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
            this.settings.setIntegrity(this.integrity);
            int i = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, this.pos.getX(), this.pos.getZ());
            this.pos = new BlockPos(this.pos.getX(), i, this.pos.getZ());
            BlockPos blockPos = StructureTemplate.transform(
                    new BlockPos(this.template.getSize().getX() - 1, 0, this.template.getSize().getZ() - 1),
                    BlockMirror.NONE,
                    this.rotation,
                    new BlockPos(0, 0, 0)
                )
                .add(this.pos);
            this.pos = new BlockPos(this.pos.getX(), this.getHeight(this.pos, worldAccess, blockPos), this.pos.getZ());
            return super.postProcess(worldAccess, random, structureBox, chunkPos);
        }

        private int getHeight(BlockPos blockPos, BlockView blockView, BlockPos blockPos2) {
            int i = blockPos.getY();
            int j = 512;
            int k = i - 1;
            int l = 0;

            for (BlockPos blockPos3 : BlockPos.iterateRegion(blockPos, blockPos2)) {
                int m = blockPos3.getX();
                int n = blockPos3.getZ();
                int o = blockPos.getY() - 1;
                BlockPos.Mutable mutable = new BlockPos.Mutable(m, o, n);
                BlockState blockState = blockView.getBlockState(mutable);

                for (FluidState fluidState = blockView.getFluidState(mutable);
                    (blockState.isAir() || fluidState.is(FluidTags.WATER) || blockState.getBlock().is(BlockTags.ICE)) && o > 1;
                    fluidState = blockView.getFluidState(mutable)
                ) {
                    mutable.set(m, --o, n);
                    blockState = blockView.getBlockState(mutable);
                }

                j = Math.min(j, o);
                if (o < k - 2) {
                    l++;
                }
            }

            int p = Math.abs(blockPos.getX() - blockPos2.getX());
            if (k - j > 2 && l > p - 2) {
                i = j + 1;
            }

            return i;
        }
    }
}

