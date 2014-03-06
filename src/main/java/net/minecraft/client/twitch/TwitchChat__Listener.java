package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.ErrorCode;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public interface TwitchChat__Listener {
    void chatInitializationCallback(ErrorCode errorCode);

    void chatShutdownCallback(ErrorCode errorCode);

    void prepareChatEmoticonDataCallback();

    void m_38405326();

    void chatStateChanged(TwitchChat__State twitchChat__State);

    void m_36439368(String string, ChatTokenizedMessage[] chatTokenizedMessages);

    void m_12574327(String string, ChatRawMessage[] chatRawMessages);

    void chatChannelUserChangeCallback(String string, ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

    void joinedChannel(String string);

    void leftChannel(String string);

    void chatCleared(String string, String string2);

    void m_08632131(String string);

    void m_08272028(String string);
}

