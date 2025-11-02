/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GUI;

import javax.swing.JInternalFrame;
/**
 *
 * @author AD
 */
public class SuppliersIF extends JInternalFrame {

    public SuppliersIF() {
        super("Nhà cung cấp", true, true, true, true);

        SuppliersForm old = new SuppliersForm();
        setContentPane(old.getContentPane());
        old.dispose();

        pack();
        if (getWidth() < 900 || getHeight() < 600) {
            setSize(1000, 650);
        }

        setVisible(true);
    }
}
