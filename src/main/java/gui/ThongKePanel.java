package gui;

import dao.ThongKeDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import util.UIStyle;

public class ThongKePanel extends JPanel {

    private final ThongKeDAO tkDAO = new ThongKeDAO();
    private JComboBox<String> cboLoai;
    private DefaultTableModel modelDT, modelTop, modelDM;

    public ThongKePanel() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Trái: Doanh thu & Lợi nhuận
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(Color.WHITE);
        left.setBorder(BorderFactory.createTitledBorder("THỐNG KÊ DOANH THU & LỢI NHUẬN"));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(Color.WHITE);
        cboLoai = new JComboBox<>(new String[]{"Theo Ngày", "Theo Tháng", "Theo Năm"});
        JButton btnXem = UIStyle.createButton("Xem thống kê", UIStyle.PRIMARY);
        top.add(new JLabel("Kỳ báo cáo:")); top.add(cboLoai); top.add(btnXem);
        left.add(top, BorderLayout.NORTH);

        modelDT = new DefaultTableModel(new String[]{"Thời gian", "Số HĐ", "Doanh thu", "Tiền vốn", "Lợi nhuận"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblDT = new JTable(modelDT);
        UIStyle.styleTable(tblDT);
        left.add(new JScrollPane(tblDT), BorderLayout.CENTER);
        add(left);

        // Phải: Top bán chạy + Thống kê theo danh mục
        JPanel right = new JPanel(new GridLayout(2, 1, 8, 8));
        right.setBackground(UIStyle.BG_MAIN);

        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBackground(Color.WHITE);
        pTop.setBorder(BorderFactory.createTitledBorder("TOP VĂN PHÒNG PHẨM BÁN CHẠY"));
        modelTop = new DefaultTableModel(new String[]{"Mã VPP", "Tên sản phẩm", "Danh mục", "Đã bán", "Doanh thu"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTop = new JTable(modelTop);
        UIStyle.styleTable(tblTop);
        pTop.add(new JScrollPane(tblTop), BorderLayout.CENTER);

        JPanel pDM = new JPanel(new BorderLayout());
        pDM.setBackground(Color.WHITE);
        pDM.setBorder(BorderFactory.createTitledBorder("DOANH THU THEO DANH MỤC"));
        modelDM = new DefaultTableModel(new String[]{"Mã DM", "Tên danh mục", "Số SP", "SL đã bán", "Doanh thu"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblDM = new JTable(modelDM);
        UIStyle.styleTable(tblDM);
        pDM.add(new JScrollPane(tblDM), BorderLayout.CENTER);

        right.add(pTop);
        right.add(pDM);
        add(right);

        btnXem.addActionListener(e -> loadDoanhThu());
        loadThongKe();
    }

    public void loadThongKe() {
        loadDoanhThu();
        modelTop.setRowCount(0);
        for (Object[] r : tkDAO.getTopBanChay()) {
            modelTop.addRow(new Object[]{r[0], r[1], r[2], r[3], UIStyle.formatMoney((double) r[4])});
        }
        modelDM.setRowCount(0);
        for (Object[] r : tkDAO.getThongKeTheoDanhMuc()) {
            modelDM.addRow(new Object[]{r[0], r[1], r[2], r[3], UIStyle.formatMoney((double) r[4])});
        }
    }

    private void loadDoanhThu() {
        modelDT.setRowCount(0);
        int idx = cboLoai.getSelectedIndex();
        String loai = idx == 0 ? "NGAY" : (idx == 1 ? "THANG" : "NAM");
        for (Object[] r : tkDAO.getDoanhThuLoiNhuan(loai)) {
            modelDT.addRow(new Object[]{
                r[0], r[1],
                UIStyle.formatMoney((double) r[2]),
                UIStyle.formatMoney((double) r[3]),
                UIStyle.formatMoney((double) r[4])
            });
        }
    }
}