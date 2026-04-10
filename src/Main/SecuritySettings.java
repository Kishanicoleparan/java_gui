/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Main;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
public class SecuritySettings extends javax.swing.JFrame {

    // UI Colors (matching AdminDashboard)
    Color sidebarColor = new Color(0, 0, 0);          // Black Sidebar
    Color bodyColor = new Color(0, 51, 51);           // Deep Dark Green
    Color headerColor = new Color(0, 77, 77);         // Header
    Color accentColor = new Color(0, 204, 153);       // Emerald Green
    
    // Sidebar components (same as AdminDashboard)
    private JPanel sidebarPanel;
    private JButton btnDashboard, btnPackages, btnReservations, btnUsers, btnSecurity, btnProfile, btnLogout;
    private JLabel logoLabel;
    
    // Security form components
    private JPasswordField txtCurrentPassword;
    private JTextField txtCurrentPasswordText;  // Text field for visible password
    private JButton btnToggleCurrentEye;
    
    private JPasswordField txtNewPassword;
    private JTextField txtNewPasswordText;      // Text field for visible password
    private JButton btnToggleNewEye;
    
    private JPasswordField txtConfirmPassword;
    private JTextField txtConfirmPasswordText;  // Text field for visible password
    private JButton btnToggleConfirmEye;
    
    private JButton btnChangePassword;
    
    public SecuritySettings() {
        initComponents();
        setupSecurityUI();
    }
private void setupSecurityUI() {
        setTitle("🔐 Security Settings - Redefined Catering");
        setSize(800, 540);  // Same size as AdminDashboard
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Main container layout
        getContentPane().setLayout(new BorderLayout());
        
        // === SIDEBAR (Exact copy from AdminDashboard) ===
        createSidebar();
        
        // === HEADER ===
        createHeader();
        
        // === MAIN CONTENT AREA ===
        createSecurityContent();
    }
    
    private void createSidebar() {
        sidebarPanel = new JPanel();
        sidebarPanel.setBackground(sidebarColor);
        sidebarPanel.setLayout(null);
        sidebarPanel.setPreferredSize(new Dimension(220, 540));
        
        // Logo
        logoLabel = new JLabel();
        setIconToLabel("/images/redefined.png", logoLabel);
        logoLabel.setBounds(50, 20, 120, 150);
        sidebarPanel.add(logoLabel);
        
        // Buttons (exact same as AdminDashboard)
        btnDashboard = createSidebarButton("Dashboard", e -> goToDashboard());
        btnPackages = createSidebarButton("Packages", e -> goToPackages());
        btnReservations = createSidebarButton("Reservations", e -> goToReservations());
        btnUsers = createSidebarButton("Users", e -> goToUsers());
        btnSecurity = createSidebarButton("Security", null); // Current page - no action
        btnProfile = createSidebarButton("Profile", e -> goToProfile());
        btnLogout = createSidebarButton("Logout", e -> performLogout());
        
        // Position buttons exactly like AdminDashboard
        btnDashboard.setBounds(40, 210, 140, 35);
        btnPackages.setBounds(40, 260, 140, 35);
        btnReservations.setBounds(40, 310, 140, 35);
        btnSecurity.setBounds(40, 400, 140, 35);
        btnUsers.setBounds(40, 360, 140, 35);
        btnProfile.setBounds(40, 440, 140, 35);
        btnLogout.setBounds(40, 480, 140, 35);
        
        // Highlight current page (Security)
        btnSecurity.setBackground(new Color(0, 255, 204)); // Brighter accent
        
        // Add all buttons to sidebar
        sidebarPanel.add(btnDashboard);
        sidebarPanel.add(btnPackages);
        sidebarPanel.add(btnReservations);
        sidebarPanel.add(btnUsers);
        sidebarPanel.add(btnSecurity);
        sidebarPanel.add(btnProfile);
        sidebarPanel.add(btnLogout);
        
        getContentPane().add(sidebarPanel, BorderLayout.WEST);
    }
    
    private JButton createSidebarButton(String text, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setBackground(new Color(0, 204, 204));
        btn.setForeground(Color.BLACK);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (listener != null) {
            btn.addActionListener(listener);
        }
        return btn;
    }
    
    private void createHeader() {
        JPanel header = new JPanel(null);
        header.setBackground(new Color(0, 102, 102));
        header.setPreferredSize(new Dimension(580, 60));
        
        JLabel lblWelcome = new JLabel("Welcome, " + Session.fullname);
        lblWelcome.setFont(new Font("Tahoma", Font.PLAIN, 24));
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setBounds(20, 10, 300, 40);
        
        JLabel lblTitle = new JLabel("Security Settings");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(350, 10, 220, 40);
        
        header.add(lblWelcome);
        header.add(lblTitle);
        getContentPane().add(header, BorderLayout.NORTH);
    }
    
