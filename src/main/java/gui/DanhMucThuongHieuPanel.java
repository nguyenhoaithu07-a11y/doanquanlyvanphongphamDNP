package gui;

import dao.DanhMucDAO;
import dao.ThuongHieuDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.DanhMuc;
import model.ThuongHieu;
import util.UIStyle;

public class DanhMucThuongHieuPanel extends JPanel {

    private final DanhMucDAO dmDAO = new DanhMucDAO();
    private final ThuongHieuDAO thDAO = new ThuongHieuDAO();
    private DefaultTableModel modelDM, modelTH;
    private JTable tblDM, tblTH;
    private JTextField txtTenDM, txtTenTH, txtQuocGia;

    public DanhMucThuongHieuPanel() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Bảng Danh mục
        JPanel pDM = new JPanel(new BorderLayout(8, 8));
        pDM.setBackground(Color.WHITE);
        pDM.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ DANH MỤC VĂN PHÒNG PHẨM"));

        JPanel topDM = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        topDM.setBackground(Color.WHITE);
        txtTenDM = new JTextField(14);
        JButton btnThemDM = UIStyle.createButton("Thêm", UIStyle.SUCCESS);
        JButton btnSuaDM = UIStyle.createButton("Sửa", UIStyle.WARNING);
        JButton btnXoaDM = UIStyle.createButton("Xóa", UIStyle.DANGER);
        topDM.add(new JLabel("Tên DM:")); topDM.add(txtTenDM);
        topDM.add(btnThemDM); topDM.add(btnSuaDM); topDM.add(btnXoaDM);
        pDM.add(topDM, BorderLayout.NORTH);

        modelDM = new DefaultTableModel(new String[]{"Mã DM", "Tên danh mục"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblDM = new JTable(modelDM);
        UIStyle.styleTable(tblDM);
        pDM.add(new JScrollPane(tblDM), BorderLayout.CENTER);
        add(pDM);

        // Bảng Thương hiệu
        JPanel pTH = new JPanel(new BorderLayout(8, 8));
        pTH.setBackground(Color.WHITE);
        pTH.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ THƯƠNG HIỆU"));

        JPanel topTH = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        topTH.setBackground(Color.WHITE);
        txtTenTH = new JTextField(10);
        txtQuocGia = new JTextField("Việt Nam", 8);
        JButton btnThemTH = UIStyle.createButton("Thêm", UIStyle.SUCCESS);
        JButton btnSuaTH = UIStyle.createButton("Sửa", UIStyle.WARNING);
        JButton btnXoaTH = UIStyle.createButton("Xóa", UIStyle.DANGER);
        topTH.add(new JLabel("Tên TH:")); topTH.add(txtTenTH);
        topTH.add(new JLabel("Quốc gia:")); topTH.add(txtQuocGia);
        topTH.add(btnThemTH); topTH.add(btnSuaTH); topTH.add(btnXoaTH);
        pTH.add(topTH, BorderLayout.NORTH);

        modelTH = new DefaultTableModel(new String[]{"Mã TH", "Tên thương hiệu", "Quốc gia"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblTH = new JTable(modelTH);
        UIStyle.styleTable(tblTH);
        pTH.add(new JScrollPane(tblTH), BorderLayout.CENTER);
        add(pTH);

        // Sự kiện Danh mục
        tblDM.getSelectionModel().addListSelectionListener(e -> {
            int r = tblDM.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) txtTenDM.setText(modelDM.getValueAt(r, 1).toString());
        });
        btnThemDM.addActionListener(e -> {
            if (txtTenDM.getText().trim().isEmpty()) return;
            if (dmDAO.insert(txtTenDM.getText().trim())) { txtTenDM.setText(""); loadData(); }
        });
        btnSuaDM.addActionListener(e -> {
            int r = tblDM.getSelectedRow();
            if (r >= 0 && dmDAO.update(new DanhMuc(modelDM.getValueAt(r, 0).toString(), txtTenDM.getText().trim()))) {
                txtTenDM.setText(""); loadData();
            }
        });
        btnXoaDM.addActionListener(e -> {
            int r = tblDM.getSelectedRow();
            if (r < 0) return;
            String ma = modelDM.getValueAt(r, 0).toString();
            if (dmDAO.isInUse(ma)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa danh mục đang có sản phẩm!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (dmDAO.delete(ma)) { txtTenDM.setText(""); loadData(); }
        });

        // Sự kiện Thương hiệu
        tblTH.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTH.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                txtTenTH.setText(modelTH.getValueAt(r, 1).toString());
                txtQuocGia.setText(modelTH.getValueAt(r, 2).toString());
            }
        });
        btnThemTH.addActionListener(e -> {
            if (txtTenTH.getText().trim().isEmpty()) return;
            if (thDAO.insert(txtTenTH.getText().trim(), txtQuocGia.getText().trim())) { txtTenTH.setText(""); loadData(); }
        });
        btnSuaTH.addActionListener(e -> {
            int r = tblTH.getSelectedRow();
            if (r >= 0 && thDAO.update(new ThuongHieu(modelTH.getValueAt(r, 0).toString(), txtTenTH.getText().trim(), txtQuocGia.getText().trim()))) {
                txtTenTH.setText(""); loadData();
            }
        });
        btnXoaTH.addActionListener(e -> {
            int r = tblTH.getSelectedRow();
            if (r < 0) return;
            String ma = modelTH.getValueAt(r, 0).toString();
            if (thDAO.isInUse(ma)) {
                JOptionPane.showMessageDialog(this, "Không thể xóa thương hiệu đang có sản phẩm!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (thDAO.delete(ma)) { txtTenTH.setText(""); loadData(); }
        });

        loadData();
    }

    public void loadData() {
        modelDM.setRowCount(0);
        for (DanhMuc dm : dmDAO.getAll()) modelDM.addRow(new Object[]{dm.getMaDM(), dm.getTenDM()});

        modelTH.setRowCount(0);
        for (ThuongHieu th : thDAO.getAll()) modelTH.addRow(new Object[]{th.getMaTH(), th.getTenTH(), th.getQuocGia()});
    }
}