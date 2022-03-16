package net.minecraft.commands.synchronization.brigadier;

import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentUtils;
import net.minecraft.network.FriendlyByteBuf;

public class DoubleArgumentInfo implements ArgumentTypeInfo<DoubleArgumentType, Template> {
    public void serializeToNetwork(Template template, FriendlyByteBuf friendlyByteBuf) {
        boolean bl = template.min != -1.7976931348623157E308;
        boolean bl2 = template.max != Double.MAX_VALUE;
        friendlyByteBuf.writeByte(ArgumentUtils.createNumberFlags(bl, bl2));
        if (bl) {
            friendlyByteBuf.writeDouble(template.min);
        }

        if (bl2) {
            friendlyByteBuf.writeDouble(template.max);
        }

    }

    public Template deserializeFromNetwork(FriendlyByteBuf friendlyByteBuf) {
        byte b = friendlyByteBuf.readByte();
        double d = ArgumentUtils.numberHasMin(b) ? friendlyByteBuf.readDouble() : -1.7976931348623157E308;
        double e = ArgumentUtils.numberHasMax(b) ? friendlyByteBuf.readDouble() : Double.MAX_VALUE;
        return new Template(d, e);
    }

    public void serializeToJson(Template template, JsonObject jsonObject) {
        if (template.min != -1.7976931348623157E308) {
            jsonObject.addProperty("min", (Number)template.min);
        }

        if (template.max != Double.MAX_VALUE) {
            jsonObject.addProperty("max", (Number)template.max);
        }

    }

    public Template unpack(DoubleArgumentType doubleArgumentType) {
        return new Template(doubleArgumentType.getMinimum(), doubleArgumentType.getMaximum());
    }

    public final class Template implements ArgumentTypeInfo.Template<DoubleArgumentType> {
        final double min;
        final double max;

        Template(double d, double e) {
            this.min = d;
            this.max = e;
        }

        public DoubleArgumentType instantiate(CommandBuildContext commandBuildContext) {
            return DoubleArgumentType.doubleArg(this.min, this.max);
        }

        public ArgumentTypeInfo<DoubleArgumentType, ?> type() {
            return DoubleArgumentInfo.this;
        }
    }
}

