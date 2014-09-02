package net.minecraft.structure;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.entity.SpawnEntry;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.world.gen.GeneratorConfig;
import net.minecraft.world.gen.class_1260;

public class NetherFortressStructure extends StructureFeature {
    private List monsterSpawns = Lists.newArrayList();

    public NetherFortressStructure() {
        this.monsterSpawns.add(new SpawnEntry(BlazeEntity.class, 10, 2, 3));
        this.monsterSpawns.add(new SpawnEntry(ZombiePigmanEntity.class, 5, 4, 4));
        this.monsterSpawns.add(new SpawnEntry(SkeletonEntity.class, 10, 4, 4));
        this.monsterSpawns.add(new SpawnEntry(MagmaCubeEntity.class, 3, 4, 4));
    }

    @Override
    public String getName() {
        return "Fortress";
    }

    public List getMonsterSpawns() {
        return this.monsterSpawns;
    }

    @Override
    protected boolean shouldStartAt(int var1, int var2) {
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
    protected GeneratorConfig getGeneratorConfig(int var1, int var2) {
        return new class_1260(this.world, this.random, var1, var2);
    }
}

