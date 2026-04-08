package com.inventory.tracker.views;

import com.inventory.tracker.dtos.InventoryItemDto;
import com.inventory.tracker.util.StatusUtil;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class ItemDetailsDialog extends Dialog {

    public ItemDetailsDialog(InventoryItemDto item) {
        setHeaderTitle("Item Details");
        setWidth("min(90vw, 480px)");

        VerticalLayout content = new VerticalLayout();
        content.setPadding(false);
        content.setSpacing(false);
        content.getStyle().set("gap", "var(--lumo-space-s)");

        content.add(
                detailRow("Product Name", item.getProductName()),
                detailRow("SKU", item.getSku()),
                detailRow("Category", item.getCategory()),
                detailRow("Quantity in Stock", String.valueOf(item.getQuantityInStock())),
                detailRow("Reorder Level", String.valueOf(item.getReorderLevel())),
                detailRow("Unit Price", formatCurrency(item.getUnitPrice())),
                statusRow(item)
        );

        add(content);

        Button closeButton = new Button("Close", e -> close());
        getFooter().add(closeButton);
    }

    private Div detailRow(String label, String value) {
        Span labelSpan = new Span(label);
        labelSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("display", "block");

        Span valueSpan = new Span(value != null ? value : "—");
        valueSpan.getStyle()
                .set("font-weight", "500")
                .set("display", "block");

        Div row = new Div(labelSpan, valueSpan);
        row.getStyle()
                .set("padding", "var(--lumo-space-xs) 0");
        return row;
    }

    private Div statusRow(InventoryItemDto item) {
        Span labelSpan = new Span("Status");
        labelSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("display", "block");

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

        Div row = new Div(labelSpan, badge);
        row.getStyle().set("padding", "var(--lumo-space-xs) 0");
        return row;
    }

    private String formatCurrency(BigDecimal price) {
        if (price == null) return "—";
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.of("pt", "PT"));
        return fmt.format(price);
    }
}