    private void createSecurityContent() {
        JPanel content = new JPanel(null);
        content.setBackground(bodyColor);
        content.setPreferredSize(new Dimension(580, 480));
        
        // Security Form Title
        JLabel lblMainTitle = new JLabel("🔐 Change Password", SwingConstants.CENTER);
        lblMainTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblMainTitle.setForeground(Color.WHITE);
        lblMainTitle.setBounds(0, 30, 580, 40);
        
        // Subtitle
        JLabel lblSubtitle = new JLabel("Verify your current password to make changes", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblSubtitle.setForeground(new Color(173, 216, 230));
        lblSubtitle.setBounds(0, 70, 580, 25);
        
        // Current Password Field
        JLabel lblCurrent = new JLabel("Current Password:");
        lblCurrent.setForeground(Color.WHITE);
        lblCurrent.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblCurrent.setBounds(100, 140, 200, 30);
        
        txtCurrentPassword = new JPasswordField();
        txtCurrentPassword.setBounds(100, 175, 320, 45);
        txtCurrentPassword.setBackground(new Color(0, 64, 64));
        txtCurrentPassword.setForeground(Color.WHITE);
        txtCurrentPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtCurrentPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, accentColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Current Password Eye Toggle Button
        btnToggleCurrentEye = createEyeToggleButton(txtCurrentPassword);
        btnToggleCurrentEye.setBounds(430, 175, 50, 45);
        
        // New Password Field
        JLabel lblNew = new JLabel("New Password:");
        lblNew.setForeground(Color.WHITE);
        lblNew.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblNew.setBounds(100, 240, 200, 30);
        
        txtNewPassword = new JPasswordField();
        txtNewPassword.setBounds(100, 275, 320, 45);
        txtNewPassword.setBackground(new Color(0, 64, 64));
        txtNewPassword.setForeground(Color.WHITE);
        txtNewPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtNewPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, accentColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // New Password Eye Toggle Button
        btnToggleNewEye = createEyeToggleButton(txtNewPassword);
        btnToggleNewEye.setBounds(430, 275, 50, 45);
        
        // Confirm Password Field
        JLabel lblConfirm = new JLabel("Confirm Password:");
        lblConfirm.setForeground(Color.WHITE);
        lblConfirm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblConfirm.setBounds(100, 340, 200, 30);
        
        txtConfirmPassword = new JPasswordField();
        txtConfirmPassword.setBounds(100, 375, 320, 45);
        txtConfirmPassword.setBackground(new Color(0, 64, 64));
        txtConfirmPassword.setForeground(Color.WHITE);
        txtConfirmPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtConfirmPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 3, 0, accentColor),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Confirm Password Eye Toggle Button
        btnToggleConfirmEye = createEyeToggleButton(txtConfirmPassword);
        btnToggleConfirmEye.setBounds(430, 375, 50, 45);
        
        // Change Password Button
        btnChangePassword = new JButton("🔄 UPDATE PASSWORD");
        btnChangePassword.setBounds(100, 450, 380, 50);
        btnChangePassword.setBackground(accentColor);
        btnChangePassword.setForeground(Color.BLACK);
        btnChangePassword.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnChangePassword.setBorder(BorderFactory.createEmptyBorder());
        btnChangePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChangePassword.addActionListener(e -> changePassword());
        
        // Add all components
        content.add(lblMainTitle);
        content.add(lblSubtitle);
        content.add(lblCurrent);
        content.add(txtCurrentPassword);
        content.add(btnToggleCurrentEye);
        content.add(lblNew);
        content.add(txtNewPassword);
        content.add(btnToggleNewEye);
        content.add(lblConfirm);
        content.add(txtConfirmPassword);
        content.add(btnToggleConfirmEye);
        content.add(btnChangePassword);
        
        getContentPane().add(content, BorderLayout.CENTER);
    }
    
