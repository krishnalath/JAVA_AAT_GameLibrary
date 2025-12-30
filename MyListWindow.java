import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.*;

public class MyListWindow {

    static final Color BG_DARK = new Color(10, 12, 24);
    static final Color BG_MEDIUM = new Color(23, 27, 51);
    static final Color BG_LIGHT = new Color(39, 45, 79);
    static final Color ACCENT_PRIMARY = new Color(0, 230, 118);
    static final Color ACCENT_DANGER = new Color(255, 82, 82);
    static final Color ACCENT_WARNING = new Color(255, 193, 7);
    static final Color TEXT_PRIMARY = new Color(236, 239, 244);
    static final Color TEXT_SECONDARY = new Color(144, 164, 174);

    public static void open(ArrayList<MyEntry> list) {
        JFrame frame = new JFrame("My Game Collection");
        frame.setSize(800, 600);
        frame.setLayout(new BorderLayout(10, 10));
        frame.getContentPane().setBackground(BG_DARK);

        /* ---------------- TOP PANEL ---------------- */
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        topPanel.setBackground(BG_MEDIUM);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel titleLabel = new JLabel("MY COLLECTION  •  " + list.size() + " GAMES");
        titleLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        titleLabel.setForeground(ACCENT_PRIMARY);
        topPanel.add(titleLabel);

        /* ---------------- CENTER LIST ---------------- */
        DefaultListModel<MyEntry> model = new DefaultListModel<>();
        for (MyEntry e : list) {
            model.addElement(e);
        }

        JList<MyEntry> jlist = new JList<>(model);
        jlist.setCellRenderer(new MyEntryCellRenderer());
        jlist.setBackground(BG_DARK);
        jlist.setSelectionBackground(new Color(68, 255, 210, 80));
        jlist.setSelectionForeground(TEXT_PRIMARY);
        jlist.setFixedCellHeight(70);
        jlist.setBorder(null);

        JScrollPane scroll = new JScrollPane(jlist);
        scroll.setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createLineBorder(ACCENT_PRIMARY, 1));
        scroll.getViewport().setBackground(BG_DARK);

        /* ---------------- BOTTOM PANEL ---------------- */
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        bottomPanel.setBackground(BG_MEDIUM);
        bottomPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton editBtn   = createStyledButton("EDIT",   ACCENT_WARNING);
        JButton deleteBtn = createStyledButton("DELETE", ACCENT_DANGER);
        JButton closeBtn  = createStyledButton("CLOSE",  new Color(239, 83, 80));

        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(closeBtn);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(scroll,   BorderLayout.CENTER);
        frame.add(bottomPanel, BorderLayout.SOUTH);

