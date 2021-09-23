package net.minecraft;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructureManager;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;

public interface class_3773$class_6616 extends StructurePieceType {
    StructurePiece load(StructureManager structureManager, NbtCompound nbtCompound);

    @Override
    default StructurePiece load(class_6625 record, NbtCompound nbt) {
        return this.load(record.structureManager(), nbt);
    }
}

