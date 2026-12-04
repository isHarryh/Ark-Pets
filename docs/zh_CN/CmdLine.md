ArkPets附加说明文档
# 命令行启动

ArkPets 的命令行启动方法。

### 前提
必须将命令行工作目录设置为程序文件所在的目录，否则可能发生各种奇怪的错误。

### 用法
`ArkPets.exe`：
```
ArkPets [--direct-start [--config <path>] [--glfw-lib <path>] [--load-lib <path>]]
        [--quiet|--warn|--info|--debug]
```

| 选项                           | 描述                                                                                    |
|:-----------------------------|:--------------------------------------------------------------------------------------|
| `--direct-start`             | 直接启动桌宠而不打开启动器。(v1.5.1+)                                                               |
| `--quiet`                    | 以`ERROR`日志等级运行，只记录错误信息。(v2.0.0+)                                                      |
| `--warn`                     | 以`WARN`日志等级运行，记录日志和警告信息。(v2.0.0+)                                                     |
| `--info`                     | 以`INFO`日志等级运行，此为默认日志等级。(v2.0.0+)                                                      |
| `--debug`                    | 以`DEBUG`日志等级运行，记录完整的调试信息，同时启用[调试功能](Debug.md)。(v2.0.0+)                               |
| `--ui-style <win\|mac\|...>` | *调试时使用* 切换启动器的 UI 样式。（v4.0.0+）                                                        |
| * `--config <path>`          | 加载指定的配置文件以启动桌宠。(v3.11.0+)                                                             |
| * `--load-lib <path>`        | *调试时使用* 加载外部库文件（例如 [RenderDoc](https://renderdoc.org)），其中 `<path>` 是文件的绝对路径。(v3.5.0+) |
| * `--glfw-lib <path>`        | *调试时使用* 手动指定使用的 GLFW 库文件，其中 `<path>` 是文件的绝对路径。(v4.0.0+)                               |

上表中，标有 * 的选项需要与`--direct-start` 同时使用。

### 用例
```shell
cd /d D:\MyArkPets
ArkPets --direct-start --debug
```

如果您使用的程序文件是 `.jar` 版本 ，命令行应该以形如 `java -jar ArkPets.jar` 或者 `ArkPets.jar` 开头。注意写完整文件名。

### JVM 选项
以下选项不是 ArkPets 的应用参数，需要通过 JVM 选项传入。对于安装包版本，可以在 `app/ArkPets.cfg` 中新增一行 `java-options=...` 来设置。

| 选项                             | 描述                                                  |
|:-------------------------------|:----------------------------------------------------|
| `-Darkpets.useSystemFont=true` | 启动器改用系统字体渲染，而不是内置的思源黑体。适用于系统字体冲突导致的文字乱码。(v3.14.0+)  |
| `-Darkpets.usesystemfont=true` | 上述字段的曾用名，新版本仍然生效，但预计在 v4.x 移除。(v3.10.0+)            |
| `-Darkpets.trustAllSsl=true`   | 关闭 HTTPS 证书校验。仅用于自签名代理等排障场景，会显著增加中间人攻击风险。(v3.14.0+) |
