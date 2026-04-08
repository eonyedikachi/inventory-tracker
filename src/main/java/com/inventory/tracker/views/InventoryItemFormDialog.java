package com.inventory.tracker.views;

import com.inventory.tracker.dtos.InventoryItemDto;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Consumer;

public class InventoryItemFormDialog extends Dialog {

    private final Binder<InventoryItemDto> binder = new Binder<>(InventoryItemDto.class);
    private final InventoryItemDto item;
    private final Consumer<InventoryItemDto> onSave;

    private TextField productNameField;
    private TextField skuField;
    private ComboBox<String> categoryField;
    private IntegerField quantityField;
    private IntegerField reorderLevelField;
    private NumberField unitPriceField;

    public InventoryItemFormDialog(InventoryItemDto existingItem,
                                    List<String> categories,
                                    Consumer<InventoryItemDto> onSave) {
        this.onSave = onSave;
        this.item = existingItem != null ? existingItem : new InventoryItemDto();

        setHeaderTitle(existingItem != null ? "Edit Item" : "Add New Item");
        setWidth("min(90vw, 500px)");
        setCloseOnOutsideClick(false);

        add(createForm(categories));
        getFooter().add(createButtons());

        configureBinding();

        binder.readBean(this.item);
    }

    private FormLayout createForm(List<String> categories) {
        productNameField = new TextField("Product Name");
        productNameField.setRequired(true);
        productNameField.setWidthFull();

        skuField = new TextField("SKU");
        skuField.setRequired(true);
        skuField.setWidthFull();

        categoryField = new ComboBox<>("Category");
        categoryField.setItems(categories);
        categoryField.setAllowCustomValue(true);
        categoryField.addCustomValueSetListener(e -> {
            String customValue = e.getDetail();
            categoryField.setValue(customValue);
        });
        categoryField.setRequired(true);
        categoryField.setWidthFull();

        quantityField = new IntegerField("Quantity in Stock");
        quantityField.setMin(0);
        quantityField.setStepButtonsVisible(true);
        quantityField.setWidthFull();

        reorderLevelField = new IntegerField("Reorder Level");
        reorderLevelField.setMin(0);
        reorderLevelField.setStepButtonsVisible(true);
        reorderLevelField.setWidthFull();

        unitPriceField = new NumberField("Unit Price (€)");
        unitPriceField.setMin(0);
        unitPriceField.setWidthFull();

        FormLayout formLayout = new FormLayout();
        formLayout.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("400px", 2)
        );
        formLayout.add(productNameField, skuField, categoryField, quantityField,
                reorderLevelField, unitPriceField);

        return formLayout;
    }

    private void configureBinding() {
        binder.forField(productNameField)
                .asRequired("Product name is required")
                .bind(InventoryItemDto::getProductName, InventoryItemDto::setProductName);

        binder.forField(skuField)
                .asRequired("SKU is required")
                .bind(InventoryItemDto::getSku, InventoryItemDto::setSku);

        binder.forField(categoryField)
                .asRequired("Category is required")
                .bind(InventoryItemDto::getCategory, InventoryItemDto::setCategory);

        binder.forField(quantityField)
                .asRequired("Quantity is required")
                .withValidator(val -> val != null && val >= 0, "Quantity must be zero or more")
                .bind(InventoryItemDto::getQuantityInStock, InventoryItemDto::setQuantityInStock);

        binder.forField(reorderLevelField)
                .asRequired("Reorder level is required")
                .withValidator(val -> val != null && val >= 0, "Reorder level must be zero or more")
                .bind(InventoryItemDto::getReorderLevel, InventoryItemDto::setReorderLevel);

        binder.forField(unitPriceField)
                .asRequired("Unit price is required")
                .withValidator(val -> val != null && val > 0, "Price must be greater than zero")
                .withConverter(
                        val -> val != null ? BigDecimal.valueOf(val) : null,
                        val -> val != null ? val.doubleValue() : null,
                        "Invalid price"
                )
                .bind(InventoryItemDto::getUnitPrice, InventoryItemDto::setUnitPrice);
    }

    private HorizontalLayout createButtons() {
        Button saveButton = new Button("Save");
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> {
            try {
                binder.writeBean(item);
                onSave.accept(item);
                close();
            } catch (ValidationException ex) {
                // Validation errors are shown inline
            }
        });

        Button cancelButton = new Button("Cancel", e -> close());

        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        return buttons;
    }
}
