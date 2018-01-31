package net.minecraft.unmapped;

import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.command.serdes.ArgumentSerializer;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.command.source.CommandSourceStack;

public class C_26991301 implements ArgumentType<NumberPredicate> {
    private static final Collection<String> f_07908411 = Arrays.asList("0..5", "..", "0", "-5", "-100..", "..100");
    private final boolean f_21996730;

    private C_26991301(boolean bl) {
        this.f_21996730 = bl;
    }

    public static C_26991301 m_63396439() {
        return new C_26991301(false);
    }

    public static NumberPredicate m_84115309(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, NumberPredicate.class);
    }

    public <S> NumberPredicate parse(StringReader stringReader) throws CommandSyntaxException {
        return NumberPredicate.fromString(stringReader, this.f_21996730);
    }

    @Override
    public Collection<String> getExamples() {
        return f_07908411;
    }

    public static class C_75102157 implements ArgumentSerializer<C_26991301> {
        public void m_80650936(C_26991301 c_26991301, PacketByteBuf packetByteBuf) {
            packetByteBuf.writeBoolean(c_26991301.f_21996730);
        }

        public C_26991301 m_97632505(PacketByteBuf packetByteBuf) {
            return new C_26991301(packetByteBuf.readBoolean());
        }

        public void m_89407175(C_26991301 c_26991301, JsonObject jsonObject) {
            jsonObject.addProperty("decimals", c_26991301.f_21996730);
        }
    }
}

