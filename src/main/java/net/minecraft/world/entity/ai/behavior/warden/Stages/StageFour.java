package net.minecraft.world.entity.ai.behavior.warden.Stages;

import com.google.common.collect.ImmutableMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class StageFour<E extends Warden> extends Behavior<E> {
    final Pose pose;
    public boolean finished = false;

    public StageFour(int i, Pose pose) {
        super(ImmutableMap.of(), i);
        this.pose = pose;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E warden) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 4;
    }

    protected boolean canStillUse(ServerLevel serverLevel, E warden, long l) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 4;
    }

    protected void start(ServerLevel serverLevel, E warden, long l) {
        warden.setPose(this.pose);
        warden.lookAt(EntityAnchorArgument.Anchor.EYES, warden.position().add(-1.0, 0.0, 0.0));
    }

    protected void stop(ServerLevel serverLevel, E warden, long l) {
        warden.lookAt(EntityAnchorArgument.Anchor.EYES, warden.position().add(-1.0, 0.0, 0.0));
        BlockPos blockPos = new BlockPos(serverLevel.getLevel().WARDEN_ARENA_POS.offset(0, 7, -11));

        for (int i = 0; i < 21; i++) {
            for (int j = 0; j < 7; j++) {
                BlockPos blockPos2 = blockPos.offset(0, j, i);
                serverLevel.setBlock(blockPos2, Blocks.RED_CONCRETE_POWDER.defaultBlockState(), 2);
            }
        }

        warden.getBrain().setMemory(MemoryModuleType.ACTING_STAGE, 5);
        serverLevel.getLevel().playSound(null, serverLevel.getLevel().WARDEN_ARENA_POS, SoundEvents.VILLAGER_CROWD_CHEER, SoundSource.MASTER, 10.0F, 1.0F);
        if (serverLevel.players().size() > 0 && !this.finished) {
            this.finished = true;

            for (int k = 0; k < 200; k++) {
                serverLevel.players().get(0).drop(Items.ROSE_BUSH.getDefaultInstance().copyWithCount(64), true, false, false);
            }

            serverLevel.players().get(0).drop(Items.DIAMOND.getDefaultInstance().copyWithCount(5), true, false, false);
            serverLevel.players()
                .get(0)
                .sendSystemMessage(Component.literal("There should have been rewards, and flowers should come from the crowd, but you know... lol"), true);
        }
    }
}

