package net.minecraft.world.gen.structure;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.world.biome.Biome__SpawnEntry;

public class FortressStructure extends StructureFeature {
    private List monsterSpawnEntries = Lists.newArrayList();

    public FortressStructure() {
        this.monsterSpawnEntries.add(new Biome__SpawnEntry(BlazeEntity.class, 10, 2, 3));
        this.monsterSpawnEntries.add(new Biome__SpawnEntry(ZombiePigmanEntity.class, 5, 4, 4));
        this.monsterSpawnEntries.add(new Biome__SpawnEntry(SkeletonEntity.class, 10, 4, 4));
        this.monsterSpawnEntries.add(new Biome__SpawnEntry(MagmaCubeEntity.class, 3, 4, 4));
    }

    @Override
    public String getName() {
        return "Fortress";
    }

    public List getMonsterSpawnEntries() {
        return this.monsterSpawnEntries;
    }

    @Override
    protected boolean isFeatureChunk(int var1, int var2) {
        int var3 = var1 >> 4;
        int var4 = var2 >> 4;
        this.random.setSeed(var3 ^ var4 << 4 ^ this.world.getSeed());
        this.random.nextInt();
        if (this.random.nextInt(3) != 0) {
            return false;
        } else {
            return var1 != (var3 << 4) + 4 + this.random.nextInt(8) ? false : var2 == (var4 << 4) + 4 + this.random.nextInt(8);
        }
    }

    @Override
    protected StructureStart createStructure(int var1, int var2) {
        return new FortressStructure__Start(this.world, this.random, var1, var2);
    }
}

