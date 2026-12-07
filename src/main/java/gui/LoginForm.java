package gui;

import dao.TaiKhoanDAO;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.TaiKhoan;
import util.UIStyle;

public class LoginForm extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private final TaiKhoanDAO tkDAO = new TaiKhoanDAO();

    public LoginForm() {
        setTitle("Đăng Nhập - Quản Lý Cửa Hàng Văn Phòng Phẩm");
        setSize(430, 310);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        JPanel header = new JPanel();
        header.setBackground(UIStyle.PRIMARY_DARK);
        header.setBorder(new EmptyBorder(16, 10, 16, 10));
        JLabel lblTitle = new JLabel("QUẢN LÝ CỬA HÀNG VĂN PHÒNG PHẨM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(Color.WHITE);
        header.add(lblTitle);
        add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(Color.WHITE);
        center.setBorder(new EmptyBorder(20, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        center.add(new JLabel("Tên đăng nhập:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtUser = new JTextField("admin");
        txtUser.setPreferredSize(new Dimension(200, 32));
        center.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        center.add(new JLabel("Mật khẩu:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPass = new JPasswordField("123456");
        txtPass.setPreferredSize(new Dimension(200, 32));
        center.add(txtPass, gbc);

        add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));
        bottom.setBackground(Color.WHITE);
        JButton btnLogin = UIStyle.createButton("Đăng Nhập", UIStyle.PRIMARY);
        JButton btnExit = UIStyle.createButton("Thoát", UIStyle.DANGER);
        bottom.add(btnLogin);
        bottom.add(btnExit);
        add(bottom, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> xuLyDangNhap());
        txtPass.addActionListener(e -> xuLyDangNhap());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void xuLyDangNhap() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword()).trim();
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
            return;
        }
        TaiKhoan tk = tkDAO.dangNhap(user, pass);
        if (tk != null) {
            new MainForm(tk).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Sai tài khoản, mật khẩu hoặc tài khoản đã bị khóa!",
                    "Đăng nhập thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}