package net.minecraft.advancement;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

public class AdvancementInfo {
    private final Text title;
    private final Text description;
    private final Item icon;
    private final Identifier background;
    private final FrameType frameType;
    private int x;
    private int y;

    public AdvancementInfo(Item item, Text text, Text text2, @Nullable Identifier identifier, FrameType frameType) {
        this.title = text;
        this.description = text2;
        this.icon = item;
        this.background = identifier;
        this.frameType = frameType;
    }

    public void setPosition(int i, int j) {
        this.x = i;
        this.y = j;
    }

    @Environment(EnvType.CLIENT)
    public Text getTitle() {
        return this.title;
    }

    @Environment(EnvType.CLIENT)
    public Text getDescription() {
        return this.description;
    }

    @Environment(EnvType.CLIENT)
    public Item getIcon() {
        return this.icon;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Identifier getBackground() {
        return this.background;
    }

    @Environment(EnvType.CLIENT)
    public FrameType getFrameType() {
        return this.frameType;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    public static AdvancementInfo deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
        Text text = JsonUtils.deserialize(jsonObject, "title", jsonDeserializationContext, Text.class);
        Text text2 = JsonUtils.deserialize(jsonObject, "description", jsonDeserializationContext, Text.class);
        Item item = JsonUtils.getItem(jsonObject, "icon");
        Identifier identifier = jsonObject.has("background") ? new Identifier(JsonUtils.getString(jsonObject, "background")) : null;
        FrameType frameType = jsonObject.has("frame") ? FrameType.byKey(JsonUtils.getString(jsonObject, "frame")) : FrameType.TASK;
        return new AdvancementInfo(item, text, text2, identifier, frameType);
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeText(this.title);
        packetByteBuf.writeText(this.description);
        packetByteBuf.writeVarInt(Item.getId(this.icon));
        packetByteBuf.writeEnum(this.frameType);
        if (this.background == null) {
            packetByteBuf.writeBoolean(false);
        } else {
            packetByteBuf.writeBoolean(true);
            packetByteBuf.writeIdentifier(this.background);
        }

        packetByteBuf.writeVarInt(this.x);
        packetByteBuf.writeVarInt(this.y);
    }

    public static AdvancementInfo deserialize(PacketByteBuf packetByteBuf) {
        Text text = packetByteBuf.readText();
        Text text2 = packetByteBuf.readText();
        Item item = Item.byId(packetByteBuf.readVarInt());
        FrameType frameType = packetByteBuf.readEnum(FrameType.class);
        Identifier identifier = packetByteBuf.readBoolean() ? packetByteBuf.readIdentifier() : null;
        AdvancementInfo advancementInfo = new AdvancementInfo(item, text, text2, identifier, frameType);
        advancementInfo.setPosition(packetByteBuf.readVarInt(), packetByteBuf.readVarInt());
        return advancementInfo;
    }
}

