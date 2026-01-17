import java.io.Serializable;

public abstract class Pet implements Serializable {
    protected String nama;
    // Kita buat public agar mudah diakses oleh GUI di file lain
    public int level;
    public String wujud; // "Bayi", "Remaja", "Dewasa"
    public int health;
    public int hunger;
    public int happiness;

    public Pet(String nama) {
        this.nama = nama;
        this.level = 1; // Mulai level 1
        this.wujud = "Bayi";
        this.health = 100;
        this.hunger = 50; // 0 = Kenyang, 100 = Lapar
        this.happiness = 50;
    }

    // --- LOGIKA EVOLUSI (DIPERBARUI) ---
    public void cekEvolusi() {
        // Aturan: Level 1-4 (Bayi), Level 5-9 (Remaja), Level 10+ (Dewasa)
        if (this.level >= 10) {
            this.wujud = "Dewasa";
        } else if (this.level >= 5) {
            this.wujud = "Remaja";
        } else {
            this.wujud = "Bayi";
        }
        // Debugging ke console (opsional)
        // System.out.println("Cek Evolusi: Level " + level + " -> Wujud " + wujud);
    }

    // Abstract Methods (Polymorphism)
    public abstract void makan();
    public abstract void main();
    public abstract void tidur();

    // Method umum
    public void dailyReset() {
        // Gunakan Math.min/max agar status tidak tembus batas 0-100
        hunger = Math.min(100, hunger + 25);
        happiness = Math.max(0, happiness - 20);
        System.out.println("🌙 Hari berganti... " + nama + " merasa lapar.");
    }

    public boolean isAlive() {
        // Mati jika health 0 ATAU hunger mencapai 100
        return health > 0 && hunger < 100;
    }

    public String getNama() { return nama; }
}