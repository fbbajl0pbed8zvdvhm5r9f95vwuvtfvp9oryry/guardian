package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.FunctionManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.tag.Tag;

public class C_9452991 implements C_6218047<MinecraftServer> {
    private final Identifier f_1267990;

    public C_9452991(Identifier identifier) {
        this.f_1267990 = identifier;
    }

    public void m_1746870(MinecraftServer minecraftServer, C_4702610<MinecraftServer> c_4702610, long l) {
        FunctionManager functionManager = minecraftServer.getFunctions();
        Tag<CommandFunction> tag = functionManager.getFunctionTags().getOrEmpty(this.f_1267990);

        for (CommandFunction commandFunction : tag.values()) {
            functionManager.run(commandFunction, functionManager.getCommandHandler());
        }
    }

    public static class C_0519717 extends C_6218047.C_8537922<MinecraftServer, C_9452991> {
        public C_0519717() {
            super(new Identifier("function_tag"), C_9452991.class);
        }

        public void m_6059591(NbtCompound nbtCompound, C_9452991 c_9452991) {
            nbtCompound.putString("Name", c_9452991.f_1267990.toString());
        }

        public C_9452991 m_0999998(NbtCompound nbtCompound) {
            Identifier identifier = new Identifier(nbtCompound.getString("Name"));
            return new C_9452991(identifier);
        }
    }
}

