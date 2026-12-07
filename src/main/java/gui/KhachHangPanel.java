package gui;

import dao.KhachHangDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.KhachHang;
import util.UIStyle;

public class KhachHangPanel extends JPanel {

    private final KhachHangDAO khDAO = new KhachHangDAO();
    private JTextField txtMa, txtHoTen, txtSDT, txtEmail, txtDiaChi, txtTim;
    private JComboBox<String> cboLoaiKhach;
    private JTable tblKH;
    private DefaultTableModel modelKH;
    private List<KhachHang> currentList;

    public KhachHangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ KHÁCH HÀNG (Khách thường xuyên được ưu đãi chiết khấu 5%)"));

        txtMa = new JTextField(); txtMa.setEditable(false);
        txtHoTen = new JTextField();
        txtSDT = new JTextField();
        txtEmail = new JTextField();
        txtDiaChi = new JTextField();
        cboLoaiKhach = new JComboBox<>(new String[]{"le - Khách lẻ", "su_dung_thuong_xuyen - Đơn vị / Trường học / Công ty"});

        form.add(new JLabel("Mã KH:")); form.add(txtMa);
        form.add(new JLabel("Họ tên / Tên đơn vị (*):")); form.add(txtHoTen);
        form.add(new JLabel("Số điện thoại (*):")); form.add(txtSDT);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Địa chỉ:")); form.add(txtDiaChi);
        form.add(new JLabel("Phân loại khách:")); form.add(cboLoaiKhach);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm Mới", UIStyle.SUCCESS);
        JButton btnSua = UIStyle.createButton("Cập Nhật", UIStyle.WARNING);
        JButton btnXoa = UIStyle.createButton("Xóa", UIStyle.DANGER);
        JButton btnMoi = UIStyle.createButton("Làm Mới", new Color(100, 116, 139));
        txtTim = new JTextField(15);
        JButton btnTim = UIStyle.createButton("Tìm SĐT / Tên", UIStyle.PRIMARY);

        bar.add(btnThem); bar.add(btnSua); bar.add(btnXoa); bar.add(btnMoi);
        bar.add(new JLabel(" | Tìm kiếm:")); bar.add(txtTim); bar.add(btnTim);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(bar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        modelKH = new DefaultTableModel(new String[]{"Mã KH", "Họ tên / Đơn vị", "Số điện thoại", "Email", "Địa chỉ", "Loại khách"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKH = new JTable(modelKH);
        UIStyle.styleTable(tblKH);
        add(new JScrollPane(tblKH), BorderLayout.CENTER);

        tblKH.getSelectionModel().addListSelectionListener(e -> {
            int r = tblKH.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0 && currentList != null) {
                KhachHang kh = currentList.get(r);
                txtMa.setText(kh.getMaKH());
                txtHoTen.setText(kh.getHoTen());
                txtSDT.setText(kh.getSoDienThoai());
                txtEmail.setText(kh.getEmail());
                txtDiaChi.setText(kh.getDiaChi());
                cboLoaiKhach.setSelectedIndex("su_dung_thuong_xuyen".equals(kh.getLoaiKhach()) ? 1 : 0);
            }
        });

        btnMoi.addActionListener(e -> {
            txtMa.setText(""); txtHoTen.setText(""); txtSDT.setText(""); txtEmail.setText(""); txtDiaChi.setText("");
            loadTable();
        });
        btnThem.addActionListener(e -> {
            if (txtHoTen.getText().trim().isEmpty() || txtSDT.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nhập đủ Họ tên và Số điện thoại!");
                return;
            }
            String loai = cboLoaiKhach.getSelectedIndex() == 1 ? "su_dung_thuong_xuyen" : "le";
            KhachHang kh = new KhachHang(null, txtHoTen.getText().trim(), txtSDT.getText().trim(), txtEmail.getText().trim(), txtDiaChi.getText().trim(), loai);
            if (khDAO.insert(kh)) { JOptionPane.showMessageDialog(this, "Thêm thành công!"); loadTable(); }
            else JOptionPane.showMessageDialog(this, "Số điện thoại đã tồn tại!");
        });
        btnSua.addActionListener(e -> {
            if (txtMa.getText().isEmpty()) return;
            String loai = cboLoaiKhach.getSelectedIndex() == 1 ? "su_dung_thuong_xuyen" : "le";
            KhachHang kh = new KhachHang(txtMa.getText(), txtHoTen.getText().trim(), txtSDT.getText().trim(), txtEmail.getText().trim(), txtDiaChi.getText().trim(), loai);
            if (khDAO.update(kh)) { JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); loadTable(); }
        });
        btnXoa.addActionListener(e -> {
            if (txtMa.getText().isEmpty()) return;
            if (khDAO.delete(txtMa.getText())) loadTable();
            else JOptionPane.showMessageDialog(this, "Không thể xóa khách hàng mặc định hoặc khách đã có hóa đơn!");
        });
        btnTim.addActionListener(e -> {
            currentList = khDAO.searchByPhoneOrName(txtTim.getText().trim());
            renderTable();
        });

        loadTable();
    }

    public void loadTable() {
        currentList = khDAO.getAll();
        renderTable();
    }

    private void renderTable() {
        modelKH.setRowCount(0);
        for (KhachHang kh : currentList) {
            modelKH.addRow(new Object[]{kh.getMaKH(), kh.getHoTen(), kh.getSoDienThoai(), kh.getEmail(), kh.getDiaChi(), kh.getTenLoaiKhach()});
        }
    }
}