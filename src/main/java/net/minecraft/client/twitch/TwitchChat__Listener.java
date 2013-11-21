package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.chat.ChatMessage;
import tv.twitch.chat.ChatUserInfo;

@Environment(EnvType.CLIENT)
public interface TwitchChat__Listener {
    void m_4514519(ChatMessage[] chatMessages);

    void m_3369385(ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3);

    void m_3048532();

    void m_6864119();

    void m_6242895();
}

