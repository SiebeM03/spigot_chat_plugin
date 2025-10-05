package me.siebe.chat.velocity;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import me.siebe.chat.api.ChatMessage;
import me.siebe.chat.api.ChatService;

import java.util.List;
import java.util.Optional;


public class VelocityChatService implements ChatService {
    private final ProxyServer server;
    private static final ChannelIdentifier CHANNEL = MinecraftChannelIdentifier.create("crosschat", "main");

    public VelocityChatService(ProxyServer server) {
        this.server = server;
    }

    @Override
    public void broadcastMessage(ChatMessage message) {
        for (RegisteredServer rs : server.getAllServers()) {
            rs.sendPluginMessage(CHANNEL, message.toBytes());
        }
    }

    @Override
    public void sendPrivateMessage(ChatMessage message) {
        List<String> recipients = message.getRecipientsNames();

        for (String recipientName : recipients) {
            Optional<Player> playerOptional = server.getPlayer(recipientName);
            playerOptional.ifPresentOrElse(
                    (player) ->
                            player.getCurrentServer().ifPresent(connection ->
                                    connection.sendPluginMessage(CHANNEL, message.toBytes())
                            ),
                    () -> System.out.println("[CrossChat] Could not find player '" + recipientName + "' to deliver private message.")
            );
        }
    }

    @Override
    public void receiveMessage(ChatMessage message) {
        // Velocity doesn’t display messages — only routes them.
    }
}
