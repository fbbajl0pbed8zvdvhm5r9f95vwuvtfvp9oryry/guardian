package net.minecraft.server.command.source;

import java.util.concurrent.Callable;

class CommandExecutor__6781989 implements Callable {
    CommandExecutor__6781989(CommandExecutor var1) {
        this.f_0225215 = var1;
    }

    public String call() {
        return this.f_0225215.getName();
    }
}

