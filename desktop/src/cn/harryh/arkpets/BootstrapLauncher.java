/** Copyright (c) 2022-2026, Harry Huang
 * At GPL-3.0 License
 */
package cn.harryh.arkpets;

import cn.harryh.arkpets.controllers.Titlebar;
import cn.harryh.arkpets.network.Connections;
import cn.harryh.arkpets.platform.WindowSystem;
import cn.harryh.arkpets.telemetry.CorePerformanceSampler;
import cn.harryh.arkpets.telemetry.HeartbeatSession;
import cn.harryh.arkpets.telemetry.wal.WalConfigCodec;
import cn.harryh.arkpets.telemetry.wal.WalCoreHeartbeatCodec;
import cn.harryh.arkpets.telemetry.wal.WalWriter;
import cn.harryh.arkpets.utils.ArgPending;
import cn.harryh.arkpets.utils.Logger;
import cn.harryh.arkpets.utils.SentryHelper;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import javafx.application.Application;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryUtil;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.Objects;

import static cn.harryh.arkpets.Const.*;


public class BootstrapLauncher {
    private static boolean useCustomGLFW;
    private static boolean isDirectStart = false;
    public static File customConfig;

    public static void main(String[] args) {
        // Disable assistive technologies
        System.setProperty("javax.accessibility.assistive_technologies", "");
        ArgPending.argCache = args;
        // Config
        new ArgPending("--config", args) {
            protected void process(String command, String addition) {
                customConfig = new File(addition);
            }
        };
        ArkConfig appConfig = Objects.requireNonNull(customConfig == null ? ArkConfig.getConfig() : ArkConfig.getConfig(customConfig));
        // Logger
        new ArgPending("--direct-start", args) {
            protected void process(String command, String addition) {
                isDirectStart = true;
            }
        };
        if (isDirectStart) {
            Logger.initialize(LogConfig.logCorePath, LogConfig.logCoreMaxKeep);
        } else {
            Logger.initialize(LogConfig.logDesktopPath, LogConfig.logDesktopMaxKeep);
        }
        try {
            Logger.setLevel(appConfig.logging_level);
        } catch (Exception ignored) {
        }
        new ArgPending(LogConfig.errorArg, args) {
            protected void process(String command, String addition) {
                Logger.setLevel(Logger.ERROR);
            }
        };
        new ArgPending(LogConfig.warnArg, args) {
            protected void process(String command, String addition) {
                Logger.setLevel(Logger.WARN);
            }
        };
        new ArgPending(LogConfig.infoArg, args) {
            protected void process(String command, String addition) {
                Logger.setLevel(Logger.INFO);
            }
        };
        new ArgPending(LogConfig.debugArg, args) {
            protected void process(String command, String addition) {
                Logger.setLevel(Logger.DEBUG);
                Logger.info("System", "Enable the debug feature");
                isDebugEnabled = true;
            }
        };
        Logger.info("System", "ArkPets version is " + appVersion);
        Logger.debug("System", "Default charset is " + Charset.defaultCharset());
        // Init temp folder
        File temp = new File(PathConfig.tempDirPath);
        if (!(temp.exists() || temp.mkdir())) {
            Logger.error("System", "Failed to create the temporary directory.");
        }
        // If requested to start the core app directly
        if (isDirectStart) {
            startCore(appConfig);
        } else {
            startDesktop();
        }
        System.exit(0);
    }

    /** The entrance of the whole program, also the bootstrap for ArkHomeFX.
     * @see ArkHomeFX
     */
    private static void startDesktop() {
        Logger.info("System", "Entering the app of DesktopLauncher");
        // 144 FPS
        System.getProperties().putIfAbsent("javafx.animation.pulse", "144");
        // Change ui style
        new ArgPending("--ui-style", ArgPending.argCache) {
            @Override
            protected void process(String command, String addition) {
                Titlebar.forceUiStyle = addition.toLowerCase();
            }
        };
        // Disable libdecor to avoid glfw and javafx problem on linux.
        if(isLinux) GLFW.glfwInitHint(GLFW.GLFW_WAYLAND_LIBDECOR, GLFW.GLFW_WAYLAND_DISABLE_LIBDECOR);
        // Allow disabling TLS certificate verification only through an explicit JVM option.
        if (Boolean.getBoolean("arkpets.trustAllSsl")) {
            Connections.enableTrustAllUnsafe();
            Logger.warn("Network", "TLS certificate verification is disabled by JVM option \"arkpets.trustAllSsl\".");
        }
        // Start telemetry
        SentryHelper.init();
        SentryHelper.beginDesktopSession();
        // Bootstrap AWT on macOS before JavaFX, mirroring the macOS branch of startCore().
        // Otherwise, the AppKit run loop would never be pumped by the main thread that has
        // already been parked inside the JavaFX bootstrap, and the later lazy AWT
        // initialization (e.g., HostTray) would deadlock the whole startup.
        if (isMac) {
            Logger.info("System", "Running on macOS, bootstrapping AWT before JavaFX.");
            System.setProperty("apple.awt.application.name", desktopTitle);
            try {
                SwingUtilities.invokeAndWait(Toolkit::getDefaultToolkit);
            } catch (Exception e) {
                Logger.error("System", "Failed to bootstrap AWT, details see below.", e);
            }
        }
        // Java FX bootstrap
        Application.launch(ArkHomeFX.class, ArgPending.argCache);
        Logger.info("System", "Exited from DesktopLauncher successfully");
        System.exit(0);
    }

