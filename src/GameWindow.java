import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*; // Import untuk IO File (Save/Load)
import javax.imageio.ImageIO;

public class GameWindow extends JFrame {
    private Pet myPet;
    private final String SAVE_FILE = "tamagotchi_save.txt"; // Nama file save

    // --- KOMPONEN GUI ---
    private BackgroundPanel mainPanel;
    private static final String BG_IMAGE_PATH = "bg_utama.png";

    // Status Bars
    private JProgressBar barHealth;
    private JProgressBar barHunger;
    private JProgressBar barHappy;
    private JLabel labelLevel;
    private JLabel labelWujud;

    public GameWindow() {
        // 1. SETUP AWAL (Cek Save File dulu)
        boolean siap = setupGame();
        if (!siap) System.exit(0);

        // 2. SETUP WINDOW
        setTitle("Tamagotchi: " + myPet.getNama());
        setSize(450, 850); // Tinggi ditambah sedikit untuk tombol Save
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- SETUP BACKGROUND PANEL ---
        mainPanel = new BackgroundPanel(BG_IMAGE_PATH);
        mainPanel.setLayout(new BorderLayout());
        setContentPane(mainPanel);

        // --- PANEL STATUS (ATAS) ---
        JPanel panelStatus = createStatusPanel();
        mainPanel.add(panelStatus, BorderLayout.NORTH);

        // --- WRAPPER PANEL BAWAH (TOMBOL + SLIDER) ---
        JPanel bottomContainer = new JPanel();
        bottomContainer.setLayout(new BoxLayout(bottomContainer, BoxLayout.Y_AXIS));
        bottomContainer.setOpaque(false);

        // 1. Panel Tombol Aksi (Makan, Main, Tidur)
        JPanel panelTombol = createButtonPanel();
        bottomContainer.add(panelTombol);

        // 2. Panel Slider (Zoom)
        JPanel panelSlider = createSliderPanel();
        bottomContainer.add(panelSlider);

        // 3. Panel System (Tombol Save) -- BARU
        JPanel panelSystem = createSystemPanel();
        bottomContainer.add(panelSystem);

        mainPanel.add(bottomContainer, BorderLayout.SOUTH);

        // Update tampilan awal
        updateUIKeseluruhan();
        setVisible(true);
    }

