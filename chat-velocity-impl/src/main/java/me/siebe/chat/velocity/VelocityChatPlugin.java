package me.siebe.chat.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import jakarta.inject.Inject;
import me.siebe.chat.api.ChatMessage;
import me.siebe.chat.api.ChatPlugin;
import me.siebe.chat.api.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Plugin(id = "chat_plugin", name = "ChatPlugin", version = "1.0")
public class VelocityChatPlugin implements ChatPlugin {
    private static final Logger log = LoggerFactory.getLogger(VelocityChatPlugin.class);
    private final ProxyServer server;
    private final VelocityChatService service;

    protected static final ChannelIdentifier CHANNEL = MinecraftChannelIdentifier.create("crosschat", "main");

    @Inject
    public VelocityChatPlugin(ProxyServer server) {
        this.server = server;
        this.service = new VelocityChatService(server);
    }

    @Subscribe
    public void onInit(ProxyInitializeEvent event) {
        server.getChannelRegistrar().register(CHANNEL);
    }

    @Subscribe
    public void onPluginMessage(PluginMessageEvent event) {
        if (!event.getIdentifier().equals(CHANNEL)) return;
        if (event.getSource() instanceof ServerConnection serverConnection) {
            ChatMessage msg = ChatMessage.fromBytes(
                    event.getData(),
                    serverConnection.getServerInfo().getName()
            );
            if (msg.isBroadcastMessage()) {
                service.broadcastMessage(msg);
            } else {
                service.sendPrivateMessage(msg);
            }
        } else {
            // Handle situation where event.getSource() is of type Player
        }

        event.setResult(PluginMessageEvent.ForwardResult.handled());
    }

    @Override
    public ChatService getService() {
        return service;
    }
}
