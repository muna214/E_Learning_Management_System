package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import utils.DBConnection;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TeacherDashboard extends Application {

    private int teacherId;
    private ComboBox<String> courseBox = new ComboBox<>();
    private ListView<String> docList = new ListView<>();

    public TeacherDashboard() {}

    public TeacherDashboard(int teacherId) {
        this.teacherId = teacherId;
    }

    @Override
    public void start(Stage stage) {
        Label title = new Label("Teacher Dashboard - Manage Courses & Documents");

        TextField tfCourseName = new TextField();
        tfCourseName.setPromptText("Course Name");

        TextField tfDocName = new TextField();
        tfDocName.setPromptText("Document Name");

        TextField tfTopic = new TextField();
        tfTopic.setPromptText("Topic");

        ComboBox<String> cbDocType = new ComboBox<>();
        cbDocType.getItems().addAll("Assignment", "CT Notes", "Lecture Notes");

        Button btnAddCourse = new Button("Add Course");
        Button btnUploadDoc = new Button("Upload Document");
        Button btnLogout = new Button("Logout");
        Label lblMsg = new Label();

        loadCourses();

        btnAddCourse.setOnAction(e -> {
            if (!tfCourseName.getText().isEmpty()) {
                try (Connection con = DBConnection.getConnection()) {
                    PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO courses(course_name,teacher_id) VALUES(?,?)");
                    ps.setString(1, tfCourseName.getText());
                    ps.setInt(2, teacherId);
                    ps.executeUpdate();
                    lblMsg.setText("Course Added!");
                    tfCourseName.clear();
                    loadCourses();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        btnUploadDoc.setOnAction(e -> {
            String docName = tfDocName.getText();
            String topic = tfTopic.getText();
            String docType = cbDocType.getValue();
            String courseName = courseBox.getValue();
            if (docName.isEmpty() || topic.isEmpty() || docType == null || courseName == null) {
                lblMsg.setText("Fill all fields!");
                return;
            }

            FileChooser fc = new FileChooser();
            File file = fc.showOpenDialog(stage);
            if (file != null) {
                try {
                    File dest = new File("uploads/" + file.getName());
                    Files.copy(file.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    try (Connection con = DBConnection.getConnection()) {
                        int courseId = getCourseId(courseName);
                        PreparedStatement ps = con.prepareStatement(
                                "INSERT INTO documents(doc_name, course_id, doc_type, topic, uploaded_by, file_path) VALUES(?,?,?,?,?,?)");
                        ps.setString(1, docName);
                        ps.setInt(2, courseId);
                        ps.setString(3, docType);
                        ps.setString(4, topic);
                        ps.setInt(5, teacherId);
                        ps.setString(6, dest.getAbsolutePath());
                        ps.executeUpdate();
                        lblMsg.setText("Document Uploaded Successfully!");
                        tfDocName.clear();
                        tfTopic.clear();
                        cbDocType.getSelectionModel().clearSelection();
                        loadDocuments(courseId);
                    }

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        courseBox.setOnAction(e -> {
            if (courseBox.getValue() != null) {
                loadDocuments(getCourseId(courseBox.getValue()));
            }
        });

        btnLogout.setOnAction(e -> {
            stage.close();
            try {
                new Login().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        VBox layout = new VBox(10,
                title,
                new HBox(10, tfCourseName, btnAddCourse),
                new HBox(10, tfDocName, cbDocType, tfTopic, btnUploadDoc),
                new HBox(10, courseBox),
                new HBox(10, docList),
                btnLogout,
                lblMsg
        );

        layout.setStyle("-fx-padding:20");
        stage.setScene(new Scene(layout, 800, 500));
        stage.setTitle("Teacher Dashboard");
        stage.show();
    }

    private void loadCourses() {
        courseBox.getItems().clear();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT course_name FROM courses WHERE teacher_id=?");
            ps.setInt(1, teacherId);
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
            PreparedStatement ps = con.prepareStatement("SELECT id FROM courses WHERE course_name=? AND teacher_id=?");
            ps.setString(1, courseName);
            ps.setInt(2, teacherId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return -1;
    }
}
