package net.minecraft.unmapped;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.HeightMap;

public class C_3452584 {
    private final Random f_8516940 = new Random();
    private final ServerWorld f_7561990;
    private int f_3936810;
    private int f_7681284;
    private int f_3391700;

    public C_3452584(ServerWorld serverWorld) {
        this.f_7561990 = serverWorld;
        this.f_3936810 = 1200;
        WorldData worldData = serverWorld.getData();
        this.f_7681284 = worldData.m_3746264();
        this.f_3391700 = worldData.m_0161348();
        if (this.f_7681284 == 0 && this.f_3391700 == 0) {
            this.f_7681284 = 24000;
            worldData.m_6970369(this.f_7681284);
            this.f_3391700 = 25;
            worldData.m_7138065(this.f_3391700);
        }
    }

    public void m_4717644() {
        if (--this.f_3936810 <= 0) {
            this.f_3936810 = 1200;
            WorldData worldData = this.f_7561990.getData();
            this.f_7681284 -= 1200;
            worldData.m_6970369(this.f_7681284);
            if (this.f_7681284 <= 0) {
                this.f_7681284 = 24000;
                if (this.f_7561990.getGameRules().getBoolean("doMobSpawning")) {
                    int i = this.f_3391700;
                    this.f_3391700 = MathHelper.clamp(this.f_3391700 + 25, 25, 75);
                    worldData.m_7138065(this.f_3391700);
                    if (this.f_8516940.nextInt(100) <= i) {
                        if (this.m_6023478()) {
                            this.f_3391700 = 25;
                        }
                    }
                }
            }
        }
    }

    private boolean m_6023478() {
        PlayerEntity playerEntity = this.f_7561990.m_2083645();
        if (playerEntity == null) {
            return true;
        }

        if (this.f_8516940.nextInt(10) != 0) {
            return false;
        }

        BlockPos blockPos = playerEntity.getSourceBlockPos();
        BlockPos blockPos2 = this.m_8585504(blockPos, 48);
        if (blockPos2 != null) {
            C_0124228 c_0124228 = EntityType.f_8836400.m_6566248(this.f_7561990, null, null, null, blockPos2, C_6558498.f_4367401, false, false);
            if (c_0124228 != null) {
                for (int i = 0; i < 2; i++) {
                    this.m_5914014(c_0124228, 8);
                }

                this.f_7561990.getData().m_5042967(c_0124228.getUuid());
                c_0124228.m_3951278(48000);
                c_0124228.m_9510528(new BlockPos(playerEntity.x, playerEntity.y, playerEntity.z));
                return true;
            }
        }

        return false;
    }

    private void m_5914014(C_0124228 c_0124228, int i) {
        BlockPos blockPos = this.m_8585504(new BlockPos(c_0124228), i);
        if (blockPos != null) {
            C_0605708 c_0605708 = EntityType.f_2060672.m_6566248(this.f_7561990, null, null, null, blockPos, C_6558498.f_4367401, false, false);
            if (c_0605708 != null) {
                c_0605708.attachLeash(c_0124228, true);
                c_0605708.m_9168258(47999);
            }
        }
    }

    @Nullable
    private BlockPos m_8585504(BlockPos blockPos, int i) {
        BlockPos blockPos2 = null;

        for (int j = 0; j < 10; j++) {
            int k = blockPos.getX() + this.f_8516940.nextInt(i * 2) - i;
            int l = blockPos.getZ() + this.f_8516940.nextInt(i * 2) - i;
            int m = this.f_7561990.getHeight(HeightMap.Type.WORLD_SURFACE, k, l);
            BlockPos blockPos3 = new BlockPos(k, m, l);
            if (NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, this.f_7561990, blockPos3, EntityType.f_8836400)) {
                blockPos2 = blockPos3;
                break;
            }
        }

        return blockPos2;
    }
}