    // --- FITUR BARU: PANEL SYSTEM (SAVE) ---
    private JPanel createSystemPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 15, 0));

        JButton btnSave = new JButton("💾 SIMPAN GAME");
        btnSave.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);

        btnSave.addActionListener(e -> saveGameData());

        p.add(btnSave);
        return p;
    }

    // --- LOGIKA SAVE & LOAD ---

    // Method untuk menyimpan ke TXT
    private void saveGameData() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SAVE_FILE))) {
            // Tentukan tipe
            String tipe = (myPet instanceof Naga) ? "Naga" : "Robot";

            // Tulis baris per baris
            writer.write(tipe); writer.newLine();
            writer.write(myPet.getNama()); writer.newLine();
            writer.write(String.valueOf(myPet.level)); writer.newLine();
            writer.write(String.valueOf(myPet.health)); writer.newLine();
            writer.write(String.valueOf(myPet.hunger)); writer.newLine();
            writer.write(String.valueOf(myPet.happiness)); writer.newLine();

            JOptionPane.showMessageDialog(this, "Game Berhasil Disimpan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan game: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Method untuk load dari TXT
    private boolean loadGameData() {
        File f = new File(SAVE_FILE);
        if (!f.exists()) return false;

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String tipe = reader.readLine();
            String nama = reader.readLine();
            int level = Integer.parseInt(reader.readLine());
            int health = Integer.parseInt(reader.readLine());
            int hunger = Integer.parseInt(reader.readLine());
            int happy = Integer.parseInt(reader.readLine());

            // Instansiasi objek berdasarkan tipe
            if (tipe.equalsIgnoreCase("Naga")) {
                myPet = new Naga(nama);
            } else {
                myPet = new Robot(nama);
            }

            // Restore status
            myPet.level = level;
            myPet.health = health;
            myPet.hunger = hunger;
            myPet.happiness = happy;
            myPet.cekEvolusi(); // Update wujud (Bayi/Remaja/Dewasa) berdasarkan level

            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "File save rusak/tidak cocok. Memulai game baru.", "Load Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    // --- FITUR BARU: SETUP GAME (Modifikasi) ---
    private boolean setupGame() {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);

        // Cek apakah ada file save
        File saveFile = new File(SAVE_FILE);
        if (saveFile.exists()) {
            int respon = JOptionPane.showConfirmDialog(null,
                    "Ditemukan file penyimpanan (Save Game).\nIngin melanjutkan permainan sebelumnya?",
                    "Lanjut Main?", JOptionPane.YES_NO_OPTION);

            if (respon == JOptionPane.YES_OPTION) {
                if (loadGameData()) return true; // Jika berhasil load, selesai
            }
        }

        // Jika tidak ada save file atau user pilih NO, buat baru
        String inputNama = JOptionPane.showInputDialog(null, "Beri nama peliharaan barumu:", "Welcome", JOptionPane.QUESTION_MESSAGE);
        if (inputNama == null || inputNama.trim().isEmpty()) return false;

        String[] options = {"Naga (Organik)", "Robot (Mekanik)"};
        int choice = JOptionPane.showOptionDialog(null, "Pilih jenis peliharaan:", "Pilih Karakter",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (choice == 0) myPet = new Naga(inputNama);
        else if (choice == 1) myPet = new Robot(inputNama);
        else return false;

        return true;
    }

    // --- BAGIAN UI LAINNYA (TIDAK BERUBAH) ---

    private JPanel createSliderPanel() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 0, 0)); // Margin dikurangi

        JLabel lbl = new JLabel("Ukuran Pet: ");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(Color.DARK_GRAY);

        JSlider sliderZoom = new JSlider(50, 200, 100);
        sliderZoom.setOpaque(false);
        sliderZoom.setPreferredSize(new Dimension(150, 20));

        sliderZoom.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                double scaleValue = sliderZoom.getValue() / 100.0;
                mainPanel.setPetScale(scaleValue);
            }
        });

        p.add(lbl);
        p.add(sliderZoom);
        return p;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 30, 0, 30));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        labelLevel = new JLabel("LEVEL 1");
        labelLevel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        labelLevel.setForeground(new Color(100, 100, 100));

        labelWujud = new JLabel("Bayi");
        labelWujud.setFont(new Font("Segoe UI", Font.BOLD, 14));
        labelWujud.setForeground(new Color(140, 140, 140));

        headerPanel.add(labelLevel, BorderLayout.WEST);
        headerPanel.add(labelWujud, BorderLayout.EAST);

        panel.add(headerPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        barHealth = createStyledProgressBar(Color.RED);
        panel.add(createLabelBar("HEALTH", barHealth));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        barHunger = createStyledProgressBar(new Color(255, 165, 0));
        panel.add(createLabelBar("FULLNESS", barHunger));
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        barHappy = createStyledProgressBar(new Color(52, 152, 219));
        panel.add(createLabelBar("HAPPINESS", barHappy));

        return panel;
    }

    private JPanel createLabelBar(String title, JProgressBar bar) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(Color.GRAY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    private JProgressBar createStyledProgressBar(Color fgColor) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(100);
        bar.setStringPainted(true);
        bar.setForeground(fgColor);
        bar.setBackground(new Color(230, 230, 230));
        bar.setBorderPainted(false);
        bar.setPreferredSize(new Dimension(100, 20));
        return bar;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JButton btnMakan = new TombolBulat("🍗", "MAKAN", new Color(255, 245, 230), new Color(230, 126, 34));
        JButton btnMain = new TombolBulat("⚽", "MAIN", new Color(235, 245, 251), new Color(52, 152, 219));
        JButton btnTidur = new TombolBulat("😴", "TIDUR", new Color(240, 240, 240), new Color(127, 140, 141));

        btnMakan.addActionListener(e -> lakukanAksi(1));
        btnMain.addActionListener(e -> lakukanAksi(2));
        btnTidur.addActionListener(e -> lakukanAksi(3));

        panel.add(btnMakan);
        panel.add(btnMain);
        panel.add(btnTidur);

        return panel;
    }

    private void updateUIKeseluruhan() {
        myPet.cekEvolusi();
        updateGambarPet();
        barHealth.setValue(myPet.health);
        barHunger.setValue(100 - myPet.hunger);
        barHappy.setValue(myPet.happiness);
        labelLevel.setText("LEVEL " + myPet.level);
        labelWujud.setText(myPet.wujud.toUpperCase());

        if (!myPet.isAlive()) {
            // Hapus save file jika mati (opsional, biar hardcore)
            new File(SAVE_FILE).delete();
            JOptionPane.showMessageDialog(this, "GAME OVER! " + myPet.getNama() + " telah tiada.", "Game Over", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
    }

    private void updateGambarPet() {
        String tipe = (myPet instanceof Naga) ? "naga" : "robot";
        String wujud = myPet.wujud.toLowerCase();
        String namaFile = tipe + "_" + wujud + ".png";

        ImageIcon iconAsli = new ImageIcon(namaFile);
        if (iconAsli.getIconWidth() != -1) {
            mainPanel.setPetImage(iconAsli.getImage());
        }
    }

    private void lakukanAksi(int tipeAksi) {
        switch (tipeAksi) {
            case 1: myPet.makan(); break;
            case 2: myPet.main(); break;
            case 3: myPet.tidur(); myPet.dailyReset(); break;
        }
        updateUIKeseluruhan();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameWindow::new);
    }
}

