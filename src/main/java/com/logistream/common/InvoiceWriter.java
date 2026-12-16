package com.logistream.common;

import com.logistream.model.Shipment;
import java.io.IOException;
import java.nio.file.*;

public class InvoiceWriter {
    public Path write(Shipment s) throws IOException {
        Path dir = Path.of("invoices");
        Files.createDirectories(dir);
        Path file = dir.resolve("shipment-" + s.getId() + ".txt");
        String text = "             LOGISTREAM\\n"
                + "           SHIPMENT INVOICE\\n\\n"
                + "Shipment ID: " + s.getId() + "\\n"
                + "Customer ID: " + s.getCustomerId() + "\\n"
                + "Route: " + s.getPickupCity() + " -> " + s.getDeliveryCity() + "\\n"
                + "Weight: " + s.getWeightKg() + " kg\\n"
                + "Priority: " + s.getPriority() + "\\n"
                + "Vehicle: " + s.getVehicleName() + "\\n"
                + "Estimated Price: Rs. " + String.format("%.2f", s.getEstimatedPrice()) + "\\n"
                + "Status: " + s.getStatus() + "\\n";
        Files.writeString(file, text, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return file;
    }
}
