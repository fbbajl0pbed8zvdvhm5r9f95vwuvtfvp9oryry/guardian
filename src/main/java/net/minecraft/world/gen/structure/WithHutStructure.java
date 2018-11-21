package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.function.Function;
import net.minecraft.entity.EntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.feature.FlowerConfiguration;
import net.minecraft.world.gen.structure.template.StructureManager;

public class WithHutStructure extends TempleFeature<FlowerConfiguration> {
    private static final List<Biome.SpawnEntry> SPAWN_ENTRIES = Lists.newArrayList(new Biome.SpawnEntry(EntityType.WITCH, 1, 1, 1));
    private static final List<Biome.SpawnEntry> f_34189663 = Lists.newArrayList(new Biome.SpawnEntry(EntityType.CAT, 1, 1, 1));

    public WithHutStructure(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    @Override
    public String getName() {
        return "Swamp_Hut";
    }

    @Override
    public int getLookupRange() {
        return 3;
    }

    @Override
    public StructureFeature.C_84181435 createStructure() {
        return WithHutStructure.Start::new;
    }

    @Override
    protected int getRandomSalt() {
        return 14357620;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries() {
        return SPAWN_ENTRIES;
    }

    @Override
    public List<Biome.SpawnEntry> m_87927497() {
        return f_34189663;
    }

    public boolean isWitchHut(WorldAccess worldAccess, BlockPos blockPos) {
        StructureStart structureStart = this.findStructure(worldAccess, blockPos, true);
        if (structureStart != StructureStart.f_36001486 && structureStart instanceof WithHutStructure.Start && !structureStart.getPieces().isEmpty()) {
            StructurePiece structurePiece = structureStart.getPieces().get(0);
            return structurePiece instanceof SwapHutPiece;
        } else {
            return false;
        }
    }

    public static class Start extends StructureStart {
        public Start(StructureFeature<?> structureFeature, int i, int j, Biome biome, StructureBox structureBox, int k, long l) {
            super(structureFeature, i, j, biome, structureBox, k, l);
        }

        @Override
        public void m_49330310(AbstractChunkGenerator<?> abstractChunkGenerator, StructureManager structureManager, int i, int j, Biome biome) {
            SwapHutPiece swapHutPiece = new SwapHutPiece(this.f_77382534, i * 16, j * 16);
            this.pieces.add(swapHutPiece);
            this.findBounds();
        }
    }
}

