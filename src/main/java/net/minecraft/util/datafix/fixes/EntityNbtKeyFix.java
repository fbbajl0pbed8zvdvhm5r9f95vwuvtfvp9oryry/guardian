package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.Schema;

public abstract class EntityNbtKeyFix implements Schema {
    private final Identifier entityId;

    public EntityNbtKeyFix(Class<?> class_) {
        if (Entity.class.isAssignableFrom(class_)) {
            this.entityId = Entities.getId((Class<? extends Entity>)class_);
        } else if (BlockEntity.class.isAssignableFrom(class_)) {
            this.entityId = BlockEntity.getKey((Class<? extends BlockEntity>)class_);
        } else {
            this.entityId = null;
        }
    }

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        if (new Identifier(nbtCompound.getString("id").toLowerCase(Locale.ROOT)).equals(this.entityId)) {
            nbtCompound = this.runFix(dataFixer, nbtCompound, i);
        }

        return nbtCompound;
    }

    abstract NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i);
}

