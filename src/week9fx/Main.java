package week9fx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;

public class Main extends Application {

    private static final String URL  = "jdbc:mysql://localhost:3306/week9?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "admin123";

    private TextField sidField, nameField, ageField, addressField;
    private TextArea outputArea;
    private Label status;

    @Override
    public void start(Stage stage) {
        // Inputs
        sidField     = new TextField();      sidField.setPromptText("e.g., 102");
        nameField    = new TextField();      nameField.setPromptText("Full name");
        ageField     = new TextField();      ageField.setPromptText("e.g., 20");
        addressField = new TextField();      addressField.setPromptText("Street, City");

        // Buttons
        Button submitBtn = new Button("Submit (INSERT)");
        Button readBtn   = new Button("Read (SELECT → TextArea)");
        submitBtn.setOnAction(e -> handleInsert());
        readBtn.setOnAction(e -> handleRead());

        outputArea = new TextArea();
        outputArea.setEditable(false);
        outputArea.setPrefRowCount(12);

        status = new Label("Ready.");


        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        form.addRow(0, new Label("SID:"),     sidField);
        form.addRow(1, new Label("Full Name:"), nameField);
        form.addRow(2, new Label("Age:"),       ageField);
        form.addRow(3, new Label("Address:"),   addressField);

        HBox buttons = new HBox(10, submitBtn, readBtn);

        VBox root = new VBox(12,
                new Label("week 9 Lab 6"),
                form,
                buttons,
                new Label("Rows:"),
                outputArea,
                status
        );
        root.setPadding(new Insets(16));

        stage.setTitle("Week 9 Lab 6");
        stage.setScene(new Scene(root, 720, 500));
        stage.show();


        ensureTableExists();
    }

    // ---------- JDBC helpers ----------
    private Connection getConn() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private void ensureTableExists() {
        final String ddl = """
            CREATE TABLE IF NOT EXISTS Student(
              sid INT PRIMARY KEY,
              fulname VARCHAR(50),
              age INT,
              address VARCHAR(100)
            )
            """;
        try (Connection c = getConn();
             Statement st = c.createStatement()) {
            st.execute(ddl);
            status.setText("Connected. Table OK.");
        } catch (SQLException ex) {
            status.setText("DB init error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    // ---------- Actions ----------
    private void handleInsert() {
        // Validate inputs
        final String sidTxt  = sidField.getText().trim();
        final String name    = nameField.getText().trim();
        final String ageTxt  = ageField.getText().trim();
        final String address = addressField.getText().trim();

        if (sidTxt.isEmpty() || name.isEmpty() || ageTxt.isEmpty()) {
            status.setText("SID, Full Name, and Age are required.");
            return;
        }

        int sidVal, ageVal;
        try {
            sidVal = Integer.parseInt(sidTxt);
            ageVal = Integer.parseInt(ageTxt);
        } catch (NumberFormatException nfe) {
            status.setText("SID and Age must be integers.");
            return;
        }

        final String sql = "INSERT INTO Student (sid, fulname, age, address) VALUES (?,?,?,?)";

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sidVal);
            ps.setString(2, name);
            ps.setInt(3, ageVal);
            ps.setString(4, address);
            int rows = ps.executeUpdate();
            status.setText("Inserted " + rows + " row(s).");

        } catch (SQLException ex) {
            status.setText("Insert failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void handleRead() {
        final String sql = "SELECT sid, fulname, age, address FROM Student ORDER BY sid";
        outputArea.clear();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s | %-20s | %-3s | %s%n", "SID", "Full Name", "Age", "Address"));
        sb.append("-------------------------------------------------------------\n");

        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;
            while (rs.next()) {
                sb.append(String.format("%-6d | %-20s | %-3d | %s%n",
                        rs.getInt("sid"),
                        rs.getString("fulname"),
                        rs.getInt("age"),
                        rs.getString("address")));
                count++;
            }
            outputArea.setText(count == 0 ? "(no rows yet)" : sb.toString());
            status.setText("Read complete: " + count + " row(s).");
        } catch (SQLException ex) {
            status.setText("Read failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch();
    }
}
