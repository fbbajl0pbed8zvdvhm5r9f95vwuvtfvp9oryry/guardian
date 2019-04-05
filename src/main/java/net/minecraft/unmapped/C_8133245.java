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

public class C_8133245 {
    private static final List<C_8133245.C_3134019> f_2220340 = Arrays.asList(
        new C_8133245.C_3134019(EntityType.f_8352723, 80), new C_8133245.C_3134019(EntityType.VINDICATION_ILLAGER, 20)
    );
    private int f_2960284;

    public int m_5402306(ServerWorld serverWorld, boolean bl, boolean bl2) {
        if (!bl) {
            return 0;
        }

        Random random = serverWorld.random;
        this.f_2960284--;
        if (this.f_2960284 > 0) {
            return 0;
        }

        this.f_2960284 = this.f_2960284 + 6000 + random.nextInt(1200);
        long l = serverWorld.getTimeOfDay() / 24000L;
        if (l < 5L || !serverWorld.isSunny()) {
            return 0;
        }

        if (random.nextInt(5) != 0) {
            return 0;
        }

        int i = serverWorld.m_2450655().size();
        if (i < 1) {
            return 0;
        }

        PlayerEntity playerEntity = serverWorld.m_2450655().get(random.nextInt(i));
        if (playerEntity.isSpectator()) {
            return 0;
        }

        if (serverWorld.m_9130187(playerEntity.getSourceBlockPos())) {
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
        this.m_8261201(serverWorld, blockPos, random, true);
        int n = (int)Math.ceil(serverWorld.getLocalDifficulty(blockPos).get());

        for (int o = 0; o < n; o++) {
            m++;
            this.m_8261201(serverWorld, blockPos, random, false);
        }

        return m;
    }

    private void m_8261201(World world, BlockPos blockPos, Random random, boolean bl) {
        C_8133245.C_3134019 c_3134019 = WeightedPicker.pick(random, f_2220340);
        C_4118253 c_4118253 = c_3134019.f_4224562.create(world);
        if (c_4118253 != null) {
            double d = blockPos.getX() + random.nextInt(5) - random.nextInt(5);
            double e = blockPos.getZ() + random.nextInt(5) - random.nextInt(5);
            BlockPos blockPos2 = c_4118253.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(d, blockPos.getY(), e));
            if (bl) {
                c_4118253.m_4373755(true);
                c_4118253.m_4906657();
            }

            c_4118253.setPosition(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
            c_4118253.initialize(world, world.getLocalDifficulty(blockPos2), C_6558498.f_7572657, null, null);
            world.addEntity(c_4118253);
        }
    }

    public static class C_3134019 extends WeightedPicker.Entry {
        public final EntityType<? extends C_4118253> f_4224562;

        public C_3134019(EntityType<? extends C_4118253> entityType, int i) {
            super(i);
            this.f_4224562 = entityType;
        }
    }
}

