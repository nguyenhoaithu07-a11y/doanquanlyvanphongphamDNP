package com.cht.quanlyvanphongpham;

import gui.LoginForm;
import javax.swing.SwingUtilities;

public class QuanLyVanPhongPham {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}