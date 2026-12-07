package gui;

import dao.DanhMucDAO;
import dao.ThuongHieuDAO;
import dao.VanPhongPhamDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DanhMuc;
import model.ThuongHieu;
import model.VanPhongPham;
import util.UIStyle;

public class VanPhongPhamPanel extends JPanel {

    private final VanPhongPhamDAO vppDAO = new VanPhongPhamDAO();
    private final DanhMucDAO dmDAO = new DanhMucDAO();
    private final ThuongHieuDAO thDAO = new ThuongHieuDAO();

    private JTextField txtMa, txtTen, txtDVT, txtGiaNhap, txtGiaBan, txtTon, txtCanhBao, txtMoTa, txtTim;
    private JComboBox<DanhMuc> cboDM, cboLocDM;
    private JComboBox<ThuongHieu> cboTH, cboLocTH;
    private JTable tblVPP;
    private DefaultTableModel modelVPP;
    private List<VanPhongPham> currentList;

    public VanPhongPhamPanel() {
        initComponents();
        reloadAll();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyle.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Form nhập liệu phía trên
        JPanel formPanel = new JPanel(new GridLayout(4, 4, 10, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createTitledBorder("THÔNG TIN VĂN PHÒNG PHẨM (Tồn kho <= Mức cảnh báo sẽ tô màu đỏ nhạt)"));

        txtMa = new JTextField();
        txtTen = new JTextField();
        cboDM = new JComboBox<>();
        cboTH = new JComboBox<>();
        txtDVT = new JTextField("Cái");
        txtGiaNhap = new JTextField();
        txtGiaBan = new JTextField();
        txtTon = new JTextField("0");
        txtCanhBao = new JTextField("10");
        txtMoTa = new JTextField();

        formPanel.add(new JLabel("Mã VPP (*):")); formPanel.add(txtMa);
        formPanel.add(new JLabel("Tên sản phẩm (*):")); formPanel.add(txtTen);
        formPanel.add(new JLabel("Danh mục:")); formPanel.add(cboDM);
        formPanel.add(new JLabel("Thương hiệu:")); formPanel.add(cboTH);
        formPanel.add(new JLabel("Đơn vị tính (*):")); formPanel.add(txtDVT);
        formPanel.add(new JLabel("Giá nhập (*):")); formPanel.add(txtGiaNhap);
        formPanel.add(new JLabel("Giá bán (*):")); formPanel.add(txtGiaBan);
        formPanel.add(new JLabel("Tồn kho / Mức cảnh báo:"));
        JPanel pSo = new JPanel(new GridLayout(1, 2, 4, 0));
        pSo.setBackground(Color.WHITE);
        pSo.add(txtTon); pSo.add(txtCanhBao);
        formPanel.add(pSo);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnBar.setBackground(Color.WHITE);
        JButton btnThem = UIStyle.createButton("Thêm Mới", UIStyle.SUCCESS);
        JButton btnSua = UIStyle.createButton("Cập Nhật", UIStyle.WARNING);
        JButton btnXoa = UIStyle.createButton("Ngừng Kinh Doanh", UIStyle.DANGER);
        JButton btnMoi = UIStyle.createButton("Làm Mới Form", new Color(100, 116, 139));

        txtTim = new JTextField(13);
        cboLocDM = new JComboBox<>();
        cboLocTH = new JComboBox<>();
        JButton btnLoc = UIStyle.createButton("Tìm / Lọc", UIStyle.PRIMARY);

        btnBar.add(btnThem); btnBar.add(btnSua); btnBar.add(btnXoa); btnBar.add(btnMoi);
        btnBar.add(new JLabel(" | Tìm:")); btnBar.add(txtTim);
        btnBar.add(cboLocDM); btnBar.add(cboLocTH); btnBar.add(btnLoc);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.add(formPanel, BorderLayout.CENTER);
        northWrap.add(btnBar, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        modelVPP = new DefaultTableModel(new String[]{
            "Mã VPP", "Tên sản phẩm", "Danh mục", "Thương hiệu", "ĐVT", "Giá nhập", "Giá bán", "Tồn kho", "Cảnh báo"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVPP = new JTable(modelVPP);
        UIStyle.styleTable(tblVPP);

        // Tô màu cảnh báo sản phẩm sắp hết hàng
        tblVPP.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    int ton = Integer.parseInt(table.getValueAt(row, 7).toString());
                    int canhBao = Integer.parseInt(table.getValueAt(row, 8).toString());
                    c.setBackground(ton <= canhBao ? new Color(254, 226, 226) : Color.WHITE);
                }
                return c;
            }
        });
        add(new JScrollPane(tblVPP), BorderLayout.CENTER);

        // Sự kiện
        tblVPP.getSelectionModel().addListSelectionListener(e -> {
            int r = tblVPP.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0 && currentList != null) {
                VanPhongPham v = currentList.get(r);
                txtMa.setText(v.getMaVPP()); txtMa.setEditable(false);
                txtTen.setText(v.getTenVPP());
                txtDVT.setText(v.getDonViTinh());
                txtGiaNhap.setText(String.valueOf((long) v.getGiaNhap()));
                txtGiaBan.setText(String.valueOf((long) v.getGiaBan()));
                txtTon.setText(String.valueOf(v.getSoLuongTon()));
                txtCanhBao.setText(String.valueOf(v.getMucCanhBao()));
                txtMoTa.setText(v.getMoTa());
                selectComboById(cboDM, v.getMaDM());
                selectComboById(cboTH, v.getMaTH());
            }
        });

