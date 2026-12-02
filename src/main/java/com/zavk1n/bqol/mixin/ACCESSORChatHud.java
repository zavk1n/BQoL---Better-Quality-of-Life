package com.zavk1n.bqol.mixin;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ChatHud.class)
public interface ACCESSORChatHud {
    @Accessor("visibleMessages")
    List<ChatHudLine.Visible> bqol$getVisibleMessages();

    @Accessor("messages")
    List<ChatHudLine> bqol$getMessages();

    @Accessor("scrolledLines")
    int bqol$getScrolledLines();
}
