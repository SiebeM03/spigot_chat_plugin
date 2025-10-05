package me.siebe.chat.paper;

import io.papermc.paper.event.player.AsyncChatEvent;
import me.siebe.chat.api.ChatMessage;
import me.siebe.chat.api.ChatPlugin;
import me.siebe.chat.api.ChatService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public class PaperChatPlugin extends JavaPlugin implements Listener, ChatPlugin {
    private PaperChatService service;
    private static final String CHANNEL = "crosschat:main";

    @Override
    public void onEnable() {
        service = new PaperChatService(this);

        // Register plugin channels
        this.getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
        this.getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this::handleIncomingMessage);

        Bukkit.getPluginManager().registerEvents(this, this);
    }

    private void handleIncomingMessage(String channel, Player player, byte[] data) {
        if (!channel.equals(CHANNEL)) return;
        ChatMessage msg = ChatMessage.fromBytes(data);
        service.receiveMessage(msg);
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        event.setCancelled(true);

        Component message = event.message();
        String plainMessage = PlainTextComponentSerializer.plainText().serialize(message);

        ChatMessage msg = new ChatMessage(
                event.getPlayer().getName(),
                getServer().getName(),
                plainMessage
        );

        service.broadcastMessage(msg);
    }

    @Override
    public ChatService getService() {
        return service;
    }
}
