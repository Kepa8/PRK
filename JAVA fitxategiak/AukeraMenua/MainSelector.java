package AukeraMenua;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainSelector {

    public static void main(String[] args) {
        JFrame frame = new JFrame("Simulazioaren bertsioa aukeratu");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 200);
        frame.setLayout(new GridLayout(3, 1));

        JLabel label = new JLabel("Zein simulazio bertsio erabili nahi duzu?", SwingConstants.CENTER);
        frame.add(label);

        JButton gabeButton = new JButton("Praktika blokeorik gabe");
        JButton arekinButton = new JButton("Praktika blokeoarekin");

        gabeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                praktika.IntersectionApp.main(null);
            }
        });

        arekinButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.dispose();
                praktikaBlokeoarekin.IntersectionApp.main(null);
            }
        });

        frame.add(gabeButton);
        frame.add(arekinButton);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
