package gui;

import dao.HoaDonDAO;
import java.awt.*;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.ChiTietHoaDon;
import model.HoaDon;
import util.UIStyle;

public class HoaDonPanel extends JPanel {

    private final HoaDonDAO hdDAO = new HoaDonDAO();
    private JTextField txtTuNgay, txtDenNgay;
    private JTable tblHD, tblCT;
    private DefaultTableModel modelHD, modelCT;
    private JTextArea txtHoaDonIn;
    private List<HoaDon> dsHD;

    public HoaDonPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filter.setBackground(Color.WHITE);
        txtTuNgay = new JTextField(LocalDate.now().minusDays(30).toString(), 10);
        txtDenNgay = new JTextField(LocalDate.now().toString(), 10);
        JButton btnLoc = UIStyle.createButton("Lọc Hóa Đơn", UIStyle.PRIMARY);
        JButton btnXuatTxt = UIStyle.createButton("Xuất File Hóa Đơn (.txt)", UIStyle.SUCCESS);
        filter.add(new JLabel("Từ ngày (yyyy-MM-dd):")); filter.add(txtTuNgay);
        filter.add(new JLabel("Đến ngày:")); filter.add(txtDenNgay);
        filter.add(btnLoc); filter.add(btnXuatTxt);
        add(filter, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.62);

        JPanel left = new JPanel(new GridLayout(2, 1, 8, 8));
        modelHD = new DefaultTableModel(new String[]{"Mã HD", "Ngày lập", "Nhân viên", "Khách hàng", "Tổng tiền", "Giảm giá", "Thanh toán", "PTTT"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblHD = new JTable(modelHD);
        UIStyle.styleTable(tblHD);

        modelCT = new DefaultTableModel(new String[]{"Mã VPP", "Tên văn phòng phẩm", "ĐVT", "Đơn giá", "Số lượng", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCT = new JTable(modelCT);
        UIStyle.styleTable(tblCT);

        left.add(new JScrollPane(tblHD));
        left.add(new JScrollPane(tblCT));
        split.setLeftComponent(left);

        txtHoaDonIn = new JTextArea();
        txtHoaDonIn.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtHoaDonIn.setEditable(false);
        txtHoaDonIn.setBorder(BorderFactory.createTitledBorder("BẢN XEM TRƯỚC IN HÓA ĐƠN"));
        split.setRightComponent(new JScrollPane(txtHoaDonIn));
        add(split, BorderLayout.CENTER);

        btnLoc.addActionListener(e -> loadHoaDon());
        tblHD.getSelectionModel().addListSelectionListener(e -> {
            int r = tblHD.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0 && dsHD != null) {
                hienThiChiTietVaIn(dsHD.get(r));
            }
        });
        btnXuatTxt.addActionListener(e -> {
            if (txtHoaDonIn.getText().isEmpty()) return;
            int r = tblHD.getSelectedRow();
            String fileName = "HoaDon_" + dsHD.get(r).getMaHD() + ".txt";
            try (FileWriter fw = new FileWriter(fileName)) {
                fw.write(txtHoaDonIn.getText());
                JOptionPane.showMessageDialog(this, "Đã xuất hóa đơn ra tệp: " + fileName);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + ex.getMessage());
            }
        });

        loadHoaDon();
    }

    public void loadHoaDon() {
        modelHD.setRowCount(0);
        modelCT.setRowCount(0);
        txtHoaDonIn.setText("");
        dsHD = hdDAO.getByDateRange(txtTuNgay.getText().trim(), txtDenNgay.getText().trim());
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (HoaDon hd : dsHD) {
            modelHD.addRow(new Object[]{
                hd.getMaHD(), sdf.format(hd.getNgayLap()), hd.getTenNV(), hd.getTenKH(),
                UIStyle.formatMoney(hd.getTongTien()), UIStyle.formatMoney(hd.getGiamGia()),
                UIStyle.formatMoney(hd.getThanhToan()), hd.getPhuongThucThanhToan()
            });
        }
    }

    private void hienThiChiTietVaIn(HoaDon hd) {
        modelCT.setRowCount(0);
        List<ChiTietHoaDon> list = hdDAO.getChiTietByMaHD(hd.getMaHD());
        StringBuilder sb = new StringBuilder();
        sb.append("===========================================\n");
        sb.append("      CỬA HÀNG VĂN PHÒNG PHẨM SAO MAI      \n");
        sb.append("===========================================\n");
        sb.append("Mã hóa đơn : ").append(hd.getMaHD()).append("\n");
        sb.append("Ngày lập   : ").append(new SimpleDateFormat("dd/MM/yyyy HH:mm").format(hd.getNgayLap())).append("\n");
        sb.append("Thu ngân   : ").append(hd.getTenNV()).append("\n");
        sb.append("Khách hàng : ").append(hd.getTenKH()).append("\n");
        sb.append("Thanh toán : ").append(hd.getPhuongThucThanhToan()).append("\n");
        sb.append("-------------------------------------------\n");
        sb.append(String.format("%-20s %4s %15s\n", "Sản phẩm", "SL", "Thành tiền"));
        sb.append("-------------------------------------------\n");

        for (ChiTietHoaDon ct : list) {
            modelCT.addRow(new Object[]{
                ct.getMaVPP(), ct.getTenVPP(), ct.getDonViTinh(),
                UIStyle.formatMoney(ct.getDonGia()), ct.getSoLuong(), UIStyle.formatMoney(ct.getThanhTien())
            });
            String ten = ct.getTenVPP().length() > 20 ? ct.getTenVPP().substring(0, 17) + "..." : ct.getTenVPP();
            sb.append(String.format("%-20s %4d %15s\n", ten, ct.getSoLuong(), UIStyle.formatMoney(ct.getThanhTien())));
        }
        sb.append("-------------------------------------------\n");
        sb.append("Tổng cộng  : ").append(UIStyle.formatMoney(hd.getTongTien())).append("\n");
        sb.append("Giảm giá   : ").append(UIStyle.formatMoney(hd.getGiamGia())).append("\n");
        sb.append("THANH TOÁN : ").append(UIStyle.formatMoney(hd.getThanhToan())).append("\n");
        sb.append("===========================================\n");
        sb.append("       CẢM ƠN QUÝ KHÁCH VÀ HẸN GẶP LẠI!    \n");
        txtHoaDonIn.setText(sb.toString());
    }
}