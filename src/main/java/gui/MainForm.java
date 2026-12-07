package gui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.TaiKhoan;
import util.UIStyle;

public class MainForm extends JFrame {

    private final TaiKhoan taiKhoan;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private final Map<String, JButton> menuBtns = new LinkedHashMap<>();

    private BanHangPanel banHangPanel;
    private VanPhongPhamPanel vppPanel;
    private DanhMucThuongHieuPanel dmThPanel;
    private KhachHangPanel khachHangPanel;
    private HoaDonPanel hoaDonPanel;
    private NhapHangPanel nhapHangPanel;
    private KhuyenMaiPanel khuyenMaiPanel;
    private ThongKePanel thongKePanel;
    private NhanVienTaiKhoanPanel nvTkPanel;

    public MainForm(TaiKhoan tk) {
        this.taiKhoan = tk;
        initComponents();
        phanQuyen();
    }

    private void initComponents() {
        setTitle("Hệ Thống Quản Lý Cửa Hàng Văn Phòng Phẩm");
        setSize(1340, 780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(23, 37, 84));
        header.setPreferredSize(new Dimension(1340, 52));
        header.setBorder(new EmptyBorder(0, 20, 0, 20));

        JLabel lblBrand = new JLabel("STATIONERY STORE - QUẢN LÝ CỬA HÀNG VĂN PHÒNG PHẨM");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBrand.setForeground(Color.WHITE);
        header.add(lblBrand, BorderLayout.WEST);

        String roleStr = "admin".equalsIgnoreCase(taiKhoan.getVaiTro()) ? "Quản trị viên" : "Nhân viên";
        JLabel lblUser = new JLabel("Xin chào: " + taiKhoan.getTenNhanVien() + " [" + roleStr + "]");
        lblUser.setFont(UIStyle.FONT_BOLD);
        lblUser.setForeground(new Color(191, 219, 254));
        header.add(lblUser, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Sidebar
        JPanel sidebar = new JPanel(new GridLayout(12, 1, 0, 5));
        sidebar.setBackground(UIStyle.PRIMARY_DARK);
        sidebar.setPreferredSize(new Dimension(245, 720));
        sidebar.setBorder(new EmptyBorder(12, 10, 12, 10));

        addMenu(sidebar, "BAN_HANG", "1. Bán Hàng (POS)");
        addMenu(sidebar, "SAN_PHAM", "2. Văn Phòng Phẩm");
        addMenu(sidebar, "DM_TH", "3. Danh Mục & Thương Hiệu");
        addMenu(sidebar, "KHACH_HANG", "4. Quản Lý Khách Hàng");
        addMenu(sidebar, "HOA_DON", "5. Hóa Đơn & In Phiếu");
        addMenu(sidebar, "NHAP_HANG", "6. Nhập Hàng Kho");
        addMenu(sidebar, "KHUYEN_MAI", "7. Khuyến Mãi");
        addMenu(sidebar, "THONG_KE", "8. Thống Kê Doanh Thu");
        addMenu(sidebar, "NHAN_VIEN", "9. Nhân Viên & Tài Khoản");

        sidebar.add(new JLabel());

        JButton btnLogout = UIStyle.createButton("Đăng Xuất", UIStyle.WARNING);
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                dispose();
            }
        });
        sidebar.add(btnLogout);

        JButton btnExit = UIStyle.createButton("Thoát Chương Trình", UIStyle.DANGER);
        btnExit.setHorizontalAlignment(SwingConstants.LEFT);
        btnExit.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Thoát khỏi phần mềm?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        sidebar.add(btnExit);
        add(sidebar, BorderLayout.WEST);

        // Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        banHangPanel = new BanHangPanel(taiKhoan);
        vppPanel = new VanPhongPhamPanel();
        dmThPanel = new DanhMucThuongHieuPanel();
        khachHangPanel = new KhachHangPanel();
        hoaDonPanel = new HoaDonPanel();
        nhapHangPanel = new NhapHangPanel(taiKhoan);
        khuyenMaiPanel = new KhuyenMaiPanel();
        thongKePanel = new ThongKePanel();
        nvTkPanel = new NhanVienTaiKhoanPanel();

        contentPanel.add(banHangPanel, "BAN_HANG");
        contentPanel.add(vppPanel, "SAN_PHAM");
        contentPanel.add(dmThPanel, "DM_TH");
        contentPanel.add(khachHangPanel, "KHACH_HANG");
        contentPanel.add(hoaDonPanel, "HOA_DON");
        contentPanel.add(nhapHangPanel, "NHAP_HANG");
        contentPanel.add(khuyenMaiPanel, "KHUYEN_MAI");
        contentPanel.add(thongKePanel, "THONG_KE");
        contentPanel.add(nvTkPanel, "NHAN_VIEN");

        add(contentPanel, BorderLayout.CENTER);
        switchTab("BAN_HANG");
    }

    private void addMenu(JPanel parent, String key, String label) {
        JButton btn = UIStyle.createButton(label, UIStyle.PRIMARY_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addActionListener(e -> switchTab(key));
        menuBtns.put(key, btn);
        parent.add(btn);
    }

    private void switchTab(String key) {
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : menuBtns.entrySet()) {
            entry.getValue().setBackground(entry.getKey().equals(key) ? UIStyle.PRIMARY : UIStyle.PRIMARY_DARK);
        }
        // Làm mới dữ liệu khi chuyển màn hình
        switch (key) {
            case "BAN_HANG": banHangPanel.reloadData(); break;
            case "SAN_PHAM": vppPanel.reloadAll(); break;
            case "DM_TH": dmThPanel.loadData(); break;
            case "KHACH_HANG": khachHangPanel.loadTable(); break;
            case "HOA_DON": hoaDonPanel.loadHoaDon(); break;
            case "NHAP_HANG": nhapHangPanel.reloadData(); break;
            case "KHUYEN_MAI": khuyenMaiPanel.loadTable(); break;
            case "THONG_KE": thongKePanel.loadThongKe(); break;
            case "NHAN_VIEN": nvTkPanel.loadAll(); break;
        }
    }

    /**
     * Phân quyền: Nhân viên không được vào Nhập hàng, Thống kê, Quản lý nhân viên
     */
    private void phanQuyen() {
        if (!"admin".equalsIgnoreCase(taiKhoan.getVaiTro())) {
            menuBtns.get("NHAP_HANG").setVisible(false);
            menuBtns.get("THONG_KE").setVisible(false);
            menuBtns.get("NHAN_VIEN").setVisible(false);
        }
    }
}