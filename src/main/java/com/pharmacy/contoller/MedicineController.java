package com.pharmacy.controller;

import com.pharmacy.model.Medicine;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MedicineController {

    @FXML private TextField nameField;
    @FXML private TextField brandField;
    @FXML private TextField qtyField;
    @FXML private TextField priceField;

    @FXML private TableView<Medicine> table;
    @FXML private TableColumn<Medicine, Integer> colId;
    @FXML private TableColumn<Medicine, String> colName;
    @FXML private TableColumn<Medicine, String> colBrand;
    @FXML private TableColumn<Medicine, Integer> colQty;
    @FXML private TableColumn<Medicine, Double> colPrice;

    private ObservableList<Medicine> medicineList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colBrand.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getBrand()));
        colQty.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getQuantity()).asObject());
        colPrice.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getPrice()).asObject());

        table.setItems(medicineList);
    }

    @FXML
    public void handleAdd() {
        String name = nameField.getText();
        String brand = brandField.getText();
        int qty = Integer.parseInt(qtyField.getText());
        double price = Double.parseDouble(priceField.getText());

        Medicine medicine = new Medicine(
                medicineList.size() + 1,
                name,
                brand,
                qty,
                price
        );

        medicineList.add(medicine);

        clearFields();
    }

    private void clearFields() {
        nameField.clear();
        brandField.clear();
        qtyField.clear();
        priceField.clear();
    }
}