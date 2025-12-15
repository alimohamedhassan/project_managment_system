package gui;

import service.ProjectService;
import model.User;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {

    private ProjectService projectService;

    // عناصر الشاشة
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginFrame() {
        // 1. تجهيز الـ Service (المحرك)
        projectService = new ProjectService();

        // 2. إعدادات النافذة الأساسية
        setTitle("Project Management System - Login");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // لتظهر في منتصف الشاشة
        setLayout(new GridLayout(4, 1, 10, 10)); // ترتيب العناصر فوق بعض

        // 3. إنشاء العناصر
        JLabel titleLabel = new JLabel("Welcome! Please Login", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));

        emailField = new JTextField();
        emailField.setBorder(BorderFactory.createTitledBorder("Email"));

        passwordField = new JPasswordField();
        passwordField.setBorder(BorderFactory.createTitledBorder("Password"));

        loginButton = new JButton("Login");
        loginButton.setBackground(new Color(70, 130, 180)); // لون أزرق
        loginButton.setForeground(Color.WHITE);

        // 4. إضافة العناصر للنافذة
        add(titleLabel);
        add(emailField);
        add(passwordField);
        add(loginButton);

        // 5. برمجة زر الدخول (Action Listener)
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // التحقق من وجود أدمن افتراضي (مثلما فعلنا في Main)
        if (projectService.getAllUsers().isEmpty()) {
            // (تنبيه: في الوضع الحقيقي نستخدم service.createUser، هنا فقط للتجربة السريعة)
            JOptionPane.showMessageDialog(null, "No users found! Please run the Console App once to generate Admin.");
        }
    }

    private void handleLogin() {
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        User user = projectService.login(email, password);

        if (user != null) {
            // الدخول ناجح
            JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user.getName());

            // --- هذا هو التعديل الجديد: فتح شاشة Dashboard وإغلاق شاشة Login ---
            new DashboardFrame(user, projectService).setVisible(true);

            // إغلاق شاشة الدخول الحالية
            this.dispose();
        } else {
            // الدخول فاشل
            JOptionPane.showMessageDialog(this, "Invalid Email or Password!", "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // دالة Main صغيرة لتجربة الشاشة وحدها
    public static void main(String[] args) {
        // تشغيل الشاشة
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}