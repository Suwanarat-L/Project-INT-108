package UI;

import Data.Subject;
import FileManager.SubjectManager;
import Helpers_Renderers.WindowHelper;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Scanner;

public class MainPage {
    JPanel MainPage;
    private JPanel menubutton;
    private JButton schedule_button;
    private JButton homework_button;
    private JButton grade_button;
    private JPanel deadlineToday;
    private JPanel datetime;
    private JPanel subjectNow;
    private JLabel date;
    private JLabel time;
    private JScrollPane header;
    private JTextArea taskTextArea;
    private JLabel studyNow;
    private JLabel dateLabel;
    private JLabel timeLabel;
    private JFrame frame;

    private final Subject[] todaySubjects;

    public MainPage() throws FileNotFoundException {
        frame = new JFrame();
        frame.setContentPane(MainPage);
        frame.setTitle("Study Management System");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1500, 900);
        frame.setLocationRelativeTo(null);

        //เปิดตารางเรียน
        SubjectManager course = new SubjectManager();
        todaySubjects = course.subjectAll();

        //แสดงเวลาตอนนี้
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss"); //จับรูปแบบเวลา
        Timer timer = new Timer(1000, e -> { //เครื่องเคาะเวลา 1000=1วิ
            time.setText(LocalTime.now().format(timeFormatter));
            //ทุก1วิข้อความตรงนาฬิกาจะเปลี่ยน
        });
        timer.start();

        //แสดงวันที่
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        date.setText(LocalDate.now().format(dayFormatter));

        //แสดงวิชาที่กำลังเรียน
        Timer timer2 = new Timer(1000, e -> {
            String today = LocalDate.now().getDayOfWeek().toString(); //getDayOfWeek() ex. monday tuesday
            LocalTime timeNow = LocalTime.now();
            boolean isStudy = false;

            if (todaySubjects != null) {
                for (Subject s : todaySubjects) {
                    if (s != null && s.getDay().equalsIgnoreCase(today)) { //เช็ควันที่ของวิชา
                        if (!timeNow.isBefore(s.getStartTime()) && timeNow.isBefore(s.getEndTime())) { //เช็คเวลา
                            studyNow.setText("Studying: " + s.getCode());
                            isStudy = true;
                            break;
                        }
                    }
                }
            }
            if (!isStudy) studyNow.setText("No Class");
        });
        timer2.start();

        //แสดงการบ้านที่ต้องส่งวันนี้ พวกการบ้านของก่่อนวันนี้ก็จะเด้งด้วย
        StringBuilder textToShow = new StringBuilder(); //กระดาษทดสำหรับเขียนข้อความ เขียนไปเรื่อยๆจนเจอคำว่าsettextถึงจะเอาไปแสดงผลหน้าจอ
        boolean hasTaskToday = false;
        try {
            File hwFile = new File("src/homework.txt");
            if (hwFile.exists()) {
                Scanner scanner = new Scanner(hwFile);
                LocalDate todayDate = LocalDate.now();
                while (scanner.hasNextLine()) {
                    String[] parts = scanner.nextLine().split(",");
                    if (parts.length >= 4) {
                        String subject = parts[0].trim();
                        String detail = parts[1].trim();
                        String deadlineDate = parts[2].trim();
                        String status = parts[3].trim();
                        if (status.equals("Completed")) continue; //เบรกข้อมูลต่อจากนี้ แล้วไปทำบรรทัดต่อไป

                        try {
                            LocalDate deadline = LocalDate.parse(deadlineDate, dayFormatter);
                            if (deadline.isEqual(todayDate) || deadline.isBefore(todayDate)) {
                                textToShow.append("• ").append(detail).append(" (").append(subject).append(")\n");
                                hasTaskToday = true;
                            }
                        } catch (Exception ex) {
                            System.out.println(ex.getMessage());
                        }
                    }
                }
                scanner.close();
            }
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        if (!hasTaskToday) textToShow.append("No homework due today");
        taskTextArea.setText(textToShow.toString()); //แสดงข้อความตรงช่องhomework

        frame.setVisible(true); //แสดงหน้าPage

        //เปลี่ยนไปหน้าอื่่น
        homework_button.addActionListener(e -> WindowHelper.switchWindow(homework_button, new HomeworkPage().mainPanel, "Homework"));
        schedule_button.addActionListener(e -> WindowHelper.switchWindow(schedule_button, new SchedulePage().mainPanel, "Schedule"));
        grade_button.addActionListener(e -> WindowHelper.switchWindow(grade_button, new GradePage().mainPanel, "Grade"));
    }

    public static void main(String[] args) throws FileNotFoundException {
        new MainPage();
    }

}