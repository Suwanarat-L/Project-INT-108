package UI;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.util.Locale;

import Helpers_Renderers.WindowHelper;

public class GradePage {
    JPanel mainPanel;
    private JPanel GPANowPanel;
    private JPanel simulationPanel;
    private JLabel Header1;
    private JLabel currenGPAX;
    private JLabel totalCredits;
    private JTextField currenGPAX_txt;
    private JTextField totalCredits_txt;
    private JLabel header2;
    private JTable simulationTable;
    private JPanel buttom;
    private JButton calculateSave_button;
    private JButton removeCourse_button;
    private JButton back_button;
    private JButton addCourse_button;
    private JLabel totalGPAX;

    public GradePage() {
        //สร้างตาราง
        String[] columns = {"Subject", "Credits", "Target Grade"};
        DefaultTableModel model = new DefaultTableModel(null, columns);
        simulationTable.setModel(model);

        //ตกแต่งตาราง
        simulationTable.setRowHeight(50);
        simulationTable.getTableHeader().setBackground(new Color(43, 130, 212));
        simulationTable.getTableHeader().setForeground(Color.WHITE);
        simulationTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        simulationTable.getTableHeader().setPreferredSize(new Dimension(100, 45));
        simulationTable.setGridColor(new Color(220, 230, 240));
        simulationTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        simulationTable.setSelectionBackground(new Color(175, 215, 250));

        back_button.addActionListener(e -> {
            try {
                WindowHelper.switchWindow(back_button, new MainPage().MainPage, "Study Management System");
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
            }
        });

        addCourse_button.addActionListener(e -> {
            String subject = JOptionPane.showInputDialog("Subject Name:");
            if (subject == null || subject.trim().isEmpty()) return;

            int credits = Integer.parseInt(JOptionPane.showInputDialog("Credit:"));
            if (credits <= 0) return;

            String grade = JOptionPane.showInputDialog("Expected Grade:");
            if (grade == null || grade.trim().isEmpty()) return;

            model.addRow(new Object[]{subject, credits, grade}); //ลงตาราง
        });

        removeCourse_button.addActionListener(e -> {
            String target = JOptionPane.showInputDialog("Subject Name:");
            if (target != null && !target.trim().isEmpty()) {
                boolean found = false;
                for (int i = 0; i < model.getRowCount(); i++) {
                    if (model.getValueAt(i, 0).toString().equalsIgnoreCase(target)) {
                        model.removeRow(i);
                        found = true;
                        break;
                    }
                }
                if (!found) JOptionPane.showMessageDialog(null, "Invalid Subject Name");
            }
        });

        calculateSave_button.addActionListener(e -> {
            try {
                double curG = Double.parseDouble(currenGPAX_txt.getText());
                int curC = Integer.parseInt(totalCredits_txt.getText());
                double totalPoints = curG * curC;
                int totalCredits = curC;

                for (int i = 0; i < model.getRowCount(); i++) {
                    int c = Integer.parseInt(model.getValueAt(i, 1).toString());
                    double g = convertGradeToPoint(model.getValueAt(i, 2).toString());
                    totalPoints += (g * c);
                    totalCredits += c;
                }
                totalGPAX.setText(String.format("Total GPAX: %.2f", (totalPoints / totalCredits)));
                JOptionPane.showMessageDialog(null, "GPAX calculated and saved successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Please enter valid numbers.",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private double convertGradeToPoint(String grade) {
        switch (grade.toUpperCase().trim()) {
            case "A":
                return 4.0;
            case "B+":
                return 3.5;
            case "B":
                return 3.0;
            case "C+":
                return 2.5;
            case "C":
                return 2.0;
            case "D+":
                return 1.5;
            case "D":
                return 1.0;
            default:
                return 0.0;
        }
    }

}