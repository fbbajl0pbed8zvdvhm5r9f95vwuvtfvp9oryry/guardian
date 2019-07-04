package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.network.PacketByteBuf;

public class C_5389365 extends PathNode {
    private float f_3629027 = Float.MAX_VALUE;
    private PathNode f_7407315;
    private boolean f_5773116;

    public C_5389365(PathNode pathNode) {
        super(pathNode.x, pathNode.y, pathNode.z);
    }

    @Environment(EnvType.CLIENT)
    public C_5389365(int i, int j, int k) {
        super(i, j, k);
    }

    public void m_8871581(float f, PathNode pathNode) {
        if (f < this.f_3629027) {
            this.f_3629027 = f;
            this.f_7407315 = pathNode;
        }
    }

    public PathNode m_9382602() {
        return this.f_7407315;
    }

    public void m_7841414() {
        this.f_5773116 = true;
    }

    public boolean m_4535860() {
        return this.f_5773116;
    }

    @Environment(EnvType.CLIENT)
    public static C_5389365 m_6507895(PacketByteBuf packetByteBuf) {
        C_5389365 c_5389365 = new C_5389365(packetByteBuf.readInt(), packetByteBuf.readInt(), packetByteBuf.readInt());
        c_5389365.f_4782562 = packetByteBuf.readFloat();
        c_5389365.f_7376914 = packetByteBuf.readFloat();
        c_5389365.visited = packetByteBuf.readBoolean();
        c_5389365.type = PathBlockingType.values()[packetByteBuf.readInt()];
        c_5389365.weight = packetByteBuf.readFloat();
        return c_5389365;
    }
}

