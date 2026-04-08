package com.inventory.tracker.views;

import com.inventory.tracker.dtos.InventoryItemDto;
import com.inventory.tracker.inf.InventoryService;
import com.inventory.tracker.util.StatusUtil;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route("inventory")
@PageTitle("Inventory")
@Menu(title = "Inventory", order = 1)
public class InventoryListView extends VerticalLayout {

    private final InventoryService inventoryService;

    private Grid<InventoryItemDto> grid;
    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private Checkbox lowStockFilter;

    private Span totalProductsValue;
    private Span lowStockValue;
    private Span outOfStockValue;

    public InventoryListView(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 heading = new H2("Inventory Management");
        heading.getStyle().set("margin-top", "0");

        add(heading, createDashboardCards(), createToolbar(), createGrid());
        refreshGrid();
    }

    private FlexLayout createDashboardCards() {
        FlexLayout layout = new FlexLayout();
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        layout.getStyle().set("gap", "var(--lumo-space-m)");
        layout.setWidthFull();

        totalProductsValue = new Span("0");
        lowStockValue = new Span("0");
        outOfStockValue = new Span("0");

        layout.add(
                buildMiniCard("Total Products", totalProductsValue, "var(--lumo-primary-text-color)"),
                buildMiniCard("Low Stock", lowStockValue, "var(--lumo-warning-text-color)"),
                buildMiniCard("Out of Stock", outOfStockValue, "var(--lumo-error-text-color)")
        );

        return layout;
    }

    private Div buildMiniCard(String title, Span valueSpan, String color) {
        Div card = new Div();
        card.getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-m)")
                .set("min-width", "160px")
                .set("flex", "1");

