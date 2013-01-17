package com.fasterxml.jackson.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TreeNode {
    JsonToken asToken();

    JsonParser$NumberType numberType();

    JsonParser traverse();
}

