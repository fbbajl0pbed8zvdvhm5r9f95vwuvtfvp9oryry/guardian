package net.minecraft.dialog;

import java.util.List;
import java.util.Optional;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.dialog.type.DialogListDialog;
import net.minecraft.dialog.type.ServerLinksDialog;
import net.minecraft.registry.Registerable;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.DialogTags;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Dialogs {
    public static final RegistryKey<Dialog> SERVER_LINKS = of("server_links");
    public static final RegistryKey<Dialog> CUSTOM_OPTIONS = of("custom_options");
    public static final int BUTTON_WIDTH = 310;

    private static RegistryKey<Dialog> of(String id) {
        return RegistryKey.of(RegistryKeys.DIALOG, Identifier.ofVanilla(id));
    }

    public static void bootstrap(Registerable<Dialog> registry) {
        RegistryEntryLookup<Dialog> registryEntryLookup = registry.getRegistryLookup(RegistryKeys.DIALOG);
        registry.register(
            SERVER_LINKS,
            new ServerLinksDialog(
                new DialogCommonData(Text.translatable("menu.server_links.title"), Optional.of(Text.translatable("menu.server_links")), true, List.of()),
                Optional.empty(),
                1,
                310
            )
        );
        registry.register(
            CUSTOM_OPTIONS,
            new DialogListDialog(
                new DialogCommonData(Text.translatable("menu.custom_options.title"), Optional.of(Text.translatable("menu.custom_options")), true, List.of()),
                registryEntryLookup.getOrThrow(DialogTags.PAUSE_SCREEN_ADDITIONS),
                Optional.empty(),
                1,
                310
            )
        );
    }
}

