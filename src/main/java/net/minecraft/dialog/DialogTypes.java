package net.minecraft.dialog;

import com.mojang.serialization.MapCodec;
import net.minecraft.dialog.type.ConfirmationDialog;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.dialog.type.DialogListDialog;
import net.minecraft.dialog.type.MultiActionDialog;
import net.minecraft.dialog.type.MultiActionInputFormDialog;
import net.minecraft.dialog.type.NoticeDialog;
import net.minecraft.dialog.type.ServerLinksDialog;
import net.minecraft.dialog.type.SimpleInputFormDialog;
import net.minecraft.registry.Registry;

public class DialogTypes {
    public static MapCodec<? extends Dialog> registerAndGetDefault(Registry<MapCodec<? extends Dialog>> registry) {
        Registry.register(registry, "notice", NoticeDialog.CODEC);
        Registry.register(registry, "server_links", ServerLinksDialog.CODEC);
        Registry.register(registry, "dialog_list", DialogListDialog.CODEC);
        Registry.register(registry, "multi_action", MultiActionDialog.CODEC);
        Registry.register(registry, "multi_action_input_form", MultiActionInputFormDialog.CODEC);
        Registry.register(registry, "simple_input_form", SimpleInputFormDialog.CODEC);
        return Registry.register(registry, "confirmation", ConfirmationDialog.CODEC);
    }
}

