package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum FaceBakery__BlockFace {
    DOWN(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null)
    ),
    UP(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null)
    ),
    NORTH(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null)
    ),
    SOUTH(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null)
    ),
    WEST(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_5940593(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null)
    ),
    EAST(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_8798572(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_1701486(), FaceBakery.m_4274587(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_8346659(), FaceBakery.m_2273394(), FaceBakery.m_4274587(), null)
    );

    private static final FaceBakery__BlockFace[] ALL = new FaceBakery__BlockFace[6];
    private final FaceBakery__BlockFace__Vertex[] vertices;

    public static FaceBakery__BlockFace byDirection(Direction var0) {
        return ALL[var0.getId()];
    }

    FaceBakery__BlockFace(FaceBakery__BlockFace__Vertex... var3) {
        this.vertices = var3;
    }

    public FaceBakery__BlockFace__Vertex getVertex(int var1) {
        return this.vertices[var1];
    }

    static {
        ALL[FaceBakery.m_1701486().getId()] = DOWN;
        ALL[FaceBakery.m_2273394().getId()] = UP;
        ALL[FaceBakery.m_4274587().getId()] = NORTH;
        ALL[FaceBakery.m_8798572().getId()] = SOUTH;
        ALL[FaceBakery.m_5940593().getId()] = WEST;
        ALL[FaceBakery.m_8346659().getId()] = EAST;
    }
}

