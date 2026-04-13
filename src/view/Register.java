package view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import utils.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class Register extends Application {

    @Override
    public void start(Stage stage) {
        Label userLbl = new Label("Username:");
        TextField userTxt = new TextField();

        Label passLbl = new Label("Password:");
        PasswordField passTxt = new PasswordField();

        Label roleLbl = new Label("Role:");
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("teacher", "student");

        Button regBtn = new Button("Register");
        Button loginBtn = new Button("Back to Login");

        Label msg = new Label();

        GridPane grid = new GridPane();
        grid.setVgap(10);
        grid.setHgap(10);

        grid.add(userLbl, 0, 0);
        grid.add(userTxt, 1, 0);
        grid.add(passLbl, 0, 1);
        grid.add(passTxt, 1, 1);
        grid.add(roleLbl, 0, 2);
        grid.add(cbRole, 1, 2);
        grid.add(regBtn, 1, 3);
        grid.add(loginBtn, 1, 4);
        grid.add(msg, 1, 5);

        regBtn.setOnAction(e -> {
            String username = userTxt.getText();
            String password = passTxt.getText();
            String role = cbRole.getValue();

            if (username.isEmpty() || password.isEmpty() || role == null) {
                msg.setText("Fill all fields!");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO users(username,password,role) VALUES(?,?,?)");
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);
                ps.executeUpdate();
                msg.setText("Registered Successfully!");
                userTxt.clear();
                passTxt.clear();
                cbRole.getSelectionModel().clearSelection();
            } catch (Exception ex) {
                ex.printStackTrace();
                msg.setText("Error: " + ex.getMessage());
            }
        });

        loginBtn.setOnAction(e -> {
            stage.close();
            try {
                new Login().start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        stage.setScene(new Scene(grid, 350, 350));
        stage.setTitle("Register");
        stage.show();
    }
}
