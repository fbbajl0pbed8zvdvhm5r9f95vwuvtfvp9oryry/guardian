package net.minecraft.client.gui.screen.dialog;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.DirectionalLayoutWidget;
import net.minecraft.client.gui.widget.ItemStackWidget;
import net.minecraft.client.gui.widget.NarratedMultilineTextWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.dialog.body.DialogBody;
import net.minecraft.dialog.body.ItemDialogBody;
import net.minecraft.dialog.body.PlainMessageDialogBody;
import net.minecraft.screen.ScreenTexts;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class DialogBodyHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends DialogBody>, DialogBodyHandler<?>> DIALOG_BODY_HANDLERS = new HashMap<>();

    private static <B extends DialogBody> void register(MapCodec<B> dialogBodyCodec, DialogBodyHandler<? super B> dialogBodyHandler) {
        DIALOG_BODY_HANDLERS.put(dialogBodyCodec, dialogBodyHandler);
    }

    @Nullable
    private static <B extends DialogBody> DialogBodyHandler<B> getHandler(B dialogBody) {
        return (DialogBodyHandler<B>)DIALOG_BODY_HANDLERS.get(dialogBody.getTypeCodec());
    }

    @Nullable
    public static <B extends DialogBody> Widget createWidget(Screen screen, B dialogBody) {
        DialogBodyHandler<B> dialogBodyHandler = getHandler(dialogBody);
        if (dialogBodyHandler == null) {
            LOGGER.warn("Unrecognized dialog body {}", dialogBody);
            return null;
        } else {
            return dialogBodyHandler.createWidget(screen, dialogBody);
        }
    }

    public static void bootstrap() {
        register(PlainMessageDialogBody.CODEC, new DialogBodyHandlers.PlainMessageDialogBodyHandler());
        register(ItemDialogBody.CODEC, new DialogBodyHandlers.ItemDialogBodyHandler());
    }

    @Environment(EnvType.CLIENT)
    static class ItemDialogBodyHandler implements DialogBodyHandler<ItemDialogBody> {
        public Widget createWidget(Screen screen, ItemDialogBody itemDialogBody) {
            if (itemDialogBody.description().isPresent()) {
                PlainMessageDialogBody plainMessageDialogBody = itemDialogBody.description().get();
                DirectionalLayoutWidget directionalLayoutWidget = DirectionalLayoutWidget.horizontal().spacing(2);
                directionalLayoutWidget.getMainPositioner().alignVerticalCenter();
                ItemStackWidget itemStackWidget = new ItemStackWidget(
                    MinecraftClient.getInstance(),
                    0,
                    0,
                    itemDialogBody.width(),
                    itemDialogBody.height(),
                    ScreenTexts.EMPTY,
                    itemDialogBody.item(),
                    itemDialogBody.showDecorations(),
                    itemDialogBody.showTooltip()
                );
                itemStackWidget.active = false;
                directionalLayoutWidget.add(itemStackWidget);
                directionalLayoutWidget.add(
                    new NarratedMultilineTextWidget(
                        plainMessageDialogBody.width(), plainMessageDialogBody.contents(), screen.getTextRenderer(), false, false, 4
                    )
                );
                return directionalLayoutWidget;
            } else {
                return new ItemStackWidget(
                    MinecraftClient.getInstance(),
                    0,
                    0,
                    itemDialogBody.width(),
                    itemDialogBody.height(),
                    itemDialogBody.item().getName(),
                    itemDialogBody.item(),
                    itemDialogBody.showDecorations(),
                    itemDialogBody.showTooltip()
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class PlainMessageDialogBodyHandler implements DialogBodyHandler<PlainMessageDialogBody> {
        public Widget createWidget(Screen screen, PlainMessageDialogBody plainMessageDialogBody) {
            return new NarratedMultilineTextWidget(plainMessageDialogBody.width(), plainMessageDialogBody.contents(), screen.getTextRenderer(), false, false, 4)
                .setCentered(true);
        }
    }
}