        /* ---------------- EDIT BUTTON ---------------- */
        editBtn.addActionListener(e -> {
            MyEntry selected = jlist.getSelectedValue();
            if (selected == null) {
                showStyledMessage(frame, "Select a game to edit", "No Selection");
                return;
            }

            JPanel panel = new JPanel(new GridLayout(3, 2, 15, 12));
            panel.setBackground(BG_DARK);
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_PRIMARY, 2),
                    new EmptyBorder(15, 20, 15, 20)
            ));

            JLabel statusLbl = createStyledLabel("Status:");
            String[] options = {"Playing", "Completed", "Wishlist"};
            JComboBox<String> statusBox = new JComboBox<>(options);
            statusBox.setSelectedItem(selected.status);
            styleComboBox(statusBox);

            JLabel ratingLbl = createStyledLabel("Rating (0-10):");
            JTextField ratingField = createStyledTextField(10);
            ratingField.setText(String.valueOf(selected.rating));

            JLabel reviewLbl = createStyledLabel("Review:");
            JTextField reviewField = createStyledTextField(20);
            reviewField.setText(selected.review);

            panel.add(statusLbl);
            panel.add(statusBox);
            panel.add(ratingLbl);
            panel.add(ratingField);
            panel.add(reviewLbl);
            panel.add(reviewField);

            int result = JOptionPane.showConfirmDialog(
                    frame, panel, "Edit: " + selected.title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );

            if (result == JOptionPane.OK_OPTION) {
                try {
                    selected.status = (String) statusBox.getSelectedItem();
                    selected.rating = Integer.parseInt(ratingField.getText().trim());
                    selected.review = reviewField.getText().trim();
                    if (selected.rating < 0 || selected.rating > 10) {
                        showStyledMessage(frame,
                                "Rating must be between 0 and 10",
                                "Invalid Rating");
                        selected.rating = Math.max(0, Math.min(10, selected.rating));
                    }
                    model.set(jlist.getSelectedIndex(), selected);
                    jlist.repaint();

                    // Save after edit
                    StorageTXT.save(list);

                    showStyledMessage(frame, "Game updated successfully!", "Success");
                } catch (NumberFormatException ex) {
                    showStyledMessage(frame, "Rating must be a number", "Invalid Input");
                }
            }
        });

        /* ---------------- DELETE BUTTON ---------------- */
        deleteBtn.addActionListener(e -> {
            MyEntry selected = jlist.getSelectedValue();
            if (selected == null) {
                showStyledMessage(frame, "Select a game to delete", "No Selection");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    frame,
                    "Delete \"" + selected.title + "\" from your library?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                list.remove(selected);
                model.removeElement(selected);
                titleLabel.setText("MY COLLECTION  •  " + list.size() + " GAMES");

                // Save after delete
                StorageTXT.save(list);

                showStyledMessage(frame, "Game deleted", "Success");
            }
        });

        /* ---------------- CLOSE BUTTON ---------------- */
        closeBtn.addActionListener(e -> {
            // Save latest state when this window closes
            StorageTXT.save(list);
            frame.dispose();
        });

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
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    private static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setBackground(BG_LIGHT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(new Font("Consolas", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_PRIMARY, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return field;
    }

    private static JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_SECONDARY);
        label.setFont(new Font("Consolas", Font.PLAIN, 14));
        return label;
    }

    private static void styleComboBox(JComboBox<?> box) {
        box.setBackground(Color.WHITE);
        box.setForeground(Color.BLACK);
        box.setFont(new Font("Consolas", Font.PLAIN, 14));
    }

    private static void showStyledMessage(JFrame parent, String message, String title) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Renderer WITHOUT [] around titles, using old theme
    static class MyEntryCellRenderer extends JPanel implements ListCellRenderer<MyEntry> {

        private final JLabel iconLabel;
        private final JLabel nameLabel;
        private final JLabel infoLabel;

        public MyEntryCellRenderer() {
            setLayout(new BorderLayout(10, 5));
            setBorder(new EmptyBorder(8, 12, 8, 12));

            iconLabel = new JLabel();
            iconLabel.setPreferredSize(new Dimension(50, 50));
            iconLabel.setHorizontalAlignment(JLabel.CENTER);
            iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

            JPanel textPanel = new JPanel(new BorderLayout(5, 5));
            textPanel.setOpaque(false);

            nameLabel = new JLabel();
            nameLabel.setFont(new Font("Consolas", Font.BOLD, 15));

            infoLabel = new JLabel();
            infoLabel.setFont(new Font("Consolas", Font.PLAIN, 12));

            textPanel.add(nameLabel, BorderLayout.NORTH);
            textPanel.add(infoLabel, BorderLayout.CENTER);

            add(iconLabel, BorderLayout.WEST);
            add(textPanel, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends MyEntry> list,
                MyEntry entry,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            nameLabel.setText(entry.title);

            StringBuilder info = new StringBuilder();
            info.append("Status: ").append(entry.status);

            if (entry.rating > 0) {
                info.append("  •  Rating: ")
                    .append(entry.rating)
                    .append("/10");
            }

            if (!entry.review.isEmpty()) {
                info.append("  •  ").append(entry.review);
            }
            infoLabel.setText(info.toString());

            switch (entry.status) {
                case "Playing":   iconLabel.setText("🎮"); break;
                case "Completed": iconLabel.setText("✅"); break;
                case "Wishlist":  iconLabel.setText("⭐"); break;
                default:          iconLabel.setText("📀");
            }

            if (isSelected) {
                setBackground(BG_LIGHT);
                nameLabel.setForeground(TEXT_PRIMARY);
                infoLabel.setForeground(TEXT_SECONDARY);
                iconLabel.setForeground(TEXT_PRIMARY);
            } else {
                setBackground(BG_DARK);
                nameLabel.setForeground(TEXT_PRIMARY);
                infoLabel.setForeground(TEXT_SECONDARY);
                iconLabel.setForeground(TEXT_PRIMARY);
            }
            return this;
        }
    }
}
