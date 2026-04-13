package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import utils.DBConnection;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentDashboard extends Application {

    private int studentId;
    private ComboBox<String> courseBox = new ComboBox<>();
    private ListView<String> docList = new ListView<>();

    public StudentDashboard() {}

    public StudentDashboard(int studentId) {
        this.studentId = studentId;
    }

    @Override
    public void start(Stage stage) {
        Label title = new Label("Student Dashboard - View Documents");
        Button downloadBtn = new Button("Download Document");
        Button logoutBtn = new Button("Logout");
        Label lblMsg = new Label();

        loadCourses();

        courseBox.setOnAction(e -> {
            if (courseBox.getValue() != null) {
                loadDocuments(getCourseId(courseBox.getValue()));
            }
        });

        downloadBtn.setOnAction(e -> {
            String selected = docList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                lblMsg.setText("Select a document first!");
                return;
            }

            String docName = selected.split(" \\[")[0];

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "SELECT file_path FROM documents WHERE doc_name=?");
                ps.setString(1, docName);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    String filePath = rs.getString("file_path");
                    File sourceFile = new File(filePath);
                    FileChooser fc = new FileChooser();
                    fc.setInitialFileName(sourceFile.getName());
                    File destFile = fc.showSaveDialog(stage);

                    if (destFile != null) {
                        try (FileInputStream fis = new FileInputStream(sourceFile);
                             FileOutputStream fos = new FileOutputStream(destFile)) {
                            byte[] buffer = new byte[1024];
                            int len;
                            while ((len = fis.read(buffer)) > 0) {
                                fos.write(buffer, 0, len);
                            }
                            lblMsg.setText("Downloaded: " + destFile.getAbsolutePath());
                        }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                lblMsg.setText("Error: " + ex.getMessage());
            }
        });

        logoutBtn.setOnAction(e -> {
            stage.close();
            try {
                new Login().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox layout = new VBox(10,
                title,
                courseBox,
                docList,
                new HBox(10, downloadBtn, logoutBtn),
                lblMsg
        );

        layout.setStyle("-fx-padding:20");
        stage.setScene(new Scene(layout, 700, 450));
        stage.setTitle("Student Dashboard");
        stage.show();
    }

    private void loadCourses() {
        courseBox.getItems().clear();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT DISTINCT c.course_name FROM courses c JOIN documents d ON c.id=d.course_id");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                courseBox.getItems().add(rs.getString("course_name"));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void loadDocuments(int courseId) {
        docList.getItems().clear();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT doc_name, doc_type, topic FROM documents WHERE course_id=?");
            ps.setInt(1, courseId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String doc = rs.getString("doc_name") + " [" + rs.getString("doc_type") + "] Topic: " + rs.getString("topic");
                docList.getItems().add(doc);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private int getCourseId(String courseName) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM courses WHERE course_name=?");
            ps.setString(1, courseName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }
}
