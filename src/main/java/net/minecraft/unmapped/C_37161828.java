package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;

public class C_37161828 {
    private static final List<C_37161828.C_21696884> f_53430486 = Arrays.asList(
        new C_37161828.C_21696884(EntityType.PILLAGER, 80), new C_37161828.C_21696884(EntityType.VINDICATION_ILLAGER, 20)
    );
    private int f_41593013;

    public int m_41747469(ServerWorld serverWorld, boolean bl, boolean bl2) {
        if (!bl) {
            return 0;
        }

        Random random = serverWorld.random;
        this.f_41593013--;
        if (this.f_41593013 > 0) {
            return 0;
        }

        this.f_41593013 = this.f_41593013 + 6000 + random.nextInt(1200);
        long l = serverWorld.getTimeOfDay() / 24000L;
        if (l < 5L || !serverWorld.isSunny()) {
            return 0;
        }

        if (random.nextInt(5) != 0) {
            return 0;
        }

        int i = serverWorld.m_82008136().size();
        if (i < 1) {
            return 0;
        }

        PlayerEntity playerEntity = serverWorld.m_82008136().get(random.nextInt(i));
        if (playerEntity.isSpectator()) {
            return 0;
        }

        if (serverWorld.m_26091050(playerEntity.getSourceBlockPos())) {
            return 0;
        }

        int j = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        int k = (24 + random.nextInt(24)) * (random.nextBoolean() ? -1 : 1);
        BlockPos blockPos = new BlockPos(playerEntity).add(j, 0, k);
        if (!serverWorld.isAreaLoaded(
            blockPos.getX() - 10, blockPos.getY() - 10, blockPos.getZ() - 10, blockPos.getX() + 10, blockPos.getY() + 10, blockPos.getZ() + 10
        )) {
            return 0;
        }

        Biome biome = serverWorld.getBiome(blockPos);
        Biome.BiomeCategory biomeCategory = biome.getBiomeCategory();
        if (biomeCategory != Biome.BiomeCategory.PLAINS
            && biomeCategory != Biome.BiomeCategory.TAIGA
            && biomeCategory != Biome.BiomeCategory.DESERT
            && biomeCategory != Biome.BiomeCategory.SAVANNA) {
            return 0;
        }

        int m = 1;
        this.m_50351032(serverWorld, blockPos, random, true);
        int n = (int)Math.ceil(serverWorld.getLocalDifficulty(blockPos).get());

        for (int o = 0; o < n; o++) {
            m++;
            this.m_50351032(serverWorld, blockPos, random, false);
        }

        return m;
    }

    private void m_50351032(World world, BlockPos blockPos, Random random, boolean bl) {
        C_37161828.C_21696884 c_21696884 = WeightedPicker.pick(random, f_53430486);
        C_83927892 c_83927892 = c_21696884.f_00361720.create(world);
        if (c_83927892 != null) {
            double d = blockPos.getX() + random.nextInt(5) - random.nextInt(5);
            double e = blockPos.getZ() + random.nextInt(5) - random.nextInt(5);
            BlockPos blockPos2 = c_83927892.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(d, blockPos.getY(), e));
            if (bl) {
                c_83927892.m_03458285(true);
                c_83927892.m_42342149();
            }

            c_83927892.setPosition(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            c_83927892.initialize(world, world.getLocalDifficulty(blockPos2), C_31453009.PATROL, null, null);
            world.addEntity(c_83927892);
        }
    }

    public static class C_21696884 extends WeightedPicker.Entry {
        public final EntityType<? extends C_83927892> f_00361720;

        public C_21696884(EntityType<? extends C_83927892> entityType, int i) {
            super(i);
            this.f_00361720 = entityType;
        }
    }
}

