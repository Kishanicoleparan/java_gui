/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Main;

import config.config;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.text.SimpleDateFormat;
import java.text.ParseException;

/**
 *
 * @author Admin
 */
public class EditReservation extends javax.swing.JDialog {

    private int reservationId;
    private Runnable onUpdate; // Callback to refresh table
    private String status;

    public EditReservation(java.awt.Frame parent, boolean modal, int reservationId, Runnable onUpdate) {
        super(parent, modal);
        this.reservationId = reservationId;
        this.onUpdate = onUpdate;

        initComponents();
        // Setup time spinner
    setupTimeSpinner();

    loadReservationData();

        // --- Setup time spinner ---
        jSpinnertime.setModel(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(jSpinnertime, "hh:mm a");
        jSpinnertime.setEditor(timeEditor);
        jSpinnertime.setValue(new Date()); // default to now

        loadReservationData();

        
    
    }
private void setupTimeSpinner() {
    jSpinnertime.setModel(new SpinnerDateModel());
    JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(jSpinnertime, "hh:mm a");
    jSpinnertime.setEditor(timeEditor);
    jSpinnertime.setValue(new Date());
}
 private void loadReservationData() {
    String sql = "SELECT event_date, event_time, num_guests, venue, phone, status, event_type FROM tbl_reservations WHERE r_id=?";
    try (Connection conn = config.connectDB();
         PreparedStatement pst = conn.prepareStatement(sql)) {

        pst.setInt(1, reservationId);
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            loadDateField(rs);
            loadTimeField(rs);
            loadOtherFields(rs);
            checkApprovalStatus(rs);
        } else {
            JOptionPane.showMessageDialog(this, "Reservation not found.");
            dispose();
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error loading reservation: " + e.getMessage());
        e.printStackTrace();
        dispose();
    }
}

private void loadDateField(ResultSet rs) throws Exception {
    String dateText = rs.getString("event_date");
    
    if (dateText != null && !dateText.trim().isEmpty()) {
        try {
            // 1. Try standard DATE format "2024-01-15"
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date parsedDate = dateFormat.parse(dateText);
            if (parsedDate != null) {
                jDateChooserdate.setDate(parsedDate);
                return;
            }
        } catch (ParseException ignored) {}
        
        try {
            // 2. Try Unix timestamp (your case: "1780625680841")
            long timestamp = Long.parseLong(dateText);
            Date dateFromTimestamp = new Date(timestamp);
            jDateChooserdate.setDate(dateFromTimestamp);
            return;
        } catch (NumberFormatException ignored) {}
        
        try {
            // 3. Try DATETIME format "2024-01-15 14:30:00"
            SimpleDateFormat datetimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date parsedDate = datetimeFormat.parse(dateText);
            if (parsedDate != null) {
                jDateChooserdate.setDate(parsedDate);
                return;
            }
        } catch (ParseException ignored) {}
    }
    
    // Final fallback: today
    jDateChooserdate.setDate(new Date());
}

private void loadTimeField(ResultSet rs) throws Exception {
    String timeText = rs.getString("event_time");
    Calendar combinedCal = Calendar.getInstance();
    
    // Use date from date field for base
    Date dateValue = jDateChooserdate.getDate();
    if (dateValue != null) {
        combinedCal.setTime(dateValue);
    }
    
    if (timeText != null && !timeText.trim().isEmpty()) {
        try {
            // 1. Try DATETIME full format "2024-01-15 14:30:00"
            SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date fullDate = fullFormat.parse(timeText);
            if (fullDate != null) {
                Calendar fullCal = Calendar.getInstance();
                fullCal.setTime(fullDate);
                combinedCal.set(Calendar.HOUR_OF_DAY, fullCal.get(Calendar.HOUR_OF_DAY));
                combinedCal.set(Calendar.MINUTE, fullCal.get(Calendar.MINUTE));
                jSpinnertime.setValue(combinedCal.getTime());
                return;
            }
        } catch (ParseException ignored) {}
        
        try {
            // 2. Try TIME only "14:30:00"
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
            Date timeOnly = timeFormat.parse(timeText);
            Calendar timeCal = Calendar.getInstance();
            timeCal.setTime(timeOnly);
            combinedCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
            combinedCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
            jSpinnertime.setValue(combinedCal.getTime());
            return;
        } catch (ParseException ignored) {}
        
        try {
            // 3. Try Unix timestamp for time
            long timestamp = Long.parseLong(timeText);
            Date timeFromTimestamp = new Date(timestamp);
            Calendar timeCal = Calendar.getInstance();
            timeCal.setTime(timeFromTimestamp);
            combinedCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
            combinedCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
            jSpinnertime.setValue(combinedCal.getTime());
            return;
        } catch (NumberFormatException ignored) {}
    }
    
    // Final fallback: current time
    Calendar now = Calendar.getInstance();
    combinedCal.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY));
    combinedCal.set(Calendar.MINUTE, now.get(Calendar.MINUTE));
    jSpinnertime.setValue(combinedCal.getTime());
}
private void loadOtherFields(ResultSet rs) throws Exception {
    jSpinnerguests.setValue(rs.getInt("num_guests"));
    jTextFieldvenue.setText(rs.getString("venue") != null ? rs.getString("venue") : "");
    jTextFieldphone.setText(rs.getString("phone") != null ? rs.getString("phone") : "");
    
    // Event type
    try {
        String eventType = rs.getString("event_type");
        if (eventType != null && !eventType.isEmpty()) {
            jComboBox1.setSelectedItem(eventType);
        }
    } catch (Exception ignored) {}
}

