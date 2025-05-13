package net.minecraft.client.gui.screens.dialog.body;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.server.dialog.body.DialogBody;
import net.minecraft.server.dialog.body.ItemBody;
import net.minecraft.server.dialog.body.PlainMessage;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class DialogBodyHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends DialogBody>, DialogBodyHandler<?>> HANDLERS = new HashMap<>();

    private static <B extends DialogBody> void register(MapCodec<B> mapCodec, DialogBodyHandler<? super B> dialogBodyHandler) {
        HANDLERS.put(mapCodec, dialogBodyHandler);
    }

    @Nullable
    private static <B extends DialogBody> DialogBodyHandler<B> getHandler(B dialogBody) {
        return (DialogBodyHandler<B>)HANDLERS.get(dialogBody.mapCodec());
    }

    @Nullable
    public static <B extends DialogBody> LayoutElement createBodyElement(Screen screen, B dialogBody) {
        DialogBodyHandler<B> dialogBodyHandler = getHandler(dialogBody);
        if (dialogBodyHandler == null) {
            LOGGER.warn("Unrecognized dialog body {}", dialogBody);
            return null;
        } else {
            return dialogBodyHandler.createControls(screen, dialogBody);
        }
    }

    public static void bootstrap() {
        register(PlainMessage.MAP_CODEC, new DialogBodyHandlers.PlainMessageHandler());
        register(ItemBody.MAP_CODEC, new DialogBodyHandlers.ItemHandler());
    }

    @Environment(EnvType.CLIENT)
    static class ItemHandler implements DialogBodyHandler<ItemBody> {
        public LayoutElement createControls(Screen screen, ItemBody itemBody) {
            if (itemBody.description().isPresent()) {
                PlainMessage plainMessage = itemBody.description().get();
                LinearLayout linearLayout = LinearLayout.horizontal().spacing(2);
                linearLayout.defaultCellSetting().alignVerticallyMiddle();
                ItemDisplayWidget itemDisplayWidget = new ItemDisplayWidget(
                    Minecraft.getInstance(),
                    0,
                    0,
                    itemBody.width(),
                    itemBody.height(),
                    CommonComponents.EMPTY,
                    itemBody.item(),
                    itemBody.showDecorations(),
                    itemBody.showTooltip()
                );
                itemDisplayWidget.active = false;
                linearLayout.addChild(itemDisplayWidget);
                linearLayout.addChild(new FocusableTextWidget(plainMessage.width(), plainMessage.contents(), screen.getFont(), false, false, 4));
                return linearLayout;
            } else {
                return new ItemDisplayWidget(
                    Minecraft.getInstance(),
                    0,
                    0,
                    itemBody.width(),
                    itemBody.height(),
                    itemBody.item().getHoverName(),
                    itemBody.item(),
                    itemBody.showDecorations(),
                    itemBody.showTooltip()
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class PlainMessageHandler implements DialogBodyHandler<PlainMessage> {
        public LayoutElement createControls(Screen screen, PlainMessage plainMessage) {
            return new FocusableTextWidget(plainMessage.width(), plainMessage.contents(), screen.getFont(), false, false, 4).setCentered(true);
        }
    }
}

