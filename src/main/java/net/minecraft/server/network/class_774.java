package net.minecraft.server.network;

import java.net.InetAddress;
import net.minecraft.server.ListenThread;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

public class class_774 extends PacketListenerManager {
    private final ListenThread field_2742;

    public class_774(MinecraftServer var1, InetAddress var2, int var3) {
        super(var1);
        this.field_2742 = new ListenThread(this, var2, var3);
        this.field_2742.start();
    }

    @Override
    public void stop() {
        super.stop();
        this.field_2742.close();
        this.field_2742.interrupt();
    }

    @Override
    public void handlePackets() {
        this.field_2742.method_2073();
        super.handlePackets();
    }

    public MinecraftDedicatedServer getServer() {
        return (MinecraftDedicatedServer)super.getServer();
    }

    public void method_2071(InetAddress var1) {
        this.field_2742.method_2075(var1);
    }
}

