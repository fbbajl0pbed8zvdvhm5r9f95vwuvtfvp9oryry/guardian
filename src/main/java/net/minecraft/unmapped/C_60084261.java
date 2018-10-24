package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.function.CommandFunction;

public class C_60084261 implements C_62125707<MinecraftServer> {
    private final Identifier f_45892898;

    public C_60084261(Identifier identifier) {
        this.f_45892898 = identifier;
    }

    public void m_94136942(MinecraftServer minecraftServer, C_14861339<MinecraftServer> c_14861339, long l) {
        FunctionManager functionManager = minecraftServer.getFunctions();
        CommandFunction commandFunction = functionManager.get(this.f_45892898);
        if (commandFunction != null) {
            functionManager.run(commandFunction, functionManager.getCommandHandler());
        }
    }

    public static class C_89397548 extends C_62125707.C_80512730<MinecraftServer, C_60084261> {
        public C_89397548() {
            super(new Identifier("function"), C_60084261.class);
        }

        public void m_83788484(NbtCompound nbtCompound, C_60084261 c_60084261) {
            nbtCompound.putString("Name", c_60084261.f_45892898.toString());
        }

        public C_60084261 m_24500588(NbtCompound nbtCompound) {
            Identifier identifier = new Identifier(nbtCompound.getString("Name"));
            return new C_60084261(identifier);
        }
    }
}

