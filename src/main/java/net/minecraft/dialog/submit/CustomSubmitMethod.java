package net.minecraft.dialog.submit;

import com.mojang.serialization.MapCodec;
import java.util.Map;
import net.minecraft.util.Identifier;

public interface CustomSubmitMethod extends SubmitMethod {
    @Override
    MapCodec<? extends CustomSubmitMethod> getCodec();

    Identifier id();

    String getSentValue(Map<String, String> data);
}

