package net.minecraft;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;

public interface class_3773$class_6615 extends StructurePieceType {
    StructurePiece load(NbtCompound nbtCompound);

    @Override
    default StructurePiece load(class_6625 record, NbtCompound nbt) {
        return this.load(nbt);
    }
}

