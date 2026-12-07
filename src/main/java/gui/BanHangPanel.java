package gui;

import dao.HoaDonDAO;
import dao.KhachHangDAO;
import dao.KhuyenMaiDAO;
import dao.VanPhongPhamDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.UIStyle;

public class BanHangPanel extends JPanel {

    private final TaiKhoan taiKhoan;
    private final VanPhongPhamDAO vppDAO = new VanPhongPhamDAO();
    private final KhachHangDAO khDAO = new KhachHangDAO();
    private final KhuyenMaiDAO kmDAO = new KhuyenMaiDAO();
    private final HoaDonDAO hdDAO = new HoaDonDAO();

    private JTextField txtTimSP, txtSoLuong, txtTienKhachDua;
    private JTable tblSanPham, tblGioHang;
    private DefaultTableModel modelSP, modelGio;
    private JComboBox<KhachHang> cboKhachHang;
    private JComboBox<KhuyenMai> cboKhuyenMai;
    private JComboBox<String> cboPTTT;
    private JLabel lblTongTien, lblGiamGia, lblThanhToan, lblTienThua;

    private List<VanPhongPham> dsVPP = new ArrayList<>();
    private final List<ChiTietHoaDon> gioHang = new ArrayList<>();

    public BanHangPanel(TaiKhoan tk) {
        this.taiKhoan = tk;
        initComponents();
        reloadData();
    }

