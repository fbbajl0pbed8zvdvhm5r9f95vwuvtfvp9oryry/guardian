package net.minecraft.block.entity;

import com.mojang.logging.LogUtils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.CopperGolemStatueBlock;
import net.minecraft.component.ComponentMap;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.TypedEntityData;
import net.minecraft.entity.passive.CopperGolemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.slf4j.Logger;

public class CopperGolemStatueBlockEntity extends BlockEntity {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<String> NBT_KEYS_TO_SAVE = List.of("CustomName");

    public CopperGolemStatueBlockEntity(BlockPos pos, BlockState state) {
        super(BlockEntityType.COPPER_GOLEM_STATUE, pos, state);
    }

    public void copyDataFrom(CopperGolemEntity copperGolemEntity) {
        this.setComponents(
            ComponentMap.builder()
                .addAll(this.getComponents())
                .add(DataComponentTypes.ENTITY_DATA, TypedEntityData.create(EntityType.COPPER_GOLEM, getEntityData(copperGolemEntity)))
                .build()
        );
        super.markDirty();
    }

    private static NbtCompound getEntityData(CopperGolemEntity copperGolemEntity) {
        try (ErrorReporter.Logging logging = new ErrorReporter.Logging(copperGolemEntity.getErrorReporterContext(), LOGGER)) {
            NbtWriteView nbtWriteView = NbtWriteView.create(logging, copperGolemEntity.getRegistryManager());
            copperGolemEntity.saveData(nbtWriteView);
            NbtCompound nbtCompound = nbtWriteView.getNbt();
            nbtCompound.getKeys().removeIf(key -> !NBT_KEYS_TO_SAVE.contains(key));
            return nbtCompound;
        }
    }

    @Nullable
    public CopperGolemEntity createCopperGolem(BlockState state) {
        TypedEntityData<EntityType<?>> typedEntityData = this.getComponents().get(DataComponentTypes.ENTITY_DATA);
        CopperGolemEntity copperGolemEntity = EntityType.COPPER_GOLEM.create(this.world, SpawnReason.TRIGGERED);
        if (copperGolemEntity != null) {
            if (typedEntityData != null) {
                typedEntityData.applyToEntity(copperGolemEntity);
            }

            return this.setupEntity(state, copperGolemEntity, this.world);
        } else {
            return null;
        }
    }

    private CopperGolemEntity setupEntity(BlockState state, CopperGolemEntity entity, World world) {
        BlockPos blockPos = this.getPos();
        entity.refreshPositionAndAngles(
            blockPos.toCenterPos().x, blockPos.getY(), blockPos.toCenterPos().z, state.get(CopperGolemStatueBlock.FACING).getPositiveHorizontalDegrees(), 0.0F
        );
        entity.headYaw = entity.getYaw();
        entity.bodyYaw = entity.getYaw();
        entity.playSpawnSound(world);
        return entity;
    }

    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }
}

