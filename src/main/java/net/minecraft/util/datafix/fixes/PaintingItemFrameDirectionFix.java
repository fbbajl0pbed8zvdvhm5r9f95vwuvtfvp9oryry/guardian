package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.math.Direction;

public class PaintingItemFrameDirectionFix extends C_78351241 {
    public PaintingItemFrameDirectionFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private NbtCompound m_80880692(NbtCompound nbtCompound, boolean bl, boolean bl2) {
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
    public C_43273078 m_01806794() {
        C_50967849<?> c_50967849 = this.m_72622138().m_93744930(C_17592268.f_06849254, "Painting");
        C_82644596<?> c_82644596 = C_17592268.m_34877152("Painting", c_50967849);
        C_50967849<?> c_509678492 = this.m_72622138().m_93744930(C_17592268.f_06849254, "ItemFrame");
        C_82644596<?> c_826445962 = C_17592268.m_34877152("ItemFrame", c_509678492);
        C_50967849<?> c_509678493 = this.m_72622138().m_12844247(C_17592268.f_06849254);
        C_43273078 c_43273078 = this.m_72574737(
            "EntityPaintingFix",
            c_509678493,
            c_32811432 -> c_32811432.m_80759990(
                c_82644596,
                c_50967849,
                c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), nbtCompound -> this.m_80880692(nbtCompound, true, false))
            )
        );
        C_43273078 c_432730782 = this.m_72574737(
            "EntityItemFrameFix",
            c_509678493,
            c_32811432 -> c_32811432.m_80759990(
                c_826445962,
                c_509678492,
                c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), nbtCompound -> this.m_80880692(nbtCompound, false, true))
            )
        );
        return C_43273078.m_66561194(c_43273078, c_432730782);
    }
}

