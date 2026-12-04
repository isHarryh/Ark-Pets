ArkPets Supplementary Documentation
# Command Line Interface

Launching ArkPets via the command line interface (CLI).

### Prerequisites
The active shell directory **must be set to the folder containing the executable**, otherwise runtime exceptions may occur.

### Usage Syntax
`ArkPets.exe`：
```
ArkPets [--direct-start [--config <path>] [--load-lib <path>]]
        [--quiet|--warn|--info|--debug]
```

| Option                | Description                                                                                                                                    |
|:----------------------|:-----------------------------------------------------------------------------------------------------------------------------------------------|
| `--direct-start`      | Launch the desktop pet immediately without launching the graphical UI. (v1.5.1+)                                                               |
| `--quiet`             | Set log level to `ERROR`, outputting error events only. (v2.0.0+)                                                                              |
| `--warn`              | Set log level to `WARN`, outputting warnings and errors. (v2.0.0+)                                                                             |
| `--info`              | Set log level to `INFO` (Default). (v2.0.0+)                                                                                                   |
| `--debug`             | Set log level to `DEBUG`, enabling detailed diagnostic logging and [Debug Features](Debug.md). (v2.0.0+)                                    |
| * `--config <path>`   | Load a specific configuration file on startup. (v3.11.0+)                                                                                      |
| * `--load-lib <path>` | *Debugging utility:* Load external libraries (such as [RenderDoc](https://renderdoc.org)), where `<path>` is the absolute file path. (v3.5.0+) |

*Options marked with an asterisk (`*`) require `--direct-start` to be set.*

### Example Usage
```shell
cd /d D:\MyArkPets
ArkPets --direct-start --debug
```

If using the `.jar` distribution, prefix command executions with `java -jar ArkPets.jar` or target `ArkPets.jar` directly. Ensure full filenames and paths are explicitly declared.

### JVM Options
The following options are not application arguments. They must be passed as JVM options. For installer builds, add a new `java-options=...` line in `app/ArkPets.cfg`.

| Option                         | Description                                                                                                                                                                   |
|:-------------------------------|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `-Darkpets.useSystemFont=true` | Make the launcher use system fonts instead of the bundled Source Han Sans. Useful when locally installed fonts cause garbled text. (v3.14.0+)                                 |
| `-Darkpets.usesystemfont=true` | Legacy name, still supported now. Will be dropped at v4.x. (v3.10.0+)                                                                                                         |
| `-Darkpets.trustAllSsl=true`   | Disable HTTPS certificate verification. Use only for troubleshooting with self-signed proxies. This significantly increases the risk of man-in-the-middle attacks. (v3.14.0+) |
