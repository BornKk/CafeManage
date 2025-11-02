/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package GUI;

import BLL.CategoryBLL;
import BLL.ProductBLL;
import DTO.CategoryDTO;
import DTO.ProductDTO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author AD
 */
public class CategoriesProductsForm extends javax.swing.JFrame {

    /**
     * Creates new form CategoriesProductsForm
     */
    public CategoriesProductsForm() {
        initComponents();
        postInit();
    }
private final BLL.CategoryBLL categoryBLL = new BLL.CategoryBLL();
private final BLL.ProductBLL  productBLL  = new BLL.ProductBLL();


private final DefaultListModel<String> catModel = new DefaultListModel<>();
private final java.util.List<CategoryItem> cats = new java.util.ArrayList<>();

private static class CategoryItem {
    String id, code, name; boolean active;
    CategoryItem(String id, String code, String name, boolean active){
        this.id=id; this.code=code; this.name=name; this.active=active;
    }
    @Override public String toString(){ return code + " - " + name + (active? "": " (inactive)"); }
}

private static long toLong(Object s){
    try { return Long.parseLong(String.valueOf(s)); } catch(Exception e){ return 0L; }
}
private static DefaultTableModel model(String[] h, Object[][] r){
    return new DefaultTableModel(r, h){ @Override public boolean isCellEditable(int r,int c){return false;} };
}

private void postInit(){
    setTitle("Categories – Products");
    setLocationRelativeTo(null);
    lstCategories.setModel(catModel);
    lstCategories.addListSelectionListener(e -> { if(!e.getValueIsAdjusting()) loadProducts(); });
    loadCategories();
    lstCategories.setModel(catModel);
    lstCategories.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    tblProducts.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

    // Khi chọn Category: đổ dữ liệu lên form + load product
    lstCategories.addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) fillCategoryFormFromSelection();
    });

    // Khi chọn Product: đổ dữ liệu lên form
    tblProducts.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) fillProductFormFromSelection();
    });

    chkCatActive.setSelected(true);
    chkProdActive.setSelected(true);

    loadCategories();
    
    
}
private void fillCategoryFormFromSelection() {
    CategoryItem c = selectedCategory();
    if (c == null) {
        txtCatCode.setText("");
        txtCatName.setText("");
        chkCatActive.setSelected(true);
        tblProducts.setModel(model(new String[]{"Id","Code","Name","Price","Active"}, new Object[0][0]));
        return;
    }
    txtCatCode.setText(c.code);
    txtCatName.setText(c.name);
    chkCatActive.setSelected(c.active);
    loadProducts(); // giữ như cũ
}

private void fillProductFormFromSelection() {
    int r = tblProducts.getSelectedRow();
    if (r < 0) {
        txtProdCode.setText("");
        txtProdName.setText("");
        txtProdPrice.setText("");
        chkProdActive.setSelected(true);
        return;
    }
    txtProdCode.setText(String.valueOf(tblProducts.getValueAt(r, 1)));
    txtProdName.setText(String.valueOf(tblProducts.getValueAt(r, 2)));
    txtProdPrice.setText(String.valueOf(tblProducts.getValueAt(r, 3)));
    Object v = tblProducts.getValueAt(r, 4);
    chkProdActive.setSelected(
        (v instanceof Boolean) ? (Boolean) v : Boolean.parseBoolean(String.valueOf(v))
    );
}
// ===== LOAD CATEGORY =====
private void loadCategories() {
    cats.clear(); 
    catModel.clear();
    try {
        for (DTO.CategoryDTO c : categoryBLL.listActive()) {     // dùng listActive()
            cats.add(new CategoryItem(c.getId(), c.getCode(), c.getName(), c.isIsActive()));
        }
        for (CategoryItem x : cats) catModel.addElement(x.toString());
        if (!cats.isEmpty()) lstCategories.setSelectedIndex(0);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Lỗi tải Category:\n" + ex.getMessage());
    }
}
private CategoryItem selectedCategory(){
    int i = lstCategories.getSelectedIndex();
    return (i<0 || i>=cats.size())? null : cats.get(i);
}

