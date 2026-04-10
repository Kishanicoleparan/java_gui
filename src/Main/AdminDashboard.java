/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Main;


import java.util.HashSet;
import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import com.toedter.calendar.JDateChooser;



/**
 *
 * @author Admin
 */
public class AdminDashboard extends javax.swing.JFrame {
// Stat labels for dynamic update
    // UI Colors
    // 🌿 Dark Green Theme Colors
Color sidebarColor = new Color(0, 0, 0);          // Black Sidebar for contrast
Color bodyColor = new Color(0, 51, 51);          // Deep Dark Green
Color headerColor = new Color(0, 77, 77);        // Slightly lighter Green for Header
Color accentColor = new Color(0, 204, 153);      // Emerald Green for Buttons/Accents

    private JLabel lblTotalReservations, lblActiveCustomers, lblPendingReservations;
    private JDateChooser dateFilter;
    private DefaultCategoryDataset dataset;
    private JFreeChart chart;

    public AdminDashboard() {
        initComponents();
        setupModernUI();
        loadDashboardData();
  

    // If logged in, continue loading dashboard
    setIconToLabel("/images/redefined.png", jLabel2);
    jLabelwel.setText("Welcome! " + Session.fullname);

    setTitle("Catering Reservation Dashboard");
   
    jPanel1.setLayout(new BorderLayout());

    setLocationRelativeTo(null);
    setDefaultCloseOperation(EXIT_ON_CLOSE);

    setupDashboard();
    loadDashboardData();
    setupChart();
}

  
private void setupModernUI() {
        setTitle("Redefined Catering - Admin Dashboard");
        setLocationRelativeTo(null);
        
        // Fix jLabelwel to show session name
        jLabelwel.setText("Welcome, " + Session.fullname);
        
        // Main Background
        jPanel1.setBackground(bodyColor);
        Jpanel3.setBackground(bodyColor);
        
        // Setup the Dynamic Dashboard Content Area
        JPanel dashboardArea = new JPanel(null);
        dashboardArea.setBackground(bodyColor);
        jPanel1.add(dashboardArea, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 60, 570, 480));

        // Create Stat Cards with better spacing
        lblTotalReservations = createStatCard("Total Reservations", "0");
        lblActiveCustomers = createStatCard("Active Customers", "0");
        lblPendingReservations = createStatCard("Pending", "0");

        lblTotalReservations.setBounds(20, 20, 160, 100);
        lblActiveCustomers.setBounds(200, 20, 160, 100);
        lblPendingReservations.setBounds(380, 20, 160, 100);

        dashboardArea.add(lblTotalReservations);
        dashboardArea.add(lblActiveCustomers);
        dashboardArea.add(lblPendingReservations);

        // Filter Section
        JLabel filterLabel = new JLabel("Filter Date:");
        filterLabel.setForeground(Color.WHITE);
        filterLabel.setBounds(20, 140, 80, 25);
        
        dateFilter = new JDateChooser();
        dateFilter.setBounds(100, 140, 150, 25);

        JButton btnFilter = new JButton("Apply Filter");
        btnFilter.setBounds(260, 140, 120, 25);
        btnFilter.setBackground(accentColor);
        btnFilter.setForeground(Color.WHITE);
        btnFilter.addActionListener(e -> loadDashboardData());

        dashboardArea.add(filterLabel);
        dashboardArea.add(dateFilter);
        dashboardArea.add(btnFilter);

        // Chart setup
        dataset = new DefaultCategoryDataset();
        chart = ChartFactory.createLineChart("Reservation Trends", "Date", "Count", dataset);
        
