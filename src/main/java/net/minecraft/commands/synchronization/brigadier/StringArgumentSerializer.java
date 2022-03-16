package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.network.FriendlyByteBuf;

public class StringArgumentSerializer implements ArgumentTypeInfo<StringArgumentType, Template> {
    public void serializeToNetwork(Template template, FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnum(template.type);
    }

    public Template deserializeFromNetwork(FriendlyByteBuf friendlyByteBuf) {
        StringArgumentType.StringType stringType = (StringArgumentType.StringType)friendlyByteBuf.readEnum(StringArgumentType.StringType.class);
        return new Template(stringType);
    }

    public void serializeToJson(Template template, JsonObject jsonObject) {
        String var10002;
        switch (template.type) {
            case SINGLE_WORD:
                var10002 = "word";
                break;
            case QUOTABLE_PHRASE:
                var10002 = "phrase";
                break;
            case GREEDY_PHRASE:
                var10002 = "greedy";
                break;
            default:
                throw new IncompatibleClassChangeError();
        }

        jsonObject.addProperty("type", var10002);
    }

    public Template unpack(StringArgumentType stringArgumentType) {
        return new Template(stringArgumentType.getType());
    }

    public final class Template implements ArgumentTypeInfo.Template<StringArgumentType> {
        final StringArgumentType.StringType type;

        public Template(StringArgumentType.StringType stringType) {
            this.type = stringType;
        }

        public StringArgumentType instantiate(CommandBuildContext commandBuildContext) {
            StringArgumentType var10000;
            switch (this.type) {
                case SINGLE_WORD:
                    var10000 = StringArgumentType.word();
                    break;
                case QUOTABLE_PHRASE:
                    var10000 = StringArgumentType.string();
                    break;
                case GREEDY_PHRASE:
                    var10000 = StringArgumentType.greedyString();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public ArgumentTypeInfo<StringArgumentType, ?> type() {
            return StringArgumentSerializer.this;
        }
    }
}

