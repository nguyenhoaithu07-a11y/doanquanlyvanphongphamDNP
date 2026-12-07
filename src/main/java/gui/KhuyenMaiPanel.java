package gui;

import dao.KhuyenMaiDAO;
import java.awt.*;
import java.sql.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.KhuyenMai;
import util.UIStyle;

public class KhuyenMaiPanel extends JPanel {

    private final KhuyenMaiDAO kmDAO = new KhuyenMaiDAO();
    private JTextField txtMa, txtTen, txtPhanTram, txtBatDau, txtKetThuc;
    private JCheckBox chkKichHoat;
    private DefaultTableModel modelKM;
    private JTable tblKM;
    private List<KhuyenMai> listKM;

    public KhuyenMaiPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("QUẢN LÝ CHƯƠNG TRÌNH KHUYẾN MÃI"));

        txtMa = new JTextField(); txtMa.setEditable(false);
        txtTen = new JTextField();
        txtPhanTram = new JTextField("10");
        txtBatDau = new JTextField("2026-01-01");
        txtKetThuc = new JTextField("2026-12-31");
        chkKichHoat = new JCheckBox("Đang kích hoạt", true);
        chkKichHoat.setBackground(Color.WHITE);

        form.add(new JLabel("Mã KM:")); form.add(txtMa);
        form.add(new JLabel("Tên chương trình (*):")); form.add(txtTen);
        form.add(new JLabel("Phần trăm giảm (0-100):")); form.add(txtPhanTram);
        form.add(new JLabel("Trạng thái:")); form.add(chkKichHoat);
        form.add(new JLabel("Ngày bắt đầu (yyyy-MM-dd):")); form.add(txtBatDau);
        form.add(new JLabel("Ngày kết thúc (yyyy-MM-dd):")); form.add(txtKetThuc);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm KM", UIStyle.SUCCESS);
        JButton btnSua = UIStyle.createButton("Cập Nhật / Bật-Tắt", UIStyle.WARNING);
        bar.add(btnThem); bar.add(btnSua);

        JPanel north = new JPanel(new BorderLayout());
        north.add(form, BorderLayout.CENTER);
        north.add(bar, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        modelKM = new DefaultTableModel(new String[]{"Mã KM", "Tên chương trình", "Giảm (%)", "Bắt đầu", "Kết thúc", "Trạng thái"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKM = new JTable(modelKM);
        UIStyle.styleTable(tblKM);
        add(new JScrollPane(tblKM), BorderLayout.CENTER);

        tblKM.getSelectionModel().addListSelectionListener(e -> {
            int r = tblKM.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) {
                KhuyenMai km = listKM.get(r);
                txtMa.setText(km.getMaKM());
                txtTen.setText(km.getTenKM());
                txtPhanTram.setText(String.valueOf(km.getPhanTramGiam()));
                txtBatDau.setText(km.getNgayBatDau().toString());
                txtKetThuc.setText(km.getNgayKetThuc().toString());
                chkKichHoat.setSelected(km.isTrangThai());
            }
        });

        btnThem.addActionListener(e -> {
            KhuyenMai km = parseForm();
            if (km != null && kmDAO.insert(km)) { JOptionPane.showMessageDialog(this, "Thêm KM thành công!"); loadTable(); }
        });
        btnSua.addActionListener(e -> {
            if (txtMa.getText().isEmpty()) return;
            KhuyenMai km = parseForm();
            if (km != null) {
                km.setMaKM(txtMa.getText());
                if (kmDAO.update(km)) { JOptionPane.showMessageDialog(this, "Cập nhật thành công!"); loadTable(); }
            }
        });

        loadTable();
    }

    private KhuyenMai parseForm() {
        try {
            String ten = txtTen.getText().trim();
            int pt = Integer.parseInt(txtPhanTram.getText().trim());
            Date bd = Date.valueOf(txtBatDau.getText().trim());
            Date kt = Date.valueOf(txtKetThuc.getText().trim());
            if (ten.isEmpty() || pt < 0 || pt > 100 || kt.before(bd)) {
                JOptionPane.showMessageDialog(this, "Kiểm tra lại tên KM, % giảm (0-100) và ngày kết thúc >= ngày bắt đầu!");
                return null;
            }
            return new KhuyenMai(null, ten, pt, bd, kt, chkKichHoat.isSelected());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Định dạng ngày (yyyy-MM-dd) hoặc % giảm không hợp lệ!");
            return null;
        }
    }

    public void loadTable() {
        modelKM.setRowCount(0);
        listKM = kmDAO.getAll();
        for (KhuyenMai km : listKM) {
            modelKM.addRow(new Object[]{
                km.getMaKM(), km.getTenKM(), km.getPhanTramGiam() + "%",
                km.getNgayBatDau(), km.getNgayKetThuc(), km.isTrangThai() ? "Kích hoạt" : "Đã tắt"
            });
        }
    }
}