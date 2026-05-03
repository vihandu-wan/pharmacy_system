package com.icet.bookrental.ui;

import com.icet.bookrental.dao.*;
import com.icet.bookrental.model.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.FileWriter;
import java.time.LocalDate;
import java.util.List;

public class MainWindow {
    private final Stage stage;
    private final AuthDAO authDAO = new AuthDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final RentalDAO rentalDAO = new RentalDAO();

    private TableView<Book> bookTable;
    private TableView<Customer> customerTable;
    private TableView<Rental> rentalTable;

    public MainWindow(Stage stage) {
        this.stage = stage;
    }

    public Parent loginView() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");

        VBox box = new VBox(14);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(380);
        box.getStyleClass().add("card");

        Label title = new Label("Book Rental Management System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Button login = new Button("Login");
        login.getStyleClass().add("primary-button");
        login.setMaxWidth(Double.MAX_VALUE);

        Label hint = new Label("Default: admin / admin123");

        login.setOnAction(e -> {
            if (authDAO.login(username.getText(), password.getText())) {
                changeScene(dashboardView());
            } else {
                alert("Login Failed", "Invalid username or password.");
            }
        });

        box.getChildren().addAll(title, username, password, login, hint);
        root.setCenter(box);
        return root;
    }

    public Parent dashboardView() {
        BorderPane root = new BorderPane();

        HBox header = new HBox();
        header.getStyleClass().add("header");
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Book Rental Management System");
        title.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logout = new Button("Logout");
        logout.getStyleClass().add("danger-button");
        logout.setOnAction(e -> changeScene(loginView()));

        header.getChildren().addAll(title, spacer, logout);

        TabPane tabs = new TabPane();
        tabs.getTabs().add(new Tab("Dashboard", dashboardTab()));
        tabs.getTabs().add(new Tab("Books", booksTab()));
        tabs.getTabs().add(new Tab("Customers", customersTab()));
        tabs.getTabs().add(new Tab("Rentals", rentalsTab()));
        tabs.getTabs().add(new Tab("Reports", reportsTab()));
        tabs.getTabs().forEach(t -> t.setClosable(false));

        root.setTop(header);
        root.setCenter(tabs);
        return root;
    }

