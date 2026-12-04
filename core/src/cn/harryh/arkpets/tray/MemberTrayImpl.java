/** Copyright (c) 2022-2026, Harry Huang, Half Nothing
 * At GPL-3.0 License
 */
package cn.harryh.arkpets.tray;

import cn.harryh.arkpets.ArkPets;
import cn.harryh.arkpets.animations.AnimData;
import cn.harryh.arkpets.concurrent.SocketClient;
import cn.harryh.arkpets.concurrent.SocketData;
import cn.harryh.arkpets.concurrent.SocketSession;
import cn.harryh.arkpets.utils.Logger;
import com.badlogic.gdx.Gdx;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Timer;
import java.util.TimerTask;

import static cn.harryh.arkpets.Const.durationNormal;
import static cn.harryh.arkpets.Const.iconFilePng;


public class MemberTrayImpl extends MemberTray {
    private final ArkPets arkPets;
    private final SocketClient client;
    private JDialog popWindow;
    private JPopupMenu popMenu;
    private TrayIcon icon;
    public volatile AnimData keepAnim;

    /** Initializes a per-character tray icon instance for an ArkPets. <br/>
     * Must be used after Gdx.app was initialized.
     * @param boundArkPets The ArkPets instance that bound to the tray icon.
     * @param client The socket client that bound to the tray icon.
     */
    public MemberTrayImpl(ArkPets boundArkPets, SocketClient client) {
        super(getName(boundArkPets));
        arkPets = boundArkPets;
        this.client = client;

        // Ui Components (must be created on the EDT):
        runOnEdtAndWait(() -> {
            popWindow = new JDialog();
            popWindow.setUndecorated(true);
            popWindow.setSize(1, 1);
            JLabel innerLabel = new JLabel(" " + name + " ");
            innerLabel.setAlignmentX(0.5f);

            popMenu = new JPopupMenu() {
                @Override
                public void firePopupMenuWillBecomeInvisible() {
                    popWindow.setVisible(false); // Hide the container when the menu is invisible.
                }
            };
            popMenu.add(innerLabel);
            popMenu.add(optKeepAnimEn);
            popMenu.add(optTransparentEn);
            if (arkPets.canChangeStage())
                popMenu.add(optChangeStage);
            popMenu.add(optExit);
        });

        Runnable onConnected = this::onConnected;
        SocketSession session = new SocketClient.ClientSocketSession(client, this);
        client.connect(onConnected, session);
        if (!client.isConnected()) {
            onDisconnected();
            client.connectWithRetry(onConnected, session);
        }
    }

    private static String getName(ArkPets boundArkPets) {
        return (boundArkPets.config.character_label == null || boundArkPets.config.character_label.isEmpty()) ?
                "Unknown" : boundArkPets.config.character_label;
    }

