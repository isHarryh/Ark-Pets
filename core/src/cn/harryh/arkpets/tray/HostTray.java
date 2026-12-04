/** Copyright (c) 2022-2026, Harry Huang, Half Nothing
 * At GPL-3.0 License
 */
package cn.harryh.arkpets.tray;

import cn.harryh.arkpets.Const;
import cn.harryh.arkpets.utils.Logger;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;


public class HostTray {
    protected TrayIcon trayIcon;
    protected volatile boolean initialized = false;
    protected Map<UUID, MemberTray> arkPetTrays = new ConcurrentHashMap<>();

    private JDialog popWindow;
    private JPopupMenu popMenu;
    private JMenu playerMenu;

    private Runnable onShowStage;
    private Runnable onCloseStage;

    private static HostTray instance;

    static {
        // Avoid AWT Thread problem.
        SwingUtilities.invokeLater(() -> {
            try {
                String laf = UIManager.getSystemLookAndFeelClassName();
                if (laf.contains("WindowsLookAndFeel")) {
                    UIManager.put("MenuItem.margin", new Insets(0, -16, 0, 0));
                    UIManager.put("Menu.margin", new Insets(0, -16, 0, 0));
                }
                UIManager.setLookAndFeel(laf);
            } catch (Exception ignored) {
            }
            Const.FontsConfig.REGULAR.loadFontToSwing();
        });
    }

    public static HostTray getInstance() {
        if (instance == null)
            try {
                SwingUtilities.invokeAndWait(() -> {
                    try {
                        instance = new HostTray();
                    } catch (Exception e) {
                        Logger.error("HostTray","Failed to get tray instance", e);
                    }
                });
            } catch (Exception e) {
                Logger.error("HostTray","Failed to get tray instance", e);
            }
        return instance;
    }

    private HostTray() {
        if (SystemTray.isSupported()) {
            // Ui Components:
            popWindow = new JDialog();
            popWindow.setUndecorated(true);
            popWindow.setSize(1, 1);
            JLabel innerLabel = new JLabel(" ArkPets ");
            innerLabel.setAlignmentX(0.5f);
            Component innerSep = Box.createVerticalStrut(5);

            playerMenu = new JMenu("角色管理");
            JMenuItem optExit = new JMenuItem("退出程序");
            optExit.addActionListener(e -> {
                Logger.info("HostTray", "Request to exit");
                if (onCloseStage != null)
                    onCloseStage.run();
            });

            popMenu = new JPopupMenu() {
                @Override
                public void firePopupMenuWillBecomeInvisible() {
                    popWindow.setVisible(false); // Hide the container when the menu is invisible.
                }
            };
            popMenu.add(innerLabel);
            popMenu.add(innerSep);
            popMenu.add(playerMenu);
            popMenu.add(optExit);
            popMenu.setSize(100, 24 * popMenu.getSubElements().length);

            Image image = Toolkit.getDefaultToolkit().getImage(HostTray.class.getResource(Const.iconFilePng));
            trayIcon = new TrayIcon(image, "ArkPets");
            trayIcon.setImageAutoSize(true);

            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseReleased(MouseEvent e) {
                    // Note that the right click is reported by both the press and the release event on Windows,
                    // so only the release event is handled in order to show the menu exactly once.
                    if (SwingUtilities.isRightMouseButton(e) || e.isPopupTrigger())
                        showDialog();
                }
            });
            trayIcon.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getButton() == 1)
                        showStage();
                }
            });
            SwingUtilities.updateComponentTreeUI(popMenu);
            popMenu.pack();
        } else {
            Logger.error("HostTray", "Tray is not supported.");
        }
    }

    public void applyTrayIcon() {
        if (initialized)
            return;
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    SystemTray.getSystemTray().add(trayIcon);
                    Logger.info("HostTray", "HostTray icon applied");
                    initialized = true;
                } catch (AWTException e) {
                    Logger.error("HostTray", "Unable to apply HostTray icon, details see below.", e);
                }
            });
        } catch (Exception e) {
            Logger.error("HostTray", "Unable to apply HostTray icon, details see below.", e);
        }
    }

    public void showDialog() {
        if (!initialized)
            return;
        Point anchor = TrayPopup.getPointerLocation(popWindow);
        Point location = TrayPopup.getLocation(anchor, popMenu.getPreferredSize());

        // Show the JDialog together with the JPopupMenu.
        popWindow.setLocation(location);
        popWindow.setVisible(true);
        popMenu.show(popWindow, 0, 0);
        Logger.debug("HostTray", "Shown @ " + location.x + ", " + location.y);
    }

    public void showStage() {
        if (!initialized)
            return;
        Logger.info("HostTray", "Request to show stage");
        if (onShowStage != null)
            onShowStage.run();
    }

    public void setOnShowStage(Runnable handler) {
        onShowStage = handler;
    }

    public void setOnCloseStage(Runnable handler) {
        onCloseStage = handler;
    }

    public MemberTray getMemberTray(UUID uuid) {
        return arkPetTrays.get(uuid);
    }

    public void forEachMemberTray(Consumer<MemberTray> action) {
        arkPetTrays.values().forEach(action);
    }

    public void addMemberTray(JMenu menu) {
        SwingUtilities.invokeLater(()->playerMenu.add(menu));
    }

    public void removeMemberTray(JMenu menu) {
        SwingUtilities.invokeLater(()->playerMenu.remove(menu));
    }

    public void addMemberTray(UUID uuid, MemberTray tray) {
        arkPetTrays.put(uuid, tray);
    }

    public void removeMemberTray(UUID uuid) {
        getMemberTray(uuid).remove();
        arkPetTrays.remove(uuid);
    }
}
