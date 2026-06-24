package application;

import javafx.scene.control.ListCell;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

public class StockItemCell extends ListCell<StockManagerBackend.StockItem> {
    @Override
    protected void updateItem(StockManagerBackend.StockItem item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
            setText(null);
            setGraphic(null);
        } else {
            VBox vbox = new VBox();
            Text name = new Text("Name: " + item.getName());
            Text price = new Text("Price: P" + item.getPrice());
            Text quantity = new Text("Quantity: " + item.getQuantity());
            Text category = new Text("Category: " + item.getCategory());
            Text description = new Text("Description: " + item.getDescription());

            vbox.getChildren().addAll(name, price, quantity, category, description);
            setGraphic(vbox);
        }
    }
}
