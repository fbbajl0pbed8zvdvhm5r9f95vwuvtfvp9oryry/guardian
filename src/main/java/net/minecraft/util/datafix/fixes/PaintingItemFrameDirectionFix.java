package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.math.Direction;

public class PaintingItemFrameDirectionFix extends DataFix {
    public PaintingItemFrameDirectionFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        boolean bl = "Painting".equals(string);
        boolean bl2 = "ItemFrame".equals(string);
        if ((bl || bl2) && !nbtCompound.contains("Facing", 99)) {
            Direction direction;
            if (nbtCompound.contains("Direction", 99)) {
                direction = Direction.byIdHorizontal(nbtCompound.getByte("Direction"));
                nbtCompound.putInt("TileX", nbtCompound.getInt("TileX") + direction.getOffsetX());
                nbtCompound.putInt("TileY", nbtCompound.getInt("TileY") + direction.getOffsetY());
                nbtCompound.putInt("TileZ", nbtCompound.getInt("TileZ") + direction.getOffsetZ());
                nbtCompound.remove("Direction");
                if (bl2 && nbtCompound.contains("ItemRotation", 99)) {
                    nbtCompound.putByte("ItemRotation", (byte)(nbtCompound.getByte("ItemRotation") * 2));
                }
            } else {
                direction = Direction.byIdHorizontal(nbtCompound.getByte("Dir"));
                nbtCompound.remove("Dir");
            }

            nbtCompound.putByte("Facing", (byte)direction.getIdHorizontal());
        }

        return nbtCompound;
    }
}

