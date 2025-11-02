package GUI;



/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
import DAL.ConnectDB;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author AD
 */
public class AreasTablesForm extends javax.swing.JFrame {

    /**
     * Creates new form AreasTablesForm
     */
    // ====== BACKING DATA & MODELS ======
    // JList dùng String để hiển thị; object thật giữ ở backing list
private final DefaultListModel<String> areaModel = new DefaultListModel<>();
private final List<AreaItem> areaBacking = new ArrayList<>();

private static final String[] STATUSES = {"EMPTY","ORDERED","UNAVAILABLE"};

    private static class AreaItem {
        String id, code, name; boolean active;
        AreaItem(String id, String code, String name, boolean active){
            this.id = id; this.code = code; this.name = name; this.active = active;
        }
        @Override public String toString(){
            return code + " - " + name + (active ? "" : " (inactive)");
        }
    }
    public AreasTablesForm() {
        initComponents();
        postInit();
    }
private void postInit() {
        // model cho JList khu vực
        lstAreas.setModel(areaModel);

        // combobox Status bàn
        cboTableStatus.setModel(new DefaultComboBoxModel<>(STATUSES));

        // chọn khu → load bàn & đổ lại text field khu
        lstAreas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                AreaItem a = selectedArea();
                if (a != null) {
                    txtAreaCode.setText(a.code);
                    txtAreaName.setText(a.name);
                    chkAreaActive.setSelected(a.active);
                } else {
                    txtAreaCode.setText("");
                    txtAreaName.setText("");
                    chkAreaActive.setSelected(false);
                }
                loadTables();
            }
        });

        // chọn 1 dòng bàn → đổ field bên phải
        tblTables.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTables.getSelectedRow();
            if (r >= 0) {
                txtTableCode.setText(String.valueOf(tblTables.getValueAt(r, 1)));
                txtTableName.setText(String.valueOf(tblTables.getValueAt(r, 2)));
                String st = String.valueOf(tblTables.getValueAt(r, 3));
                cboTableStatus.setSelectedItem(st);
                Object act = tblTables.getValueAt(r, 4);
                chkTableActive.setSelected(act instanceof Boolean ? (Boolean) act : "true".equalsIgnoreCase(String.valueOf(act)));
            }
        });

        // gán handler cho các nút (nếu bạn chưa gắn trong Design)
        safeBind(btnAddArea,   e -> onAddArea());
        safeBind(btnEditArea,  e -> onEditArea());
        safeBind(btnDelArea,   e -> onDelArea());
        safeBind(btnAddTable,  e -> onAddTable());
        safeBind(btnEditTable, e -> onEditTable());
        safeBind(btnDelTable,  e -> onDelTable());

        loadAreas();
    }

    // Tránh null
    private static void safeBind(AbstractButton b, ActionListener al) {
        if (b != null) b.addActionListener(al);
    }

    // ====== LOAD KHU VỰC ======
    private void loadAreas() {
        areaModel.clear();
        areaBacking.clear();
        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                 "SELECT Id, Code, Name, IsActive FROM dbo.Areas ORDER BY Code");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AreaItem ai = new AreaItem(
                        rs.getString("Id"),
                        rs.getString("Code"),
                        rs.getString("Name"),
                        rs.getBoolean("IsActive"));
                areaBacking.add(ai);
                areaModel.addElement(ai.toString());
            }
            if (!areaBacking.isEmpty()) lstAreas.setSelectedIndex(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải Khu: " + ex.getMessage());
        }
    }

    private AreaItem selectedArea() {
        int i = lstAreas.getSelectedIndex();
        return (i >= 0 && i < areaBacking.size()) ? areaBacking.get(i) : null;
    }

    private void selectAreaById(String id) {
        for (int i = 0; i < areaBacking.size(); i++) {
            if (areaBacking.get(i).id.equals(id)) {
                lstAreas.setSelectedIndex(i);
                return;
            }
        }
    }

    // ====== LOAD BÀN THEO KHU ======
    private void loadTables() {
        AreaItem a = selectedArea();
        if (a == null) {
            tblTables.setModel(emptyTableModel());
            return;
        }
        List<Object[]> rows = new ArrayList<>();
        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT Id, Code, Name, Status, IsActive " +
                     "FROM dbo.CafeTables WHERE AreaId=? ORDER BY Code")) {
            ps.setString(1, a.id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                            rs.getString("Id"),
                            rs.getString("Code"),
                            rs.getString("Name"),
                            rs.getString("Status"),
                            rs.getBoolean("IsActive")
                    });
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi tải Bàn: " + ex.getMessage());
        }
        String[] h = {"Id", "Code", "Name", "Status", "Active"};
        tblTables.setModel(tableModel(h, rows));
        // Ẩn cột Id (nếu muốn)
        if (tblTables.getColumnModel().getColumnCount() > 0) {
            tblTables.getColumnModel().getColumn(0).setMinWidth(0);
            tblTables.getColumnModel().getColumn(0).setMaxWidth(0);
        }
    }

    private String selectedTableId() {
        int r = tblTables.getSelectedRow();
        if (r < 0) return null;
        Object v = tblTables.getValueAt(r, 0);
        return (v == null) ? null : String.valueOf(v);
    }

    // ====== CRUD KHU VỰC ======
    private void onAddArea() {
        String code = txtAreaCode.getText().trim();
        String name = txtAreaName.getText().trim();
        boolean active = chkAreaActive.isSelected();

        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập mã & tên khu.");
            return;
        }
        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO dbo.Areas(Code,Name,IsActive) VALUES(?,?,?)",
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setBoolean(3, active);
            ps.executeUpdate();

            String newId = null;
            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) newId = String.valueOf(gk.getObject(1));
            }
            loadAreas();
            if (newId != null) selectAreaById(newId);
            JOptionPane.showMessageDialog(this, "Đã thêm khu.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thêm được khu:\n" + ex.getMessage());
        }
    }

    private void onEditArea() {
        AreaItem a = selectedArea();
        if (a == null) { JOptionPane.showMessageDialog(this, "Chọn khu."); return; }

        String code = txtAreaCode.getText().trim();
        String name = txtAreaName.getText().trim();
        boolean active = chkAreaActive.isSelected();
        if (code.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mã/Tên khu không được trống.");
            return;
        }
        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE dbo.Areas SET Code=?, Name=?, IsActive=? WHERE Id=?")) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setBoolean(3, active);
            ps.setString(4, a.id);
            ps.executeUpdate();
            loadAreas();
            selectAreaById(a.id);
            JOptionPane.showMessageDialog(this, "Đã sửa khu.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không sửa được khu:\n" + ex.getMessage());
        }
    }

    private void onDelArea() {
        AreaItem a = selectedArea();
        if (a == null) { JOptionPane.showMessageDialog(this, "Chọn khu."); return; }

        if (JOptionPane.showConfirmDialog(this, "Xoá khu " + a.code + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection cn = ConnectDB.getConnection();
                 PreparedStatement ps = cn.prepareStatement("DELETE FROM dbo.Areas WHERE Id=?")) {
                ps.setString(1, a.id);
                ps.executeUpdate();
                loadAreas();
                JOptionPane.showMessageDialog(this, "Đã xoá khu.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Không xoá được khu (có bàn/đơn tham chiếu?):\n" + ex.getMessage());
            }
        }
    }

    // ====== CRUD BÀN ======
    private void onAddTable() {
        AreaItem a = selectedArea();
        if (a == null) { JOptionPane.showMessageDialog(this, "Chọn khu."); return; }

        String code = txtTableCode.getText().trim();
        String name = txtTableName.getText().trim();
        String status = String.valueOf(cboTableStatus.getSelectedItem());
        boolean active = chkTableActive.isSelected();

        if (code.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập mã bàn."); return; }

        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "INSERT INTO dbo.CafeTables(AreaId, Code, Name, Status, IsActive) VALUES(?,?,?,?,?)")) {
            ps.setString(1, a.id);
            ps.setString(2, code);
            ps.setString(3, name);
            ps.setString(4, status);
            ps.setBoolean(5, active);
            ps.executeUpdate();
            loadTables();
            JOptionPane.showMessageDialog(this, "Đã thêm bàn.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thêm được bàn:\n" + ex.getMessage());
        }
    }

    private void onEditTable() {
        String id = selectedTableId();
        if (id == null) { JOptionPane.showMessageDialog(this, "Chọn bàn."); return; }

        int r = tblTables.getSelectedRow();
        String code   = txtTableCode.getText().trim().isEmpty() ? String.valueOf(tblTables.getValueAt(r,1)) : txtTableCode.getText().trim();
        String name   = txtTableName.getText().trim().isEmpty() ? String.valueOf(tblTables.getValueAt(r,2)) : txtTableName.getText().trim();
        String status = String.valueOf(cboTableStatus.getSelectedItem());
        boolean active = chkTableActive.isSelected();

        try (Connection cn = ConnectDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "UPDATE dbo.CafeTables SET Code=?, Name=?, Status=?, IsActive=? WHERE Id=?")) {
            ps.setString(1, code);
            ps.setString(2, name);
            ps.setString(3, status);
            ps.setBoolean(4, active);
            ps.setString(5, id);
            ps.executeUpdate();
            loadTables();
            JOptionPane.showMessageDialog(this, "Đã sửa bàn.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không sửa được bàn:\n" + ex.getMessage());
        }
    }

    private void onDelTable() {
        String id = selectedTableId();
        if (id == null) { JOptionPane.showMessageDialog(this, "Chọn bàn."); return; }

        if (JOptionPane.showConfirmDialog(this, "Xoá bàn đã chọn?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try (Connection cn = ConnectDB.getConnection();
                 PreparedStatement ps = cn.prepareStatement("DELETE FROM dbo.CafeTables WHERE Id=?")) {
                ps.setString(1, id);
                ps.executeUpdate();
                loadTables();
                JOptionPane.showMessageDialog(this, "Đã xoá bàn.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Không xoá được bàn (đang có Order/Invoice?):\n" + ex.getMessage());
            }
        }
    }

    // ====== TABLE MODEL TRỢ GIÚP ======
    private static DefaultTableModel emptyTableModel() {
        return tableModel(new String[]{"Id","Code","Name","Status","Active"}, new ArrayList<>());
    }

    private static DefaultTableModel tableModel(String[] headers, List<Object[]> rows) {
        DefaultTableModel m = new DefaultTableModel(null, headers) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return (columnIndex == 4) ? Boolean.class : String.class;
            }
        };
        for (Object[] row : rows) m.addRow(row);
        return m;
    }    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlRoot = new javax.swing.JPanel();
        pnlleft = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        txtAreaName = new javax.swing.JTextField();
        chkAreaActive = new javax.swing.JCheckBox();
        btnAddArea = new javax.swing.JButton();
        btnEditArea = new javax.swing.JButton();
        btnDelArea = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtAreaCode = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        Scrollpane1 = new javax.swing.JScrollPane();
        lstAreas = new javax.swing.JList<>();
        pnlRight = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTables = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        chkTableActive = new javax.swing.JCheckBox();
        btnAddTable = new javax.swing.JButton();
        btnEditTable = new javax.swing.JButton();
        btnDelTable = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtTableCode = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtTableName = new javax.swing.JTextField();
        cboTableStatus = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        pnlRoot.setLayout(new java.awt.GridLayout(1, 0));

        pnlleft.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        txtAreaName.setText("Name");
        txtAreaName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAreaNameActionPerformed(evt);
            }
        });

        chkAreaActive.setText("Active");

        btnAddArea.setText("Thêm");
        btnAddArea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddAreaActionPerformed(evt);
            }
        });

        btnEditArea.setText("Sửa");
        btnEditArea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditAreaActionPerformed(evt);
            }
        });

        btnDelArea.setText("Xóa");
        btnDelArea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelAreaActionPerformed(evt);
            }
        });

        jLabel1.setText("Mã khu");

        txtAreaCode.setText("Code");
        txtAreaCode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAreaCodeActionPerformed(evt);
            }
        });

        jLabel2.setText("Tên khu");

        jLabel3.setText("Active khu");

        lstAreas.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        Scrollpane1.setViewportView(lstAreas);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnAddArea)
                        .addGap(20, 20, 20)
                        .addComponent(btnEditArea)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtAreaCode, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtAreaName, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(chkAreaActive))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnDelArea)
                        .addGap(43, 43, 43))))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(Scrollpane1, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addComponent(Scrollpane1, javax.swing.GroupLayout.PREFERRED_SIZE, 288, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(txtAreaCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtAreaName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGap(29, 29, 29))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel3)
                        .addComponent(chkAreaActive)))
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnAddArea)
                        .addComponent(btnEditArea))
                    .addComponent(btnDelArea))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlleft.add(jPanel2, java.awt.BorderLayout.PAGE_START);

        pnlRoot.add(pnlleft);

        pnlRight.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        pnlRight.setLayout(new java.awt.BorderLayout());

        tblTables.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblTables);

        pnlRight.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        chkTableActive.setText("Active");

        btnAddTable.setText("Thêm");
        btnAddTable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddTableActionPerformed(evt);
            }
        });

        btnEditTable.setText("Sửa");
        btnEditTable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditTableActionPerformed(evt);
            }
        });

        btnDelTable.setText("Xóa");
        btnDelTable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelTableActionPerformed(evt);
            }
        });

        jLabel7.setText("Mã bàn");

        txtTableCode.setText("Code");

        jLabel8.setText("Tên bàn");

        jLabel9.setText("Active bàn");

        txtTableName.setText("Name");
        txtTableName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTableNameActionPerformed(evt);
            }
        });

        cboTableStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "EMPTY", "ORDERED", "UNAVAILABLE" }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTableCode, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(chkTableActive))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtTableName, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(btnAddTable)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnEditTable)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnDelTable)
                        .addGap(57, 57, 57))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(cboTableStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtTableCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTableName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(cboTableStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(chkTableActive))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 25, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddTable)
                    .addComponent(btnEditTable)
                    .addComponent(btnDelTable)))
        );

        pnlRight.add(jPanel1, java.awt.BorderLayout.PAGE_END);

        pnlRoot.add(pnlRight);

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel4.setText("Quản Lý Khu Vực & Bàn");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pnlRoot, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(201, 201, 201))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel4)
                .addGap(32, 32, 32)
                .addComponent(pnlRoot, javax.swing.GroupLayout.DEFAULT_SIZE, 420, Short.MAX_VALUE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtAreaNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAreaNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAreaNameActionPerformed

    private void txtTableNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTableNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTableNameActionPerformed

    private void btnAddTableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddTableActionPerformed
        onAddTable();
    }//GEN-LAST:event_btnAddTableActionPerformed

    private void txtAreaCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAreaCodeActionPerformed
        
    }//GEN-LAST:event_txtAreaCodeActionPerformed

    private void btnAddAreaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddAreaActionPerformed
        onAddArea();
    }//GEN-LAST:event_btnAddAreaActionPerformed

    private void btnEditAreaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditAreaActionPerformed
        onEditArea();
    }//GEN-LAST:event_btnEditAreaActionPerformed

    private void btnDelAreaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelAreaActionPerformed
        onDelArea();
    }//GEN-LAST:event_btnDelAreaActionPerformed

    private void btnEditTableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditTableActionPerformed
        onEditTable();
    }//GEN-LAST:event_btnEditTableActionPerformed

    private void btnDelTableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelTableActionPerformed
        onDelTable();
    }//GEN-LAST:event_btnDelTableActionPerformed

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
            java.util.logging.Logger.getLogger(AreasTablesForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AreasTablesForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AreasTablesForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AreasTablesForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AreasTablesForm().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JScrollPane Scrollpane1;
    private javax.swing.JButton btnAddArea;
    private javax.swing.JButton btnAddTable;
    private javax.swing.JButton btnDelArea;
    private javax.swing.JButton btnDelTable;
    private javax.swing.JButton btnEditArea;
    private javax.swing.JButton btnEditTable;
    private javax.swing.JComboBox<String> cboTableStatus;
    private javax.swing.JCheckBox chkAreaActive;
    private javax.swing.JCheckBox chkTableActive;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JList<String> lstAreas;
    private javax.swing.JPanel pnlRight;
    private javax.swing.JPanel pnlRoot;
    private javax.swing.JPanel pnlleft;
    private javax.swing.JTable tblTables;
    private javax.swing.JTextField txtAreaCode;
    private javax.swing.JTextField txtAreaName;
    private javax.swing.JTextField txtTableCode;
    private javax.swing.JTextField txtTableName;
    // End of variables declaration//GEN-END:variables
}
