package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.math.Direction;

public class PaintingItemFrameDirectionFix extends C_2182729 {
    public PaintingItemFrameDirectionFix(int i, boolean bl) {
        super(i, bl);
    }

    private NbtCompound m_8449944(NbtCompound nbtCompound, boolean bl, boolean bl2) {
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

    @Override
    public C_6383824 m_2569017() {
        C_4742812<NbtCompound> c_4742812 = C_3580359.m_3300846().m_5629522();
        C_9475358<?> c_9475358 = this.m_6724949().m_6278252(C_3580359.f_5351318, "Painting");
        C_4742812<?> c_47428122 = C_3580359.m_0989858("Painting", c_9475358);
        C_9475358<?> c_94753582 = this.m_6724949().m_6278252(C_3580359.f_5351318, "ItemFrame");
        C_4742812<?> c_47428123 = C_3580359.m_0989858("ItemFrame", c_94753582);
        C_9475358<?> c_94753583 = this.m_6724949().m_2073957(C_3580359.f_1648932);
        C_6383824 c_6383824 = this.m_2540837(
            "EntityPaintingFix",
            c_94753583,
            c_2062529 -> c_2062529.m_3081775(
                c_47428122, c_9475358, c_2062529x -> c_2062529x.m_1112527(c_4742812, this.m_8449944(c_2062529x.m_9099615(c_4742812), true, false)), false
            )
        );
        C_6383824 c_63838242 = this.m_2540837(
            "EntityItemFrameFix",
            c_94753583,
            c_2062529 -> c_2062529.m_3081775(
                c_47428123, c_94753582, c_2062529x -> c_2062529x.m_1112527(c_4742812, this.m_8449944(c_2062529x.m_9099615(c_4742812), false, true)), false
            )
        );
        return C_6383824.m_1918997(c_6383824, c_63838242);
    }
}

