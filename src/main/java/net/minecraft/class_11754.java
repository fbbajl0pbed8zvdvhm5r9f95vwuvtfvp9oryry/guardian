package net.minecraft;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.ServerPlayerConfigurationTask;

public class class_11754 implements ServerPlayerConfigurationTask {
    public static final ServerPlayerConfigurationTask.Key field_62064 = new ServerPlayerConfigurationTask.Key("server_code_of_conduct");
    private final Supplier<String> field_62065;

    public class_11754(Supplier<String> supplier) {
        this.field_62065 = supplier;
    }

    @Override
    public void sendPacket(Consumer<Packet<?>> sender) {
        sender.accept(new class_11751(this.field_62065.get()));
    }

    @Override
    public ServerPlayerConfigurationTask.Key getKey() {
        return field_62064;
    }
}

