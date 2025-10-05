package me.siebe.chat.paper;

import me.siebe.chat.api.ChatMessage;
import me.siebe.chat.api.ChatService;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class PaperChatService implements ChatService {
    private final Plugin plugin;
    private static final String CHANNEL = "crosschat:main";

    public PaperChatService(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void broadcastMessage(ChatMessage message) {
        // plugin messaging requires a player
        if (!Bukkit.getOnlinePlayers().isEmpty()) {
            Player player = Bukkit.getOnlinePlayers().iterator().next();
            player.sendPluginMessage(plugin, CHANNEL, message.toBytes());
        }
    }

    @Override
    public void sendPrivateMessage(ChatMessage message) {
        if (!Bukkit.getOnlinePlayers().isEmpty()) {
            Player player = Bukkit.getOnlinePlayers().iterator().next();
            player.sendPluginMessage(plugin, CHANNEL, message.toBytes());
        }
    }

    @Override
    public void receiveMessage(ChatMessage message) {
        if (message.isBroadcastMessage()) {
            Bukkit.broadcastMessage("§7[" + message.getServerName() + "] §f<" + message.getSenderName() + "> " + message.getContent());
        } else {
            for (String receiver : message.getRecipientsNames()) {
                Player p = Bukkit.getPlayerExact(receiver);
                if (p != null && p.isOnline()) {
                    p.sendMessage(Component.text("[PM from " + message.getSenderName() + "] " + message.getContent()));
                }
            }
        }
    }
}
