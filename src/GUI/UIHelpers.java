package GUI;
import javax.swing.table.DefaultTableModel;

public class UIHelpers {
  public static DefaultTableModel model(String[] h, Object[][] r){
    return new DefaultTableModel(r, h){
      @Override public boolean isCellEditable(int row,int col){ return false; }
    };
  }
}
