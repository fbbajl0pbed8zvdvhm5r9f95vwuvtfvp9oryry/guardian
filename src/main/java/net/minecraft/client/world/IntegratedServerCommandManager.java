package net.minecraft.client.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.integrated.IntegratedServer;

@Environment(EnvType.CLIENT)
public class IntegratedServerCommandManager extends CommandManager {
    public IntegratedServerCommandManager(IntegratedServer integratedServer) {
        super(integratedServer);
    }
}

