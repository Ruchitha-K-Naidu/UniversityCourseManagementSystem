import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
//lab4
public class AdminCourseDashboard extends Application {

    // ===== JDBC =====
    private Connection con;
    private Statement stmt;
    private ResultSet rs;

    // ===== DATA =====
    private final ObservableList<Course> masterData =
            FXCollections.observableArrayList();

    private TableView<Course> table = new TableView<>();

    private Label totalCoursesLabel = new Label("0");
    private Label totalCreditsLabel = new Label("0");
    private Label avgCapacityLabel = new Label("0");

    // Edit fields
    private TextField txtTitle = new TextField();
    private TextField txtCredits = new TextField();
    private TextField txtCapacity = new TextField();

    // Add fields
    private TextField txtAddCode = new TextField();
    private TextField txtAddTitle = new TextField();
    private TextField txtAddCredits = new TextField();
    private TextField txtAddCapacity = new TextField();
    private CheckBox chkElective = new CheckBox("Elective Course");

    private ImageView imageView = new ImageView();
private File selectedImageFile;

private void chooseImage() {
    FileChooser fc = new FileChooser();
    fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg")
    );
    selectedImageFile = fc.showOpenDialog(null);

    if (selectedImageFile != null) {
        imageView.setImage(new Image(selectedImageFile.toURI().toString()));
    }
}

    @Override
    public void start(Stage stage) {

        connectDB();
        loadCoursesFromDB();

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f4f4f4;");

        root.setTop(createStatsPanel());
        configureTable();
        imageView.setFitWidth(150);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);

        VBox centerBox = new VBox(10, new Label("Course List"), table);
        root.setCenter(centerBox);

        HBox bottom = new HBox(15,
                createAddCoursePanel(),
                createEditAndNavigationPanel()
        );
        bottom.setPadding(new Insets(10));
        root.setBottom(bottom);

        table.getSelectionModel().selectedItemProperty().addListener(
    (obs, oldSel, newSel) -> {
        if (newSel != null) {
            txtTitle.setText(newSel.getTitle());
            txtCredits.setText(String.valueOf(newSel.getCredits()));
            txtCapacity.setText(String.valueOf(newSel.getCapacity()));

            try {
                // 🔹 CREATE A FRESH ResultSet (VERY IMPORTANT)
                PreparedStatement ps = con.prepareStatement(
                    "SELECT course_image FROM course WHERE code = ?"
                );
                ps.setString(1, newSel.getCode());

                ResultSet imgRs = ps.executeQuery();
                if (imgRs.next()) {
                    Blob blob = imgRs.getBlob("course_image");
                    if (blob != null) {
                        imageView.setImage(new Image(blob.getBinaryStream()));
                    } else {
                        imageView.setImage(null);
                    }
                }
            } catch (Exception e) {
                showError(e.getMessage());
            }
        }
    }
);


        masterData.addListener(
                (ListChangeListener<Course>) c -> updateDashboardStats()
        );
        updateDashboardStats();

        stage.setScene(new Scene(root, 1150, 650));
        stage.setTitle("University Course Dashboard – Lab 4");
        stage.show();
    }

    // ===== DB CONNECTION =====
    private void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/AD_java",
                    "root",
                    "0208200672R@k"
            );

            stmt = con.createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_UPDATABLE
            );
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ===== LOAD FROM DB =====
    private void loadCoursesFromDB() {
        try {
            masterData.clear();
            rs = stmt.executeQuery("SELECT * FROM course");

            while (rs.next()) {
                String type = rs.getString("course_type");

                if ("ELECTIVE".equalsIgnoreCase(type)) {
                    masterData.add(new ElectiveCourse(
                            rs.getInt("course_id"),
                            rs.getString("code"),
                            rs.getString("title"),
                            rs.getInt("credits"),
                            rs.getInt("capacity")
                    ));
                } else {
                    masterData.add(new CoreCourse(
                            rs.getInt("course_id"),
                            rs.getString("code"),
                            rs.getString("title"),
                            rs.getInt("credits"),
                            rs.getInt("capacity")
                    ));
                }
            }
            table.setItems(masterData);

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ===== DASHBOARD =====
    private HBox createStatsPanel() {
        HBox stats = new HBox(20);
        stats.setAlignment(Pos.CENTER);

        stats.getChildren().addAll(
                createCard("Total Courses", totalCoursesLabel, "#3498db"),
                createCard("Total Credits", totalCreditsLabel, "#2ecc71"),
                createCard("Avg Capacity", avgCapacityLabel, "#e67e22")
        );
        return stats;
    }

    private VBox createCard(String title, Label valueLabel, String colorHex) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15));
        card.setPrefWidth(150);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: " + colorHex + ";" +
                "-fx-border-width: 0 0 0 5;"
        );

        Label titleLbl = new Label(title);
        titleLbl.setTextFill(Color.GRAY);
        titleLbl.setFont(Font.font("Arial", 12));
        valueLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        card.getChildren().addAll(titleLbl, valueLabel);
        return card;
    }

    // ===== TABLE =====
    private void configureTable() {

        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));

        TableColumn<Course, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Course, Integer> creditCol = new TableColumn<>("Credits");
        creditCol.setCellValueFactory(new PropertyValueFactory<>("credits"));

        TableColumn<Course, Integer> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));

        TableColumn<Course, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("courseType"));

        table.getColumns().addAll(codeCol, titleCol, creditCol, capCol, typeCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // ===== ADD COURSE =====
    private VBox createAddCoursePanel() {

        txtAddCode.setPromptText("Code");
        txtAddTitle.setPromptText("Title");
        txtAddCredits.setPromptText("Credits");
        txtAddCapacity.setPromptText("Capacity");

        Button btnAdd = new Button("Add Course");
        btnAdd.setStyle("-fx-background-color:#2ecc71; -fx-text-fill:white;");
        btnAdd.setOnAction(e -> addNewCourse());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(5);

        form.addRow(0, new Label("Code:"), txtAddCode);
        form.addRow(1, new Label("Title:"), txtAddTitle);
        form.addRow(2, new Label("Credits:"), txtAddCredits);
        form.addRow(3, new Label("Capacity:"), txtAddCapacity);
        form.add(chkElective, 1, 4);

        VBox box = new VBox(10, new Label("Add New Course"), form, btnAdd);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color:white;");

        return box;
    }

    private void addNewCourse() {
        try {
            ResultSet r = stmt.executeQuery("SELECT MAX(course_id) FROM course");
            int id = 1;
            if (r.next()) id = r.getInt(1) + 1;

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO course (course_id, code, title, credits, capacity, course_type) " +
                    "VALUES (?, ?, ?, ?, ?, ?)"
            );

            ps.setInt(1, id);
            ps.setString(2, txtAddCode.getText());
            ps.setString(3, txtAddTitle.getText());
            ps.setInt(4, Integer.parseInt(txtAddCredits.getText()));
            ps.setInt(5, Integer.parseInt(txtAddCapacity.getText()));
            ps.setString(6, chkElective.isSelected() ? "ELECTIVE" : "CORE");

            ps.executeUpdate();
            loadCoursesFromDB();

            txtAddCode.clear();
            txtAddTitle.clear();
            txtAddCredits.clear();
            txtAddCapacity.clear();
            chkElective.setSelected(false);

            new Alert(Alert.AlertType.INFORMATION, "Course added successfully").show();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ===== EDIT + NAVIGATION =====
    private VBox createEditAndNavigationPanel() {

    GridPane editForm = new GridPane();
    editForm.setHgap(10);
    editForm.setVgap(5);

    editForm.addRow(0, new Label("Title:"), txtTitle);
    editForm.addRow(1, new Label("Credits:"), txtCredits);
    editForm.addRow(2, new Label("Capacity:"), txtCapacity);

    Button uploadImg = new Button("Upload Image");
    uploadImg.setOnAction(e -> chooseImage());

    Button btnUpdate = new Button("Update Selected Course");
    btnUpdate.setStyle("-fx-background-color:#3498db; -fx-text-fill:white;");
    btnUpdate.setOnAction(e -> updateSelectedCourse());

    VBox editBox = new VBox(
            10,
            new Label("Edit Course"),
            editForm,
            uploadImg,
            imageView,
            btnUpdate
    );

    Button first = new Button("First");
    Button next = new Button("Next");
    Button prev = new Button("Previous");
    Button last = new Button("Last");

    first.setOnAction(e -> moveFirst());
    next.setOnAction(e -> moveNext());
    prev.setOnAction(e -> movePrev());
    last.setOnAction(e -> moveLast());

    HBox nav = new HBox(10, first, next, prev, last);
    nav.setAlignment(Pos.CENTER);

    Button metaBtn = new Button("Show Metadata");
    metaBtn.setOnAction(e -> showMetaData());

    Button joinBtn = new Button("Show Course + Department");
    joinBtn.setOnAction(e -> showJoinResult());

    return new VBox(10, editBox, nav, metaBtn, joinBtn);
}


    private void updateSelectedCourse() {
        try {
            int index = table.getSelectionModel().getSelectedIndex();
            if (index == -1) return;

            rs.absolute(index + 1);
            rs.updateString("title", txtTitle.getText());
            rs.updateInt("credits", Integer.parseInt(txtCredits.getText()));
            rs.updateInt("capacity", Integer.parseInt(txtCapacity.getText()));
            if (selectedImageFile != null) {
               FileInputStream fis = new FileInputStream(selectedImageFile);
               rs.updateBinaryStream("course_image", fis, fis.available());
            }
            rs.updateRow();

            loadCoursesFromDB();
            new Alert(Alert.AlertType.INFORMATION, "Record updated successfully").show();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void moveFirst() { try { rs.first(); table.getSelectionModel().select(0); table.scrollTo(0);} catch (Exception e) {showError(e.getMessage());} }
    private void movePrev()  { try {if (!rs.isFirst()) {rs.previous();int index = rs.getRow() - 1;table.getSelectionModel().select(index);table.scrollTo(index);}} catch (Exception e) {showError(e.getMessage());}}
    private void moveNext()  { try {if (!rs.isLast()) {rs.next();int index = rs.getRow() - 1;table.getSelectionModel().select(index);table.scrollTo(index);}} catch (Exception e) {showError(e.getMessage());}}
    private void moveLast()  { try {rs.last();int index = rs.getRow() - 1;table.getSelectionModel().select(index);table.scrollTo(index);} catch (Exception e) {showError(e.getMessage());}}

    // ===== STATS =====
    private void updateDashboardStats() {
        totalCoursesLabel.setText(String.valueOf(masterData.size()));
        totalCreditsLabel.setText(
                String.valueOf(masterData.stream().mapToInt(Course::getCredits).sum())
        );
        avgCapacityLabel.setText(
                String.format("%.1f",
                        masterData.stream().mapToInt(Course::getCapacity).average().orElse(0))
        );
    }
    private void showJoinResult() {
    try {
        ResultSet joinRs = stmt.executeQuery(
            "SELECT c.code, c.title, c.credits, d.dept_name " +
            "FROM course c JOIN department d ON c.dept_id = d.dept_id"
        );

        StringBuilder sb = new StringBuilder();
        sb.append("COURSE – DEPARTMENT DETAILS\n\n");

        while (joinRs.next()) {
            sb.append("Code: ").append(joinRs.getString("code"))
              .append("\nTitle: ").append(joinRs.getString("title"))
              .append("\nCredits: ").append(joinRs.getInt("credits"))
              .append("\nDepartment: ").append(joinRs.getString("dept_name"))
              .append("\n---------------------------\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("JOIN Result");
        alert.setHeaderText("Course & Department Details");
        alert.setContentText(sb.toString());
        alert.show();

    } catch (Exception e) {
        showError(e.getMessage());
    }
}

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).show();
    }

    private void showMetaData() {
    try {
        ResultSetMetaData meta = rs.getMetaData();
        int colCount = meta.getColumnCount();

        StringBuilder info = new StringBuilder();
        info.append("Total Columns: ").append(colCount).append("\n\n");

        for (int i = 1; i <= colCount; i++) {
            info.append(meta.getColumnName(i))
                .append(" : ")
                .append(meta.getColumnTypeName(i))
                .append("\n");
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Table Metadata");
        alert.setHeaderText("Course Table Structure");
        alert.setContentText(info.toString());
        alert.show();

    } catch (Exception e) {
        showError(e.getMessage());
    }
}


    // ===== DOMAIN =====
    public static abstract class Course {
        private final int id;
        private final String code;
        private final String title;
        private final int credits;
        private final int capacity;
        private final String courseType;

        public Course(int id, String code, String title, int credits, int capacity, String type) {
            this.id = id;
            this.code = code;
            this.title = title;
            this.credits = credits;
            this.capacity = capacity;
            this.courseType = type;
        }
        public String getCode(){ return code; }
        public String getTitle(){ return title; }
        public int getCredits(){ return credits; }
        public int getCapacity(){ return capacity; }
        public String getCourseType(){ return courseType; }
    }

    public static class CoreCourse extends Course {
        public CoreCourse(int id,String c,String t,int cr,int cap){
            super(id,c,t,cr,cap,"CORE");
        }
    }

    public static class ElectiveCourse extends Course {
        public ElectiveCourse(int id,String c,String t,int cr,int cap){
            super(id,c,t,cr,cap,"ELECTIVE");
        }
    }
}
