<p align="center">
  <img src="docs/images/banner.svg" alt="Theatrical Boost" width="820">
</p>

<p align="center"><a href="https://github.com/TonyD365/theatrical-boost/releases/latest"><b>⬇️ 下载</b></a> · <a href="README.md">English</a> · <a href="CHANGELOG.md">更新日志</a></p>

**Theatrical Boost** 让 [Theatrical: Extra Lights](https://modrinth.com/mod/theatrical-extra-lights) 的体积光束便宜很多：烟雾和阴影都保留，帧率也保住。

![同样七束光，左边原版，右边装了 Theatrical Boost](docs/images/compare.png)

## 功能

- **小画布**：光束画在一半或四分之一大小的画布上，再叠回画面。方块、灯具和文字仍是全分辨率。
- **边缘清晰**：放大时看距离，光束前的栅栏不会糊。
- **优化着色器**：阴影和烟雾少算几次，看不见的部分不算。
- **自动画质**：低于目标帧率就降，有余量再升。
- **纯客户端**：服务器不用装。没装 Extra Lights 时什么都不做。

## 快多少

7 盏 `moving_beam`，2560×1440，Apple M5，RAYMARCH、HIGH、开阴影，每帧等待 GPU：

| | 光束（Sodium + Iris） | fps | 光束（无 Sodium） | fps |
| --- | --- | --- | --- | --- |
| 只有 Extra Lights | 18.9 ms | 48 | 42.0 ms | 22 |
| 优化着色器，全尺寸 | 16.7 ms | 52 | 37.4 ms | 24 |
| **半分辨率** | **6.2 ms** | **118** | **12.0 ms** | **65** |
| 四分之一 | 2.3 ms | 217 | 3.4 ms | 171 |

这是一台电脑、一个场景的数字。只有光束是瓶颈时才有帮助。

## 安装

1. Minecraft **1.20.1**，[Fabric](https://fabricmc.net/use/) 和 [Fabric API](https://modrinth.com/mod/fabric-api)。
2. [Theatrical](https://modrinth.com/mod/theatrical) 和 [Extra Lights](https://modrinth.com/mod/theatrical-extra-lights)（针对 1.4.13）。
3. 把 [最新版](https://github.com/TonyD365/theatrical-boost/releases/latest) 的 `theatricalboost-<版本>+mc1.20.1.jar` 放进 `mods`。

## 命令

| 命令 | 作用 |
| --- | --- |
| `/theatricalboost quality auto` | 自动（默认） |
| `/theatricalboost quality half` / `quarter` / `full` | 固定大小 |
| `/theatricalboost quality off` | 光束恢复全尺寸 |
| `/theatricalboost target 60` | 自动画质的目标帧率 |
| `/theatricalboost stats` | 光束数、画布、档位和 fps |

优化着色器由 `config/theatricalboost.json` 的 `shader` 控制，改完按 F3+T。

## 限制

- 只优化 RAYMARCH 光束，地面光斑、激光、烟火不变。
- 开光影包时 Extra Lights 用另一种光束，本模组不起作用（没有用光影包测过）。
- 帧率受别的东西限制时，自动画质大约每 30 秒会试降一次再退回。

## 许可

[MIT](LICENSE)。Theatrical: Extra Lights 的作者是 dumann089、Rushmead 和 J8-Diablo（MIT），Theatrical 的作者是 Rushmead。本模组是独立附加模组，与他们没有关联。
