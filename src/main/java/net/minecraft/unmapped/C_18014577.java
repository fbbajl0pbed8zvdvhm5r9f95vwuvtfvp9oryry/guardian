package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.network.PacketByteBuf;

public class C_18014577 extends PathNode {
    private float f_31236514 = Float.MAX_VALUE;
    private PathNode f_13290368;
    private boolean f_24442049;

    public C_18014577(PathNode pathNode) {
        super(pathNode.x, pathNode.y, pathNode.z);
    }

    @Environment(EnvType.CLIENT)
    public C_18014577(int i, int j, int k) {
        super(i, j, k);
    }

    public void m_03383374(float f, PathNode pathNode) {
        if (f < this.f_31236514) {
            this.f_31236514 = f;
            this.f_13290368 = pathNode;
        }
    }

    public PathNode m_70242072() {
        return this.f_13290368;
    }

    public void m_45757379() {
        this.f_24442049 = true;
    }

    public boolean m_66043517() {
        return this.f_24442049;
    }

    @Environment(EnvType.CLIENT)
    public static C_18014577 m_34066235(PacketByteBuf packetByteBuf) {
        C_18014577 c_18014577 = new C_18014577(packetByteBuf.readInt(), packetByteBuf.readInt(), packetByteBuf.readInt());
        c_18014577.f_91780392 = packetByteBuf.readFloat();
        c_18014577.f_34525936 = packetByteBuf.readFloat();
        c_18014577.visited = packetByteBuf.readBoolean();
        c_18014577.type = PathBlockingType.values()[packetByteBuf.readInt()];
        c_18014577.weight = packetByteBuf.readFloat();
        return c_18014577;
    }
}

