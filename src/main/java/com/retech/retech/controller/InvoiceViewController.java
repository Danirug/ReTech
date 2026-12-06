package com.retech.retech.controller;

import com.retech.retech.dao.InvoiceDAO;
import com.retech.retech.model.Customer;
import com.retech.retech.model.Invoice;
import com.retech.retech.model.PartAllocation;
import com.retech.retech.model.Repair;
import com.retech.retech.util.AlertUtil;
import com.retech.retech.util.MoneyUtil;
import com.retech.retech.util.SceneManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.HPos;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

/**
 * Printable invoice shown in its own window. Opened after payment and from Repair History.
 */
public class InvoiceViewController {

    @FXML
    private VBox invoiceContent;
    @FXML
    private Label invoiceIdLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label repairIdLabel;
    @FXML
    private Label customerNameLabel;
    @FXML
    private Label customerContactLabel;
    @FXML
    private Label deviceLabel;
    @FXML
    private Label serialLabel;
    @FXML
    private Label technicianLabel;
    @FXML
    private Label faultLabel;
    @FXML
    private Label diagnosisLabel;
    @FXML
    private GridPane partsGrid;
    @FXML
    private Label partsTotalLabel;
    @FXML
    private Label serviceChargeLabel;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private Label paymentMethodLabel;
    @FXML
    private Label amountPaidLabel;
    @FXML
    private Label changeLabel;

    /** Opens a new window showing the invoice. customer may be null if it could not be loaded. */
    public static void show(Invoice invoice, Repair repair, Customer customer, List<PartAllocation> parts)
            throws IOException {
        FXMLLoader loader = SceneManager.createLoader("invoice-view.fxml");
        Parent root = loader.load();
        InvoiceViewController controller = loader.getController();
        controller.setData(invoice, repair, customer, parts);

        Stage stage = new Stage();
        stage.initOwner(SceneManager.getPrimaryStage());
        stage.setTitle("Invoice " + invoice.getInvoiceId());
        Scene scene = new Scene(root);
        SceneManager.applyStylesheet(scene);
        stage.setScene(scene);
        stage.show();
    }

    private void setData(Invoice invoice, Repair repair, Customer customer, List<PartAllocation> parts) {
        invoiceIdLabel.setText(invoice.getInvoiceId());
        dateLabel.setText(invoice.getPaidAt().format(InvoiceDAO.TIMESTAMP));
        repairIdLabel.setText(repair.getRepairId());

        customerNameLabel.setText(repair.getCustomerName());
        customerContactLabel.setText(customer == null ? "" : customer.getPhone() + "  |  " + customer.getEmail());

        deviceLabel.setText(repair.getDevice());
        serialLabel.setText(repair.getSerialNumber() == null ? "-" : repair.getSerialNumber());
        technicianLabel.setText(repair.getTechnician());
        faultLabel.setText(repair.getReportedFault());
        diagnosisLabel.setText(repair.getDiagnosis() == null ? "-" : repair.getDiagnosis());

        fillPartsGrid(parts);

        partsTotalLabel.setText("LKR " + MoneyUtil.format(invoice.getPartsTotal()));
        serviceChargeLabel.setText("LKR " + MoneyUtil.format(invoice.getServiceCharge()));
        grandTotalLabel.setText("LKR " + MoneyUtil.format(invoice.getGrandTotal()));
        paymentMethodLabel.setText(invoice.getPaymentMethod().getDisplayName());
        amountPaidLabel.setText("LKR " + MoneyUtil.format(invoice.getAmountPaid()));
        changeLabel.setText("LKR " + MoneyUtil.format(invoice.getChangeGiven()));
    }

    /** Adds one grid row per part, below the header row defined in the FXML. */
    private void fillPartsGrid(List<PartAllocation> parts) {
        if (parts.isEmpty()) {
            partsGrid.add(new Label("No spare parts used."), 0, 1, 4, 1);
            return;
        }
        int row = 1;
        for (PartAllocation part : parts) {
            partsGrid.add(new Label(part.getPartId() + " - " + part.getPartName()), 0, row);
            partsGrid.add(rightAligned(String.valueOf(part.getQuantity())), 1, row);
            partsGrid.add(rightAligned(MoneyUtil.format(part.getUnitPrice())), 2, row);
            partsGrid.add(rightAligned(MoneyUtil.format(part.getLineTotal())), 3, row);
            row++;
        }
    }

    private Label rightAligned(String text) {
        Label label = new Label(text);
        GridPane.setHalignment(label, HPos.RIGHT);
        return label;
    }

    @FXML
    private void handlePrint() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            AlertUtil.showWarning("Print", "No printer is available on this computer.");
            return;
        }
        if (!job.showPrintDialog(invoiceContent.getScene().getWindow())) {
            return; // user cancelled
        }
        // Shrink the invoice if it is wider than the printable area of the page.
        PageLayout layout = job.getJobSettings().getPageLayout();
        double scale = Math.min(1.0, layout.getPrintableWidth() / invoiceContent.getBoundsInParent().getWidth());
        Scale transform = new Scale(scale, scale);
        invoiceContent.getTransforms().add(transform);
        boolean printed = job.printPage(invoiceContent);
        invoiceContent.getTransforms().remove(transform);
        if (printed) {
            job.endJob();
        } else {
            AlertUtil.showError("Print", "The invoice could not be printed.");
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) invoiceContent.getScene().getWindow()).close();
    }
}
