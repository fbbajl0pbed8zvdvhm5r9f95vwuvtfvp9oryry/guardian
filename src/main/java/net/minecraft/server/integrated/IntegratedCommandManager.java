package net.minecraft.server.integrated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.handler.CommandManager;

@Environment(EnvType.CLIENT)
public class IntegratedCommandManager extends CommandManager {
    public IntegratedCommandManager(IntegratedServer integratedServer) {
        super(integratedServer);
    }
}