private void checkApprovalStatus(ResultSet rs) throws Exception {
    status = rs.getString("status");
    if ("APPROVED".equalsIgnoreCase(status)) {
        jDateChooserdate.setEnabled(false);
        jSpinnertime.setEnabled(false);
        jSpinnerguests.setEnabled(false);
        jTextFieldvenue.setEnabled(false);
        jTextFieldphone.setEnabled(false);
        jComboBox1.setEnabled(false);
        jButtonsave.setEnabled(false);
        JOptionPane.showMessageDialog(this, "Reservation is APPROVED and cannot be edited.");
    }
}

   private void saveReservation() {
    try {
        Date selectedDate = jDateChooserdate.getDate();
        if (selectedDate == null) {
            JOptionPane.showMessageDialog(this, "Please select a date.");
            return;
        }

        Date spinnerTime = (Date) jSpinnertime.getValue();
        Calendar combined = Calendar.getInstance();
        combined.setTime(selectedDate);
        Calendar timeCal = Calendar.getInstance();
        timeCal.setTime(spinnerTime);
        combined.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
        combined.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
        combined.set(Calendar.SECOND, 0);

        // ALWAYS store as SQLite TEXT format
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        String eventDateText = dateFormat.format(combined.getTime());
        String eventTimeText = timeFormat.format(combined.getTime());

        int guests = (Integer) jSpinnerguests.getValue();
        String venue = jTextFieldvenue.getText().trim();
        String phone = jTextFieldphone.getText().trim();
        String eventType = (String) jComboBox1.getSelectedItem();

        String sql = "UPDATE tbl_reservations SET event_date=?, event_time=?, venue=?, num_guests=?, phone=?, event_type=? WHERE r_id=?";
        try (Connection conn = config.connectDB();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, eventDateText);   // DATE as TEXT "2024-01-15"
            pst.setString(2, eventTimeText);   // TIME as TEXT "2024-01-15 14:30:00"
            pst.setString(3, venue);
            pst.setInt(4, guests);
            pst.setString(5, phone);
            pst.setString(6, eventType);
            pst.setInt(7, reservationId);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "✅ Updated successfully!");
                if (onUpdate != null) onUpdate.run();
                dispose();
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        e.printStackTrace();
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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jButtoncancel = new javax.swing.JButton();
        jTextFieldphone = new javax.swing.JTextField();
        jDateChooserdate = new com.toedter.calendar.JDateChooser();
        jSpinnerguests = new javax.swing.JSpinner();
        jSpinnertime = new javax.swing.JSpinner();
        jLabel6 = new javax.swing.JLabel();
        jTextFieldvenue = new javax.swing.JTextField();
        jButtonsave = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(0, 102, 102));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Event Date:");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 100, -1, -1));

        jLabel2.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Number of Guests:");
        jPanel1.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 200, -1, 30));

        jLabel3.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Event Time:");
        jPanel1.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 150, -1, -1));

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Phone Number:");
        jPanel1.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 370, -1, -1));

        jButtoncancel.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jButtoncancel.setText("Cancel");
        jPanel1.add(jButtoncancel, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 470, 190, -1));
        jPanel1.add(jTextFieldphone, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 370, 190, 30));

        jDateChooserdate.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jDateChooserdateMouseClicked(evt);
            }
        });
        jPanel1.add(jDateChooserdate, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 90, 190, 30));
        jPanel1.add(jSpinnerguests, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 200, 190, 30));

        jSpinnertime.setModel(new javax.swing.SpinnerDateModel(new java.util.Date(), null, null, java.util.Calendar.AM_PM));
        jPanel1.add(jSpinnertime, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 150, 190, 30));

        jLabel6.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Venue:");
        jPanel1.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 320, -1, -1));
        jPanel1.add(jTextFieldvenue, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 320, 190, 30));

        jButtonsave.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jButtonsave.setText("Save");
        jButtonsave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonsaveActionPerformed(evt);
            }
        });
        jPanel1.add(jButtonsave, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 420, 190, -1));

        jPanel2.setBackground(new java.awt.Color(0, 153, 153));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Edit Reservation");
        jPanel2.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(150, 10, -1, 30));

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 460, 60));

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Wedding", "Birthday", "Corporate", "Christmas", "Valentines Day", "Fiesta", " " }));
        jPanel1.add(jComboBox1, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 250, 190, 40));

        jLabel7.setFont(new java.awt.Font("Tahoma", 0, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("Event Type:");
        jPanel1.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 260, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 459, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 516, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonsaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonsaveActionPerformed
     saveReservation();

    }//GEN-LAST:event_jButtonsaveActionPerformed

    private void jDateChooserdateMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jDateChooserdateMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jDateChooserdateMouseClicked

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
            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(EditReservation.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                // Replace 1 with a valid reservation ID in your database
            int testReservationId = 1;

                EditReservation dialog = new EditReservation(new javax.swing.JFrame(), true, testReservationId, () -> {});
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                 dialog.setLocationRelativeTo(null);
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButtoncancel;
    private javax.swing.JButton jButtonsave;
    private javax.swing.JComboBox<String> jComboBox1;
    private com.toedter.calendar.JDateChooser jDateChooserdate;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSpinner jSpinnerguests;
    private javax.swing.JSpinner jSpinnertime;
    private javax.swing.JTextField jTextFieldphone;
    private javax.swing.JTextField jTextFieldvenue;
    // End of variables declaration//GEN-END:variables
}
