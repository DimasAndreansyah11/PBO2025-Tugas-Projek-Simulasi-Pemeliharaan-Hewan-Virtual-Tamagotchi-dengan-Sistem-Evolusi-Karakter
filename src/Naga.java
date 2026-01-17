public class Naga extends Pet {
    public Naga(String nama) { super(nama); }

    @Override
    public void makan() {
        level++; // Naik level setiap makan
        hunger = Math.max(0, hunger - 30);
        health = Math.min(100, health + 10);
        System.out.println(nama + " makan daging bakar. (Level Up!)");
    }

    @Override
    public void main() {
        level++; // Naik level setiap main
        happiness = Math.min(100, happiness + 20);
        hunger = Math.min(100, hunger + 15); // Main bikin lapar
        System.out.println(nama + " menyemburkan api kecil. (Level Up!)");
    }

    @Override
    public void tidur() {
        // Tidur memulihkan banyak health tapi tidak menaikkan level
        health = Math.min(100, health + 30);
        hunger = Math.min(100, hunger + 10);
        System.out.println(nama + " tidur di tumpukan emas. Zzz...");
    }
}