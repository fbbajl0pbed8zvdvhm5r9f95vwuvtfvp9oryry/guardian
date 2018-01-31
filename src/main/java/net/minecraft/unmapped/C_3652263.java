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

public class C_3652263 implements ArgumentType<NumberPredicate> {
    private static final Collection<String> f_2576286 = Arrays.asList("0..5", "..", "0", "-5", "-100..", "..100");
    private final boolean f_5101072;

    private C_3652263(boolean bl) {
        this.f_5101072 = bl;
    }

    public static C_3652263 m_6194155() {
        return new C_3652263(false);
    }

    public static NumberPredicate m_0263528(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, NumberPredicate.class);
    }

    public <S> NumberPredicate parse(StringReader stringReader) throws CommandSyntaxException {
        return NumberPredicate.fromString(stringReader, this.f_5101072);
    }

    @Override
    public Collection<String> getExamples() {
        return f_2576286;
    }

    public static class C_6085362 implements ArgumentSerializer<C_3652263> {
        public void serialize(C_3652263 c_3652263, PacketByteBuf packetByteBuf) {
            packetByteBuf.writeBoolean(c_3652263.f_5101072);
        }

        public C_3652263 deserialize(PacketByteBuf packetByteBuf) {
            return new C_3652263(packetByteBuf.readBoolean());
        }

        public void serialize(C_3652263 c_3652263, JsonObject jsonObject) {
            jsonObject.addProperty("decimals", c_3652263.f_5101072);
        }
    }
}

