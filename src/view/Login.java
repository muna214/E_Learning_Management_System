package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Login extends Application {

    @Override
    public void start(Stage stage) {
        Label userLbl = new Label("Username:");
        TextField userTxt = new TextField();

        Label passLbl = new Label("Password:");
        PasswordField passTxt = new PasswordField();

        Button loginBtn = new Button("Login");
        Button regBtn = new Button("Register");

        Label msg = new Label();

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);

        grid.add(userLbl, 0, 0);
        grid.add(userTxt, 1, 0);
        grid.add(passLbl, 0, 1);
        grid.add(passTxt, 1, 1);
        grid.add(loginBtn, 1, 2);
        grid.add(regBtn, 1, 3);
        grid.add(msg, 1, 4);

        loginBtn.setOnAction(e -> {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT * FROM users WHERE username=? AND password=?";
                PreparedStatement pst = con.prepareStatement(sql);
                pst.setString(1, userTxt.getText());
                pst.setString(2, passTxt.getText());
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String role = rs.getString("role");
                    stage.close();
                    if (role.equals("teacher")) {
                        new TeacherDashboard(userId).start(new Stage());
                    } else {
                        new StudentDashboard(userId).start(new Stage());
                    }
                } else {
                    msg.setText("Invalid Login!");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        regBtn.setOnAction(e -> {
            stage.close();
            try {
                new Register().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        stage.setScene(new Scene(grid, 350, 300));
        stage.setTitle("Login");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