    private Parent dashboardTab() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(25));
        grid.setHgap(20);
        grid.setVgap(20);

        grid.add(summaryCard("Total Books", String.valueOf(bookDAO.countBooks())), 0, 0);
        grid.add(summaryCard("Total Customers", String.valueOf(customerDAO.countCustomers())), 1, 0);
        grid.add(summaryCard("Active Rentals", String.valueOf(rentalDAO.countActiveRentals())), 0, 1);
        grid.add(summaryCard("Total Fine Income", "Rs. " + rentalDAO.totalFine()), 1, 1);

        return grid;
    }

    private VBox summaryCard(String title, String value) {
        VBox box = new VBox(8);
        box.getStyleClass().add("card");
        box.setPrefSize(260, 120);
        Label t = new Label(title);
        t.setStyle("-fx-font-size: 16px;");
        Label v = new Label(value);
        v.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");
        box.getChildren().addAll(t, v);
        return box;
    }

    private Parent booksTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        TextField search = new TextField();
        search.setPromptText("Search books...");

        TextField title = new TextField(); title.setPromptText("Title");
        TextField author = new TextField(); author.setPromptText("Author");
        TextField category = new TextField(); category.setPromptText("Category");
        TextField qty = new TextField(); qty.setPromptText("Quantity");

        HBox form = new HBox(10, title, author, category, qty);

        Button add = new Button("Add");
        add.getStyleClass().add("success-button");
        Button update = new Button("Update");
        update.getStyleClass().add("primary-button");
        Button delete = new Button("Delete");
        delete.getStyleClass().add("danger-button");

        HBox buttons = new HBox(10, add, update, delete);

        bookTable = new TableView<>();
        addColumn(bookTable, "ID", "id");
        addColumn(bookTable, "Title", "title");
        addColumn(bookTable, "Author", "author");
        addColumn(bookTable, "Category", "category");
        addColumn(bookTable, "Qty", "quantity");

        Runnable refresh = () -> bookTable.setItems(FXCollections.observableArrayList(bookDAO.getAll(search.getText())));
        refresh.run();

        search.textProperty().addListener((obs, old, val) -> refresh.run());

        bookTable.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> {
            if (b != null) {
                title.setText(b.getTitle());
                author.setText(b.getAuthor());
                category.setText(b.getCategory());
                qty.setText(String.valueOf(b.getQuantity()));
            }
        });

        add.setOnAction(e -> {
            try {
                validate(title.getText(), "Title is required");
                validate(author.getText(), "Author is required");
                bookDAO.add(new Book(0, title.getText(), author.getText(), category.getText(), Integer.parseInt(qty.getText())));
                refresh.run();
                clear(title, author, category, qty);
            } catch (Exception ex) { alert("Error", ex.getMessage()); }
        });

        update.setOnAction(e -> {
            Book selected = bookTable.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select Book", "Please select a book to update."); return; }
            try {
                selected.setTitle(title.getText());
                selected.setAuthor(author.getText());
                selected.setCategory(category.getText());
                selected.setQuantity(Integer.parseInt(qty.getText()));
                bookDAO.update(selected);
                refresh.run();
            } catch (Exception ex) { alert("Error", ex.getMessage()); }
        });

        delete.setOnAction(e -> {
            Book selected = bookTable.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select Book", "Please select a book to delete."); return; }
            try {
                bookDAO.delete(selected.getId());
                refresh.run();
            } catch (Exception ex) { alert("Error", "Cannot delete book if it has rental records."); }
        });

        root.getChildren().addAll(search, form, buttons, bookTable);
        return root;
    }

    private Parent customersTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        TextField search = new TextField();
        search.setPromptText("Search customers...");

        TextField name = new TextField(); name.setPromptText("Name");
        TextField phone = new TextField(); phone.setPromptText("Phone");
        TextField email = new TextField(); email.setPromptText("Email");

        HBox form = new HBox(10, name, phone, email);

        Button add = new Button("Add");
        add.getStyleClass().add("success-button");
        Button update = new Button("Update");
        update.getStyleClass().add("primary-button");
        Button delete = new Button("Delete");
        delete.getStyleClass().add("danger-button");

        HBox buttons = new HBox(10, add, update, delete);

        customerTable = new TableView<>();
        addColumn(customerTable, "ID", "id");
        addColumn(customerTable, "Name", "name");
        addColumn(customerTable, "Phone", "phone");
        addColumn(customerTable, "Email", "email");

        Runnable refresh = () -> customerTable.setItems(FXCollections.observableArrayList(customerDAO.getAll(search.getText())));
        refresh.run();

        search.textProperty().addListener((obs, old, val) -> refresh.run());

        customerTable.getSelectionModel().selectedItemProperty().addListener((obs, old, c) -> {
            if (c != null) {
                name.setText(c.getName());
                phone.setText(c.getPhone());
                email.setText(c.getEmail());
            }
        });

        add.setOnAction(e -> {
            try {
                validate(name.getText(), "Customer name is required");
                validate(phone.getText(), "Phone number is required");
                customerDAO.add(new Customer(0, name.getText(), phone.getText(), email.getText()));
                refresh.run();
                clear(name, phone, email);
            } catch (Exception ex) { alert("Error", ex.getMessage()); }
        });

        update.setOnAction(e -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select Customer", "Please select a customer to update."); return; }
            try {
                selected.setName(name.getText());
                selected.setPhone(phone.getText());
                selected.setEmail(email.getText());
                customerDAO.update(selected);
                refresh.run();
            } catch (Exception ex) { alert("Error", ex.getMessage()); }
        });

        delete.setOnAction(e -> {
            Customer selected = customerTable.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select Customer", "Please select a customer to delete."); return; }
            try {
                customerDAO.delete(selected.getId());
                refresh.run();
            } catch (Exception ex) { alert("Error", "Cannot delete customer if rental records exist."); }
        });

        root.getChildren().addAll(search, form, buttons, customerTable);
        return root;
    }

    private Parent rentalsTab() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));

        TextField search = new TextField();
        search.setPromptText("Search rentals...");

        TextField bookId = new TextField(); bookId.setPromptText("Book ID");
        TextField customerId = new TextField(); customerId.setPromptText("Customer ID");
        DatePicker issueDate = new DatePicker(LocalDate.now());
        DatePicker dueDate = new DatePicker(LocalDate.now().plusDays(7));

        Button rent = new Button("Rent Book");
        rent.getStyleClass().add("success-button");
        Button returnBook = new Button("Return Selected Book");
        returnBook.getStyleClass().add("primary-button");

        HBox form = new HBox(10, bookId, customerId, issueDate, dueDate, rent, returnBook);

        rentalTable = new TableView<>();
        addColumn(rentalTable, "ID", "id");
        addColumn(rentalTable, "Book ID", "bookId");
        addColumn(rentalTable, "Customer ID", "customerId");
        addColumn(rentalTable, "Book", "bookTitle");
        addColumn(rentalTable, "Customer", "customerName");
        addColumn(rentalTable, "Issue", "issueDate");
        addColumn(rentalTable, "Due", "dueDate");
        addColumn(rentalTable, "Return", "returnDate");
        addColumn(rentalTable, "Fine", "fine");
        addColumn(rentalTable, "Status", "status");

        Runnable refresh = () -> rentalTable.setItems(FXCollections.observableArrayList(rentalDAO.getAll(search.getText())));
        refresh.run();

        search.textProperty().addListener((obs, old, val) -> refresh.run());

        rent.setOnAction(e -> {
            try {
                rentalDAO.rentBook(
                        Integer.parseInt(bookId.getText()),
                        Integer.parseInt(customerId.getText()),
                        issueDate.getValue(),
                        dueDate.getValue()
                );
                refresh.run();
                clear(bookId, customerId);
            } catch (Exception ex) { alert("Rental Error", ex.getMessage()); }
        });

        returnBook.setOnAction(e -> {
            Rental selected = rentalTable.getSelectionModel().getSelectedItem();
            if (selected == null) { alert("Select Rental", "Please select a rental record."); return; }
            if ("RETURNED".equals(selected.getStatus())) { alert("Already Returned", "This book has already been returned."); return; }

            try {
                rentalDAO.returnBook(selected.getId(), selected.getBookId(), selected.getDueDate(), LocalDate.now());
                alert("Returned", "Book returned successfully. Fine: Rs. " + rentalDAO.calculateFine(selected.getDueDate(), LocalDate.now()));
                refresh.run();
            } catch (Exception ex) { alert("Return Error", ex.getMessage()); }
        });

        root.getChildren().addAll(search, form, rentalTable);
        return root;
    }

    private Parent reportsTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(25));

        Label title = new Label("Reports");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label info = new Label("Generate rental history report as CSV file.");

        Button export = new Button("Export Rental Report CSV");
        export.getStyleClass().add("primary-button");

        export.setOnAction(e -> exportRentalReport());

        root.getChildren().addAll(title, info, export);
        return root;
    }

    private void exportRentalReport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Rental Report");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        chooser.setInitialFileName("rental_report.csv");

        var file = chooser.showSaveDialog(stage);
        if (file == null) return;

        List<Rental> rentals = rentalDAO.getAll("");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("ID,Book,Customer,Issue Date,Due Date,Return Date,Fine,Status\n");
            for (Rental r : rentals) {
                writer.write(r.getId() + "," + safe(r.getBookTitle()) + "," + safe(r.getCustomerName()) + ","
                        + r.getIssueDate() + "," + r.getDueDate() + "," + r.getReturnDate() + ","
                        + r.getFine() + "," + r.getStatus() + "\n");
            }
            alert("Exported", "Rental report exported successfully.");
        } catch (Exception ex) {
            alert("Export Error", ex.getMessage());
        }
    }

    private String safe(String value) {
        if (value == null) return "";
        return "\""+ value.replace("\"", "\"\"") + "\"";
    }

    private <T> void addColumn(TableView<T> table, String title, String property) {
        TableColumn<T, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(120);
        table.getColumns().add(col);
    }

    private void clear(TextField... fields) {
        for (TextField f : fields) f.clear();
    }

    private void validate(String value, String message) throws Exception {
        if (value == null || value.trim().isEmpty()) throw new Exception(message);
    }

    private void changeScene(Parent root) {
        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        stage.setScene(scene);
    }

    private void alert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
