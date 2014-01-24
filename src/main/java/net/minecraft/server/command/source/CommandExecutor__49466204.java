package net.minecraft.server.command.source;

import java.util.concurrent.Callable;

class CommandExecutor__49466204 implements Callable {
    CommandExecutor__49466204(CommandExecutor var1) {
        this.f_94819191 = var1;
    }

    public String call() {
        return this.f_94819191.getCommand();
    }
}

