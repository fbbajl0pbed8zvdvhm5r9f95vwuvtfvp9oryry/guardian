package net.minecraft.client.gui.screen.dialog;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.dialog.submit.CommandTemplateSubmitMethod;
import net.minecraft.dialog.submit.CustomFormSubmitMethod;
import net.minecraft.dialog.submit.CustomSubmitMethod;
import net.minecraft.dialog.submit.CustomTemplateSubmitMethod;
import net.minecraft.dialog.submit.ParsedTemplate;
import net.minecraft.dialog.submit.SubmitMethod;
import net.minecraft.network.packet.c2s.play.CustomClickActionC2SPacket;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SubmitMethodHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends SubmitMethod>, SubmitMethodHandler<?>> SUBMIT_METHOD_HANDLERS = new HashMap<>();

    private static <T extends SubmitMethod> void register(MapCodec<T> submitMethodCodec, SubmitMethodHandler<? super T> submitMethodHandler) {
        SUBMIT_METHOD_HANDLERS.put(submitMethodCodec, submitMethodHandler);
    }

    @Nullable
    private static <T extends SubmitMethod> SubmitMethodHandler<T> getHandler(T submitMethod) {
        return (SubmitMethodHandler<T>)SUBMIT_METHOD_HANDLERS.get(submitMethod.getCodec());
    }

    public static <T extends SubmitMethod> SubmitMethodHandler.Callback createCallback(T submitMethod) {
        SubmitMethodHandler<T> submitMethodHandler = getHandler(submitMethod);
        if (submitMethodHandler == null) {
            LOGGER.warn("Unrecognized submit action {}", submitMethod);
            return SubmitMethodHandler.Callback.EMPTY;
        } else {
            return submitMethodHandler.createCallback(submitMethod);
        }
    }

    public static void bootstrap() {
        register(CommandTemplateSubmitMethod.CODEC, new SubmitMethodHandlers.CommandTemplateSubmitMethodHandler());
        SubmitMethodHandler<CustomSubmitMethod> submitMethodHandler = new SubmitMethodHandlers.CustomSubmitMethodHandler();
        register(CustomFormSubmitMethod.CODEC, submitMethodHandler);
        register(CustomTemplateSubmitMethod.CODEC, submitMethodHandler);
    }

    @Environment(EnvType.CLIENT)
    static class CommandTemplateSubmitMethodHandler implements SubmitMethodHandler<CommandTemplateSubmitMethod> {
        public SubmitMethodHandler.Callback createCallback(CommandTemplateSubmitMethod commandTemplateSubmitMethod) {
            ParsedTemplate parsedTemplate = commandTemplateSubmitMethod.template();
            return (networkHandler, data) -> {
                String string = parsedTemplate.apply(data);
                networkHandler.runClickEventCommand(string, true);
            };
        }
    }

    @Environment(EnvType.CLIENT)
    static class CustomSubmitMethodHandler implements SubmitMethodHandler<CustomSubmitMethod> {
        public SubmitMethodHandler.Callback createCallback(CustomSubmitMethod customSubmitMethod) {
            return (networkHandler, data) -> {
                String string = customSubmitMethod.getSentValue(data);
                networkHandler.sendPacket(new CustomClickActionC2SPacket(customSubmitMethod.id(), Optional.of(string)));
            };
        }
    }
}

