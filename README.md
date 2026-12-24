# Exact Ping

Replaces the ping bars in the Tab player list with the exact number, such as `42ms`, and draws a live graph of your own ping underneath.

- Exact ping in milliseconds for every player in the Tab list. Anything above 99999 shows as 99999.
- Coloured green (50 and under) through yellow (150) to red (300 and over).
- Rows widen so long numbers fit. Unknown ping shows a grey `?`.
- A graph of your own ping: current, average, highest, and bars for the last 60 samples, one a second. It sits below the list, and below the server's footer text if there is one.
- Works on any server. Client-side only: no other mods needed, nothing needed on the server.

This source builds the NeoForge and Fabric jars for Minecraft 26.4.1.

![Vanilla, Exact Ping, and Exact Ping with the graph](media/comparison.png)

## How it works

The numbers in the list are the ones the server sends for the vanilla bars. Many large servers put fake or fixed values there, and then everyone shows the same ping.

The graph measures your own connection. While it is on, the mod sends one small ping request a second, the same one the vanilla F3 network chart uses, and times the answer. It does this whether or not the list is open, so the graph is already filled when you press Tab. Set `graph` to `false` and nothing is sent. The graph starts empty on each new connection.

As in vanilla, the list does not open when you are alone in a singleplayer world.

## Config

Edit `config/exactping.json`, then restart the game. There is no in-game settings screen. A `format` or `plainColor` the mod cannot use is ignored and the default is used instead. If the file itself cannot be read, every option uses its default.

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. `false` restores the vanilla bars and turns off the graph. |
| `format` | `"%dms"` | Text of the number. `%d` is the ping. The result can be up to 24 characters long. |
| `colored` | `true` | Green-to-red colouring. Also applies to the graph. |
| `plainColor` | `"FFFFFF"` | Colour (RRGGBB) used when `colored` is off. |
| `shadow` | `true` | Drop shadow behind the numbers in the list. |
| `graph` | `true` | Graph under the list. |

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`, the Fabric Loader version in `ports/26.4.1-fabric/gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

The NeoForge jar is written to `build/libs`, the Fabric jar to `ports/26.4.1-fabric/build/libs`. Both are built from the same code in `src`.