        Span titleSpan = new Span(title);
        titleSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)");

        valueSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-xxl)")
                .set("font-weight", "700")
                .set("display", "block")
                .set("color", color);

        card.add(titleSpan, valueSpan);
        return card;
    }

    private HorizontalLayout createToolbar() {
        searchField = new TextField();
        searchField.setPlaceholder("Search by product name...");
        searchField.setPrefixComponent(VaadinIcon.SEARCH.create());
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.setClearButtonVisible(true);
        searchField.addValueChangeListener(e -> refreshGrid());

        categoryFilter = new ComboBox<>("Category");
        categoryFilter.setPlaceholder("All categories");
        categoryFilter.setClearButtonVisible(true);
        categoryFilter.addValueChangeListener(e -> refreshGrid());

        lowStockFilter = new Checkbox("Low stock only");
        lowStockFilter.addValueChangeListener(e -> refreshGrid());

        Button addButton = new Button("Add Item", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openForm(null));

        HorizontalLayout toolbar = new HorizontalLayout(searchField, categoryFilter, lowStockFilter, addButton);
        toolbar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        toolbar.setFlexGrow(1, searchField);
        toolbar.setWidthFull();
        toolbar.getStyle().set("flex-wrap", "wrap");
        toolbar.getStyle().set("gap", "var(--lumo-space-s)");

        return toolbar;
    }

    private Grid<InventoryItemDto> createGrid() {
        grid = new Grid<>(InventoryItemDto.class, false);
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setSizeFull();

        grid.addColumn(InventoryItemDto::getProductName)
                .setHeader("Product Name")
                .setSortable(true)
                .setFlexGrow(2);

        grid.addColumn(InventoryItemDto::getSku)
                .setHeader("SKU")
                .setSortable(true)
                .setFlexGrow(1);

        grid.addColumn(InventoryItemDto::getCategory)
                .setHeader("Category")
                .setSortable(true)
                .setFlexGrow(1);

        grid.addColumn(InventoryItemDto::getQuantityInStock)
                .setHeader("Quantity")
                .setSortable(true)
                .setFlexGrow(0);

        grid.addColumn(item -> formatCurrency(item.getUnitPrice()))
                .setHeader("Unit Price")
                .setSortable(true)
                .setFlexGrow(0);

        grid.addComponentColumn(this::createStatusBadge)
                .setHeader("Status")
                .setSortable(true)
                .setFlexGrow(0);

        grid.addComponentColumn(item -> {
            Button viewBtn = new Button(VaadinIcon.EYE.create());
            viewBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
            viewBtn.getElement().setAttribute("title", "View details");
            viewBtn.addClickListener(e -> openDetailsDialog(item));

            Button editBtn = new Button(VaadinIcon.EDIT.create());
            editBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL);
            editBtn.getElement().setAttribute("title", "Edit");
            editBtn.addClickListener(e -> openForm(item));

            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
            deleteBtn.getElement().setAttribute("title", "Delete");
            deleteBtn.addClickListener(e -> confirmDelete(item));

            HorizontalLayout actions = new HorizontalLayout(viewBtn, editBtn, deleteBtn);
            actions.setSpacing(false);
            actions.getStyle().set("gap", "var(--lumo-space-xs)");
            return actions;
        }).setHeader("Actions").setFlexGrow(0).setWidth("150px");

        return grid;
    }

    private Span createStatusBadge(InventoryItemDto item) {
        Span badge = new Span(item.getStatus());
        badge.getElement().getThemeList().add("badge");

        switch (item.getStatus()) {
            case StatusUtil.IN_STOCK -> badge.getElement().getThemeList().add("success");
            case StatusUtil.LOW_STOCK -> {
                badge.getElement().getThemeList().add("warning");
                badge.getElement().getThemeList().add("primary");
            }
            case StatusUtil.OUT_OF_STOCK -> badge.getElement().getThemeList().add("error");
        }
        return badge;
    }

    private String formatCurrency(BigDecimal price) {
        if (price == null) return "";
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.of("pt", "PT"));
        return fmt.format(price);
    }

    private void openForm(InventoryItemDto item) {
        List<String> categories = inventoryService.findAllCategories();
        InventoryItemFormDialog formDialog = new InventoryItemFormDialog(
                item, categories, savedItem -> {
            if (item == null) {
                inventoryService.save(savedItem);
                showNotification("Item added successfully!", NotificationVariant.LUMO_SUCCESS);
            } else {
                inventoryService.update(savedItem.getId(), savedItem);
                showNotification("Item updated successfully!", NotificationVariant.LUMO_SUCCESS);
            }
            refreshGrid();
        });
        formDialog.open();
    }

    private void openDetailsDialog(InventoryItemDto item) {
        ItemDetailsDialog detailsDialog = new ItemDetailsDialog(item);
        detailsDialog.open();
    }

    private void confirmDelete(InventoryItemDto item) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete Item");
        dialog.setText("Are you sure you want to delete \"" + item.getProductName() + "\"?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            inventoryService.delete(item.getId());
            showNotification("Item deleted successfully!", NotificationVariant.LUMO_SUCCESS);
            refreshGrid();
        });
        dialog.open();
    }

    private void refreshGrid() {
        String search = searchField != null ? searchField.getValue() : "";
        String category = categoryFilter != null ? categoryFilter.getValue() : null;
        boolean lowStock = lowStockFilter != null && lowStockFilter.getValue();

        List<InventoryItemDto> items = inventoryService.search(search, category, lowStock);
        grid.setItems(items);

        // Refresh category filter options
        List<String> categories = inventoryService.findAllCategories();
        if (categoryFilter != null) {
            String current = categoryFilter.getValue();
            categoryFilter.setItems(categories);
            if (current != null && categories.contains(current)) {
                categoryFilter.setValue(current);
            }
        }

        // Refresh dashboard cards
        if (totalProductsValue != null) {
            totalProductsValue.setText(String.valueOf(inventoryService.countAll()));
        }
        if (lowStockValue != null) {
            lowStockValue.setText(String.valueOf(inventoryService.countLowStock()));
        }
        if (outOfStockValue != null) {
            outOfStockValue.setText(String.valueOf(inventoryService.countOutOfStock()));
        }
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = Notification.show(message, 3000, Notification.Position.TOP_END);
        notification.addThemeVariants(variant);
    }
}
