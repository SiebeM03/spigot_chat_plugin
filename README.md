# ChatPlugin

A Minecraft plugin system that enables cross-server messaging using Velocity proxy. The plugin supports both Paper/Spigot servers and Velocity proxy, allowing players to send messages to players on other servers within the network.

## Features

- **Cross-Server Messaging**: Send messages to players on different servers
- **Private Messaging**: Send direct messages to specific players
- **Broadcast Messaging**: Send messages to all players across the network
- **API Integration**: Easy integration with other plugins through the chat-api
- **Multi-Platform Support**: Works with both Paper/Spigot and Velocity

## Architecture

This project is structured as a multi-module Maven project:

- **`chat-api`**: Core API interfaces and data models
- **`chat-paper-impl`**: Paper/Spigot server implementation
- **`chat-velocity-impl`**: Velocity proxy implementation

## Installation

### For Paper/Spigot Servers

1. Download the `chat-paper.jar` from the `chat-paper-impl/target/` directory
2. Place the JAR file in your server's `plugins/` folder
3. Restart your server

### For Velocity Proxy

1. Download the `chat-velocity.jar` from the `chat-velocity-impl/target/` directory
2. Place the JAR file in your Velocity proxy's `plugins/` folder
3. Restart your Velocity proxy

## Building from Source

To build the project from source:

```bash
mvn clean package
```

This will generate JAR files in each module's `target/` directory.

## API Usage

The ChatPlugin provides an API that other plugins can use to send cross-server messages. Here's how to integrate it into your plugin:

### Maven Dependency

```xml
<dependency>
    <groupId>me.siebe</groupId>
    <artifactId>chat-api</artifactId>
    <version>1.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```


### Java Example

```java
// Get the ChatPlugin instance
ChatPlugin chatPlugin = (ChatPlugin) getServer().getPluginManager().getPlugin("ChatPlugin");

if (chatPlugin != null) {
    ChatService service = chatPlugin.getService();
    
    // Broadcast a message to all players
    ChatMessage broadcastMsg = new ChatMessage(
        "SendersName", 
        null, 
        "Hello everyone across all servers!"
    );
    service.broadcastMessage(broadcastMsg);
    
    // Send a private message to specific players
    ChatMessage privateMsg = new ChatMessage(
        "SendersName",
        null,
        Arrays.asList("Player1", "Player2"),
        "Private message for specific players"
    );
    service.sendPrivateMessage(privateMsg);
}
```

## API Reference

### ChatMessage Class

The `ChatMessage` class represents a message in the cross-server chat system.

#### Constructors

```java
// For broadcast messages
ChatMessage(String senderName, String serverName, String content)

// For targeted messages
ChatMessage(String senderName, String serverName, List<String> recipientsNames, String content)
```

#### Parameters

- `senderName`: Name of the sender (usually the player's name)
- `serverName`: Name of the server (Velocity will automatically override this value with the name of the server from which the message was sent, these names are defined in your velocity.toml file)
- `recipientsNames`: List of player names to receive the message (null or empty for broadcast)
- `content`: The message content

### ChatService Interface

The `ChatService` interface provides methods for sending and receiving messages.

#### Methods

- `broadcastMessage(ChatMessage message)`: Sends a message to all players across all servers
- `sendPrivateMessage(ChatMessage message)`: Sends a message to specific players, an empty recipientsName list will broadcast the message to all online players similar to `broadcastMessage(ChatMessage message)`
- `receiveMessage(ChatMessage message)`: Handles incoming messages (internal use)

## Message Format

Messages are serialized using a custom format with semicolon (`;`) separators:

```
senderName;serverName;recipients;content
```

Where recipients are comma-separated player names, or empty for broadcast messages.

## Requirements

- **Java 17+**
- **Minecraft 1.21+**
- **Paper/Spigot** (for server-side plugin)
- **Velocity** (for proxy-side plugin)
- **Maven** (for building from source)

## Dependencies

The project uses minimal external dependencies to ensure compatibility:

- **Paper API** (for Paper implementation)
- **Velocity API** (for Velocity implementation)

## Configuration

Currently, the plugin works out of the box without additional configuration. Future versions may include configurable options for message formatting and routing.

## Development

### Project Structure

```
chat_plugin/
├── chat-api/                 # Core API interfaces and models
│   ├── src/main/java/
│   │   └── me/siebe/chat/api/
│   │       ├── ChatPlugin.java
│   │       ├── ChatService.java
│   │       └── ChatMessage.java
│   └── pom.xml
├── chat-paper-impl/          # Paper/Spigot implementation
│   ├── src/main/java/
│   │   └── me/siebe/chat/paper/
│   │       ├── PaperChatPlugin.java
│   │       └── PaperChatService.java
│   ├── src/main/resources/
│   │   └── plugin.yml
│   └── pom.xml
├── chat-velocity-impl/       # Velocity implementation
│   ├── src/main/java/
│   │   └── me/siebe/chat/velocity/
│   │       ├── VelocityChatPlugin.java
│   │       └── VelocityChatService.java
│   ├── src/main/resources/
│   │   └── velocity-plugin.json
│   └── pom.xml
└── pom.xml                   # Parent POM
```
