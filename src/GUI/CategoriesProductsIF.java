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
public class CategoriesProductsIF extends JInternalFrame {

    public CategoriesProductsIF() {
        // title, resizable, closable, maximizable, iconifiable
        super("Danh mục & Sản phẩm", true, true, true, true);

        // Dùng lại UI của form JFrame cũ
        CategoriesProductsForm old = new CategoriesProductsForm();
        setContentPane(old.getContentPane());
        // Không dùng shell JFrame nữa
        old.dispose();

        // Nếu AbsoluteLayout làm pack() quá nhỏ, đặt size tối thiểu
        pack();
        if (getWidth() < 900 || getHeight() < 600) {
            setSize(1000, 650);
        }

        setVisible(true);
    }
}
