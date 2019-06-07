package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;

public class C_37161828 {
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

        this.f_41593013 = this.f_41593013 + 12000 + random.nextInt(1200);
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
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        mutable.set(playerEntity.x, playerEntity.y, playerEntity.z).move(j, 0, k);
        if (!serverWorld.isAreaLoaded(
            mutable.getX() - 10, mutable.getY() - 10, mutable.getZ() - 10, mutable.getX() + 10, mutable.getY() + 10, mutable.getZ() + 10
        )) {
            return 0;
        }

        Biome biome = serverWorld.getBiome(mutable);
        Biome.BiomeCategory biomeCategory = biome.getBiomeCategory();
        if (biomeCategory == Biome.BiomeCategory.MUSHROOM) {
            return 0;
        }

        int m = 0;
        int n = (int)Math.ceil(serverWorld.getLocalDifficulty(mutable).get()) + 1;

        for (int o = 0; o < n; o++) {
            m++;
            mutable.setY(serverWorld.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, mutable).getY());
            if (o == 0) {
                if (!this.m_50351032(serverWorld, mutable, random, true)) {
                    break;
                }
            } else {
                this.m_50351032(serverWorld, mutable, random, false);
            }

            mutable.setX(mutable.getX() + random.nextInt(5) - random.nextInt(5));
            mutable.setZ(mutable.getZ() + random.nextInt(5) - random.nextInt(5));
        }

        return m;
    }

    private boolean m_50351032(World world, BlockPos blockPos, Random random, boolean bl) {
        if (!C_83927892.m_74902422(EntityType.PILLAGER, world, C_31453009.PATROL, blockPos, random)) {
            return false;
        }

        C_83927892 c_83927892 = EntityType.PILLAGER.create(world);
        if (c_83927892 != null) {
            if (bl) {
                c_83927892.m_03458285(true);
                c_83927892.m_42342149();
            }

            c_83927892.setPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            c_83927892.initialize(world, world.getLocalDifficulty(blockPos), C_31453009.PATROL, null, null);
            world.addEntity(c_83927892);
            return true;
        } else {
            return false;
        }
    }
}

