package com.pbo.tugasbesar.ui.frames;

import com.pbo.tugasbesar.entities.User;
import com.pbo.tugasbesar.enums.UserRole;
import com.pbo.tugasbesar.managers.FontManager;
import com.pbo.tugasbesar.services.AuthService;
import com.pbo.tugasbesar.ui.components.FontIcon;
import com.pbo.tugasbesar.ui.panels.*;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import javax.swing.tree.TreeSelectionModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.Objects;

@Component
public class MainFrame extends JFrame {
    private JPanel currentPanel;
    private MenuBar menuBar;
    private Sidebar sidebar;

    // Inject dependencies
    private final FontManager fontManager;
    private final HomePanel homePanel;
    private final ApplicationContext applicationContext;
    private final AuthService authService;

    public MainFrame(
            FontManager fontManager,
            HomePanel homePanel,
            AuthService authService,
            ApplicationContext applicationContext
    ) {
        // Inject dependencies
        this.fontManager = fontManager;
        this.homePanel = homePanel;
        this.authService = authService;
        this.applicationContext = applicationContext;

        initComponents();
    }

    private void initComponents() {
        // Initialize the main frame
        menuBar = new MenuBar();
        sidebar = new Sidebar();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1366, 768);
        setJMenuBar(menuBar);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        add(sidebar, BorderLayout.WEST);

