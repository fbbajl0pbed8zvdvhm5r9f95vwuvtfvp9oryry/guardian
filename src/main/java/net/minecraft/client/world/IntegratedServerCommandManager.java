package net.minecraft.client.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.CommandManager;

@Environment(EnvType.CLIENT)
public class IntegratedServerCommandManager extends CommandManager {
}

