package com.inventory.tracker.views;

import com.inventory.tracker.inf.InventoryService;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route("")
@PageTitle("Dashboard")
@Menu(title = "Dashboard", order = 0)
public class DashboardView extends VerticalLayout {

    private final InventoryService inventoryService;

    private Span totalProductsValue;
    private Span lowStockValue;
    private Span outOfStockValue;

    public DashboardView(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 heading = new H2("Dashboard");
        heading.getStyle().set("margin-top", "0");

        FlexLayout cardsLayout = createCardsLayout();

        add(heading, cardsLayout);
        refreshDashboard();
    }

    private FlexLayout createCardsLayout() {
        FlexLayout layout = new FlexLayout();
        layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        layout.getStyle()
                .set("gap", "var(--lumo-space-l)");
        layout.setWidthFull();

        layout.add(
                createCard("Total Products", "total-card", true),
                createCard("Low Stock", "low-stock-card", false),
                createCard("Out of Stock", "out-of-stock-card", false)
        );

        return layout;
    }

    private Div createCard(String title, String cssClass, boolean isTotal) {
        Div card = new Div();
        card.addClassName("dashboard-card");
        card.addClassName(cssClass);
        card.getStyle()
                .set("background", "var(--lumo-contrast-5pct)")
                .set("border-radius", "var(--lumo-border-radius-l)")
                .set("padding", "var(--lumo-space-l)")
                .set("min-width", "200px")
                .set("flex", "1");

        Span titleSpan = new Span(title);
        titleSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-s)")
                .set("color", "var(--lumo-secondary-text-color)")
                .set("font-weight", "500");

        Span valueSpan = new Span("0");
        valueSpan.getStyle()
                .set("font-size", "var(--lumo-font-size-xxxl)")
                .set("font-weight", "700")
                .set("display", "block")
                .set("margin-top", "var(--lumo-space-s)");

        if ("low-stock-card".equals(cssClass)) {
            valueSpan.getStyle().set("color", "var(--lumo-warning-text-color)");
            lowStockValue = valueSpan;
        } else if ("out-of-stock-card".equals(cssClass)) {
            valueSpan.getStyle().set("color", "var(--lumo-error-text-color)");
            outOfStockValue = valueSpan;
        } else {
            valueSpan.getStyle().set("color", "var(--lumo-primary-text-color)");
            totalProductsValue = valueSpan;
        }

        Div content = new Div(titleSpan, valueSpan);
        card.add(content);
        return card;
    }

    private void refreshDashboard() {
        totalProductsValue.setText(String.valueOf(inventoryService.countAll()));
        lowStockValue.setText(String.valueOf(inventoryService.countLowStock()));
        outOfStockValue.setText(String.valueOf(inventoryService.countOutOfStock()));
    }
}
