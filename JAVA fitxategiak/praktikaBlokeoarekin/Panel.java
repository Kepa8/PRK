package praktikaBlokeoarekin;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.util.concurrent.ConcurrentHashMap;

public class Panel extends JPanel implements ActionListener {
    private Image background;
    private Image car1, car2, car3, car4;
    private Timer timer;
    
    private int[] x = {50, 700, 470, 300};
    private int[] y = {450, 280, 700, 50};
    
    private final int[] originalX = {50, 700, 470, 300};
    private final int[] originalY = {450, 280, 700, 50};
    
    private final int[] direction = {0, 2, 3, 1};
    
    private ConcurrentHashMap<Integer, String> carStatus = new ConcurrentHashMap<>();
    
    public Panel() {
        try {
            ImageIcon bg = new ImageIcon(this.getClass().getResource("kruzea.png"));
            background = bg.getImage();
            
            ImageIcon car1Icon = new ImageIcon(this.getClass().getResource("kotxe1.png"));
            car1 = car1Icon.getImage();
            
            ImageIcon car2Icon = new ImageIcon(this.getClass().getResource("kotxe2.png"));
            car2 = car2Icon.getImage();
            
            ImageIcon car3Icon = new ImageIcon(this.getClass().getResource("kotxe3.png"));
            car3 = car3Icon.getImage();
            
            ImageIcon car4Icon = new ImageIcon(this.getClass().getResource("kotxe4.png"));
            car4 = car4Icon.getImage();
        } catch (Exception e) {
            System.out.println("Error loading images: " + e.getMessage());
        }
        
        this.setBackground(Color.white);
        
        for (int i = 0; i < 4; i++) {
            carStatus.put(i, "");
        }
        
        timer = new Timer(15, this);
        timer.start();
    }
    
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        if (background != null) {
            g2d.drawImage(background, 0, 0, getWidth(), getHeight(), this);
        }
        
        Image[] cars = {car1, car2, car3, car4};
        
        for (int i = 0; i < 4; i++) {
            if (cars[i] != null) {
                switch (direction[i]) {
                    case 0:
                        g2d.drawImage(cars[i], x[i], y[i], this);
                        break;
                    case 1:
                        g2d.drawImage(cars[i], x[i], y[i], this);
                        break;
                    case 2:
                        g2d.drawImage(cars[i], x[i], y[i], this);
                        break;
                    case 3:
                        g2d.drawImage(cars[i], x[i], y[i], this);
                        break;
                }
                
                g2d.setFont(new Font("Arial", Font.BOLD, 14));
                g2d.setColor(Color.BLACK);
                g2d.drawString(carStatus.getOrDefault(i, ""), getStatusTextX(i), getStatusTextY(i));
            }
        }
    }
    
    private int getStatusTextX(int carIndex) {
        switch (carIndex) {
            case 0: return x[0] + 10;
            case 1: return x[1] - 100;
            case 2: return x[2] - 60;
            case 3: return x[3] + 10;
            default: return 0;
        }
    }
    
    private int getStatusTextY(int carIndex) {
        switch (carIndex) {
            case 0: return y[0] - 10;
            case 1: return y[1] - 10;
            case 2: return y[2] - 10;
            case 3: return y[3] + 60;
            default: return 0;
        }
    }
    
    public void updateCarPosition(int carId, int newX, int newY) {
        x[carId] = newX;
        y[carId] = newY;
    }
    
    public void resetCarPosition(int carId) {
        x[carId] = originalX[carId];
        y[carId] = originalY[carId];
    }
    
    public void setCarStatus(int carId, String status) {
        carStatus.put(carId, status);
    }
    
    public String getCarStatus(int carId) {
        return carStatus.getOrDefault(carId, "");
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        repaint();
    }
    
    public int getCarX(int carId) {
        return x[carId];
    }
    
    public int getCarY(int carId) {
        return y[carId];
    }
}