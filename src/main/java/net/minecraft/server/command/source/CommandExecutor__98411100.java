package net.minecraft.server.command.source;

import java.util.concurrent.Callable;

class CommandExecutor__98411100 implements Callable {
    CommandExecutor__98411100(CommandExecutor var1) {
        this.f_03396196 = var1;
    }

    public String call() {
        return this.f_03396196.getName();
    }
}

