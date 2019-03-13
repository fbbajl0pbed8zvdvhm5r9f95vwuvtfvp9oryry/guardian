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

public class C_96951893 {
    private final Random f_55311391 = new Random();
    private final ServerWorld f_87752097;
    private int f_62778156;
    private int f_86059335;
    private int f_04740090;

    public C_96951893(ServerWorld serverWorld) {
        this.f_87752097 = serverWorld;
        this.f_62778156 = 1200;
        WorldData worldData = serverWorld.getData();
        this.f_86059335 = worldData.m_20995308();
        this.f_04740090 = worldData.m_63092442();
        if (this.f_86059335 == 0 && this.f_04740090 == 0) {
            this.f_86059335 = 24000;
            worldData.m_01227482(this.f_86059335);
            this.f_04740090 = 25;
            worldData.m_61489389(this.f_04740090);
        }
    }

    public void m_19547458() {
        if (--this.f_62778156 <= 0) {
            this.f_62778156 = 1200;
            WorldData worldData = this.f_87752097.getData();
            this.f_86059335 -= 1200;
            worldData.m_01227482(this.f_86059335);
            if (this.f_86059335 <= 0) {
                this.f_86059335 = 24000;
                if (this.f_87752097.getGameRules().getBoolean("doMobSpawning")) {
                    int i = this.f_04740090;
                    this.f_04740090 = MathHelper.clamp(this.f_04740090 + 25, 25, 75);
                    worldData.m_61489389(this.f_04740090);
                    if (this.f_55311391.nextInt(100) <= i) {
                        if (this.m_09305353()) {
                            this.f_04740090 = 25;
                        }
                    }
                }
            }
        }
    }

    private boolean m_09305353() {
        PlayerEntity playerEntity = this.f_87752097.m_08543066();
        if (playerEntity == null) {
            return true;
        }

        if (this.f_55311391.nextInt(10) != 0) {
            return false;
        }

        BlockPos blockPos = playerEntity.getSourceBlockPos();
        BlockPos blockPos2 = this.m_33504559(blockPos, 48);
        if (blockPos2 != null) {
            C_19852238 c_19852238 = EntityType.WANDERING_TRADER.m_27747205(this.f_87752097, null, null, null, blockPos2, C_31453009.EVENT, false, false);
            if (c_19852238 != null) {
                for (int i = 0; i < 2; i++) {
                    this.m_57352507(c_19852238, 8);
                }

                this.f_87752097.getData().m_32641749(c_19852238.getUuid());
                c_19852238.m_73671048(48000);
                c_19852238.m_88871501(new BlockPos(playerEntity.x, playerEntity.y, playerEntity.z));
                return true;
            }
        }

        return false;
    }

    private void m_57352507(C_19852238 c_19852238, int i) {
        BlockPos blockPos = this.m_33504559(new BlockPos(c_19852238), i);
        if (blockPos != null) {
            C_02116967 c_02116967 = EntityType.TRADER_LLAMA.m_27747205(this.f_87752097, null, null, null, blockPos, C_31453009.EVENT, false, false);
            if (c_02116967 != null) {
                c_02116967.attachLeash(c_19852238, true);
                c_02116967.m_64067809(47999);
            }
        }
    }

    @Nullable
    private BlockPos m_33504559(BlockPos blockPos, int i) {
        BlockPos blockPos2 = null;

        for (int j = 0; j < 10; j++) {
            int k = blockPos.getX() + this.f_55311391.nextInt(i * 2) - i;
            int l = blockPos.getZ() + this.f_55311391.nextInt(i * 2) - i;
            int m = this.f_87752097.getHeight(HeightMap.Type.WORLD_SURFACE, k, l);
            BlockPos blockPos3 = new BlockPos(k, m, l);
            if (NaturalSpawner.isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, this.f_87752097, blockPos3, EntityType.WANDERING_TRADER)) {
                blockPos2 = blockPos3;
                break;
            }
        }

        return blockPos2;
    }
}

