package net.minecraft.advancements;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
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

    @Environment(EnvType.CLIENT)
    public ItemStack getIcon() {
        return this.icon;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public ResourceLocation getBackground() {
        return this.background;
    }

    public FrameType getFrame() {
        return this.frame;
    }

    public boolean shouldAnnounceChat() {
        return this.announceChat;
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
    public boolean shouldShowToast() {
        return this.showToast;
    }

    public boolean isHidden() {
        return this.hidden;
    }

    public static DisplayInfo fromJson(JsonObject object) {
        Component component = Component.Serializer.fromJson(object.get("title"));
        Component component2 = Component.Serializer.fromJson(object.get("description"));
        if (component != null && component2 != null) {
            ItemStack itemStack = getIcon(GsonHelper.getAsJsonObject(object, "icon"));
            ResourceLocation resourceLocation = object.has("background") ? new ResourceLocation(GsonHelper.getAsString(object, "background")) : null;
            FrameType frameType = object.has("frame") ? FrameType.byName(GsonHelper.getAsString(object, "frame")) : FrameType.TASK;
            boolean bl = GsonHelper.getAsBoolean(object, "show_toast", true);
            boolean bl2 = GsonHelper.getAsBoolean(object, "announce_to_chat", true);
            boolean bl3 = GsonHelper.getAsBoolean(object, "hidden", false);
            return new DisplayInfo(itemStack, component, component2, resourceLocation, frameType, bl, bl2, bl3);
        } else {
            throw new JsonSyntaxException("Both title and description must be set");
        }
    }

    private static ItemStack getIcon(JsonObject object) {
        if (!object.has("item")) {
            throw new JsonSyntaxException("Unsupported icon type, currently only items are supported (add 'item' key)");
        }

        Item item = GsonHelper.getAsItem(object, "item");
        if (object.has("data")) {
            throw new JsonParseException("Disallowed data tag found");
        }

        ItemStack itemStack = new ItemStack(item);
        if (object.has("nbt")) {
            try {
                CompoundTag compoundTag = TagParser.parseTag(GsonHelper.convertToString(object.get("nbt"), "nbt"));
                itemStack.setTag(compoundTag);
            } catch (CommandSyntaxException commandSyntaxException) {
                throw new JsonSyntaxException("Invalid nbt tag: " + commandSyntaxException.getMessage());
            }
        }

        return itemStack;
    }

    public void serializeToNetwork(FriendlyByteBuf buf) {
        buf.writeComponent(this.title);
        buf.writeComponent(this.description);
        buf.writeItem(this.icon);
        buf.writeEnum(this.frame);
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

        buf.writeInt(i);
        if (this.background != null) {
            buf.writeResourceLocation(this.background);
        }

        buf.writeFloat(this.x);
        buf.writeFloat(this.y);
    }

    public static DisplayInfo fromNetwork(FriendlyByteBuf buf) {
        Component component = buf.readComponent();
        Component component2 = buf.readComponent();
        ItemStack itemStack = buf.readItem();
        FrameType frameType = buf.readEnum(FrameType.class);
        int i = buf.readInt();
        ResourceLocation resourceLocation = (i & 1) != 0 ? buf.readResourceLocation() : null;
        boolean bl = (i & 2) != 0;
        boolean bl2 = (i & 4) != 0;
        DisplayInfo displayInfo = new DisplayInfo(itemStack, component, component2, resourceLocation, frameType, bl, false, bl2);
        displayInfo.setLocation(buf.readFloat(), buf.readFloat());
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
        jsonObject.addProperty("item", Registry.ITEM.getKey(this.icon.getItem()).toString());
        if (this.icon.hasTag()) {
            jsonObject.addProperty("nbt", this.icon.getTag().toString());
        }

        return jsonObject;
    }
}

