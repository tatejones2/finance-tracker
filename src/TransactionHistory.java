import javafx.geometry.Insets; 
import javafx.geometry.Pos; 
import javafx.scene.Scene; 
import javafx.scene.control.*; 
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox; 
import javafx.stage.Modality; 
import javafx.stage.Stage; 
import java.util.Locale;

public class TransactionHistory { 

    public TransactionHistory(Stage parentStage) { 

        Stage transactionStage = new Stage(); 
        transactionStage.initModality(Modality.APPLICATION_MODAL); 
        transactionStage.setTitle("Transaction History"); 

        String fileName = "spendings.csv";
        
        // Create TableView
        TableView<String[]> table = new TableView<>();
        
        TableColumn<String[], String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(param -> {
            String[] row = param.getValue();
            return new javafx.beans.property.SimpleStringProperty(row.length > 0 ? row[0] : "");
        });
        dateCol.setPrefWidth(120);
        
        TableColumn<String[], String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(param -> {
            String[] row = param.getValue();
            return new javafx.beans.property.SimpleStringProperty(row.length > 1 ? "$" + row[1] : "");
        });
        amountCol.setPrefWidth(100);
        
        TableColumn<String[], String> categoryCol = new TableColumn<>("Category");
        categoryCol.setCellValueFactory(param -> {
            String[] row = param.getValue();
            return new javafx.beans.property.SimpleStringProperty(row.length > 2 ? row[2] : "");
        });
        categoryCol.setPrefWidth(150);
        
        TableColumn<String[], String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(param -> {
            String[] row = param.getValue();
            return new javafx.beans.property.SimpleStringProperty(row.length > 3 ? row[3] : "");
        });
        notesCol.setPrefWidth(200);
        
        table.getColumns().addAll(dateCol, amountCol, categoryCol, notesCol);
        
        // Load data
        ObservableList<String[]> transactions = FXCollections.observableArrayList(
                CSVReader.getAllTransactions(fileName));
        FilteredList<String[]> filteredTransactions = new FilteredList<>(transactions);
        SortedList<String[]> sortedTransactions = new SortedList<>(filteredTransactions);
        sortedTransactions.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedTransactions);
        table.setPlaceholder(new Label(transactions.isEmpty()
                ? "No transactions found." : "No transactions match your filters."));

        TextField searchField = new TextField();
        searchField.setPromptText("Search notes or categories");
        searchField.setAccessibleText("Search transaction notes or categories");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.setAccessibleText("Filter by category");
        categoryFilter.getItems().add("All Categories");
        transactions.stream()
                .filter(row -> row.length > 2)
                .map(row -> row[2])
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(categoryFilter.getItems()::add);
        categoryFilter.getSelectionModel().selectFirst();

        Runnable updateFilter = () -> {
            String search = searchField.getText().trim().toLowerCase(Locale.ROOT);
            String selectedCategory = categoryFilter.getValue();
            // Use the selection index so a saved category named "All Categories" can be filtered.
            boolean allCategories = categoryFilter.getSelectionModel().getSelectedIndex() <= 0;
            filteredTransactions.setPredicate(row -> {
                String category = row.length > 2 ? row[2] : "";
                String notes = row.length > 3 ? row[3] : "";
                boolean matchesSearch = category.toLowerCase(Locale.ROOT).contains(search)
                        || notes.toLowerCase(Locale.ROOT).contains(search);
                return matchesSearch && (allCategories || category.equals(selectedCategory));
            });
        };
        searchField.textProperty().addListener((observable, oldValue, newValue) -> updateFilter.run());
        categoryFilter.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldValue, newValue) -> updateFilter.run());

        Button resetButton = new Button("Reset");
        resetButton.setOnAction(e -> {
            searchField.clear();
            categoryFilter.getSelectionModel().selectFirst();
        });

        HBox filters = new HBox(10, searchField, categoryFilter, resetButton);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.setPadding(new Insets(10));
        
        // Export button
        Button exportButton = new Button("Export All Transactions to Text File");
        exportButton.setOnAction(e -> {
            CSVReader.read(fileName);
            AlertError.showInfo("Export Complete", "Transaction history exported to reports/ExpenseReport.txt");
        });
        
        // Close button
        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> transactionStage.close());
        
        VBox buttonBox = new VBox(10, exportButton, closeButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(10));
        
        BorderPane layout = new BorderPane();
        layout.setTop(filters);
        layout.setCenter(table);
        layout.setBottom(buttonBox);
        
        Scene scene = new Scene(layout, 600, 500); 
        transactionStage.setScene(scene); 
        transactionStage.showAndWait(); 
    } 

}
