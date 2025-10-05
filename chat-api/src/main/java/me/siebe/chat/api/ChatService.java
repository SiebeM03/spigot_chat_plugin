package me.siebe.chat.api;

public interface ChatService {
    /**
     * Sends a chat message into the cross-server system.
     * On Paper, this means sending it up to the proxy.
     * On Velocity, this means forwarding it to all servers.
     */
    void broadcastMessage(ChatMessage message);

    void sendPrivateMessage(ChatMessage message);

    /**
     * Handles an incoming chat message from the cross-server system.
     * On Paper, this means broadcasting to players.
     * On Velocity, this usually just means re-routing.
     */
    void receiveMessage(ChatMessage message);
}
