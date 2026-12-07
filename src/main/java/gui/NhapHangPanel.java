package gui;

import dao.NhaCungCapDAO;
import dao.PhieuNhapDAO;
import dao.VanPhongPhamDAO;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class NhapHangPanel extends JPanel {

    private final TaiKhoan taiKhoan;
    private final NhaCungCapDAO nccDAO = new NhaCungCapDAO();
    private final VanPhongPhamDAO vppDAO = new VanPhongPhamDAO();
    private final PhieuNhapDAO pnDAO = new PhieuNhapDAO();

    private JComboBox<NhaCungCap> cboNCC;
    private JComboBox<VanPhongPham> cboVPP;
    private JTextField txtSoLuong, txtGiaNhap;
    private JLabel lblTongNhap;
    private DefaultTableModel modelTam, modelLichSu;
    private final List<ChiTietPhieuNhap> dsNhapTam = new ArrayList<>();

    public NhapHangPanel(TaiKhoan tk) {
        this.taiKhoan = tk;
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Trái: Lập phiếu nhập mới
        JPanel left = new JPanel(new BorderLayout(8, 8));
        left.setBackground(Color.WHITE);
        left.setBorder(BorderFactory.createTitledBorder("LẬP PHIẾU NHẬP HÀNG TỪ NHÀ CUNG CẤP"));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 6));
        form.setBackground(Color.WHITE);
        cboNCC = new JComboBox<>();
        cboVPP = new JComboBox<>();
        txtSoLuong = new JTextField("10");
        txtGiaNhap = new JTextField();

        form.add(new JLabel("Nhà cung cấp:")); form.add(cboNCC);
        form.add(new JLabel("Sản phẩm VPP:")); form.add(cboVPP);
        form.add(new JLabel("Số lượng nhập:")); form.add(txtSoLuong);
        form.add(new JLabel("Đơn giá nhập mới:")); form.add(txtGiaNhap);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        addRow.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm vào phiếu", UIStyle.PRIMARY);
        JButton btnXoaDong = UIStyle.createButton("Xóa dòng", UIStyle.DANGER);
        addRow.add(btnThem); addRow.add(btnXoaDong);

        JPanel northLeft = new JPanel(new BorderLayout());
        northLeft.add(form, BorderLayout.CENTER);
        northLeft.add(addRow, BorderLayout.SOUTH);
        left.add(northLeft, BorderLayout.NORTH);

        modelTam = new DefaultTableModel(new String[]{"Mã VPP", "Tên sản phẩm", "SL", "Giá nhập", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTam = new JTable(modelTam);
        UIStyle.styleTable(tblTam);
        left.add(new JScrollPane(tblTam), BorderLayout.CENTER);

        JPanel southLeft = new JPanel(new BorderLayout(8, 8));
        southLeft.setBackground(Color.WHITE);
        lblTongNhap = new JLabel("Tổng tiền phiếu nhập: 0 đ");
        lblTongNhap.setFont(UIStyle.FONT_TITLE);
        lblTongNhap.setForeground(UIStyle.DANGER);
        JButton btnLuuPN = UIStyle.createButton("XÁC NHẬN NHẬP KHO", UIStyle.SUCCESS);
        southLeft.add(lblTongNhap, BorderLayout.WEST);
        southLeft.add(btnLuuPN, BorderLayout.EAST);
        left.add(southLeft, BorderLayout.SOUTH);
        add(left);

        // Phải: Lịch sử phiếu nhập
        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBackground(Color.WHITE);
        right.setBorder(BorderFactory.createTitledBorder("LỊCH SỬ PHIẾU NHẬP KHO"));
        modelLichSu = new DefaultTableModel(new String[]{"Mã PN", "Ngày nhập", "Nhà cung cấp", "Người nhập", "Tổng tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblLS = new JTable(modelLichSu);
        UIStyle.styleTable(tblLS);
        right.add(new JScrollPane(tblLS), BorderLayout.CENTER);
        add(right);

        // Sự kiện
        cboVPP.addActionListener(e -> {
            VanPhongPham v = (VanPhongPham) cboVPP.getSelectedItem();
            if (v != null) txtGiaNhap.setText(String.valueOf((long) v.getGiaNhap()));
        });
        btnThem.addActionListener(e -> {
            VanPhongPham v = (VanPhongPham) cboVPP.getSelectedItem();
            if (v == null) return;
            try {
                int sl = Integer.parseInt(txtSoLuong.getText().trim());
                double gia = Double.parseDouble(txtGiaNhap.getText().trim());
                if (sl <= 0 || gia <= 0) throw new NumberFormatException();
                dsNhapTam.add(new ChiTietPhieuNhap(null, v.getMaVPP(), v.getTenVPP(), v.getDonViTinh(), sl, gia));
                refreshTam();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số lượng và giá nhập phải là số dương!");
            }
        });
        btnXoaDong.addActionListener(e -> {
            int r = tblTam.getSelectedRow();
            if (r >= 0) { dsNhapTam.remove(r); refreshTam(); }
        });
        btnLuuPN.addActionListener(e -> {
            if (dsNhapTam.isEmpty()) return;
            PhieuNhap pn = new PhieuNhap();
            pn.setMaNCC(((NhaCungCap) cboNCC.getSelectedItem()).getMaNCC());
            pn.setMaNV(taiKhoan.getMaNV());
            double tong = 0;
            for (ChiTietPhieuNhap ct : dsNhapTam) tong += ct.getThanhTien();
            pn.setTongTien(tong);
            try {
                String maPN = pnDAO.taoPhieuNhap(pn, dsNhapTam);
                JOptionPane.showMessageDialog(this, "Nhập kho thành công! Mã phiếu: " + maPN);
                dsNhapTam.clear();
                refreshTam();
                reloadData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Lỗi nhập kho: " + ex.getMessage());
            }
        });

        reloadData();
    }

    public void reloadData() {
        cboNCC.removeAllItems();
        for (NhaCungCap ncc : nccDAO.getAll()) cboNCC.addItem(ncc);

        cboVPP.removeAllItems();
        for (VanPhongPham v : vppDAO.getAll()) cboVPP.addItem(v);

        modelLichSu.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        for (PhieuNhap pn : pnDAO.getAll()) {
            modelLichSu.addRow(new Object[]{pn.getMaPN(), sdf.format(pn.getNgayNhap()), pn.getTenNCC(), pn.getTenNV(), UIStyle.formatMoney(pn.getTongTien())});
        }
    }

    private void refreshTam() {
        modelTam.setRowCount(0);
        double tong = 0;
        for (ChiTietPhieuNhap ct : dsNhapTam) {
            tong += ct.getThanhTien();
            modelTam.addRow(new Object[]{ct.getMaVPP(), ct.getTenVPP(), ct.getSoLuong(), UIStyle.formatMoney(ct.getDonGiaNhap()), UIStyle.formatMoney(ct.getThanhTien())});
        }
        lblTongNhap.setText("Tổng tiền phiếu nhập: " + UIStyle.formatMoney(tong));
    }
}