public class Robot extends Pet {
    public Robot(String nama) { super(nama); }

    @Override
    public void makan() {
        level++;
        hunger = Math.max(0, hunger - 25);
        health = Math.min(100, health + 15);
        System.out.println(nama + " mengisi ulang oli & baterai. (Level Up!)");
    }

    @Override
    public void main() {
        level++;
        happiness = Math.min(100, happiness + 25);
        hunger = Math.min(100, hunger + 10);
        System.out.println(nama + " melakukan update software. (Level Up!)");
    }

    @Override
    public void tidur() {
        health = Math.min(100, health + 25);
        System.out.println(nama + " masuk mode standby.");
    }
}