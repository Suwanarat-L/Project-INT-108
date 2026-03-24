package UI;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import FileManager.HomeworkTableModel;
import Helpers_Renderers.StatusRenderer;
import Helpers_Renderers.WindowHelper;

public class HomeworkPage {
    JPanel mainPanel;
    private JButton add_button;
    private JButton back_button;
    private JTable homeworkTable;
    private JPanel button;

    public HomeworkPage() {
        //ตกแต่งตาราง
        HomeworkTableModel tableModel = new HomeworkTableModel();
        homeworkTable.setModel(tableModel);
        homeworkTable.setRowHeight(55);
        homeworkTable.getTableHeader().setBackground(new Color(43, 130, 212));
        homeworkTable.getTableHeader().setForeground(Color.WHITE);
        homeworkTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        homeworkTable.getTableHeader().setPreferredSize(new Dimension(100, 50));
        homeworkTable.setGridColor(new Color(220, 230, 240));
        homeworkTable.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        homeworkTable.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        back_button.addActionListener(e -> {
            try {
                WindowHelper.switchWindow(back_button, new MainPage().MainPage, "Study Management System");
            } catch (Exception ex) {
                System.out.println(ex.getMessage());
            }
        });

        add_button.addActionListener(e -> {
            String subject = JOptionPane.showInputDialog("Subject:");
            if (subject == null || subject.trim().isEmpty()) return;

            String detail = JOptionPane.showInputDialog("Detail:");
            if (detail == null || detail.trim().isEmpty()) return;

            String deadline;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            do {
                deadline = JOptionPane.showInputDialog("Deadline (20/03/2026):");
                if (deadline == null || deadline.trim().isEmpty()) return;
                deadline = deadline.trim();
                try {
                    //แปลเป็นLocalDate
                    LocalDate.parse(deadline, dateFormatter);
                    break; //ถ้าแปลได้ก็เบรก

                } catch (DateTimeParseException ex) {
                    //ถ้าแปลไม่ได้
                    JOptionPane.showMessageDialog(null,
                            "Invalid date!\nPlease enter a valid date in dd/MM/yyyy format.\nExample: 25/03/2026",
                            "Date Error",
                            JOptionPane.ERROR_MESSAGE);

                    deadline = ""; //รีเซ็ต แล้วถามใหม่
                }
            } while (deadline.isEmpty());

            tableModel.addRow(new Object[]{subject.trim(), detail.trim(), deadline.trim(), "Not Started"}); //Addลงตาราง

        });

        //ไว้กดเปลี่ยนสถานะของการบ้าน
        homeworkTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = homeworkTable.rowAtPoint(e.getPoint());
                int col = homeworkTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 3) {
                    String currentStatus = homeworkTable.getValueAt(row, col).toString();
                    if (currentStatus.equals("Not Started")) {
                        if (JOptionPane.showConfirmDialog(null, "Are you sure you have completed this task?") == JOptionPane.YES_OPTION) {
                            tableModel.setValueAt("Completed", row, col);
                        }
                    } else if (currentStatus.equals("Completed")) {
                        if (JOptionPane.showConfirmDialog(null, "Change status back to 'Not Started'?") == JOptionPane.YES_OPTION) {
                            tableModel.setValueAt("Not Started", row, col);
                        }
                    }
                }
            }
        });

        //ไว้กดลบวิชา
        homeworkTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = homeworkTable.rowAtPoint(e.getPoint());
                int col = homeworkTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 0) {
                    String subjectName = tableModel.getValueAt(row, 0).toString();
                    String detail = tableModel.getValueAt(row, 1).toString();
                    int confirm = JOptionPane.showConfirmDialog(null,
                            "Are you sure you want to delete this homework?\n[" + subjectName + "] " + detail,
                            "Delete Confirmation",
                            JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        tableModel.removeRow(row);
                    }
                }
            }
        });
    }

}