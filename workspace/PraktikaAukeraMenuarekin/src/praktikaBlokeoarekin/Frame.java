package praktikaBlokeoarekin;

import javax.swing.JFrame;

public class Frame extends JFrame {
    Panel panel = new Panel();

    public Frame() {
        super();
        initialize();
    }

    private void initialize() {
        this.setTitle("Bidegurutzea");
        this.add(panel);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(800, 800);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
        this.setResizable(false);
    }
}