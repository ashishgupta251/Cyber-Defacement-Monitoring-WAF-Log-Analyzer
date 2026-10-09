package com.ashish.defacementmonitor.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfReportService {

    @Autowired
    private WebsiteService websiteService;

    @Autowired
    private com.ashish.defacementmonitor.repository.DefacementAlertRepository alertRepository;

    @Autowired
    private com.ashish.defacementmonitor.repository.AttackLogRepository attackLogRepository;

    public byte[] generateReport() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

        // Title
        document.add(new Paragraph("Cyber Defacement Monitoring & WAF Log Analyzer")
                .setBold().setFontSize(18));
        document.add(new Paragraph("Security Report — Generated on " +
                java.time.LocalDateTime.now().format(fmt))
                .setFontSize(10).setFontColor(ColorConstants.GRAY));
        document.add(new Paragraph("\n"));

        // Websites section
        document.add(new Paragraph("Monitored Websites").setBold().setFontSize(14));
        Table websiteTable = new Table(UnitValue.createPercentArray(new float[]{3, 4, 2}));
        websiteTable.setWidth(UnitValue.createPercentValue(100));
        websiteTable.addHeaderCell(headerCell("Name"));
        websiteTable.addHeaderCell(headerCell("URL"));
        websiteTable.addHeaderCell(headerCell("Status"));

        websiteService.getAllWebsites().forEach(site -> {
            websiteTable.addCell(new Cell().add(new Paragraph(site.getName())));
            websiteTable.addCell(new Cell().add(new Paragraph(site.getUrl())));
            websiteTable.addCell(new Cell().add(new Paragraph(site.isActive() ? "Active" : "Inactive")));
        });
        document.add(websiteTable);
        document.add(new Paragraph("\n"));

        // Defacement Alerts section
        document.add(new Paragraph("Defacement Alerts").setBold().setFontSize(14));
        Table alertTable = new Table(UnitValue.createPercentArray(new float[]{4, 2, 3}));
        alertTable.setWidth(UnitValue.createPercentValue(100));
        alertTable.addHeaderCell(headerCell("Website"));
        alertTable.addHeaderCell(headerCell("Status"));
        alertTable.addHeaderCell(headerCell("Detected At"));

        alertRepository.findAll().forEach(alert -> {
            alertTable.addCell(new Cell().add(new Paragraph(alert.getWebsiteUrl())));
            alertTable.addCell(new Cell().add(new Paragraph(alert.isResolved() ? "Resolved" : "Open")));
            alertTable.addCell(new Cell().add(new Paragraph(alert.getDetectedAt().format(fmt))));
        });
        document.add(alertTable);
        document.add(new Paragraph("\n"));

        // Attack Logs section
        document.add(new Paragraph("WAF Attack Logs").setBold().setFontSize(14));
        Table attackTable = new Table(UnitValue.createPercentArray(new float[]{3, 3, 2, 3}));
        attackTable.setWidth(UnitValue.createPercentValue(100));
        attackTable.addHeaderCell(headerCell("Source IP"));
        attackTable.addHeaderCell(headerCell("Attack Type"));
        attackTable.addHeaderCell(headerCell("Severity"));
        attackTable.addHeaderCell(headerCell("Detected At"));

        attackLogRepository.findAll().forEach(log -> {
            attackTable.addCell(new Cell().add(new Paragraph(log.getSourceIp())));
            attackTable.addCell(new Cell().add(new Paragraph(log.getAttackType())));
            attackTable.addCell(new Cell().add(new Paragraph(log.getSeverity())));
            attackTable.addCell(new Cell().add(new Paragraph(log.getDetectedAt().format(fmt))));
        });
        document.add(attackTable);

        document.close();
        return out.toByteArray();
    }

    private Cell headerCell(String text) {
        return new Cell().add(new Paragraph(text).setBold())
                .setBackgroundColor(ColorConstants.LIGHT_GRAY);
    }
}