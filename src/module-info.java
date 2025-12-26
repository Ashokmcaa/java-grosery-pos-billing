//module GroceryPOS {
//    requires javafx.controls;
//    requires javafx.fxml;
//
//    opens grocerybill.ui to javafx.fxml; // Allow FXMLLoader to access controllers
//    exports grocerybill.ui; // Optional, for other modules
//    
//     requires java.sql;  // <-- Add this line
//     
// 
//
// }
//
//


module GroceryPOS {
    requires javafx.controls;
    requires javafx.fxml;

    opens grocerybill.ui.controllers to javafx.fxml;
    exports grocerybill.models; // உங்கள் model-ஐ export செய்யலாம்
    opens grocerybill.ui to javafx.graphics;         // MainApp access

    requires java.sql;
}
