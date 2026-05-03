package praktikaBlokeoarekin;

public class IntersectionApp {
    public static void main(String[] args) {
        Frame frame = new Frame();
        frame.setVisible(true);

        int speed1 = 25 + (int)(Math.random() * 15);
        int speed2 = 25 + (int)(Math.random() * 15);
        int speed3 = 25 + (int)(Math.random() * 15);
        int speed4 = 25 + (int)(Math.random() * 15);

        Car car1 = new Car(0, speed1, frame);
        Car car2 = new Car(1, speed2, frame);
        Car car3 = new Car(2, speed3, frame);
        Car car4 = new Car(3, speed4, frame);

        car1.start();
        car2.start();
        car3.start();
        car4.start();
    }
}