// ===== LOAD PRODUCT =====
private void loadProducts(){
    CategoryItem c = selectedCategory();
    if (c == null){
        tblProducts.setModel(model(new String[]{"Id","Code","Name","Price","Active"}, new Object[0][0]));
        return;
    }
    try {
        var list = productBLL.listByCategory(c.id);
        java.util.List<Object[]> rows = new java.util.ArrayList<>();
        for (DTO.ProductDTO p : list){
            rows.add(new Object[]{ p.getId(), p.getCode(), p.getName(), p.getUnitPrice(), p.isIsActive() });
        }
        tblProducts.setModel(model(new String[]{"Id","Code","Name","Price","Active"},
                                   rows.toArray(new Object[0][])));
    } catch (Exception ex){
        JOptionPane.showMessageDialog(this, "Lỗi tải Product:\n"+ex.getMessage());
    }
}

private String selectedProductId() {
    int r = tblProducts.getSelectedRow();
    if (r < 0) return null;
    Object v = tblProducts.getValueAt(r, 0); // cột 0 là Id
    return (v == null) ? null : String.valueOf(v);
}

// ===== CRUD CATEGORY =====
public void onAddCategory(){
    try {
        categoryBLL.add(txtCatCode.getText(), txtCatName.getText(), chkCatActive.isSelected());
        loadCategories(); JOptionPane.showMessageDialog(this,"Đã thêm nhóm");
    } catch (Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
}
public void onEditCategory(){
    CategoryItem c = selectedCategory(); if (c==null){ JOptionPane.showMessageDialog(this,"Chọn nhóm"); return; }
    String code = txtCatCode.getText().isBlank()? c.code : txtCatCode.getText();
    String name = txtCatName.getText().isBlank()? c.name : txtCatName.getText();
    try {
        categoryBLL.update(c.id, code, name, chkCatActive.isSelected());
        loadCategories(); JOptionPane.showMessageDialog(this,"Đã sửa nhóm");
    } catch (Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
}
public void onDelCategory(){
    CategoryItem c = selectedCategory(); if (c==null){ JOptionPane.showMessageDialog(this,"Chọn nhóm"); return; }
    if (JOptionPane.showConfirmDialog(this,"Xoá nhóm "+c.code+"?","Xác nhận",
            JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
        try { categoryBLL.delete(c.id); loadCategories(); JOptionPane.showMessageDialog(this,"Đã xoá nhóm"); }
        catch (Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }
}

// ===== CRUD PRODUCT =====
public void onAddProduct(){
    CategoryItem c = selectedCategory(); if (c==null){ JOptionPane.showMessageDialog(this,"Chọn nhóm"); return; }
    double price;
    try { price = txtProdPrice.getText().isBlank()? 0.0 : Double.parseDouble(txtProdPrice.getText().trim()); }
    catch(Exception e){ JOptionPane.showMessageDialog(this,"Đơn giá không hợp lệ"); return; }

    try {
        productBLL.add(c.id, txtProdCode.getText(), txtProdName.getText(), price, chkProdActive.isSelected());
        loadProducts(); JOptionPane.showMessageDialog(this,"Đã thêm sản phẩm");
    } catch (Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
}
public void onEditProduct(){
    CategoryItem c = selectedCategory();
    if (c == null) { 
        JOptionPane.showMessageDialog(this, "Chọn nhóm"); 
        return; 
    }

    String id = selectedProductId();
    if (id == null) { 
        JOptionPane.showMessageDialog(this, "Chọn sản phẩm"); 
        return; 
    }

    int r = tblProducts.getSelectedRow();
    String code = txtProdCode.getText().isBlank()
            ? String.valueOf(tblProducts.getValueAt(r, 1))
            : txtProdCode.getText();
    String name = txtProdName.getText().isBlank()
            ? String.valueOf(tblProducts.getValueAt(r, 2))
            : txtProdName.getText();

    double price;
    try {
        price = txtProdPrice.getText().isBlank()
                ? Double.parseDouble(String.valueOf(tblProducts.getValueAt(r, 3)))
                : Double.parseDouble(txtProdPrice.getText().trim());
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Đơn giá không hợp lệ");
        return;
    }

    try {
        productBLL.update(id, c.id, code, name, price, chkProdActive.isSelected());
        loadProducts();
        JOptionPane.showMessageDialog(this, "Đã sửa sản phẩm");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage());
    }
}
public void onDelProduct(){
    String id = selectedProductId();
    if (id == null) { 
        JOptionPane.showMessageDialog(this, "Chọn sản phẩm"); 
        return; 
    }

    if (JOptionPane.showConfirmDialog(
            this, "Xoá sản phẩm đã chọn?", "Xác nhận",
            JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
        try {
            productBLL.delete(id);
            loadProducts();
            JOptionPane.showMessageDialog(this, "Đã xoá sản phẩm");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
    
    
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        pnlLeft = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstCategories = new javax.swing.JList<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txtCatCode = new javax.swing.JTextField();
        txtCatName = new javax.swing.JTextField();
        chkCatActive = new javax.swing.JCheckBox();
        btnAddCategory = new javax.swing.JButton();
        btnEditCategory = new javax.swing.JButton();
        btnDelCategory = new javax.swing.JButton();
        pnlRight = new javax.swing.JPanel();
        JScrollPane = new javax.swing.JScrollPane();
        tblProducts = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtProdCode = new javax.swing.JTextField();
        txtProdName = new javax.swing.JTextField();
        chkProdActive = new javax.swing.JCheckBox();
        btnAddProduct = new javax.swing.JButton();
        btnEditProduct = new javax.swing.JButton();
        btnDelProduct = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtProdPrice = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        jPanel1.setLayout(new java.awt.GridLayout(1, 0));

        pnlLeft.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lstCategories.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(lstCategories);

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel1.setText("Mã Nhóm");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel2.setText("Tên Nhóm");

        txtCatCode.setText("Code");

        txtCatName.setText("Name");

        chkCatActive.setText("Active");
        chkCatActive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkCatActiveActionPerformed(evt);
            }
        });

        btnAddCategory.setText("Thêm");
        btnAddCategory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddCategoryActionPerformed(evt);
            }
        });

        btnEditCategory.setText("Sửa");
        btnEditCategory.setToolTipText("");
        btnEditCategory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditCategoryActionPerformed(evt);
            }
        });

        btnDelCategory.setText("Xóa");
        btnDelCategory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelCategoryActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlLeftLayout = new javax.swing.GroupLayout(pnlLeft);
        pnlLeft.setLayout(pnlLeftLayout);
        pnlLeftLayout.setHorizontalGroup(
            pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlLeftLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1)
                .addContainerGap())
            .addGroup(pnlLeftLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlLeftLayout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCatName, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlLeftLayout.createSequentialGroup()
                        .addGroup(pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(pnlLeftLayout.createSequentialGroup()
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCatCode, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(chkCatActive))
                            .addGroup(pnlLeftLayout.createSequentialGroup()
                                .addComponent(btnAddCategory)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnEditCategory)
                                .addGap(137, 137, 137)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDelCategory)
                        .addGap(41, 41, 41))))
        );
        pnlLeftLayout.setVerticalGroup(
            pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlLeftLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addGroup(pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtCatCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkCatActive))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtCatName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addGroup(pnlLeftLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddCategory)
                    .addComponent(btnEditCategory)
                    .addComponent(btnDelCategory))
                .addContainerGap(39, Short.MAX_VALUE))
        );

        jPanel1.add(pnlLeft);

        pnlRight.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        tblProducts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        JScrollPane.setViewportView(tblProducts);

        jLabel4.setText("Mã Sản Phẩm");

        jLabel5.setText("Tên Sản Phẩm");

        txtProdCode.setText("Code");

        txtProdName.setText("Name");

        chkProdActive.setText("Active");
        chkProdActive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkProdActiveActionPerformed(evt);
            }
        });

        btnAddProduct.setText("Thêm");
        btnAddProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddProductActionPerformed(evt);
            }
        });

        btnEditProduct.setText("Sửa");
        btnEditProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditProductActionPerformed(evt);
            }
        });

        btnDelProduct.setText("Xóa");
        btnDelProduct.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelProductActionPerformed(evt);
            }
        });

        jLabel7.setText("Đơn Giá");

        txtProdPrice.setText("Giá");

        javax.swing.GroupLayout pnlRightLayout = new javax.swing.GroupLayout(pnlRight);
        pnlRight.setLayout(pnlRightLayout);
        pnlRightLayout.setHorizontalGroup(
            pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRightLayout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRightLayout.createSequentialGroup()
                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtProdPrice, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlRightLayout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtProdName, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlRightLayout.createSequentialGroup()
                            .addComponent(btnAddProduct)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnEditProduct)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnDelProduct))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlRightLayout.createSequentialGroup()
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 82, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtProdCode, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(125, 125, 125)
                            .addComponent(chkProdActive))))
                .addContainerGap(23, Short.MAX_VALUE))
            .addComponent(JScrollPane, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
        );
        pnlRightLayout.setVerticalGroup(
            pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRightLayout.createSequentialGroup()
                .addComponent(JScrollPane, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtProdCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkProdActive))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtProdName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtProdPrice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addGroup(pnlRightLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddProduct)
                    .addComponent(btnEditProduct)
                    .addComponent(btnDelProduct))
                .addContainerGap(38, Short.MAX_VALUE))
        );

        jPanel1.add(pnlRight);

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel3.setText("Quản Lý Doanh Mục & Sản Phẩm");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(31, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 844, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(134, 134, 134))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void chkCatActiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkCatActiveActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkCatActiveActionPerformed

    private void btnAddCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddCategoryActionPerformed
        onAddCategory();
    }//GEN-LAST:event_btnAddCategoryActionPerformed

    private void btnEditCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditCategoryActionPerformed
        onEditCategory();
    }//GEN-LAST:event_btnEditCategoryActionPerformed

    private void btnDelCategoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelCategoryActionPerformed
        onDelCategory();
    }//GEN-LAST:event_btnDelCategoryActionPerformed

    private void chkProdActiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkProdActiveActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkProdActiveActionPerformed

    private void btnAddProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddProductActionPerformed
        onAddProduct();
    }//GEN-LAST:event_btnAddProductActionPerformed

    private void btnEditProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditProductActionPerformed
        onEditProduct();
    }//GEN-LAST:event_btnEditProductActionPerformed

    private void btnDelProductActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelProductActionPerformed
        onDelProduct();
    }//GEN-LAST:event_btnDelProductActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CategoriesProductsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CategoriesProductsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CategoriesProductsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CategoriesProductsForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CategoriesProductsForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane JScrollPane;
    private javax.swing.JButton btnAddCategory;
    private javax.swing.JButton btnAddProduct;
    private javax.swing.JButton btnDelCategory;
    private javax.swing.JButton btnDelProduct;
    private javax.swing.JButton btnEditCategory;
    private javax.swing.JButton btnEditProduct;
    private javax.swing.JCheckBox chkCatActive;
    private javax.swing.JCheckBox chkProdActive;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JList<String> lstCategories;
    private javax.swing.JPanel pnlLeft;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JTable tblProducts;
    private javax.swing.JTextField txtCatCode;
    private javax.swing.JTextField txtCatName;
    private javax.swing.JTextField txtProdCode;
    private javax.swing.JTextField txtProdName;
    private javax.swing.JTextField txtProdPrice;
    // End of variables declaration//GEN-END:variables
}