        // Chart Styling
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.GRAY);
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBounds(20, 180, 520, 270);
        dashboardArea.add(chartPanel);
    }

  private JLabel createStatCard(String title, String value) {
    // Gigamit nato ang HTML para sa spacing ug font weight
    JLabel label = new JLabel("<html><div style='text-align: center; font-family: sans-serif;'>"
            + "<span style='font-size: 10px; color: #b2bec3;'>" + title.toUpperCase() + "</span><br>"
            + "<span style='font-size: 22px; color: #ffffff;'><b>" + value + "</b></span>"
            + "</div></html>");
    
    label.setOpaque(true);
    // Mas ngitngit nga green para sa card body aron mo-lutaw ang text
    label.setBackground(new Color(0, 64, 64)); 
    label.setHorizontalAlignment(SwingConstants.CENTER);
    
    // Emerald green line sa ubos para sa "active" feel
    label.setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, accentColor)); 
    
    return label;
}
  private void setupChart() {
    dataset = new DefaultCategoryDataset();
    chart = ChartFactory.createLineChart(
        "Reservation Trends", // Chart Title
        "Timeline",           // X-Axis
        "Count",              // Y-Axis
        dataset
    );

    // --- Styling sa JFreeChart ---
    chart.setBackgroundPaint(new Color(0, 80, 80)); // Match sa dashboard background
    chart.getTitle().setPaint(Color.WHITE);

    CategoryPlot plot = chart.getCategoryPlot();
    plot.setBackgroundPaint(new Color(0, 64, 64)); // Darker interior plot
    plot.setDomainGridlinePaint(new Color(0, 153, 153)); // Teal gridlines
    plot.setRangeGridlinePaint(new Color(0, 153, 153));
    
    // Usbon ang color sa line ngadto sa Emerald Green
    LineAndShapeRenderer renderer = new LineAndShapeRenderer();
    renderer.setSeriesPaint(0, accentColor); // Ang line color
    renderer.setSeriesStroke(0, new BasicStroke(3.0f)); // Mas bagnot nga line
    plot.setRenderer(renderer);

    // Usbon ang color sa Axis Labels
    plot.getDomainAxis().setTickLabelPaint(Color.WHITE);
    plot.getDomainAxis().setLabelPaint(Color.WHITE);
    plot.getRangeAxis().setTickLabelPaint(Color.WHITE);
    plot.getRangeAxis().setLabelPaint(Color.WHITE);

    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    chartPanel.setBackground(new Color(0, 102, 102));
    
    // I-apply kini sa imong setupDashboard() area
}
  private void loadDashboardData() {
    // Gigamit nato ang try-with-resources para sa Connection
    try (java.sql.Connection conn = config.config.connectDB()) {
        
        // --- 1. TOTAL RESERVATIONS ---
        String totalQuery = "SELECT COUNT(*) FROM tbl_reservations";
        try (java.sql.PreparedStatement pst1 = conn.prepareStatement(totalQuery);
             java.sql.ResultSet rs1 = pst1.executeQuery()) {
            if (rs1.next()) {
                updateCard(lblTotalReservations, "Total Reservations", rs1.getInt(1));
            }
        }

        // --- 2. ACTIVE CUSTOMERS ---
        String activeQuery = "SELECT COUNT(*) FROM tbl_accounts WHERE status='APPROVED'";
        try (java.sql.PreparedStatement pst2 = conn.prepareStatement(activeQuery);
             java.sql.ResultSet rs2 = pst2.executeQuery()) {
            if (rs2.next()) {
                updateCard(lblActiveCustomers, "Active Customers", rs2.getInt(1));
            }
        }

        // --- 3. PENDING RESERVATIONS ---
        String pendingQuery = "SELECT COUNT(*) FROM tbl_reservations WHERE status='PENDING'";
        try (java.sql.PreparedStatement pst3 = conn.prepareStatement(pendingQuery);
             java.sql.ResultSet rs3 = pst3.executeQuery()) {
            if (rs3.next()) {
                updateCard(lblPendingReservations, "Pending", rs3.getInt(1));
            }
        }

        // --- 4. CHART DATA LOGIC ---
        dataset.clear(); // Limpyohan ang karaan nga data sa chart
        
        StringBuilder chartQuery = new StringBuilder("SELECT event_date, COUNT(*) as total FROM tbl_reservations ");
        
        // I-check kung naay napili nga date sa filter
        boolean hasDate = (dateFilter.getDate() != null);
        if (hasDate) {
            chartQuery.append("WHERE event_date = ? ");
        }
        chartQuery.append("GROUP BY event_date ORDER BY event_date ASC");

        try (java.sql.PreparedStatement pstChart = conn.prepareStatement(chartQuery.toString())) {
            if (hasDate) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                pstChart.setString(1, sdf.format(dateFilter.getDate()));
            }

            try (java.sql.ResultSet rsChart = pstChart.executeQuery()) {
                while (rsChart.next()) {
                    // Ang rsChart.getString("event_date") mohatag og format nga "YYYY-MM-DD"
                    // Mao ni ang i-display sa X-Axis sa imong chart
                    dataset.addValue(rsChart.getInt("total"), "Reservations", rsChart.getString("event_date"));
                }
            }
        }

    } catch (java.sql.SQLException e) {
        // Mas maayo nga naay visual alert para sa admin
        JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "System Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
    private void updateCard(JLabel label, String title, int value) {
    label.setText("<html><div style='text-align: center; font-family: sans-serif;'>"
            + "<span style='font-size: 10px; color: #b2bec3;'>" + title.toUpperCase() + "</span><br>"
            + "<span style='font-size: 22px; color: #ffffff;'><b>" + value + "</b></span>"
            + "</div></html>");
}
 private void setupDashboard() {
    // Clear old components
    jPanel1.removeAll();
    jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

    // 1. SIDEBAR (Fixed at Black)
    jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 220, 540));

    // 2. TOP HEADER (Dark Green Header)
    Jpanel3.setBackground(new Color(0, 102, 102)); 
    jPanel1.add(Jpanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 0, 580, 60));

    // 3. MAIN DASHBOARD AREA (Deep Dark Green)
    JPanel dashboardArea = new JPanel();
    dashboardArea.setLayout(null);
    dashboardArea.setOpaque(true);
    dashboardArea.setBackground(new Color(0, 102, 102)); // 👈 Dark Green Background

    jPanel1.add(dashboardArea, 
            new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 60, 580, 480));

    // 4. STAT CARDS
    // Nindot ang Blue cards batok sa Green background, pero pwede pud nimo himoong Dark Gray
    lblTotalReservations = createStatCard("Total Reservations", "0");
    lblActiveCustomers = createStatCard("Active Customers", "0");
    lblPendingReservations = createStatCard("Pending Reservations", "0");

    lblTotalReservations.setBounds(20, 20, 160, 100);
    lblActiveCustomers.setBounds(200, 20, 160, 100);
    lblPendingReservations.setBounds(380, 20, 160, 100);

    dashboardArea.add(lblTotalReservations);
    dashboardArea.add(lblActiveCustomers);
    dashboardArea.add(lblPendingReservations);

    // 5. DATE FILTER
    JLabel filterLabel = new JLabel("Filter by Date:");
    filterLabel.setForeground(Color.WHITE);
    filterLabel.setBounds(20, 140, 100, 25);
    
    dateFilter = new JDateChooser();
    dateFilter.setBounds(120, 140, 150, 25);

    JButton btnFilter = new JButton("Filter");
    btnFilter.setBounds(280, 140, 100, 25);
    btnFilter.setBackground(new Color(0, 204, 153)); // Emerald Green Button
    btnFilter.setForeground(Color.BLACK);
    btnFilter.addActionListener(e -> loadDashboardData());

    dashboardArea.add(filterLabel);
    dashboardArea.add(dateFilter);
    dashboardArea.add(btnFilter);

    // 6. CHART
    dataset = new DefaultCategoryDataset();
    chart = ChartFactory.createLineChart("Reservation Trend", "Date", "Count", dataset);
    
    ChartPanel chartPanel = new ChartPanel(chart);
    chartPanel.setBounds(20, 190, 540, 260);
    dashboardArea.add(chartPanel);

    dashboardArea.revalidate();
    dashboardArea.repaint();
}



    

    
   
    private void setIconToLabel(String imagePath, javax.swing.JLabel label) {

    ImageIcon icon = new ImageIcon(getClass().getResource(imagePath));
    Image img = icon.getImage();

    Image scaledImg = img.getScaledInstance(
            label.getWidth(),
            label.getHeight(),
            Image.SCALE_SMOOTH
    );

    label.setIcon(new ImageIcon(scaledImg));
}




    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jButton1ViewUsers = new javax.swing.JButton();
        UserProfile = new javax.swing.JButton();
        logout = new javax.swing.JButton();
        jButton3Reservations = new javax.swing.JButton();
        jButton4Packages = new javax.swing.JButton();
        jButton5dashboard = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jButton1security = new javax.swing.JButton();
        Jpanel3 = new javax.swing.JPanel();
        jLabelwelcome = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabelwel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowActivated(java.awt.event.WindowEvent evt) {
                formWindowActivated(evt);
            }
        });
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jButton1ViewUsers.setBackground(new java.awt.Color(0, 204, 204));
        jButton1ViewUsers.setText("Users");
        jButton1ViewUsers.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ViewUsersActionPerformed(evt);
            }
        });
        jPanel2.add(jButton1ViewUsers, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 360, 140, -1));

        UserProfile.setBackground(new java.awt.Color(0, 204, 204));
        UserProfile.setText("Profile");
        UserProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                UserProfileActionPerformed(evt);
            }
        });
        jPanel2.add(UserProfile, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 440, 140, -1));

        logout.setBackground(new java.awt.Color(0, 204, 204));
        logout.setText("Logout");
        logout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutActionPerformed(evt);
            }
        });
        jPanel2.add(logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 480, 140, -1));

        jButton3Reservations.setBackground(new java.awt.Color(0, 204, 204));
        jButton3Reservations.setText("Reservations");
        jButton3Reservations.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ReservationsActionPerformed(evt);
            }
        });
        jPanel2.add(jButton3Reservations, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 310, 140, -1));

        jButton4Packages.setBackground(new java.awt.Color(0, 204, 204));
        jButton4Packages.setText("Packages");
        jButton4Packages.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4PackagesActionPerformed(evt);
            }
        });
        jPanel2.add(jButton4Packages, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 260, 140, -1));

        jButton5dashboard.setBackground(new java.awt.Color(0, 204, 204));
        jButton5dashboard.setText("Dashboard");
        jButton5dashboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5dashboardActionPerformed(evt);
            }
        });
        jPanel2.add(jButton5dashboard, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 210, 140, -1));

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/redefined.png"))); // NOI18N
        jLabel2.setOpaque(true);
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 20, -1, 150));

        jButton1security.setBackground(new java.awt.Color(0, 204, 204));
        jButton1security.setText("Security");
        jButton1security.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1securityActionPerformed(evt);
            }
        });
        jPanel2.add(jButton1security, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 400, 140, -1));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 220, 540));

        Jpanel3.setBackground(new java.awt.Color(0, 102, 102));
        Jpanel3.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabelwelcome.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        Jpanel3.add(jLabelwelcome, new org.netbeans.lib.awtextra.AbsoluteConstraints(161, 19, -1, -1));

        jLabel6.setBackground(new java.awt.Color(255, 255, 255));
        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Admin Dashboard");
        Jpanel3.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 10, -1, -1));

        jLabelwel.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabelwel.setForeground(new java.awt.Color(255, 255, 255));
        jLabelwel.setText("jLabel1");
        Jpanel3.add(jLabelwel, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 10, -1, -1));

        jPanel1.add(Jpanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 0, 590, 60));

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 800, 540));

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void logoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutActionPerformed
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            // ✅ Clear session data
            Session.u_id = 0;
            Session.fullname = null;
            Session.type = null;

            // ✅ Go back to login
            LoginForm lgf = new LoginForm();
            lgf.setVisible(true);
            lgf.pack();
            lgf.setLocationRelativeTo(null);

            // ✅ Close current window
            this.dispose();
        }
    }//GEN-LAST:event_logoutActionPerformed

    private void UserProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UserProfileActionPerformed
        UsersProf2 users = new UsersProf2();
        users.setVisible(true);
        users.pack();
        users.setLocationRelativeTo(null);
        this.dispose();
    }//GEN-LAST:event_UserProfileActionPerformed

    private void jButton1ViewUsersActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ViewUsersActionPerformed
        UsersTable utbl = new UsersTable();
        utbl.setVisible(true);
        utbl.pack();
        utbl.setLocationRelativeTo(null);
        this.dispose();
    }//GEN-LAST:event_jButton1ViewUsersActionPerformed

    private void jButton4PackagesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4PackagesActionPerformed
    PackagesTable pg = new PackagesTable();
    pg.setVisible(true);
    pg.pack();
    pg.setLocationRelativeTo(null);
    this.dispose();
    }//GEN-LAST:event_jButton4PackagesActionPerformed

    private void jButton5dashboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5dashboardActionPerformed
      AdminDashboard adm = new AdminDashboard();
      adm.setVisible(true);
      this.dispose();

    }//GEN-LAST:event_jButton5dashboardActionPerformed

    private void jButton3ReservationsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ReservationsActionPerformed
    ReservationsTable rf = new ReservationsTable();
    rf.setVisible(true);
    rf.pack();
    rf.setLocationRelativeTo(null);
    this.dispose();
    }//GEN-LAST:event_jButton3ReservationsActionPerformed

    private void formWindowActivated(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowActivated
       // 🔐 CHECK LOGIN FIRST
    if (Session.u_id == 0) {

        JOptionPane.showMessageDialog(this, "Please login first!");

        // Open login form
        LoginForm login = new LoginForm();
        login.setVisible(true);
        login.pack();
        login.setLocationRelativeTo(null);

        // Close this dashboard immediately
        this.dispose();
        return;
    }
    }//GEN-LAST:event_formWindowActivated

    private void jButton1securityActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1securityActionPerformed
       // Open Security Settings with Password Change
    SecuritySettings security = new SecuritySettings();
    security.setVisible(true);
    security.pack();
    security.setLocationRelativeTo(null);
    // Don't dispose current dashboard - keep it open
    }//GEN-LAST:event_jButton1securityActionPerformed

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
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AdminDashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AdminDashboard().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Jpanel3;
    private javax.swing.JButton UserProfile;
    private javax.swing.JButton jButton1ViewUsers;
    private javax.swing.JButton jButton1security;
    private javax.swing.JButton jButton3Reservations;
    private javax.swing.JButton jButton4Packages;
    private javax.swing.JButton jButton5dashboard;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabelwel;
    private javax.swing.JLabel jLabelwelcome;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JButton logout;
    // End of variables declaration//GEN-END:variables
}