// --- CLASS LAINNYA TIDAK BERUBAH (Hanya Copy Paste untuk Kelengkapan) ---
class BackgroundPanel extends JPanel {
    private Image backgroundImage;
    private Image petImage;
    private double petScale = 1.0;

    public BackgroundPanel(String filePath) {
        try {
            backgroundImage = ImageIO.read(new File(filePath));
        } catch (IOException e) {
            this.setBackground(new Color(253, 242, 233));
        }
    }

    public void setPetImage(Image img) {
        this.petImage = img;
        repaint();
    }

    public void setPetScale(double scale) {
        this.petScale = scale;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
        }
        if (petImage != null) {
            int baseSize = 250;
            int drawWidth = (int) (baseSize * petScale);
            int drawHeight = (int) (baseSize * petScale);
            int x = (getWidth() - drawWidth) / 2;
            int groundY = getHeight() - 370; // Posisi disesuaikan agar tombol Save muat
            int y = groundY - (drawHeight - 150);
            g.drawImage(petImage, x, y, drawWidth, drawHeight, this);
        }
    }
}

class TombolBulat extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private Color iconColor;
    private String labelBawah;
    private String iconEmoji;

    public TombolBulat(String emoji, String text, Color bg, Color iconC) {
        this.iconEmoji = emoji;
        this.labelBawah = text;
        this.normalColor = bg;
        this.hoverColor = bg.darker();
        this.iconColor = iconC;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setPreferredSize(new Dimension(80, 100));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { normalColor = bg.darker(); repaint(); }
            public void mouseExited(MouseEvent e) { normalColor = bg; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int diameter = 70;
        int x = (getWidth() - diameter) / 2;
        int y = 0;

        g2.setColor(normalColor);
        g2.fillOval(x, y, diameter, diameter);

        g2.setColor(iconColor);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(x, y, diameter, diameter);

        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        FontMetrics fm = g2.getFontMetrics();
        int emojiX = x + (diameter - fm.stringWidth(iconEmoji)) / 2;
        int emojiY = y + (diameter + fm.getAscent()) / 2 - 8;
        g2.drawString(iconEmoji, emojiX, emojiY);

        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(Color.DARK_GRAY);
        FontMetrics fm2 = g2.getFontMetrics();
        int textX = (getWidth() - fm2.stringWidth(labelBawah)) / 2;
        g2.drawString(labelBawah, textX, diameter + 20);
    }
}