        renderPanel(homePanel);
    }

    private void renderPanel(JPanel panel) {
        if (currentPanel != null) {
            remove(currentPanel);
        }

        currentPanel = panel;

        add(currentPanel, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            User currentUser = authService.getCurrentUser();
            if (currentUser != null) {
                menuBar.usernameLabel.setText(currentUser.getUsername());
                sidebar.updateTreeForUserRole();
            }
        }

        super.setVisible(visible);
    }

    private class Sidebar extends JPanel {
        // Title sections
        private ImageIcon titleIcon;
        private JLabel titleLabel;
        private JPanel titlePanel;

        // Tree menu sections
        private DefaultMutableTreeNode treeRoot;

        private DefaultMutableTreeNode homeNode;

        private DefaultMutableTreeNode transactionNode;
        private DefaultMutableTreeNode orderNode;
        private DefaultMutableTreeNode listTransactionNode;

        private DefaultMutableTreeNode menuNode;

        private DefaultMutableTreeNode userNode;

        private JTree menuTree;
        private JScrollPane menuScrollPane;

        public Sidebar() {

            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

            initTitlePanel();
            initTreeMenu();
        }

        public void initTitlePanel() {
            titleIcon = new ImageIcon(Objects.requireNonNull(getClass().getResource("/icons/nama_bg_remove.png")));
            titleLabel = new JLabel();
            titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));

            titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setIcon(new ImageIcon(titleIcon.getImage().getScaledInstance(160, 80, Image.SCALE_SMOOTH)));
            titleLabel.setIconTextGap(10);

            titlePanel.setOpaque(false);
            titlePanel.setMaximumSize(new Dimension(200, 80));
            titlePanel.add(titleLabel);

            add(titlePanel);
        }

        public void initTreeMenu() {
            treeRoot = new DefaultMutableTreeNode("Menu");

            homeNode = new DefaultMutableTreeNode("Home");

            transactionNode = new DefaultMutableTreeNode("Transaction");
            orderNode = new DefaultMutableTreeNode("Order");
            listTransactionNode = new DefaultMutableTreeNode("History");

            menuNode = new DefaultMutableTreeNode("Menu");

            userNode = new DefaultMutableTreeNode("User");

            treeRoot.add(homeNode);
            treeRoot.add(transactionNode);
            treeRoot.add(menuNode);

            menuTree = new JTree(treeRoot);
            menuScrollPane = new JScrollPane(menuTree);

            menuScrollPane.setOpaque(false);
            menuScrollPane.getViewport().setOpaque(false);
            menuScrollPane.setBorder(null);
            menuScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            menuScrollPane.setPreferredSize(new Dimension(getPreferredSize().width, 200));

            transactionNode.add(orderNode);
            transactionNode.add(listTransactionNode);

            menuTree.getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
            menuTree.setRootVisible(false);
            menuTree.setShowsRootHandles(true);
            menuTree.setOpaque(false);
//        menuTree.setBackground(new Color(0, 0, 0, 0));
            menuTree.setCellRenderer(new DefaultTreeCellRenderer() {
                @Override
                public java.awt.Component getTreeCellRendererComponent(JTree tree, Object value, boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                    super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);

                    setOpaque(false);
                    setTextSelectionColor(Color.WHITE);
                    setTextNonSelectionColor(Color.WHITE);
                    setBackgroundSelectionColor(new Color(63, 63, 63, 99));
                    setBorderSelectionColor(null);
                    setMaximumSize(new Dimension(menuTree.getWidth(), 40));
                    setFont(menuTree.getFont().deriveFont(Font.BOLD, 18f));

                    Font iconFont = fontManager.get("MaterialIconsRound-Regular.otf").deriveFont(24f);
                    String nodeText = value.toString();

                    switch (nodeText) {
                        case "Home" -> setIcon(new FontIcon("\uea44", iconFont, Color.WHITE, 24));
                        case "Transaction" -> setIcon(new FontIcon("\uef6e", iconFont, Color.WHITE, 24));
                        case "Menu" -> setIcon(new FontIcon("\ue556", iconFont, Color.WHITE, 24));
                        case "User" -> setIcon(new FontIcon("\ue7fd", iconFont, Color.WHITE, 24));
                        default -> setIcon(new FontIcon("\uaf70", iconFont, Color.WHITE, 24));
                    }

                    return this;
                }
            });
            menuTree.addTreeSelectionListener(e -> {
                DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) menuTree.getLastSelectedPathComponent();

                if (selectedNode != null) {
                    String selectedNodeName = selectedNode.getUserObject().toString();

                    switch(selectedNodeName) {
                        case "Home" -> renderPanel(applicationContext.getBean(HomePanel.class));
                        case "Order" -> renderPanel(applicationContext.getBean(OrderPanel.class));
                        case "History" -> renderPanel(applicationContext.getBean(TransactionHistoryPanel.class, true));
                        case "Menu" -> renderPanel(applicationContext.getBean(MenuPanel.class));
                        case "User" -> renderPanel(applicationContext.getBean(UserPanel.class));
//                        case "Tambah User" -> navigationManager.navigateToAddUser();
//                        default -> System.o
                    }
                }
            });

            add(menuScrollPane);
        }

        public void updateTreeForUserRole() {
            if (authService.getCurrentUser().getRole() == UserRole.OWNER) {
                if (!treeRoot.isNodeChild(userNode)) {
                    treeRoot.add(userNode);
                    ((javax.swing.tree.DefaultTreeModel) menuTree.getModel()).reload();
                }
            } else {
                if (treeRoot.isNodeChild(userNode)) {
                    treeRoot.remove(userNode);
                    ((javax.swing.tree.DefaultTreeModel) menuTree.getModel()).reload();
                }
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(33, 104, 248),
                    getWidth(), 0, new Color(91, 58, 197)
            );
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }

        @Override
        public Dimension getPreferredSize() {
            Container parent = getParent();
            if (parent != null) {
                int width = (int) (parent.getWidth() * 0.18); // 18% of parent's width
                return new Dimension(width, parent.getHeight());
            }
            return super.getPreferredSize();
        }
    }

    private class MenuBar extends JMenuBar {
        private final JLabel titleLabel;
        private final JLabel usernameLabel;
        private final JMenu profileMenu;
        private final JMenuItem logoutMenuItem;

        public MenuBar() {
            titleLabel = new JLabel("Tugas Besar PBO");
            usernameLabel = new JLabel();
            profileMenu = new JMenu("\ue853");
            logoutMenuItem = new JMenuItem("Logout");

            usernameLabel.setBorder(new EmptyBorder(0, 0, 0, 6));

            profileMenu.setFont(fontManager.get("MaterialIconsRound-Regular.otf").deriveFont(18f));
            profileMenu.add(logoutMenuItem);

            logoutMenuItem.addActionListener(this::onLogoutClick);

            add(titleLabel);
            add(Box.createHorizontalGlue());
            add(usernameLabel);
            add(profileMenu);
        }

        private void onLogoutClick(ActionEvent e) {
            LoginFrame loginFrame = applicationContext.getBean(LoginFrame.class);

            authService.logout();
            MainFrame.this.setVisible(false);
            loginFrame.setVisible(true);
        }
    }
}
