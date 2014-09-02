package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public interface class_1926 {
    void method_10467(ErrorCode errorCode);

    void method_10469(ErrorCode errorCode);

    void method_10465();

    void method_10468();

    void method_10458(class_1925 enum_);

    void method_10462(String string, ChatTokenizedMessage[] chatTokenizedMessages);

    void method_10461(String string, ChatRawMessage[] chatRawMessages);

    void method_7220(String string, ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

    void method_10459(String string);

    void method_10463(String string);

    void method_10460(String string, String string2);

    void method_10464(String string);

    void method_10466(String string);
}