     private JButton createEyeToggleButton(JPasswordField passwordField) {
        JButton eyeBtn = new JButton();
        eyeBtn.setBackground(new Color(0, 64, 64));
        eyeBtn.setBorder(BorderFactory.createEmptyBorder());
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.setFocusPainted(false);
        eyeBtn.setContentAreaFilled(false);
        
        // Eye icon (closed by default)
        JLabel eyeIcon = new JLabel("👁");
        eyeIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        eyeIcon.setForeground(accentColor);
        eyeBtn.setLayout(new BorderLayout());
        eyeBtn.add(eyeIcon);
        
        // Toggle functionality
        eyeBtn.addActionListener(new ActionListener() {
            private boolean isVisible = false;
            private JTextField textField;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                JPanel parent = (JPanel) passwordField.getParent();
                
                if (!isVisible) {
                    // Switch to visible text
                    textField = new JTextField();
                    textField.setText(new String(passwordField.getPassword()));
                    textField.setBounds(passwordField.getBounds());
                    textField.setBackground(new Color(0, 64, 64));
                    textField.setForeground(Color.WHITE);
                    textField.setFont(passwordField.getFont());
                    textField.setBorder(passwordField.getBorder());
                    textField.setSelectionColor(accentColor);
                    
                    // Sync text changes back to password field
                    textField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                        public void insertUpdate(javax.swing.event.DocumentEvent e) {
                            passwordField.setText(textField.getText());
                        }
                        public void removeUpdate(javax.swing.event.DocumentEvent e) {
                            passwordField.setText(textField.getText());
                        }
                        public void changedUpdate(javax.swing.event.DocumentEvent e) {
                            passwordField.setText(textField.getText());
                        }
                    });
                    
                    parent.add(textField);
                    parent.remove(passwordField);
                    parent.revalidate();
                    parent.repaint();
                    
                    // Change to closed eye
                    eyeIcon.setText("🙈");
                    isVisible = true;
                } else {
                    // Switch back to password field
                    passwordField.setText(textField.getText());
                    parent.remove(textField);
                    parent.add(passwordField);
                    parent.revalidate();
                    parent.repaint();
                    
                    // Change to open eye
                    eyeIcon.setText("👁");
                    isVisible = false;
                }
            }
        });
        
        return eyeBtn;
    }
    // === SIDEBAR NAVIGATION METHODS ===
    private void goToDashboard() {
        AdminDashboard dashboard = new AdminDashboard();
        dashboard.setVisible(true);
        this.dispose();
    }
    
    private void goToPackages() {
        PackagesTable pg = new PackagesTable();
        pg.setVisible(true);
        pg.pack();
        pg.setLocationRelativeTo(null);
        this.dispose();
    }
    
    private void goToReservations() {
        ReservationsTable rf = new ReservationsTable();
        rf.setVisible(true);
        rf.pack();
        rf.setLocationRelativeTo(null);
        this.dispose();
    }
    
    private void goToUsers() {
        UsersTable utbl = new UsersTable();
        utbl.setVisible(true);
        utbl.pack();
        utbl.setLocationRelativeTo(null);
        this.dispose();
    }
    
    private void goToProfile() {
        UsersProf2 users = new UsersProf2();
        users.setVisible(true);
        users.pack();
        users.setLocationRelativeTo(null);
        this.dispose();
    }
    
    private void performLogout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
            "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            Session.u_id = 0;
            Session.fullname = null;
            Session.type = null;
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
   // === PASSWORD CHANGE LOGIC ===
    private void changePassword() {
        String currentPass = new String(txtCurrentPassword.getPassword());
        String newPass = new String(txtNewPassword.getPassword());
        String confirmPass = new String(txtConfirmPassword.getPassword());
        
        // Validation
        if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "❌ New passwords do not match!", "Password Mismatch", JOptionPane.ERROR_MESSAGE);
            txtConfirmPassword.setText("");
            txtConfirmPassword.requestFocus();
            return;
        }
        
        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "⚠️ New password must be at least 6 characters!", "Password Too Short", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Verify current password
        if (!verifyCurrentPassword(currentPass)) {
            JOptionPane.showMessageDialog(this, "❌ Current password is incorrect!", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            txtCurrentPassword.setText("");
            txtCurrentPassword.requestFocus();
            return;
        }
        
        // Update password (with hashing)
        if (updatePassword(hashPassword(newPass))) {
            JOptionPane.showMessageDialog(this, 
                "✅ Password changed successfully!\nPlease use your new password for future logins.", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear fields
            txtCurrentPassword.setText("");
            txtNewPassword.setText("");
            txtConfirmPassword.setText("");
            txtCurrentPassword.requestFocus();
        }
    }
    
    private boolean verifyCurrentPassword(String currentPass) {
        try (java.sql.Connection conn = config.config.connectDB()) {
            String query = "SELECT password FROM tbl_accounts WHERE u_id = ? AND type = 'ADMIN'";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setInt(1, Session.u_id);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                return rs.getString("password").equals(hashPassword(currentPass));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
    
    private boolean updatePassword(String hashedPassword) {
        try (java.sql.Connection conn = config.config.connectDB()) {
            String query = "UPDATE tbl_accounts SET password = ? WHERE u_id = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, hashedPassword);
            pst.setInt(2, Session.u_id);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
    
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashedBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password; // Fallback
        }
    }
    
    private void setIconToLabel(String imagePath, JLabel label) {
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
            Image img = icon.getImage();
            Image scaledImg = img.getScaledInstance(120, 150, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(scaledImg));
        } catch (Exception e) {
            label.setText("LOGO");
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(SecuritySettings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SecuritySettings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SecuritySettings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SecuritySettings.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new SecuritySettings().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}

  
