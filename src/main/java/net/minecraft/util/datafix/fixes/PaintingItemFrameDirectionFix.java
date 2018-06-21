package net.minecraft.util.datafix.fixes;

import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.unmapped.C_9475358;
import net.minecraft.util.math.Direction;

public class PaintingItemFrameDirectionFix extends C_2182729 {
    public PaintingItemFrameDirectionFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    private C_8215692<?> m_8449944(C_8215692<?> c_8215692, boolean bl, boolean bl2) {
        if ((bl || bl2) && !c_8215692.m_4434135("Facing").flatMap(C_8215692::m_3169012).isPresent()) {
            Direction direction;
            if (c_8215692.m_4434135("Direction").flatMap(C_8215692::m_3169012).isPresent()) {
                direction = Direction.byIdHorizontal(c_8215692.m_2926390("Direction"));
                c_8215692 = c_8215692.m_8354728("TileX", c_8215692.m_2000097(c_8215692.m_5130177("TileX") + direction.getOffsetX()));
                c_8215692 = c_8215692.m_8354728("TileY", c_8215692.m_2000097(c_8215692.m_5130177("TileY") + direction.getOffsetY()));
                c_8215692 = c_8215692.m_8354728("TileZ", c_8215692.m_2000097(c_8215692.m_5130177("TileZ") + direction.getOffsetZ()));
                c_8215692 = c_8215692.m_4282120("Direction");
                if (bl2 && c_8215692.m_4434135("ItemRotation").flatMap(C_8215692::m_3169012).isPresent()) {
                    c_8215692 = c_8215692.m_8354728("ItemRotation", c_8215692.m_5470005((byte)(c_8215692.m_2926390("ItemRotation") * 2)));
                }
            } else {
                direction = Direction.byIdHorizontal(c_8215692.m_2926390("Dir"));
                c_8215692 = c_8215692.m_4282120("Dir");
            }

            c_8215692 = c_8215692.m_8354728("Facing", c_8215692.m_5470005((byte)direction.getIdHorizontal()));
        }

        return c_8215692;
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_6278252(C_3580359.f_1648932, "Painting");
        C_4742812<?> c_4742812 = C_3580359.m_0989858("Painting", c_9475358);
        C_9475358<?> c_94753582 = this.m_6724949().m_6278252(C_3580359.f_1648932, "ItemFrame");
        C_4742812<?> c_47428122 = C_3580359.m_0989858("ItemFrame", c_94753582);
        C_9475358<?> c_94753583 = this.m_6724949().m_2073957(C_3580359.f_1648932);
        C_6383824 c_6383824 = this.m_2540837(
            "EntityPaintingFix",
            c_94753583,
            c_2062529 -> c_2062529.m_3081775(
                c_4742812, c_9475358, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), c_8215692 -> this.m_8449944(c_8215692, true, false))
            )
        );
        C_6383824 c_63838242 = this.m_2540837(
            "EntityItemFrameFix",
            c_94753583,
            c_2062529 -> c_2062529.m_3081775(
                c_47428122, c_94753582, c_2062529x -> c_2062529x.m_9613191(C_3580359.m_4619061(), c_8215692 -> this.m_8449944(c_8215692, false, true))
            )
        );
        return C_6383824.m_1918997(c_6383824, c_63838242);
    }
}

