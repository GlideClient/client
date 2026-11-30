package me.eldodebug.soar.injection.interfaces;

import net.minecraft.client.network.NetworkPlayerInfo;

public interface IMixinChatLine {
    NetworkPlayerInfo getPlayerInfo();
}
