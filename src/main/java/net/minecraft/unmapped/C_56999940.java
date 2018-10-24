package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.tag.Tag;

public class C_56999940 implements C_62125707<MinecraftServer> {
    private final Identifier f_35382445;

    public C_56999940(Identifier identifier) {
        this.f_35382445 = identifier;
    }

    public void m_67791366(MinecraftServer minecraftServer, C_14861339<MinecraftServer> c_14861339, long l) {
        FunctionManager functionManager = minecraftServer.getFunctions();
        Tag<CommandFunction> tag = functionManager.getFunctionTags().getOrEmpty(this.f_35382445);

        for (CommandFunction commandFunction : tag.values()) {
            functionManager.run(commandFunction, functionManager.getCommandHandler());
        }
    }

    public static class C_03125584 extends C_62125707.C_80512730<MinecraftServer, C_56999940> {
        public C_03125584() {
            super(new Identifier("function_tag"), C_56999940.class);
        }

        public void m_78046191(NbtCompound nbtCompound, C_56999940 c_56999940) {
            nbtCompound.putString("Name", c_56999940.f_35382445.toString());
        }

        public C_56999940 m_53362793(NbtCompound nbtCompound) {
            Identifier identifier = new Identifier(nbtCompound.getString("Name"));
            return new C_56999940(identifier);
        }
    }
}

