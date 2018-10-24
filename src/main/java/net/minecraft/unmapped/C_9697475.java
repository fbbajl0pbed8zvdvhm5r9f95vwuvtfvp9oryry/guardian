package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.function.CommandFunction;

public class C_9697475 implements C_6218047<MinecraftServer> {
    private final Identifier f_2976993;

    public C_9697475(Identifier identifier) {
        this.f_2976993 = identifier;
    }

    public void m_1746870(MinecraftServer minecraftServer, C_4702610<MinecraftServer> c_4702610, long l) {
        FunctionManager functionManager = minecraftServer.getFunctions();
        CommandFunction commandFunction = functionManager.get(this.f_2976993);
        if (commandFunction != null) {
            functionManager.run(commandFunction, functionManager.getCommandHandler());
        }
    }

    public static class C_4334008 extends C_6218047.C_8537922<MinecraftServer, C_9697475> {
        public C_4334008() {
            super(new Identifier("function"), C_9697475.class);
        }

        public void m_6059591(NbtCompound nbtCompound, C_9697475 c_9697475) {
            nbtCompound.putString("Name", c_9697475.f_2976993.toString());
        }

        public C_9697475 m_0999998(NbtCompound nbtCompound) {
            Identifier identifier = new Identifier(nbtCompound.getString("Name"));
            return new C_9697475(identifier);
        }
    }
}