        btnMoi.addActionListener(e -> clearForm());
        btnThem.addActionListener(e -> themVPP());
        btnSua.addActionListener(e -> suaVPP());
        btnXoa.addActionListener(e -> {
            String ma = txtMa.getText().trim();
            if (ma.isEmpty()) return;
            if (JOptionPane.showConfirmDialog(this, "Ngừng kinh doanh sản phẩm " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                if (vppDAO.stopSelling(ma)) { clearForm(); loadTable("", "", ""); }
            }
        });
        btnLoc.addActionListener(e -> {
            DanhMuc dm = (DanhMuc) cboLocDM.getSelectedItem();
            ThuongHieu th = (ThuongHieu) cboLocTH.getSelectedItem();
            loadTable(txtTim.getText().trim(), dm != null ? dm.getMaDM() : "", th != null ? th.getMaTH() : "");
        });
    }

    public void reloadAll() {
        cboDM.removeAllItems();
        cboLocDM.removeAllItems();
        cboLocDM.addItem(new DanhMuc("", "-- Tất cả Danh mục --"));
        for (DanhMuc dm : dmDAO.getAll()) {
            cboDM.addItem(dm);
            cboLocDM.addItem(dm);
        }

        cboTH.removeAllItems();
        cboLocTH.removeAllItems();
        cboLocTH.addItem(new ThuongHieu("", "-- Tất cả Thương hiệu --", ""));
        for (ThuongHieu th : thDAO.getAll()) {
            cboTH.addItem(th);
            cboLocTH.addItem(th);
        }
        clearForm();
        loadTable("", "", "");
    }

    private void loadTable(String kw, String maDM, String maTH) {
        modelVPP.setRowCount(0);
        currentList = vppDAO.search(kw, maDM, maTH);
        for (VanPhongPham v : currentList) {
            modelVPP.addRow(new Object[]{
                v.getMaVPP(), v.getTenVPP(), v.getTenDM(), v.getTenTH(), v.getDonViTinh(),
                UIStyle.formatMoney(v.getGiaNhap()), UIStyle.formatMoney(v.getGiaBan()),
                v.getSoLuongTon(), v.getMucCanhBao()
            });
        }
    }

    private void clearForm() {
        txtMa.setText(vppDAO.generateNewId());
        txtMa.setEditable(true);
        txtTen.setText("");
        txtDVT.setText("Cái");
        txtGiaNhap.setText("");
        txtGiaBan.setText("");
        txtTon.setText("0");
        txtCanhBao.setText("10");
        txtMoTa.setText("");
    }

    private VanPhongPham getFormData() {
        String ma = txtMa.getText().trim();
        String ten = txtTen.getText().trim();
        String dvt = txtDVT.getText().trim();
        if (ma.isEmpty() || ten.isEmpty() || dvt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không được để trống Mã, Tên sản phẩm và Đơn vị tính!");
            return null;
        }
        try {
            double giaNhap = Double.parseDouble(txtGiaNhap.getText().trim());
            double giaBan = Double.parseDouble(txtGiaBan.getText().trim());
            int ton = Integer.parseInt(txtTon.getText().trim());
            int canhBao = Integer.parseInt(txtCanhBao.getText().trim());
            if (giaNhap <= 0 || giaBan <= 0 || giaBan < giaNhap || ton < 0 || canhBao < 0) {
                JOptionPane.showMessageDialog(this, "Giá phải > 0, Giá bán >= Giá nhập và Số lượng >= 0!");
                return null;
            }
            VanPhongPham v = new VanPhongPham();
            v.setMaVPP(ma);
            v.setTenVPP(ten);
            v.setMaDM(((DanhMuc) cboDM.getSelectedItem()).getMaDM());
            v.setMaTH(((ThuongHieu) cboTH.getSelectedItem()).getMaTH());
            v.setDonViTinh(dvt);
            v.setGiaNhap(giaNhap);
            v.setGiaBan(giaBan);
            v.setSoLuongTon(ton);
            v.setMucCanhBao(canhBao);
            v.setMoTa(txtMoTa.getText().trim());
            return v;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá và số lượng phải là số hợp lệ!");
            return null;
        }
    }

    private void themVPP() {
        VanPhongPham v = getFormData();
        if (v == null) return;
        if (vppDAO.existsId(v.getMaVPP())) {
            JOptionPane.showMessageDialog(this, "Mã sản phẩm " + v.getMaVPP() + " đã tồn tại!");
            return;
        }
        if (vppDAO.insert(v)) {
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            clearForm();
            loadTable("", "", "");
        }
    }

    private void suaVPP() {
        VanPhongPham v = getFormData();
        if (v == null) return;
        if (vppDAO.update(v)) {
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
            loadTable("", "", "");
        }
    }

    private void selectComboById(JComboBox<?> cbo, String id) {
        for (int i = 0; i < cbo.getItemCount(); i++) {
            Object item = cbo.getItemAt(i);
            if (item instanceof DanhMuc && ((DanhMuc) item).getMaDM().equals(id)) { cbo.setSelectedIndex(i); break; }
            if (item instanceof ThuongHieu && ((ThuongHieu) item).getMaTH().equals(id)) { cbo.setSelectedIndex(i); break; }
        }
    }
}