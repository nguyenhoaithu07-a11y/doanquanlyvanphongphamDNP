package gui;

import dao.NhanVienDAO;
import dao.TaiKhoanDAO;
import java.awt.*;
import java.sql.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.NhanVien;
import model.TaiKhoan;
import util.UIStyle;

public class NhanVienTaiKhoanPanel extends JPanel {

    private final NhanVienDAO nvDAO = new NhanVienDAO();
    private final TaiKhoanDAO tkDAO = new TaiKhoanDAO();

    private JTextField txtMaNV, txtHoTen, txtNgaySinh, txtSDT, txtDiaChi, txtChucVu;
    private JComboBox<String> cboGioiTinh, cboVaiTro;
    private JTextField txtMaTK, txtUser, txtPass;
    private JComboBox<NhanVien> cboNhanVien;
    private JCheckBox chkTrangThai;
    private DefaultTableModel modelNV, modelTK;
    private List<NhanVien> listNV;
    private List<TaiKhoan> listTK;

    public NhanVienTaiKhoanPanel() {
        setLayout(new GridLayout(1, 2, 12, 12));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Trái: Nhân viên
        JPanel pNV = new JPanel(new BorderLayout(8, 8));
        pNV.setBackground(Color.WHITE);
        pNV.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ HỒ SƠ NHÂN VIÊN"));

        JPanel formNV = new JPanel(new GridLayout(4, 4, 6, 6));
        formNV.setBackground(Color.WHITE);
        txtMaNV = new JTextField(); txtMaNV.setEditable(false);
        txtHoTen = new JTextField();
        cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        txtNgaySinh = new JTextField("2000-01-01");
        txtSDT = new JTextField();
        txtDiaChi = new JTextField();
        txtChucVu = new JTextField("Nhân viên bán hàng");

        formNV.add(new JLabel("Mã NV:")); formNV.add(txtMaNV);
        formNV.add(new JLabel("Họ tên:")); formNV.add(txtHoTen);
        formNV.add(new JLabel("Giới tính:")); formNV.add(cboGioiTinh);
        formNV.add(new JLabel("Ngày sinh:")); formNV.add(txtNgaySinh);
        formNV.add(new JLabel("SĐT:")); formNV.add(txtSDT);
        formNV.add(new JLabel("Chức vụ:")); formNV.add(txtChucVu);
        formNV.add(new JLabel("Địa chỉ:")); formNV.add(txtDiaChi);

        JPanel barNV = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barNV.setBackground(Color.WHITE);
        JButton btnThemNV = UIStyle.createButton("Thêm NV", UIStyle.SUCCESS);
        JButton btnSuaNV = UIStyle.createButton("Sửa NV", UIStyle.WARNING);
        barNV.add(btnThemNV); barNV.add(btnSuaNV);

        JPanel northNV = new JPanel(new BorderLayout());
        northNV.add(formNV, BorderLayout.CENTER);
        northNV.add(barNV, BorderLayout.SOUTH);
        pNV.add(northNV, BorderLayout.NORTH);

        modelNV = new DefaultTableModel(new String[]{"Mã NV", "Họ tên", "Giới tính", "SĐT", "Chức vụ"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblNV = new JTable(modelNV);
        UIStyle.styleTable(tblNV);
        pNV.add(new JScrollPane(tblNV), BorderLayout.CENTER);
        add(pNV);

        // Phải: Tài khoản
        JPanel pTK = new JPanel(new BorderLayout(8, 8));
        pTK.setBackground(Color.WHITE);
        pTK.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ TÀI KHOẢN & PHÂN QUYỀN"));

        JPanel formTK = new JPanel(new GridLayout(3, 4, 6, 6));
        formTK.setBackground(Color.WHITE);
        txtMaTK = new JTextField(); txtMaTK.setEditable(false);
        txtUser = new JTextField();
        txtPass = new JTextField("123456");
        cboVaiTro = new JComboBox<>(new String[]{"nhanvien", "admin"});
        cboNhanVien = new JComboBox<>();
        chkTrangThai = new JCheckBox("Hoạt động", true);
        chkTrangThai.setBackground(Color.WHITE);

        formTK.add(new JLabel("Mã TK:")); formTK.add(txtMaTK);
        formTK.add(new JLabel("Tên đăng nhập:")); formTK.add(txtUser);
        formTK.add(new JLabel("Mật khẩu:")); formTK.add(txtPass);
        formTK.add(new JLabel("Vai trò:")); formTK.add(cboVaiTro);
        formTK.add(new JLabel("Nhân viên:")); formTK.add(cboNhanVien);
        formTK.add(new JLabel("Trạng thái:")); formTK.add(chkTrangThai);

        JPanel barTK = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barTK.setBackground(Color.WHITE);
        JButton btnThemTK = UIStyle.createButton("Cấp Tài Khoản", UIStyle.SUCCESS);
        JButton btnSuaTK = UIStyle.createButton("Cập Nhật TK", UIStyle.WARNING);
        barTK.add(btnThemTK); barTK.add(btnSuaTK);

        JPanel northTK = new JPanel(new BorderLayout());
        northTK.add(formTK, BorderLayout.CENTER);
        northTK.add(barTK, BorderLayout.SOUTH);
        pTK.add(northTK, BorderLayout.NORTH);

        modelTK = new DefaultTableModel(new String[]{"Mã TK", "Tài khoản", "Vai trò", "Nhân viên", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblTK = new JTable(modelTK);
        UIStyle.styleTable(tblTK);
        pTK.add(new JScrollPane(tblTK), BorderLayout.CENTER);
        add(pTK);

        // Sự kiện
        tblNV.getSelectionModel().addListSelectionListener(e -> {
            int r = tblNV.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                NhanVien nv = listNV.get(r);
                txtMaNV.setText(nv.getMaNV());
                txtHoTen.setText(nv.getHoTen());
                cboGioiTinh.setSelectedItem(nv.getGioiTinh());
                txtNgaySinh.setText(nv.getNgaySinh() != null ? nv.getNgaySinh().toString() : "");
                txtSDT.setText(nv.getSoDienThoai());
                txtDiaChi.setText(nv.getDiaChi());
                txtChucVu.setText(nv.getChucVu());
            }
        });
        btnThemNV.addActionListener(e -> {
            try {
                NhanVien nv = new NhanVien(null, txtHoTen.getText().trim(), cboGioiTinh.getSelectedItem().toString(),
                        Date.valueOf(txtNgaySinh.getText().trim()), txtSDT.getText().trim(), txtDiaChi.getText().trim(), txtChucVu.getText().trim());
                if (nvDAO.insert(nv)) { JOptionPane.showMessageDialog(this, "Thêm NV thành công!"); loadAll(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Kiểm tra lại dữ liệu (Ngày sinh yyyy-MM-dd, SĐT không trùng)!"); }
        });
        btnSuaNV.addActionListener(e -> {
            if (txtMaNV.getText().isEmpty()) return;
            try {
                NhanVien nv = new NhanVien(txtMaNV.getText(), txtHoTen.getText().trim(), cboGioiTinh.getSelectedItem().toString(),
                        Date.valueOf(txtNgaySinh.getText().trim()), txtSDT.getText().trim(), txtDiaChi.getText().trim(), txtChucVu.getText().trim());
                if (nvDAO.update(nv)) { JOptionPane.showMessageDialog(this, "Cập nhật NV thành công!"); loadAll(); }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lỗi dữ liệu!"); }
        });

        tblTK.getSelectionModel().addListSelectionListener(e -> {
            int r = tblTK.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                TaiKhoan tk = listTK.get(r);
                txtMaTK.setText(tk.getMaTK());
                txtUser.setText(tk.getTenDangNhap());
                txtPass.setText(tk.getMatKhau());
                cboVaiTro.setSelectedItem(tk.getVaiTro());
                chkTrangThai.setSelected(tk.isTrangThai());
            }
        });
        btnThemTK.addActionListener(e -> {
            NhanVien nv = (NhanVien) cboNhanVien.getSelectedItem();
            if (nv == null || txtUser.getText().trim().isEmpty()) return;
            TaiKhoan tk = new TaiKhoan();
            tk.setTenDangNhap(txtUser.getText().trim());
            tk.setMatKhau(txtPass.getText().trim());
            tk.setVaiTro(cboVaiTro.getSelectedItem().toString());
            tk.setMaNV(nv.getMaNV());
            tk.setTrangThai(chkTrangThai.isSelected());
            if (tkDAO.insert(tk)) { JOptionPane.showMessageDialog(this, "Tạo tài khoản thành công!"); loadAll(); }
            else JOptionPane.showMessageDialog(this, "Tên đăng nhập đã tồn tại!");
        });
        btnSuaTK.addActionListener(e -> {
            if (txtMaTK.getText().isEmpty()) return;
            NhanVien nv = (NhanVien) cboNhanVien.getSelectedItem();
            TaiKhoan tk = new TaiKhoan();
            tk.setMaTK(txtMaTK.getText());
            tk.setMatKhau(txtPass.getText().trim());
            tk.setVaiTro(cboVaiTro.getSelectedItem().toString());
            tk.setMaNV(nv.getMaNV());
            tk.setTrangThai(chkTrangThai.isSelected());
            if (tkDAO.update(tk)) { JOptionPane.showMessageDialog(this, "Cập nhật tài khoản thành công!"); loadAll(); }
        });

        loadAll();
    }

    public void loadAll() {
        modelNV.setRowCount(0);
        cboNhanVien.removeAllItems();
        listNV = nvDAO.getAll();
        for (NhanVien nv : listNV) {
            modelNV.addRow(new Object[]{nv.getMaNV(), nv.getHoTen(), nv.getGioiTinh(), nv.getSoDienThoai(), nv.getChucVu()});
            cboNhanVien.addItem(nv);
        }

        modelTK.setRowCount(0);
        listTK = tkDAO.getAll();
        for (TaiKhoan tk : listTK) {
            modelTK.addRow(new Object[]{tk.getMaTK(), tk.getTenDangNhap(), tk.getVaiTro(), tk.getTenNhanVien(), tk.isTrangThai() ? "Hoạt động" : "Bị khóa"});
        }
    }
}