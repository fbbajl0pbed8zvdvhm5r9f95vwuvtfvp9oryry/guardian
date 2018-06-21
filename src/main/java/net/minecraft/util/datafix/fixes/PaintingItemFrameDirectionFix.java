package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_43273078;
import net.minecraft.unmapped.C_50967849;
import net.minecraft.unmapped.C_78351241;
import net.minecraft.unmapped.C_82644596;
import net.minecraft.util.math.Direction;

public class PaintingItemFrameDirectionFix extends C_78351241 {
    public PaintingItemFrameDirectionFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    private C_22499196<?> m_80880692(C_22499196<?> c_22499196, boolean bl, boolean bl2) {
        if ((bl || bl2) && !c_22499196.m_58132698("Facing").flatMap(C_22499196::m_12658505).isPresent()) {
            Direction direction;
            if (c_22499196.m_58132698("Direction").flatMap(C_22499196::m_12658505).isPresent()) {
                direction = Direction.byIdHorizontal(c_22499196.m_47825650("Direction"));
                c_22499196 = c_22499196.m_19569765("TileX", c_22499196.m_74323788(c_22499196.m_62446335("TileX") + direction.getOffsetX()));
                c_22499196 = c_22499196.m_19569765("TileY", c_22499196.m_74323788(c_22499196.m_62446335("TileY") + direction.getOffsetY()));
                c_22499196 = c_22499196.m_19569765("TileZ", c_22499196.m_74323788(c_22499196.m_62446335("TileZ") + direction.getOffsetZ()));
                c_22499196 = c_22499196.m_02104771("Direction");
                if (bl2 && c_22499196.m_58132698("ItemRotation").flatMap(C_22499196::m_12658505).isPresent()) {
                    c_22499196 = c_22499196.m_19569765("ItemRotation", c_22499196.m_39078229((byte)(c_22499196.m_47825650("ItemRotation") * 2)));
                }
            } else {
                direction = Direction.byIdHorizontal(c_22499196.m_47825650("Dir"));
                c_22499196 = c_22499196.m_02104771("Dir");
            }

            c_22499196 = c_22499196.m_19569765("Facing", c_22499196.m_39078229((byte)direction.getIdHorizontal()));
        }

        return c_22499196;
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
                c_82644596, c_50967849, c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), c_22499196 -> this.m_80880692(c_22499196, true, false))
            )
        );
        C_43273078 c_432730782 = this.m_72574737(
            "EntityItemFrameFix",
            c_509678493,
            c_32811432 -> c_32811432.m_80759990(
                c_826445962,
                c_509678492,
                c_32811432x -> c_32811432x.m_21880976(C_17592268.m_72489512(), c_22499196 -> this.m_80880692(c_22499196, false, true))
            )
        );
        return C_43273078.m_66561194(c_43273078, c_432730782);
    }
}

