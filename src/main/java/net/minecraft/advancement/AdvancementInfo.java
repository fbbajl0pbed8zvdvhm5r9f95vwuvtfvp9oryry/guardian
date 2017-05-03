package net.minecraft.advancement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

public class AdvancementInfo {
    private final Text title;
    private final Text description;
    private final ItemStack icon;
    private final Identifier background;
    private final FrameType frameType;
    private final boolean toast;
    private final boolean chat;
    private float x;
    private float y;

    public AdvancementInfo(ItemStack itemStack, Text text, Text text2, @Nullable Identifier identifier, FrameType frameType, boolean bl, boolean bl2) {
        this.title = text;
        this.description = text2;
        this.icon = itemStack;
        this.background = identifier;
        this.frameType = frameType;
        this.toast = bl;
        this.chat = bl2;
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

    public static AdvancementInfo deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Text text = JsonUtils.deserialize(jsonObject, "title", jsonDeserializationContext, Text.class);
        Text text2 = JsonUtils.deserialize(jsonObject, "description", jsonDeserializationContext, Text.class);
        ItemStack itemStack = deserializeIcon(JsonUtils.getJsonObject(jsonObject, "icon"));
        Identifier identifier = jsonObject.has("background") ? new Identifier(JsonUtils.getString(jsonObject, "background")) : null;
        FrameType frameType = jsonObject.has("frame") ? FrameType.byKey(JsonUtils.getString(jsonObject, "frame")) : FrameType.TASK;
        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "show_toast", true);
        boolean bl2 = JsonUtils.getBooleanOrDefault(jsonObject, "announce_to_chat", true);
        return new AdvancementInfo(itemStack, text, text2, identifier, frameType, bl, bl2);
    }

    private static ItemStack deserializeIcon(JsonObject jsonObject) {
        if (!jsonObject.has("item")) {
            throw new JsonSyntaxException("Unsupported icon type, currently only items are supported (add 'item' key)");
        }

        Item item = JsonUtils.getItem(jsonObject, "item");
        int i = JsonUtils.getIntegerOrDefault(jsonObject, "data", 0);
        return new ItemStack(item, 1, i);
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeText(this.title);
        packetByteBuf.writeText(this.description);
        packetByteBuf.writeItem(this.icon);
        packetByteBuf.writeEnum(this.frameType);
        if (this.background == null) {
            packetByteBuf.writeBoolean(false);
        } else {
            packetByteBuf.writeBoolean(true);
            packetByteBuf.writeIdentifier(this.background);
        }

        packetByteBuf.writeBoolean(this.toast);
        packetByteBuf.writeFloat(this.x);
        packetByteBuf.writeFloat(this.y);
    }

    public static AdvancementInfo deserialize(PacketByteBuf packetByteBuf) {
        Text text = packetByteBuf.readText();
        Text text2 = packetByteBuf.readText();
        ItemStack itemStack = packetByteBuf.readItem();
        FrameType frameType = packetByteBuf.readEnum(FrameType.class);
        Identifier identifier = packetByteBuf.readBoolean() ? packetByteBuf.readIdentifier() : null;
        boolean bl = packetByteBuf.readBoolean();
        AdvancementInfo advancementInfo = new AdvancementInfo(itemStack, text, text2, identifier, frameType, bl, false);
        advancementInfo.setPosition(packetByteBuf.readFloat(), packetByteBuf.readFloat());
        return advancementInfo;
    }
}

