package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public enum FaceBakery__BlockFace {
    DOWN(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null)
    ),
    UP(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null)
    ),
    NORTH(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null)
    ),
    SOUTH(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null)
    ),
    WEST(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_83487774(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null)
    ),
    EAST(
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_73826884(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_28215302(), FaceBakery.m_91425445(), null),
        new FaceBakery__BlockFace__Vertex(FaceBakery.m_51319951(), FaceBakery.m_25300906(), FaceBakery.m_91425445(), null)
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
        ALL[FaceBakery.m_28215302().getId()] = DOWN;
        ALL[FaceBakery.m_25300906().getId()] = UP;
        ALL[FaceBakery.m_91425445().getId()] = NORTH;
        ALL[FaceBakery.m_73826884().getId()] = SOUTH;
        ALL[FaceBakery.m_83487774().getId()] = WEST;
        ALL[FaceBakery.m_51319951().getId()] = EAST;
    }
}