    private void initComponents() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ==================== BÊN TRÁI: DANH SÁCH VĂN PHÒNG PHẨM ====================
        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createTitledBorder(null, "DANH SÁCH VĂN PHÒNG PHẨM",
                TitledBorder.LEFT, TitledBorder.TOP, UIStyle.FONT_TITLE, UIStyle.PRIMARY_DARK));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        searchBar.setBackground(Color.WHITE);
        txtTimSP = new JTextField(16);
        JButton btnTim = UIStyle.createButton("Tìm kiếm", UIStyle.PRIMARY);
        JButton btnReset = UIStyle.createButton("Tất cả", new Color(100, 116, 139));
        searchBar.add(new JLabel("Mã / Tên SP:"));
        searchBar.add(txtTimSP);
        searchBar.add(btnTim);
        searchBar.add(btnReset);
        leftPanel.add(searchBar, BorderLayout.NORTH);

        modelSP = new DefaultTableModel(new String[]{"Mã VPP", "Tên sản phẩm", "ĐVT", "Giá bán", "Tồn kho"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSanPham = new JTable(modelSP);
        UIStyle.styleTable(tblSanPham);
        leftPanel.add(new JScrollPane(tblSanPham), BorderLayout.CENTER);

        JPanel addBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        addBar.setBackground(Color.WHITE);
        txtSoLuong = new JTextField("1", 5);
        JButton btnThemGio = UIStyle.createButton("Thêm Vào Giỏ >>", UIStyle.SUCCESS);
        addBar.add(new JLabel("Số lượng:"));
        addBar.add(txtSoLuong);
        addBar.add(btnThemGio);
        leftPanel.add(addBar, BorderLayout.SOUTH);
        add(leftPanel);

        // ==================== BÊN PHẢI: GIỎ HÀNG & THANH TOÁN ====================
        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createTitledBorder(null, "GIỎ HÀNG & THANH TOÁN",
                TitledBorder.LEFT, TitledBorder.TOP, UIStyle.FONT_TITLE, UIStyle.PRIMARY_DARK));

        modelGio = new DefaultTableModel(new String[]{"Mã VPP", "Tên sản phẩm", "ĐVT", "Đơn giá", "SL", "Thành tiền"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblGioHang = new JTable(modelGio);
        UIStyle.styleTable(tblGioHang);
        rightPanel.add(new JScrollPane(tblGioHang), BorderLayout.CENTER);

        JPanel cartActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        cartActions.setBackground(Color.WHITE);
        JButton btnSuaSL = UIStyle.createButton("Sửa SL", UIStyle.WARNING);
        JButton btnXoaDong = UIStyle.createButton("Xóa dòng", UIStyle.DANGER);
        JButton btnXoaHet = UIStyle.createButton("Làm mới giỏ", new Color(100, 116, 139));
        cartActions.add(btnSuaSL);
        cartActions.add(btnXoaDong);
        cartActions.add(btnXoaHet);

        JPanel payPanel = new JPanel(new GridLayout(8, 2, 8, 6));
        payPanel.setBackground(new Color(248, 250, 252));
        payPanel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        cboKhachHang = new JComboBox<>();
        cboKhuyenMai = new JComboBox<>();
        cboPTTT = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản", "Thẻ ngân hàng"});
        txtTienKhachDua = new JTextField("0");

        lblTongTien = new JLabel("0 đ"); lblTongTien.setFont(UIStyle.FONT_BOLD);
        lblGiamGia = new JLabel("0 đ"); lblGiamGia.setForeground(UIStyle.WARNING); lblGiamGia.setFont(UIStyle.FONT_BOLD);
        lblThanhToan = new JLabel("0 đ"); lblThanhToan.setForeground(UIStyle.DANGER); lblThanhToan.setFont(UIStyle.FONT_TITLE);
        lblTienThua = new JLabel("0 đ"); lblTienThua.setForeground(UIStyle.SUCCESS); lblTienThua.setFont(UIStyle.FONT_BOLD);

        payPanel.add(new JLabel("Khách hàng (Thường xuyên giảm thêm 5%):")); payPanel.add(cboKhachHang);
        payPanel.add(new JLabel("Chương trình khuyến mãi:")); payPanel.add(cboKhuyenMai);
        payPanel.add(new JLabel("Phương thức thanh toán:")); payPanel.add(cboPTTT);
        payPanel.add(new JLabel("Tổng tiền hàng:")); payPanel.add(lblTongTien);
        payPanel.add(new JLabel("Tổng giảm giá:")); payPanel.add(lblGiamGia);
        payPanel.add(new JLabel("KHÁCH CẦN THANH TOÁN:")); payPanel.add(lblThanhToan);
        payPanel.add(new JLabel("Tiền khách đưa:")); payPanel.add(txtTienKhachDua);
        payPanel.add(new JLabel("Tiền thừa trả khách:")); payPanel.add(lblTienThua);

        JButton btnThanhToan = UIStyle.createButton("THANH TOÁN & LẬP HÓA ĐƠN", UIStyle.PRIMARY);
        btnThanhToan.setPreferredSize(new Dimension(250, 40));

        JPanel southRight = new JPanel(new BorderLayout(4, 4));
        southRight.setBackground(Color.WHITE);
        southRight.add(cartActions, BorderLayout.NORTH);
        southRight.add(payPanel, BorderLayout.CENTER);
        southRight.add(btnThanhToan, BorderLayout.SOUTH);
        rightPanel.add(southRight, BorderLayout.SOUTH);
        add(rightPanel);

        // Sự kiện
        btnTim.addActionListener(e -> loadSanPham(txtTimSP.getText().trim()));
        btnReset.addActionListener(e -> { txtTimSP.setText(""); loadSanPham(""); });
        btnThemGio.addActionListener(e -> themVaoGio());
        btnSuaSL.addActionListener(e -> suaSoLuongGio());
        btnXoaDong.addActionListener(e -> {
            int r = tblGioHang.getSelectedRow();
            if (r >= 0) { gioHang.remove(r); refreshGioHang(); }
        });
        btnXoaHet.addActionListener(e -> { gioHang.clear(); refreshGioHang(); });
        cboKhachHang.addActionListener(e -> tinhTien());
        cboKhuyenMai.addActionListener(e -> tinhTien());
        txtTienKhachDua.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) { tinhTien(); }
        });
        btnThanhToan.addActionListener(e -> xuLyThanhToan());
    }

    public void reloadData() {
        loadSanPham("");
        cboKhachHang.removeAllItems();
        for (KhachHang kh : khDAO.getAll()) cboKhachHang.addItem(kh);

        cboKhuyenMai.removeAllItems();
        for (KhuyenMai km : kmDAO.getActivePromotions()) cboKhuyenMai.addItem(km);
    }

    private void loadSanPham(String kw) {
        modelSP.setRowCount(0);
        dsVPP = kw.isEmpty() ? vppDAO.getAll() : vppDAO.search(kw, "", "");
        for (VanPhongPham v : dsVPP) {
            modelSP.addRow(new Object[]{v.getMaVPP(), v.getTenVPP(), v.getDonViTinh(), UIStyle.formatMoney(v.getGiaBan()), v.getSoLuongTon()});
        }
    }

    private void themVaoGio() {
        int r = tblSanPham.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một sản phẩm bên bảng trái!");
            return;
        }
        int sl;
        try {
            sl = Integer.parseInt(txtSoLuong.getText().trim());
            if (sl <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên dương!");
            return;
        }

        VanPhongPham sp = dsVPP.get(r);
        for (ChiTietHoaDon ct : gioHang) {
            if (ct.getMaVPP().equals(sp.getMaVPP())) {
                if (ct.getSoLuong() + sl > sp.getSoLuongTon()) {
                    JOptionPane.showMessageDialog(this, "Vượt quá số lượng tồn kho (" + sp.getSoLuongTon() + ")!");
                    return;
                }
                ct.setSoLuong(ct.getSoLuong() + sl);
                refreshGioHang();
                return;
            }
        }

        if (sl > sp.getSoLuongTon()) {
            JOptionPane.showMessageDialog(this, "Số lượng tồn kho chỉ còn: " + sp.getSoLuongTon());
            return;
        }
        gioHang.add(new ChiTietHoaDon(null, sp.getMaVPP(), sp.getTenVPP(), sp.getDonViTinh(), sl, sp.getGiaBan()));
        refreshGioHang();
    }

    private void suaSoLuongGio() {
        int r = tblGioHang.getSelectedRow();
        if (r < 0) return;
        ChiTietHoaDon ct = gioHang.get(r);
        String input = JOptionPane.showInputDialog(this, "Nhập số lượng mới cho " + ct.getTenVPP() + ":", ct.getSoLuong());
        if (input == null) return;
        try {
            int newSL = Integer.parseInt(input.trim());
            if (newSL <= 0) throw new NumberFormatException();
            for (VanPhongPham v : dsVPP) {
                if (v.getMaVPP().equals(ct.getMaVPP()) && newSL > v.getSoLuongTon()) {
                    JOptionPane.showMessageDialog(this, "Tồn kho chỉ còn: " + v.getSoLuongTon());
                    return;
                }
            }
            ct.setSoLuong(newSL);
            refreshGioHang();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
        }
    }

    private void refreshGioHang() {
        modelGio.setRowCount(0);
        for (ChiTietHoaDon ct : gioHang) {
            modelGio.addRow(new Object[]{
                ct.getMaVPP(), ct.getTenVPP(), ct.getDonViTinh(),
                UIStyle.formatMoney(ct.getDonGia()), ct.getSoLuong(), UIStyle.formatMoney(ct.getThanhTien())
            });
        }
        tinhTien();
    }

    private double[] tinhToanSoLieu() {
        double tong = 0;
        for (ChiTietHoaDon ct : gioHang) tong += ct.getThanhTien();

        int phanTram = 0;
        KhuyenMai km = (KhuyenMai) cboKhuyenMai.getSelectedItem();
        if (km != null) phanTram += km.getPhanTramGiam();

        KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
        // Chiết khấu thêm 5% cho khách hàng đơn vị/trường học/công ty sử dụng thường xuyên
        if (kh != null && "su_dung_thuong_xuyen".equalsIgnoreCase(kh.getLoaiKhach())) {
            phanTram += 5;
        }
        if (phanTram > 100) phanTram = 100;

        double giam = Math.round(tong * phanTram / 100.0);
        double thanhToan = tong - giam;
        return new double[]{tong, giam, thanhToan};
    }

    private void tinhTien() {
        double[] val = tinhToanSoLieu();
        lblTongTien.setText(UIStyle.formatMoney(val[0]));
        lblGiamGia.setText(UIStyle.formatMoney(val[1]));
        lblThanhToan.setText(UIStyle.formatMoney(val[2]));
        try {
            double khachDua = Double.parseDouble(txtTienKhachDua.getText().trim());
            double thua = khachDua - val[2];
            lblTienThua.setText(thua >= 0 ? UIStyle.formatMoney(thua) : "Chưa đủ tiền");
        } catch (NumberFormatException e) {
            lblTienThua.setText("0 đ");
        }
    }

    private void xuLyThanhToan() {
        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng đang trống!");
            return;
        }
        double[] val = tinhToanSoLieu();
        String pttt = cboPTTT.getSelectedItem().toString();
        if ("Tiền mặt".equals(pttt)) {
            try {
                double khachDua = Double.parseDouble(txtTienKhachDua.getText().trim());
                if (khachDua < val[2]) {
                    JOptionPane.showMessageDialog(this, "Tiền khách đưa chưa đủ để thanh toán!");
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền khách đưa hợp lệ!");
                return;
            }
        }

        KhachHang kh = (KhachHang) cboKhachHang.getSelectedItem();
        KhuyenMai km = (KhuyenMai) cboKhuyenMai.getSelectedItem();

        HoaDon hd = new HoaDon();
        hd.setMaNV(taiKhoan.getMaNV());
        hd.setMaKH(kh != null ? kh.getMaKH() : "KH000");
        hd.setMaKM(km != null ? km.getMaKM() : null);
        hd.setTongTien(val[0]);
        hd.setGiamGia(val[1]);
        hd.setThanhToan(val[2]);
        hd.setPhuongThucThanhToan(pttt);

        try {
            String maHD = hdDAO.taoHoaDon(hd, gioHang);
            JOptionPane.showMessageDialog(this, "Thanh toán thành công! Mã hóa đơn: " + maHD);
            gioHang.clear();
            txtTienKhachDua.setText("0");
            refreshGioHang();
            loadSanPham("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi lập hóa đơn: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}