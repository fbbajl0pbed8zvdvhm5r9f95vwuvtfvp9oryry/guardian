package net.minecraft.server.command.source;

import java.util.concurrent.Callable;

class CommandExecutor__2981093 implements Callable {
    CommandExecutor__2981093(CommandExecutor var1) {
        this.f_6243016 = var1;
    }

    public String call() {
        return this.f_6243016.getCommand();
    }
}

