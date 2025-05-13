package net.minecraft.server.dialog;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DialogTags;

public class Dialogs {
    public static final ResourceKey<Dialog> SERVER_LINKS = create("server_links");
    public static final ResourceKey<Dialog> CUSTOM_OPTIONS = create("custom_options");
    public static final int BIG_BUTTON_WIDTH = 310;

    private static ResourceKey<Dialog> create(String string) {
        return ResourceKey.create(Registries.DIALOG, ResourceLocation.withDefaultNamespace(string));
    }

    public static void bootstrap(BootstrapContext<Dialog> bootstrapContext) {
        HolderGetter<Dialog> holderGetter = bootstrapContext.lookup(Registries.DIALOG);
        bootstrapContext.register(
            SERVER_LINKS,
            new ServerLinksDialog(
                new CommonDialogData(
                    Component.translatable("menu.server_links.title"), Optional.of(Component.translatable("menu.server_links")), true, List.of()
                ),
                Optional.empty(),
                1,
                310
            )
        );
        bootstrapContext.register(
            CUSTOM_OPTIONS,
            new DialogListDialog(
                new CommonDialogData(
                    Component.translatable("menu.custom_options.title"), Optional.of(Component.translatable("menu.custom_options")), true, List.of()
                ),
                holderGetter.getOrThrow(DialogTags.PAUSE_SCREEN_ADDITIONS),
                Optional.empty(),
                1,
                310
            )
        );
    }
}

