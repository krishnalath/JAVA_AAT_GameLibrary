import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

public class GameLibrary {

    // Load saved list at startup
    static ArrayList<MyEntry> myList = StorageTXT.load();
    static ArrayList<RawgApi.GameInfo> lastTop10 = new ArrayList<>();
    static int nextID = myList.size() + 1;
    static boolean isClearing = false;

    // Cyberpunk / neon theme
    static final Color BG_DARK = new Color(10, 12, 24);
    static final Color BG_MEDIUM = new Color(23, 27, 51);
    static final Color BG_LIGHT = new Color(39, 45, 79);
    static final Color ACCENT_PRIMARY = new Color(0, 230, 118);
    static final Color ACCENT_SECONDARY = new Color(255, 64, 129);
    static final Color TEXT_PRIMARY = new Color(236, 239, 244);
    static final Color TEXT_SECONDARY = new Color(144, 164, 174);

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame("Game Library");
        frame.setSize(900, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BG_DARK);

        // IMPORTANT: save list when window is closing
        frame.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                StorageTXT.save(myList);
            }
        });

        /* ---------- TOP BAR ---------- */
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topPanel.setBackground(BG_MEDIUM);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("GAME LIBRARY");
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 24));
        titleLabel.setForeground(ACCENT_PRIMARY);

        String[] GENRES = {
                "action", "adventure", "indie", "role-playing-games-rpg", "shooter",
                "strategy", "sports", "racing", "fighting",
                "simulation", "platformer", "puzzle", "arcade"
        };
        JComboBox<String> genreBox = new JComboBox<>(GENRES);
        genreBox.setSelectedIndex(0);
        genreBox.setBackground(Color.WHITE);
        genreBox.setForeground(Color.BLACK);
        genreBox.setFont(new Font("Consolas", Font.PLAIN, 14));

        Color GREEN_SEL = new Color(0, 200, 120);      // collapsed box background
        Color SKY_BLUE  = new Color(135, 206, 235);    // dropdown rows

        genreBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                lbl.setFont(new Font("Consolas", Font.PLAIN, 14));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

                if (index == -1) {
                    lbl.setBackground(GREEN_SEL);
                    lbl.setForeground(Color.BLACK);
                } else {
                    if (isSelected) {
                        lbl.setBackground(SKY_BLUE.darker());
                        lbl.setForeground(Color.BLACK);
                    } else {
                        lbl.setBackground(SKY_BLUE);
                        lbl.setForeground(Color.BLACK);
                    }
                }
                return lbl;
            }
        });

        JButton fetchBtn = createStyledButton("FETCH TOP 10", ACCENT_PRIMARY);
        JButton siteBtn  = createStyledButton("GO TO SITE", ACCENT_SECONDARY);
        JButton clearBtn = createStyledButton("CLEAR", new Color(120, 144, 156));
        siteBtn.setEnabled(false);

        genreBox.addActionListener(e -> {
            if (isClearing) return;
            if (genreBox.isPopupVisible()) return;
            fetchBtn.doClick();
        });

        topPanel.add(titleLabel);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(new JLabel("GENRE:") {
            {
                setForeground(TEXT_SECONDARY);
                setFont(new Font("Consolas", Font.PLAIN, 14));
            }
        });
        topPanel.add(genreBox);
        topPanel.add(fetchBtn);
        topPanel.add(siteBtn);
        topPanel.add(clearBtn);

        /* ---------- CENTER LIST + INFO ---------- */
        DefaultListModel<RawgApi.GameInfo> topModel = new DefaultListModel<>();
        JList<RawgApi.GameInfo> topList = new JList<>(topModel);
        topList.setCellRenderer(new GameCellRenderer());
        topList.setBackground(BG_DARK);
        topList.setSelectionBackground(new Color(68, 255, 210, 80));
        topList.setSelectionForeground(TEXT_PRIMARY);
        topList.setFixedCellHeight(80);
        topList.setBorder(null);

        JScrollPane scroll = new JScrollPane(topList);
        scroll.setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(ACCENT_PRIMARY, 1));
        scroll.getViewport().setBackground(BG_DARK);

        JPanel infoPanel = new JPanel(new BorderLayout(10, 10));
        infoPanel.setBackground(BG_DARK);
        infoPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel infoTitle = new JLabel();
        infoTitle.setFont(new Font("Consolas", Font.BOLD, 18));
        infoTitle.setForeground(ACCENT_SECONDARY);

        JLabel infoBody = new JLabel();
        infoBody.setFont(new Font("Consolas", Font.PLAIN, 13));
        infoBody.setForeground(TEXT_SECONDARY);

        JLabel infoImage = new JLabel();
        infoImage.setPreferredSize(new Dimension(120, 120));
        infoImage.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel infoTextPanel = new JPanel(new BorderLayout(5, 5));
        infoTextPanel.setOpaque(false);
        infoTextPanel.add(infoTitle, BorderLayout.NORTH);
        infoTextPanel.add(infoBody, BorderLayout.CENTER);

        infoPanel.add(infoImage, BorderLayout.WEST);
        infoPanel.add(infoTextPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(BG_DARK);
        centerPanel.add(scroll, BorderLayout.CENTER);
        centerPanel.add(infoPanel, BorderLayout.SOUTH);

        /* ---------- BOTTOM BAR ---------- */
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        bottomPanel.setBackground(BG_MEDIUM);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton addBtn   = createStyledButton("ADD TO MY LIST", new Color(0, 191, 165));
        JButton viewBtn  = createStyledButton("VIEW MY LIST", new Color(255, 193, 7));
        JButton closeBtn = createStyledButton("CLOSE", new Color(239, 83, 80));

        bottomPanel.add(addBtn);
        bottomPanel.add(viewBtn);
        bottomPanel.add(closeBtn);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        /* ---------- LIST SELECTION ---------- */
        topList.addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;

            int idx = topList.getSelectedIndex();
            boolean hasSelection = idx >= 0;
            siteBtn.setEnabled(hasSelection);

            if (!hasSelection) {
                infoTitle.setText("");
                infoBody.setText("");
                infoImage.setIcon(null);
                infoImage.setText("");
                return;
            }

            RawgApi.GameInfo game = lastTop10.get(idx);
            infoTitle.setText(game.name);

            String genre = (String) genreBox.getSelectedItem();
            String basic = "<html>ID: " + game.id +
                    (genre == null ? "" : "<br>Genre: " + genre) +
                    "<br><i>Loading overview...</i></html>";
            infoBody.setText(basic);

            if (game.imageIcon != null) {
                Image img = game.imageIcon.getImage()
                        .getScaledInstance(120, 120, Image.SCALE_SMOOTH);
                infoImage.setIcon(new ImageIcon(img));
                infoImage.setText("");
            } else {
                infoImage.setIcon(null);
                infoImage.setText("🎮");
                infoImage.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
            }

            if (game.description != null && !game.description.isEmpty()
                    && game.siteUrl != null && !game.siteUrl.isEmpty()) {
                infoBody.setText("<html>" + game.description.replace("\n", "<br>") + "</html>");
                siteBtn.setEnabled(true);
                return;
            }

            new SwingWorker<RawgApi.GameInfo, Void>() {
                @Override
                protected RawgApi.GameInfo doInBackground() {
                    return RawgApi.getDetails(game);
                }

                @Override
                protected void done() {
                    try {
                        RawgApi.GameInfo g = get();
                        int currentIndex = topList.getSelectedIndex();
                        if (currentIndex < 0 || lastTop10.get(currentIndex) != g) return;

                        if (g.description != null && !g.description.isEmpty()) {
                            infoBody.setText("<html>" + g.description.replace("\n", "<br>") + "</html>");
                        }
                        siteBtn.setEnabled(g.siteUrl != null && !g.siteUrl.isEmpty());
                    } catch (Exception ex) {
                        // ignore
                    }
                }
            }.execute();
        });

        /* ---------- CLEAR BUTTON ---------- */
        clearBtn.addActionListener(e -> {
            isClearing = true;

            topModel.clear();
            lastTop10.clear();
            topList.clearSelection();

            siteBtn.setEnabled(false);

            infoTitle.setText("");
            infoBody.setText("");
            infoImage.setIcon(null);
            infoImage.setText("");

            genreBox.setSelectedIndex(0);

            isClearing = false;
            topList.repaint();
        });

        /* ---------- FETCH GAMES ---------- */
        fetchBtn.addActionListener(e -> {
            topModel.clear();
            lastTop10.clear();
            topList.clearSelection();
            siteBtn.setEnabled(false);
            infoTitle.setText("");
            infoBody.setText("");
            infoImage.setIcon(null);
            infoImage.setText("");

            String genre = ((String) genreBox.getSelectedItem()).toLowerCase();
            if (genre == null || genre.trim().isEmpty()) {
                showStyledMessage(frame, "Please choose a genre", "Input Required");
                return;
            }

            fetchBtn.setEnabled(false);
            fetchBtn.setText("LOADING...");

            SwingWorker<ArrayList<RawgApi.GameInfo>, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected ArrayList<RawgApi.GameInfo> doInBackground() {
                        return RawgApi.getTop10ByGenre(genre);
                    }

                    @Override
                    protected void done() {
                        try {
                            lastTop10 = get();
                            if (lastTop10.isEmpty()) {
                                showStyledMessage(
                                    frame,
                                    "No games found for genre: " + genre,
                                    "No Results"
                                );
                            } else {
                                for (RawgApi.GameInfo g : lastTop10) {
                                    topModel.addElement(g);
                                }
                            }
                        } catch (Exception ex) {
                            showStyledMessage(
                                frame,
                                "Error fetching games: " + ex.getMessage(),
                                "Error"
                            );
                        } finally {
                            fetchBtn.setEnabled(true);
                            fetchBtn.setText("FETCH TOP 10");
                        }
                    }
                };
            worker.execute();
        });

        /* ---------- GO TO SITE ---------- */
        siteBtn.addActionListener(e -> {
            int index = topList.getSelectedIndex();
            if (index < 0) return;

            RawgApi.GameInfo game = lastTop10.get(index);
            siteBtn.setEnabled(false);
            siteBtn.setText("OPENING...");

            try {
                if (game.siteUrl == null || game.siteUrl.isEmpty()) {
                    game = RawgApi.getDetails(game);
                }
                if (game.siteUrl == null || game.siteUrl.isEmpty()) {
                    showStyledMessage(frame,
                            "Official site not available for:\n" + game.name,
                            "Not Available");
                } else {
                    Desktop.getDesktop().browse(new URI(game.siteUrl));
                }
            } catch (Exception ex) {
                showStyledMessage(frame, "Failed to open browser", "Error");
            } finally {
                siteBtn.setEnabled(topList.getSelectedIndex() >= 0);
                siteBtn.setText("GO TO SITE");
            }
        });

        /* ---------- ADD / VIEW / CLOSE ---------- */
        addBtn.addActionListener(e -> {
            String title;
            int index = topList.getSelectedIndex();
            if (index >= 0) {
                title = lastTop10.get(index).name;
            } else {
                title = JOptionPane.showInputDialog(
                        frame, "Enter game name:", "Add Game",
                        JOptionPane.PLAIN_MESSAGE);
                if (title == null || title.trim().isEmpty())
                    return;
            }

            String[] options = { "Playing", "Completed", "Wishlist" };
            String status = (String) JOptionPane.showInputDialog(
                    frame,
                    "Select status for: " + title,
                    "Game Status",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    options,
                    options[0]);
            if (status == null)
                return;

            myList.add(new MyEntry(nextID++, title, status));
            showStyledMessage(frame,
                    "Added \"" + title + "\" to your list!",
                    "Success");
        });

        viewBtn.addActionListener(e -> MyListWindow.open(myList));
        closeBtn.addActionListener(e -> frame.dispose());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JButton createStyledButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setBackground(color);
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Consolas", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    private static void showStyledMessage(JFrame parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Custom cell renderer WITHOUT [] around titles
    static class GameCellRenderer extends JPanel implements ListCellRenderer<RawgApi.GameInfo> {

        private final JLabel iconLabel;
        private final JLabel nameLabel;
        private final JLabel infoLabel;

        public GameCellRenderer() {
            setLayout(new BorderLayout(10, 5));
            setBorder(new EmptyBorder(8, 12, 8, 12));

            iconLabel = new JLabel();
            iconLabel.setPreferredSize(new Dimension(60, 60));
            iconLabel.setHorizontalAlignment(JLabel.CENTER);
            iconLabel.setOpaque(true);
            iconLabel.setBackground(BG_MEDIUM);
            iconLabel.setBorder(BorderFactory.createLineBorder(BG_LIGHT, 1));

            JPanel textPanel = new JPanel(new BorderLayout(5, 5));
            textPanel.setOpaque(false);

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Consolas", Font.BOLD, 16));
            nameLabel.setForeground(TEXT_PRIMARY);

            infoLabel = new JLabel();
            infoLabel.setFont(new Font("Consolas", Font.PLAIN, 11));
            infoLabel.setForeground(TEXT_SECONDARY);

            textPanel.add(nameLabel, BorderLayout.NORTH);
            textPanel.add(infoLabel, BorderLayout.CENTER);

            add(iconLabel, BorderLayout.WEST);
            add(textPanel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends RawgApi.GameInfo> list,
                RawgApi.GameInfo game,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            nameLabel.setText(game.name);
            infoLabel.setText("ID " + game.id + "  •  select to view details");

            if (game.imageIcon != null) {
                iconLabel.setIcon(game.imageIcon);
                iconLabel.setText("");
            } else {
                iconLabel.setIcon(null);
                iconLabel.setText("🎮");
                iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
            }

            if (isSelected) {
                setBackground(BG_LIGHT);
            } else {
                setBackground(BG_DARK);
            }

            return this;
        }
    }
}
