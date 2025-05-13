package net.minecraft.client.gui.screens.dialog.submit;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.protocol.game.ServerboundCustomClickActionPacket;
import net.minecraft.server.dialog.submit.CommandTemplate;
import net.minecraft.server.dialog.submit.CustomForm;
import net.minecraft.server.dialog.submit.CustomSubmitMethod;
import net.minecraft.server.dialog.submit.CustomTemplate;
import net.minecraft.server.dialog.submit.ParsedTemplate;
import net.minecraft.server.dialog.submit.SubmitMethod;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SubmitMethodHandlers {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MapCodec<? extends SubmitMethod>, SubmitMethodHandler<?>> FACTORIES = new HashMap<>();

    private static <T extends SubmitMethod> void register(MapCodec<T> mapCodec, SubmitMethodHandler<? super T> submitMethodHandler) {
        FACTORIES.put(mapCodec, submitMethodHandler);
    }

    @Nullable
    private static <T extends SubmitMethod> SubmitMethodHandler<T> get(T submitMethod) {
        return (SubmitMethodHandler<T>)FACTORIES.get(submitMethod.mapCodec());
    }

    public static <T extends SubmitMethod> SubmitMethodHandler.Callback createCallback(T submitMethod) {
        SubmitMethodHandler<T> submitMethodHandler = get(submitMethod);
        if (submitMethodHandler == null) {
            LOGGER.warn("Unrecognized submit action {}", submitMethod);
            return SubmitMethodHandler.Callback.NOP;
        } else {
            return submitMethodHandler.createCallback(submitMethod);
        }
    }

    public static void bootstrap() {
        register(CommandTemplate.MAP_CODEC, new SubmitMethodHandlers.SendCommand());
        SubmitMethodHandler<CustomSubmitMethod> submitMethodHandler = new SubmitMethodHandlers.SendCustom();
        register(CustomForm.MAP_CODEC, submitMethodHandler);
        register(CustomTemplate.MAP_CODEC, submitMethodHandler);
    }

    @Environment(EnvType.CLIENT)
    static class SendCommand implements SubmitMethodHandler<CommandTemplate> {
        public SubmitMethodHandler.Callback createCallback(CommandTemplate commandTemplate) {
            ParsedTemplate parsedTemplate = commandTemplate.template();
            return (clientPacketListener, map) -> {
                String string = parsedTemplate.instantiate(map);
                clientPacketListener.sendUnattendedCommand(string, true);
            };
        }
    }

    @Environment(EnvType.CLIENT)
    static class SendCustom implements SubmitMethodHandler<CustomSubmitMethod> {
        public SubmitMethodHandler.Callback createCallback(CustomSubmitMethod customSubmitMethod) {
            return (clientPacketListener, map) -> {
                String string = customSubmitMethod.payload(map);
                clientPacketListener.send(new ServerboundCustomClickActionPacket(customSubmitMethod.id(), Optional.of(string)));
            };
        }
    }
}

