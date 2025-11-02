/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package GUI;

import javax.swing.*;
/**
 *
 * @author AD
 */
public class AreasTablesIF extends JInternalFrame {
    public AreasTablesIF() {
        super("Khu vực & Bàn", true, true, true, true);
        AreasTablesForm old = new AreasTablesForm();
        setContentPane(old.getContentPane());
        old.dispose();                 // bỏ vỏ JFrame cũ
        pack();                        // tính lại kích thước theo content
        setVisible(true);
    }
}
