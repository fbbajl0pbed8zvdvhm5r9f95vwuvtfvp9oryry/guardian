package net.minecraft.advancement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.Registry;

public class AdvancementInfo {
    private final Text title;
    private final Text description;
    private final ItemStack icon;
    private final Identifier background;
    private final FrameType frameType;
    private final boolean toast;
    private final boolean chat;
    private final boolean hidden;
    private float x;
    private float y;

    public AdvancementInfo(
        ItemStack itemStack, Text text, Text text2, @Nullable Identifier identifier, FrameType frameType, boolean bl, boolean bl2, boolean bl3
    ) {
        this.title = text;
        this.description = text2;
        this.icon = itemStack;
        this.background = identifier;
        this.frameType = frameType;
        this.toast = bl;
        this.chat = bl2;
        this.hidden = bl3;
    }

    public void setPosition(float f, float g) {
        this.x = f;
        this.y = g;
    }

    public Text getTitle() {
        return this.title;
    }

    public Text getDescription() {
        return this.description;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getIcon() {
        return this.icon;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Identifier getBackground() {
        return this.background;
    }

    public FrameType getFrameType() {
        return this.frameType;
    }

    public boolean showInChat() {
        return this.chat;
    }

    @Environment(EnvType.CLIENT)
    public float getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public float getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public boolean showInToast() {
        return this.toast;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public static AdvancementInfo deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Text text = JsonUtils.deserialize(jsonObject, "title", jsonDeserializationContext, Text.class);
        Text text2 = JsonUtils.deserialize(jsonObject, "description", jsonDeserializationContext, Text.class);
        if (text != null && text2 != null) {
            ItemStack itemStack = deserializeIcon(JsonUtils.getJsonObject(jsonObject, "icon"));
            Identifier identifier = jsonObject.has("background") ? new Identifier(JsonUtils.getString(jsonObject, "background")) : null;
            FrameType frameType = jsonObject.has("frame") ? FrameType.byKey(JsonUtils.getString(jsonObject, "frame")) : FrameType.TASK;
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "show_toast", true);
            boolean bl2 = JsonUtils.getBooleanOrDefault(jsonObject, "announce_to_chat", true);
            boolean bl3 = JsonUtils.getBooleanOrDefault(jsonObject, "hidden", false);
            return new AdvancementInfo(itemStack, text, text2, identifier, frameType, bl, bl2, bl3);
        } else {
            throw new JsonSyntaxException("Both title and description must be set");
        }
    }

    private static ItemStack deserializeIcon(JsonObject jsonObject) {
        if (!jsonObject.has("item")) {
            throw new JsonSyntaxException("Unsupported icon type, currently only items are supported (add 'item' key)");
        }

        Item item = JsonUtils.getItem(jsonObject, "item");
        if (jsonObject.has("data")) {
            throw new JsonParseException("Disallowed data tag found");
        }

        ItemStack itemStack = new ItemStack(item);
        if (jsonObject.has("nbt")) {
            try {
                NbtCompound nbtCompound = SnbtParser.parse(JsonUtils.asString(jsonObject.get("nbt"), "nbt"));
                itemStack.setNbt(nbtCompound);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException("Invalid nbt tag: " + commandSyntaxException.getMessage());
            }
        }

        return itemStack;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeText(this.title);
        packetByteBuf.writeText(this.description);
        packetByteBuf.writeItem(this.icon);
        packetByteBuf.writeEnum(this.frameType);
        int i = 0;
        if (this.background != null) {
            i |= 1;
        }

        if (this.toast) {
            i |= 2;
        }

        if (this.hidden) {
            i |= 4;
        }

        packetByteBuf.writeInt(i);
        if (this.background != null) {
            packetByteBuf.writeIdentifier(this.background);
        }

        packetByteBuf.writeFloat(this.x);
        packetByteBuf.writeFloat(this.y);
    }

    public static AdvancementInfo deserialize(PacketByteBuf packetByteBuf) {
        Text text = packetByteBuf.readText();
        Text text2 = packetByteBuf.readText();
        ItemStack itemStack = packetByteBuf.readItem();
        FrameType frameType = packetByteBuf.readEnum(FrameType.class);
        int i = packetByteBuf.readInt();
        Identifier identifier = (i & 1) != 0 ? packetByteBuf.readIdentifier() : null;
        boolean bl = (i & 2) != 0;
        boolean bl2 = (i & 4) != 0;
        AdvancementInfo advancementInfo = new AdvancementInfo(itemStack, text, text2, identifier, frameType, bl, false, bl2);
        advancementInfo.setPosition(packetByteBuf.readFloat(), packetByteBuf.readFloat());
        return advancementInfo;
    }

    public JsonElement toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("icon", this.iconToJson());
        jsonObject.add("title", Text.Serializer.toJsonTree(this.title));
        jsonObject.add("description", Text.Serializer.toJsonTree(this.description));
        jsonObject.addProperty("frame", this.frameType.getKey());
        jsonObject.addProperty("show_toast", this.toast);
        jsonObject.addProperty("announce_to_chat", this.chat);
        jsonObject.addProperty("hidden", this.hidden);
        if (this.background != null) {
            jsonObject.addProperty("background", this.background.toString());
        }

        return jsonObject;
    }

    private JsonObject iconToJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("item", Registry.ITEM.getKey(this.icon.getItem()).toString());
        if (this.icon.hasNbt()) {
            jsonObject.addProperty("nbt", this.icon.getNbt().toString());
        }

        return jsonObject;
    }
}

