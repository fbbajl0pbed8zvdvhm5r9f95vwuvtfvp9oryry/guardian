package net.minecraft.advancements;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class DisplayInfo {
    private final Component title;
    private final Component description;
    private final ItemStack icon;
    @Nullable
    private final ResourceLocation background;
    private final FrameType frame;
    private final boolean showToast;
    private final boolean announceChat;
    private final boolean hidden;
    private float x;
    private float y;

    public DisplayInfo(
        ItemStack icon,
        Component title,
        Component description,
        @Nullable ResourceLocation background,
        FrameType frame,
        boolean showToast,
        boolean announceChat,
        boolean hidden
    ) {
        this.title = title;
        this.description = description;
        this.icon = icon;
        this.background = background;
        this.frame = frame;
        this.showToast = showToast;
        this.announceChat = announceChat;
        this.hidden = hidden;
    }

    public void setLocation(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Component getTitle() {
        return this.title;
    }

    public Component getDescription() {
        return this.description;
    }

    public ItemStack getIcon() {
        return this.icon;
    }

    @Nullable
    public ResourceLocation getBackground() {
        return this.background;
    }

    public FrameType getFrame() {
        return this.frame;
    }

    public float getX() {
        return this.x;
    }

    public float getY() {
        return this.y;
    }

    public boolean shouldShowToast() {
        return this.showToast;
    }

    public boolean shouldAnnounceChat() {
        return this.announceChat;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public static DisplayInfo fromJson(JsonObject json) {
        Component component = Component.Serializer.fromJson(json.get("title"));
        Component component2 = Component.Serializer.fromJson(json.get("description"));
        if (component != null && component2 != null) {
            ItemStack itemStack = getIcon(GsonHelper.getAsJsonObject(json, "icon"));
            ResourceLocation resourceLocation = json.has("background") ? new ResourceLocation(GsonHelper.getAsString(json, "background")) : null;
            FrameType frameType = json.has("frame") ? FrameType.byName(GsonHelper.getAsString(json, "frame")) : FrameType.TASK;
            boolean bl = GsonHelper.getAsBoolean(json, "show_toast", true);
            boolean bl2 = GsonHelper.getAsBoolean(json, "announce_to_chat", true);
            boolean bl3 = GsonHelper.getAsBoolean(json, "hidden", false);
            return new DisplayInfo(itemStack, component, component2, resourceLocation, frameType, bl, bl2, bl3);
        } else {
            throw new JsonSyntaxException("Both title and description must be set");
        }
    }

    private static ItemStack getIcon(JsonObject json) {
        if (!json.has("item")) {
            throw new JsonSyntaxException("Unsupported icon type, currently only items are supported (add 'item' key)");
        }

        Holder<Item> holder = GsonHelper.getAsItem(json, "item");
        if (json.has("data")) {
            throw new JsonParseException("Disallowed data tag found");
        }

        ItemStack itemStack = new ItemStack(holder);
        if (json.has("nbt")) {
            try {
                CompoundTag compoundTag = TagParser.parseTag(GsonHelper.convertToString(json.get("nbt"), "nbt"));
                itemStack.setTag(compoundTag);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException("Invalid nbt tag: " + commandSyntaxException.getMessage());
            }
        }

        return itemStack;
    }

    public void serializeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeComponent(this.title);
        buffer.writeComponent(this.description);
        buffer.writeItem(this.icon);
        buffer.writeEnum(this.frame);
        int i = 0;
        if (this.background != null) {
            i |= 1;
        }

        if (this.showToast) {
            i |= 2;
        }

        if (this.hidden) {
            i |= 4;
        }

        buffer.writeInt(i);
        if (this.background != null) {
            buffer.writeResourceLocation(this.background);
        }

        buffer.writeFloat(this.x);
        buffer.writeFloat(this.y);
    }

    public static DisplayInfo fromNetwork(FriendlyByteBuf buffer) {
        Component component = buffer.readComponent();
        Component component2 = buffer.readComponent();
        ItemStack itemStack = buffer.readItem();
        FrameType frameType = buffer.readEnum(FrameType.class);
        int i = buffer.readInt();
        ResourceLocation resourceLocation = (i & 1) != 0 ? buffer.readResourceLocation() : null;
        boolean bl = (i & 2) != 0;
        boolean bl2 = (i & 4) != 0;
        DisplayInfo displayInfo = new DisplayInfo(itemStack, component, component2, resourceLocation, frameType, bl, false, bl2);
        displayInfo.setLocation(buffer.readFloat(), buffer.readFloat());
        return displayInfo;
    }

    public JsonElement serializeToJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("icon", this.serializeIcon());
        jsonObject.add("title", Component.Serializer.toJsonTree(this.title));
        jsonObject.add("description", Component.Serializer.toJsonTree(this.description));
        jsonObject.addProperty("frame", this.frame.getName());
        jsonObject.addProperty("show_toast", this.showToast);
        jsonObject.addProperty("announce_to_chat", this.announceChat);
        jsonObject.addProperty("hidden", this.hidden);
        if (this.background != null) {
            jsonObject.addProperty("background", this.background.toString());
        }

        return jsonObject;
    }

    private JsonObject serializeIcon() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("item", BuiltInRegistries.ITEM.getKey(this.icon.getItem()).toString());
        if (this.icon.hasTag()) {
            jsonObject.addProperty("nbt", this.icon.getTag().toString());
        }

        return jsonObject;
    }
}

