<p align="center">
  <img src="docs/images/banner.svg" alt="Theatrical Boost: faster stage light beams for Minecraft" width="820">
</p>

<p align="center">
  <a href="https://github.com/TonyD365/theatrical-boost/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/TonyD365/theatrical-boost?color=e8892b"></a>
  <a href="https://github.com/TonyD365/theatrical-boost/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/TonyD365/theatrical-boost/actions/workflows/ci.yml/badge.svg"></a>
  <img alt="Minecraft 1.20.1" src="https://img.shields.io/badge/Minecraft-1.20.1-62B47A">
  <img alt="Fabric" src="https://img.shields.io/badge/loader-Fabric-DBD0B4">
  <img alt="Client only" src="https://img.shields.io/badge/side-client-22d3ee">
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/github/license/TonyD365/theatrical-boost?color=22d3ee"></a>
</p>

<p align="center">
  <a href="https://github.com/TonyD365/theatrical-boost/releases/latest"><b>⬇️ Download</b></a> ·
  <a href="#install">Install</a> ·
  <a href="#commands">Commands</a> ·
  <a href="#how-it-works">How it works</a> ·
  <a href="CHANGELOG.md">What's new</a> ·
  <a href="README.zh-CN.md">中文</a>
</p>

**Theatrical Boost** makes the volumetric light beams of
[Theatrical: Extra Lights](https://modrinth.com/mod/theatrical-extra-lights) much cheaper to draw.
A rig of moving lights keeps its haze and its shadows, and your frame rate.

![The same seven beams without and with Theatrical Boost](docs/images/compare.png)

## Features

- **Smaller beams:** beams are drawn into a half or quarter size picture and put back over the scene. Blocks, fixtures and text stay at full resolution.
- **Sharp edges:** the enlargement looks at distance, so a fence in front of a beam stays crisp.
- **Cheaper shader:** shadows and haze are looked up less often, and samples too faint to see are skipped.
- **Automatic quality:** steps down under your target frame rate, and back up when there is room.
- **Client only:** works on any server. Without Extra Lights it does nothing.

## How much faster

Seven `moving_beam` fixtures, 2560×1440, Apple M5, RAYMARCH at HIGH with beam shadows, waiting for the GPU every frame:

| | Beams, Sodium + Iris | fps | Beams, no Sodium | fps |
| --- | --- | --- | --- | --- |
| Extra Lights alone | 18.9 ms | 48 | 42.0 ms | 22 |
| Cheaper shader, full size | 16.7 ms | 52 | 37.4 ms | 24 |
| **Half** | **6.2 ms** | **118** | **12.0 ms** | **65** |
| Quarter | 2.3 ms | 217 | 3.4 ms | 171 |

One scene on one computer: yours will differ. It helps when the beams are what is slow.

## Install

1. Minecraft **1.20.1** with [Fabric](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. [Theatrical](https://modrinth.com/mod/theatrical) and [Extra Lights](https://modrinth.com/mod/theatrical-extra-lights) (made for 1.4.13).
3. Put `theatricalboost-<version>+mc1.20.1.jar` from the [latest release](https://github.com/TonyD365/theatrical-boost/releases/latest) into `mods`. The server doesn't need it.

## Commands

| Command | Does |
| --- | --- |
| `/theatricalboost quality auto` | Automatic (the default) |
| `/theatricalboost quality half` / `quarter` / `full` | A fixed size |
| `/theatricalboost quality off` | Beams at full size, as without the mod |
| `/theatricalboost target 60` | The frame rate automatic aims for |
| `/theatricalboost stats` | Beams, picture size, level and fps |

The cheaper shader is switched with `shader` in `config/theatricalboost.json`; press F3+T afterwards.

## How it works

Extra Lights computes a beam for every pixel it covers: up to 24 steps through the haze, and at each
step up to 32 more towards the lamp to see whether a block is in the way. Theatrical Boost sends
those draws to a smaller half-float picture, then adds it over the scene with a filter that only
mixes pixels at about the same distance. The shader is edited as it is loaded; if it isn't the one
the edits were made for, it is left exactly as it is.

## Limits

- Only the RAYMARCH beams. Floor spots, lasers and fireworks are unchanged.
- With a shader pack on, Extra Lights draws another kind of beam and this mod has nothing to do (not tested with any pack).
- If something other than the beams limits your frame rate, automatic tries a lower size about every 30 seconds and goes back.

## Build

`./gradlew build` (JDK 25 for Gradle). `./gradlew :1.20.1:runClient -Pselftest=true` times every quality and takes pictures; add `-Psodium=true` for Sodium and Iris.

## License and credits

[MIT](LICENSE). Theatrical: Extra Lights is by dumann089, Rushmead and J8-Diablo (MIT); Theatrical is by Rushmead. This is an independent addon, not made by or affiliated with them.
