package grocerybill.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.print.PageLayout;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.transform.Scale;

import java.net.URL;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.scene.Parent;


/**
 * InvoicePrintController
 * Works with invoice_print.fxml
 *
 * Usage:
 *   InvoicePrintController ctrl = ...; // loader.getController()
 *   ctrl.setInvoiceData(invoice);      // supply Invoice object (see inner class)
 */
public class InvoicePrintController implements Initializable {

    // --- FXML injected nodes (match invoice_print.fxml) ---
    @FXML private StackPane rootPane; // top-level StackPane in FXML
    @FXML private Label lblCustomerName;
    @FXML private Label lblCustomerAddress;
    @FXML private Label lblInvoiceNo;
    @FXML private Label lblDate;
    @FXML private Label lblCashier;

    @FXML private TableView<InvoiceLine> tblInvoiceItems;
    @FXML private TableColumn<InvoiceLine, String> colProd;
    @FXML private TableColumn<InvoiceLine, Integer> colQty;
    @FXML private TableColumn<InvoiceLine, Double> colRate;
    @FXML private TableColumn<InvoiceLine, Double> colAmount;

    @FXML private Label lblSubtotal;
    @FXML private Label lblDiscount;
    @FXML private Label lblGST;
    @FXML private Label lblGrandTotal;
    @FXML private Label lblFooterNote;

    @FXML private Button btnPrint;
    @FXML private Button btnClose;

    private final ObservableList<InvoiceLine> invoiceLines = FXCollections.observableArrayList();
    private final DecimalFormat moneyFmt = new DecimalFormat("#0.00");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Table column bindings
        colProd.setCellValueFactory(new PropertyValueFactory<>("description"));
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colRate.setCellValueFactory(new PropertyValueFactory<>("rate"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));

        tblInvoiceItems.setItems(invoiceLines);

        // default footer
        lblFooterNote.setText("Thank you for shopping with us!");
    }

    /**
     * Populate controller with invoice data and refresh UI.
     * You can call this after FXMLLoader and before showing the print preview.
     */
    public void setInvoiceData(Invoice invoice) {
        if (invoice == null) return;

        lblInvoiceNo.setText(invoice.getInvoiceNo());
        lblDate.setText(invoice.getDate().format(dtf));
        lblCashier.setText(invoice.getCashier() == null ? "" : invoice.getCashier());

        lblCustomerName.setText(invoice.getCustomerName() == null ? "" : invoice.getCustomerName());
        lblCustomerAddress.setText(invoice.getCustomerAddress() == null ? "" : invoice.getCustomerAddress());

        invoiceLines.setAll(invoice.getLines());

        lblSubtotal.setText(moneyFmt.format(invoice.getSubtotal()));
        lblDiscount.setText(moneyFmt.format(invoice.getDiscount()));
        lblGST.setText(moneyFmt.format(invoice.getGst()));
        lblGrandTotal.setText(moneyFmt.format(invoice.getGrandTotal()));

        if (invoice.getFooterNote() != null) lblFooterNote.setText(invoice.getFooterNote());
    }

    /**
     * Handler for "Print" button — prints the entire rootPane node.
     * Uses scaling to fit page printable area.
     */
    @FXML
    private void handlePrint(ActionEvent event) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            showAlert("Print Error", "No printers available.");
            return;
        }

        Stage stage = (Stage) btnPrint.getScene().getWindow();
        if (!job.showPrintDialog(stage)) {
            job.cancelJob();
            return;
        }
 
        Parent node = rootPane;   // ✔ Parent instead of Node
        node.applyCss();
        node.layout();

        Printer printer = job.getPrinter();
        PageLayout pageLayout = job.getJobSettings().getPageLayout();

        double printableWidth  = pageLayout.getPrintableWidth();
        double printableHeight = pageLayout.getPrintableHeight();

        double nodeWidth = node.getBoundsInParent().getWidth();
        double nodeHeight = node.getBoundsInParent().getHeight();

        double scaleX = printableWidth / nodeWidth;
        double scaleY = printableHeight / nodeHeight;
        double scale  = Math.min(scaleX, scaleY);

        if (scale > 1) scale = 1;

        Scale transform = new Scale(scale, scale);
        node.getTransforms().add(transform);

        boolean printed = job.printPage(node);
        if (printed) job.endJob();
        else showAlert("Print Failed", "Could not print invoice.");

        node.getTransforms().remove(transform);
    }


    @FXML
    private void handleClose(ActionEvent event) {
        Stage stage = (Stage) btnClose.getScene().getWindow();
        stage.close();
    }

    // small helper to show simple alerts
    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    // -------------------------
    // Inner model classes
    // -------------------------

    /**
     * InvoiceLine - represents a single line item on the invoice
     */
    public static class InvoiceLine {
        private final String description;
        private final int quantity;
        private final double rate;
        private final double amount;

        public InvoiceLine(String description, int quantity, double rate) {
            this.description = description;
            this.quantity = quantity;
            this.rate = rate;
            this.amount = quantity * rate;
        }

        // getters used by PropertyValueFactory
        public String getDescription() { return description; }
        public int getQuantity() { return quantity; }
        public double getRate() { return rate; }
        public double getAmount() { return amount; }
    }

    /**
     * Invoice - small container used to populate the print view.
     * Replace this with your domain model if you have one.
     */
    public static class Invoice {
        private final String invoiceNo;
        private final java.time.LocalDateTime date;
        private final String cashier;
        private final String customerName;
        private final String customerAddress;
        private final List<InvoiceLine> lines;
        private final double subtotal;
        private final double discount;
        private final double gst;
        private final double grandTotal;
        private final String footerNote;

        public Invoice(String invoiceNo,
                       java.time.LocalDateTime date,
                       String cashier,
                       String customerName,
                       String customerAddress,
                       List<InvoiceLine> lines,
                       double subtotal,
                       double discount,
                       double gst,
                       double grandTotal,
                       String footerNote) {
            this.invoiceNo = invoiceNo;
            this.date = date;
            this.cashier = cashier;
            this.customerName = customerName;
            this.customerAddress = customerAddress;
            this.lines = lines;
            this.subtotal = subtotal;
            this.discount = discount;
            this.gst = gst;
            this.grandTotal = grandTotal;
            this.footerNote = footerNote;
        }

        public String getInvoiceNo() { return invoiceNo; }
        public java.time.LocalDateTime getDate() { return date; }
        public String getCashier() { return cashier; }
        public String getCustomerName() { return customerName; }
        public String getCustomerAddress() { return customerAddress; }
        public List<InvoiceLine> getLines() { return lines; }
        public double getSubtotal() { return subtotal; }
        public double getDiscount() { return discount; }
        public double getGst() { return gst; }
        public double getGrandTotal() { return grandTotal; }
        public String getFooterNote() { return footerNote; }
    }
}
