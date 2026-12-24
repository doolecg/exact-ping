<h1 align="center"><a href="https://www.curseforge.com/minecraft/mc-mods/exact-ping"><img src="media/banner.png" alt="Exact Ping"></a></h1>

<p align="center">Replaces the ping bars in the Tab list with the exact number, and graphs your own connection underneath.</p>

<p align="center">
<a href="https://www.curseforge.com/minecraft/mc-mods/exact-ping"><img src="https://img.shields.io/curseforge/dt/1849903?style=flat-square&label=downloads&labelColor=0f1113&color=2EA043" alt="Downloads on CurseForge"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/exact-ping/files"><img src="https://img.shields.io/badge/Minecraft-26.4.1-2EA043?style=flat-square&labelColor=0f1113" alt="Minecraft 26.4.1"></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/licence-MIT-2EA043?style=flat-square&labelColor=0f1113" alt="MIT licence"></a>
</p>

![Vanilla, Exact Ping, and Exact Ping with the graph](media/comparison.png)

## What you get

- The ping of every player in milliseconds, up to 99999.
- Colours from green (50 and under) through yellow (150) to red (300 and over). Unknown ping shows a grey `?`.
- Rows that widen, so long numbers fit.
- A graph of your own ping: current, average, highest, and bars for the last 60 samples, one a second.
- It works on any server.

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

## How it works

The numbers in the list are the ones the server sends for the vanilla bars. Many large servers put fake or fixed values there, and then everyone shows the same ping.

The graph measures your own connection. While it is on, the mod sends one small ping request a second, the same one the vanilla F3 network chart uses, and times the answer. It does this whether or not the list is open, so the graph is already filled when you press Tab. Set `graph` to `false` and nothing is sent. The graph starts empty on each new connection.

As in vanilla, the list does not open when you are alone in a singleplayer world.

## Download

Get it from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/exact-ping/files). It is client-side only: put it in your own `mods` folder. No other mods are needed.

| Minecraft | Fabric | NeoForge | Forge |
| --- | :---: | :---: | :---: |
| 26.4.1 | Yes | Yes | |
| 26.4 | Yes | Yes | |
| 26.3 | Yes | Yes | Yes |
| 26.2 | Yes | Yes | Yes |
| 26.1.2 | Yes | Yes | Yes |
| 1.21.1 | Yes | Yes | Yes |

This repository holds the source of the 26.4.1 jars, version 1.0.0.

## Building

Needs JDK 25. The Minecraft and NeoForge versions are set in `gradle.properties`, the Fabric Loader version in `ports/26.4.1-fabric/gradle.properties`.

    ./gradlew build
    ./gradlew -p ports/26.4.1-fabric build

The NeoForge jar is written to `build/libs`, the Fabric jar to `ports/26.4.1-fabric/build/libs`. Both are built from the same code in `src`.

## Licence

[MIT](LICENSE). Use it in any modpack.
