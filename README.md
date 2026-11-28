# Rogue Node Checkers

A networked game of checkers for CS 3700 (Networking & Distributed Computing), Fall 2026, MSU Denver.

Two players run a Java Swing client on their own machines and connect over TCP to a self-built game server. The server is the **authority**: it holds the official board, decides whose turn it is, validates every move, and sends the updated board to both players. Clients only display the board and send move requests.

**Team: The Nodes**

| Member | GitHub |
| --- | --- |
| Angelo Adducci | `CrunchAstro` |
| Juan De La Garza | `jdelagar` |
| Rylin Quintana | `QQuintana` |
| Audrey Western | `audreyw9785` |

## Requirements

- **JDK 22**
- **Maven 3.9+** (Eclipse ships with Maven support; in VS Code, use the Extension Pack for Java)
- Git

Maven downloads the only library dependency (Gson, for JSON messages) automatically.

## Build

From the repository root:

```
mvn compile
```

Run the tests:

```
mvn test
```

## Run

The server listens on port **1234**. Start the server first, then one client per player.

1. Start the server:

   ```
   mvn compile exec:java@server
   ```

2. Start a client (once per player, each in its own terminal or on its own computer):

   ```
   mvn exec:java@client
   ```

   The client asks for a **username**, then the **server address**:
   - Server on the same computer: press Enter to keep `localhost`.
   - Server on another computer: type that computer's IP address.

The server pairs every two clients that connect into their own game session, in the order they connect. A third and fourth client start a separate game. Before reconnecting for a new game, close your old client windows, or the server may pair you with one of them.

**From Eclipse:** File > Import > Maven > Existing Maven Projects, select this folder, then right-click `Server.java` > Run As > Java Application, and do the same for `Client.java` (once per player).

**From VS Code:** open `Server.java` and click **Run** above `main`, then do the same for `Client.java` (once per player).

### Server console commands

Type these into the terminal where the server is running:

| Command | Does |
| --- | --- |
| `status` | Shows how many clients are connected and how many are waiting for a game |
| `stop` | Shuts the server down cleanly, closing every connection |

### Playing across computers

1. Start the server on the host computer and find its IP address: `ipconfig` (Windows), `hostname -I` (Linux), or `ipconfig getifaddr en0` (Mac).
2. On each player's computer, start a client and type the host's IP at the server address prompt.
3. Every computer has to be able to reach the host on port 1234:
   - **Same network:** use the host's local IP. Some networks (campus Wi-Fi especially) block devices from connecting to each other. If it won't connect, put everyone on one phone hotspot.
   - **Different networks (over the internet):** host the server somewhere reachable from the internet, with port 1234 open or forwarded to it. The team tested this with a self-hosted server: players on campus and at home played the same game.

## How it works

```
Player 1 Client <--(TCP)--> Game Server <--(TCP)--> Player 2 Client
```

1. Two players connect to the server.
2. The server creates a game session and assigns each client a player (red or black).
3. The server sends the starting board to both clients.
4. The active player clicks a move; the client sends the move request to the server.
5. The server validates it. An illegal move is rejected and the player is asked for another.
6. A legal move updates the server's board, the new board goes to both clients, and the turn switches.
7. This repeats until the server detects that the game is over.

TCP is used instead of UDP because a turn-based game needs every move delivered, in order; speed matters much less than an accurate game state.

More detail:

- [docs/architecture.md](docs/architecture.md): the classes, the threads, and the distributed-systems concepts the project demonstrates
- [docs/protocol.md](docs/protocol.md): the JSON messages exchanged between client and server

## Project structure

| Path | What |
| --- | --- |
| `src/main/java/checkers/Server.java` | Accepts connections on port 1234, pairs players, starts a `GameSession` per pair, and takes `status`/`stop` console commands |
| `src/main/java/checkers/ClientHandler.java` | One per connected client, on its own thread: reads and writes that client's messages |
| `src/main/java/checkers/GameSession.java` | One game: the authoritative board, turns, move validation, captures, kings, win detection |
| `src/main/java/checkers/GameMessage.java` | The message format, serialized to JSON with Gson |
| `src/main/java/checkers/GameMessageTest.java` | Checks that every message type survives the JSON round trip (run its `main`) |
| `src/main/java/checkers/Client.java` | Asks for a username and server address, connects, listens for messages, sends move requests |
| `src/main/java/checkers/GameBoard.java` | The client's Swing window and 8x8 board |
| `src/main/java/checkers/BoardSquare.java` | One square: draws the checker and king crown, and turns clicks into move requests |
| `src/main/java/org/` | The original single-machine game and early skeletons, kept as a reference; being removed (#20) |
| `docs/` | Architecture and protocol documentation |
| `pom.xml` | Maven build: Java 22, Gson, JUnit 5, and the `server`/`client` run targets |

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for branches, commit messages, and pull requests.

## Submitting

The final project is submitted as a Git bundle of the whole repository, with its history:

```
git bundle create team_the_nodes.bundle --all
git bundle verify team_the_nodes.bundle
```
