package net.minecraft.client.main;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RunArgs {
    public final RunArgs__User user;
    public final RunArgs__Display display;
    public final RunArgs__Directories location;
    public final RunArgs__Game game;
    public final RunArgs__Server server;

    public RunArgs(RunArgs__User var1, RunArgs__Display var2, RunArgs__Directories var3, RunArgs__Game var4, RunArgs__Server var5) {
        this.user = var1;
        this.display = var2;
        this.location = var3;
        this.game = var4;
        this.server = var5;
    }
}

