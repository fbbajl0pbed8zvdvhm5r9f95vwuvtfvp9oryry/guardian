package net.minecraft.world.level.block.entity;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.coppergolem.CopperGolem;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import org.slf4j.Logger;

public class CopperGolemStatueBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<String> SAVED_COPPER_GOLEM_TAGS = List.of("CustomName");

    public CopperGolemStatueBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.COPPER_GOLEM_STATUE, blockPos, blockState);
    }

    public void createStatue(CopperGolem copperGolem) {
        this.setComponents(
            DataComponentMap.builder()
                .addAll(this.components())
                .set(DataComponents.ENTITY_DATA, TypedEntityData.of(EntityType.COPPER_GOLEM, createCustomData(copperGolem)))
                .build()
        );
        super.setChanged();
    }

    private static CompoundTag createCustomData(CopperGolem copperGolem) {
        CompoundTag var4;
        try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(copperGolem.problemPath(), LOGGER)) {
            TagValueOutput tagValueOutput = TagValueOutput.createWithContext(scopedCollector, copperGolem.registryAccess());
            copperGolem.save(tagValueOutput);
            CompoundTag compoundTag = tagValueOutput.buildResult();
            compoundTag.keySet().removeIf(string -> !SAVED_COPPER_GOLEM_TAGS.contains(string));
            var4 = compoundTag;
        }

        return var4;
    }

    @Nullable
    public CopperGolem removeStatue(BlockState blockState) {
        TypedEntityData<EntityType<?>> typedEntityData = this.components().get(DataComponents.ENTITY_DATA);
        CopperGolem copperGolem = EntityType.COPPER_GOLEM.create(this.level, EntitySpawnReason.TRIGGERED);
        if (copperGolem != null) {
            if (typedEntityData != null) {
                typedEntityData.loadInto(copperGolem);
            }

            return this.initCopperGolem(blockState, copperGolem, this.level);
        } else {
            return null;
        }
    }

    private CopperGolem initCopperGolem(BlockState blockState, CopperGolem copperGolem, Level level) {
        BlockPos blockPos = this.getBlockPos();
        copperGolem.snapTo(blockPos.getCenter().x, blockPos.getY(), blockPos.getCenter().z, blockState.getValue(CopperGolemStatueBlock.FACING).toYRot(), 0.0F);
        copperGolem.yHeadRot = copperGolem.getYRot();
        copperGolem.yBodyRot = copperGolem.getYRot();
        copperGolem.playSpawnSound(level);
        return copperGolem;
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

