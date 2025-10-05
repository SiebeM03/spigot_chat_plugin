package me.siebe.chat.api;

import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChatMessage {
    private final String senderName;
    private final String serverName;
    private final List<String> recipientsNames;
    private final String content;

    private static final String SEPARATOR = ";";
    private static final String RECEIVER_SEPARATOR = ",";

    public ChatMessage(String senderName, String serverName, String content) {
        this(senderName, serverName, new ArrayList<>(), content);
    }

    public ChatMessage(String senderName, String serverName, List<String> receiverNames, String content) {
        this.senderName = senderName;
        this.serverName = serverName;
        this.recipientsNames = receiverNames != null ? receiverNames : new ArrayList<>();
        this.content = content;
    }

    public String getSenderName() {
        return senderName;
    }

    public List<String> getRecipientsNames() {
        return recipientsNames;
    }

    public boolean isBroadcastMessage() {
        return recipientsNames == null || recipientsNames.isEmpty();
    }

    public String getServerName() {
        return serverName;
    }

    public String getContent() {
        return content;
    }

    /**
     * Converts this {@link ChatMessage} instance into a byte array representation.
     * <p>
     * The method concatenates the {@code senderName}, {@code serverName}, and {@code content}
     * fields using a predefined separator, then encodes the resulting string as UTF-8 bytes.
     * </p>
     *
     * @return a UTF-8 encoded byte array representing this chat message.
     */
    public byte[] toBytes() {
        String receivers = String.join(RECEIVER_SEPARATOR, recipientsNames);
        String payload = String.join(
                SEPARATOR,
                senderName,
                serverName,
                receivers,
                content
        );
        System.out.println(payload);
        return payload.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Reconstructs a {@link ChatMessage} instance from the given byte array.
     * <p>
     * The input data is expected to be a UTF-8 encoded string with fields separated by semicolons ({@code ;}).
     * If a non-null {@code serverName} parameter is provided, it will override the server name parsed from
     * the byte data.
     * </p>
     *
     * @param data       the byte array representing the serialized chat message.
     * @param serverName an optional server name to override the one contained in the data;
     *                   if {@code null}, the server name from the data is used.
     * @return a {@link ChatMessage} instance reconstructed from the byte data.
     * @throws IllegalArgumentException if the byte data does not contain at least three parts.
     */
    public static ChatMessage fromBytes(byte[] data, @Nullable String overrideServerName) {
        String raw = new String(data, StandardCharsets.UTF_8);
        System.out.println(raw);
        String[] parts = raw.split(";");

        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid ChatMessage format. Expected 4 parts but got " + parts.length);
        }

        String senderName = parts[0];
        String serverName = overrideServerName != null ? overrideServerName : parts[1];
        String receiversRaw = parts[2];
        List<String> receivers = Arrays
                .stream(receiversRaw.split(RECEIVER_SEPARATOR))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        String content = parts[3];

        return new ChatMessage(senderName, serverName, receivers, content);
    }

    /**
     * Reconstructs a {@link ChatMessage} instance from the given byte array.
     *
     * @param data the byte array representing the serialized chat message.
     * @return a {@link ChatMessage} instance reconstructed from the byte data.
     * @throws IllegalArgumentException if the byte data does not contain at least three parts.
     */
    public static ChatMessage fromBytes(byte[] data) {
        return fromBytes(data, null);
    }
}