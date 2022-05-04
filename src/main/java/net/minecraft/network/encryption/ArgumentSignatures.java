package net.minecraft.network.encryption;

import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedArgument;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.command.argument.TextConvertibleArgumentType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;

public record ArgumentSignatures(long salt, Map<String, byte[]> signatures) {
    private static final int MAX_ARGUMENT_NAME_LENGTH = 16;

    public ArgumentSignatures(PacketByteBuf buf) {
        this(buf.readLong(), buf.readMap(buf2 -> buf2.readString(16), PacketByteBuf::readByteArray));
    }

    public static ArgumentSignatures none() {
        return new ArgumentSignatures(0L, Map.of());
    }

    @Nullable
    public NetworkEncryptionUtils.SignatureData createSignatureData(String argumentName) {
        byte[] bs = this.signatures.get(argumentName);
        return bs != null ? new NetworkEncryptionUtils.SignatureData(this.salt, bs) : null;
    }

    public void write(PacketByteBuf buf) {
        buf.writeLong(this.salt);
        buf.writeMap(this.signatures, (bufx, argumentName) -> bufx.writeString(argumentName, 16), PacketByteBuf::writeByteArray);
    }

    public static Map<String, Text> collectArguments(CommandContextBuilder<?> builder) {
        CommandContextBuilder<?> commandContextBuilder = builder.getLastChild();
        Map<String, Text> map = new Object2ObjectArrayMap<>();

        for (ParsedCommandNode<?> parsedCommandNode : commandContextBuilder.getNodes()) {
            if (parsedCommandNode.getNode() instanceof ArgumentCommandNode<?, ?> argumentCommandNode
                && argumentCommandNode.getType() instanceof TextConvertibleArgumentType<?> textConvertibleArgumentType) {
                ParsedArgument<?, ?> parsedArgument = commandContextBuilder.getArguments().get(argumentCommandNode.getName());
                if (parsedArgument != null) {
                    map.put(argumentCommandNode.getName(), resultToText(textConvertibleArgumentType, parsedArgument));
                }
            }
        }

        return map;
    }

    private static <T> Text resultToText(TextConvertibleArgumentType<T> type, ParsedArgument<?, ?> argument) {
        return type.toText((T)argument.getResult());
    }
}