    private TrayIcon getTrayIcon(Image image) {
        try {
            icon = new TrayIcon(image, name);
        } catch (Exception e) {
            Logger.error("MemberTray", "Unable to apply MemberTray icon, details see below.", e);
            return icon;
        }
        icon.setImageAutoSize(true);
        icon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                // Note that the right click is reported by both the press and the release event on Windows,
                // so only the release event is handled in order to show the menu exactly once.
                if (SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger())
                    showDialog();
            }
        });
        return icon;
    }

    @Override
    public void onExit() {
        Logger.info("MemberTray", "Request to exit");
        Gdx.app.postRunnable(() -> arkPets.cha.setAlpha(0f));
        runOnEdt(this::remove);

        Timer exitTimer = new Timer("MemberTray-Exit", true);
        exitTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                Gdx.app.postRunnable(Gdx.app::exit);
                exitTimer.cancel();
            }
        }, (int) durationNormal.toMillis());
    }

    @Override
    public void onChangeStage() {
        Logger.info("MemberTray", "Request to change stage");
        Gdx.app.postRunnable(arkPets::changeStage);
        runOnEdt(() -> {
            if (keepAnim != null) {
                keepAnim = null;
                popMenu.remove(optKeepAnimDis);
                popMenu.add(optKeepAnimEn, 1);
            }
        });
    }

    @Override
    public void onTransparentDis() {
        Logger.info("MemberTray", "Transparent disabled");
        Gdx.app.postRunnable(() -> arkPets.setTransparentMode(false));
        runOnEdt(() -> {
            popMenu.remove(optTransparentDis);
            popMenu.add(optTransparentEn, 2);
        });
    }

    @Override
    public void onTransparentEn() {
        Logger.info("MemberTray", "Transparent enabled");
        Gdx.app.postRunnable(() -> arkPets.setTransparentMode(true));
        runOnEdt(() -> {
            popMenu.remove(optTransparentEn);
            popMenu.add(optTransparentDis, 2);
        });
    }

    @Override
    public void onKeepAnimDis() {
        Logger.info("MemberTray", "Action-Mode disabled");
        keepAnim = null;
        runOnEdt(() -> {
            popMenu.remove(optKeepAnimDis);
            popMenu.add(optKeepAnimEn, 1);
        });
    }

    @Override
    public void onKeepAnimEn() {
        Logger.info("MemberTray", "Action-Mode enabled");
        keepAnim = arkPets.behavior.defaultAnim();
        runOnEdt(() -> {
            popMenu.remove(optKeepAnimEn);
            popMenu.add(optKeepAnimDis, 1);
        });
    }

    @Override
    public void sendOperation(SocketData.Operation operation) {
        client.sendRequest(SocketData.ofOperation(uuid, operation));
    }

    @Override
    public void remove() {
        runOnEdt(() -> {
            popMenu.removeAll();
            popWindow.dispose();
            client.disconnect();
        });
    }

    public void onConnected() {
        Logger.info("MemberTray", "Integrated tray service connected");
        boolean[] menuState = new boolean[2]; // [0] action mode enabled, [1] transparent mode enabled
        runOnEdtAndWait(() -> {
            // If integration was succeeded, remove the ISOLATED tray icon.
            if (icon != null)
                SystemTray.getSystemTray().remove(icon);
            for (MenuElement element : popMenu.getSubElements()) {
                if (element.equals(optKeepAnimDis))
                    menuState[0] = true;
                if (element.equals(optTransparentDis))
                    menuState[1] = true;
            }
        });
        client.sendRequest(SocketData.ofLogin(uuid, name));
        if (arkPets.canChangeStage())
            sendOperation(SocketData.Operation.CAN_CHANGE_STAGE);
        if (menuState[0])
            sendOperation(SocketData.Operation.KEEP_ACTION);
        if (menuState[1])
            sendOperation(SocketData.Operation.TRANSPARENT_MODE);
    }

    public void onDisconnected() {
        runOnEdt(() -> {
            // When connection was broken:
            Logger.info("MemberTray", "Integrated tray service disconnected");
            Image image = Toolkit.getDefaultToolkit().createImage(getClass().getResource(iconFilePng));
            TrayIcon icon = getTrayIcon(image);

            // Add the ISOLATED tray icon to the system tray.
            try {
                SystemTray.getSystemTray().add(icon);
                Logger.info("MemberTray", "Isolated tray icon applied");
            } catch (AWTException e) {
                Logger.error("MemberTray", "Unable to apply isolated tray icon, details see below", e);
            }
        });
    }

    /** Hides the menu.
     */
    public void hideDialog() {
        runOnEdt(() -> {
            if (popMenu.isVisible()) {
                popMenu.setVisible(false);
                Logger.debug("MemberTray", "Hidden");
            }
        });
    }

    /** Shows the menu at the current mouse pointer.
     */
    public void showDialog() {
        runOnEdt(() -> {
            // Note that the pointer location is reported in the logical screen space shared by the AWT and libGDX,
            // so it is used directly instead of the device pixels given by libGDX.
            Point anchor = TrayPopup.getPointerLocation(popWindow);
            // Note that `JPopupMenu#pack` does nothing before the menu was shown once,
            // so the preferred size is used to measure the menu size instead.
            Point location = TrayPopup.getLocation(anchor, popMenu.getPreferredSize());

            // Show the JDialog together with the JPopupMenu.
            popWindow.setLocation(location);
            popWindow.setVisible(true);
            popMenu.show(popWindow, 0, 0);
            Logger.debug("MemberTray", "Shown @ " + location.x + ", " + location.y);
        });
    }

    /** Toggles the menu at the current mouse pointer.
     */
    public void toggleDialog() {
        runOnEdt(() -> {
            if (popMenu.isVisible()) {
                hideDialog();
            } else {
                showDialog();
            }
        });
    }
}