    /** The bootstrap for ArkPets the libGDX app.
     * @see ArkPets
     */
    private static void startCore(ArkConfig appConfig) {
        Logger.info("System", "Entering the app of EmbeddedLauncher");
        new ArgPending("--load-lib", ArgPending.argCache) {
            @Override
            protected void process(String command, String addition) {
                Logger.info("System", "Loading the specified library \"" + addition + "\"");
                try {
                    System.load(addition);
                } catch (UnsatisfiedLinkError e) {
                    Logger.error("System", "Failed to load the specified library, details see below.", e);
                }
            }
        };
        new ArgPending("--glfw-lib", ArgPending.argCache) {
            @Override
            protected void process(String command, String addition) {
                Logger.info("System", "Using the specified GLFW library \"" + addition +"\"");
                Configuration.GLFW_LIBRARY_NAME.set(addition);
                useCustomGLFW = true;
            }
        };
        WindowSystem windowSystem = ArkConfig.getWindowSystemFrom(appConfig.window_system);
        // Start telemetry heartbeat
        CorePerformanceSampler performanceSampler = appConfig.enable_telemetry ? new CorePerformanceSampler() : null;
        writeConfigRecord(WalConfigCodec.WalConfigSnapshot.collect(appConfig));
        HeartbeatSession<WalCoreHeartbeatCodec.WalHeartbeatEvent> session = new HeartbeatSession<>(WalCoreHeartbeatCodec.INSTANCE,
                (startTime, stopped) -> new WalCoreHeartbeatCodec.WalHeartbeatEvent(
                        appConfig.character_asset,
                        startTime,
                        stopped,
                        performanceSampler == null ? null : performanceSampler.snapshot()
                ));

        try {
            WindowSystem.init(windowSystem);
            Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
            // Configure ANGLE
            Logger.info("System", "Using ANGLE renderer");
            config.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 2, 0);
            Configuration.OPENGL_EXPLICIT_INIT.set(true);
            // Configure FPS
            config.setForegroundFPS(fpsDefault);
            config.setIdleFPS(fpsDefault);
            // Configure window layout
            config.setDecorated(WindowSystem.needDecorated());
            config.setResizable(WindowSystem.needResize());
            config.setWindowSizeLimits(1, 1, 65535, 65535);
            config.setWindowedMode(coreWidthDefault, coreHeightDefault);
            config.setWindowPosition(0, 0);
            // Configure window title
            final String TITLE = coreTitleManager.getIdleTitle();
            config.setTitle(TITLE);
            // Configure window display
            config.setInitialVisible(true);
            config.setTransparentFramebuffer(true);
            config.setInitialBackgroundColor(Color.CLEAR);
            // Use async GLFW on macOS
            if (isMac) {
                Logger.info("System", "Running on macOS, using async GLFW.");
                System.setProperty("apple.awt.application.name", TITLE);
                SwingUtilities.invokeAndWait(Toolkit::getDefaultToolkit);
                Configuration.GLFW_CHECK_THREAD0.set(false);
                if (!useCustomGLFW) Configuration.GLFW_LIBRARY_NAME.set("glfw_async");
            }
            // Handle GLFW error
            GLFW.glfwSetErrorCallback(new GLFWErrorCallback() {
                @Override
                public void invoke(int error, long description) {
                    if (error != GLFW.GLFW_NO_ERROR) {
                        String descriptionString = MemoryUtil.memUTF8(description);
                        Logger.error("System", "Detected a GLFW error: (Code " + error + ") " + descriptionString);
                    }
                }
            });
            // Instantiate the App
            Lwjgl3Application app = new Lwjgl3Application(new ArkPets(TITLE, appConfig, performanceSampler), config);
        } catch (Exception e) {
            WindowSystem.free();
            Logger.error("System", "A fatal error occurs in the runtime of Lwjgl3Application, details see below.", e);
            session.crash(e);
            System.exit(-1);
        }
        WindowSystem.free();
        Logger.info("System", "Exited from EmbeddedLauncher successfully");
        session.finish();
        System.exit(0);
    }

    private static void writeConfigRecord(Map<String, Object> config) {
        try (WalWriter writer = WalWriter.open(ProcessHandle.current().pid())) {
            writer.append(WalConfigCodec.INSTANCE, config);
        } catch (IOException e) {
            Logger.warn("System", "Failed to write config snapshot");
        }
    }
}
