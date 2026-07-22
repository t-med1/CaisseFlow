package com.caisseflow.app.pdf;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import com.caisseflow.app.data.local.entity.OperationEntity;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.DateUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class PdfReceiptGenerator {

    private static final int PAGE_WIDTH = 298;
    private static final int PAGE_HEIGHT = 420;
    private static final int MARGIN = 24;

    public File generate(Context context, OperationEntity operation) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint title = new Paint();
        title.setTextSize(16f);
        title.setFakeBoldText(true);

        Paint label = new Paint();
        label.setTextSize(10f);
        label.setColor(0xFF43474E);

        Paint value = new Paint();
        value.setTextSize(12f);

        Paint divider = new Paint();
        divider.setColor(0xFFDFE2EB);
        divider.setStrokeWidth(1f);

        int y = MARGIN;
        canvas.drawText("CaisseFlow", MARGIN, y, title);
        y += 18;
        canvas.drawText("Reçu d'opération", MARGIN, y, label);
        y += 20;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 20;

        y = drawRow(canvas, "N° opération", operation.getId(), label, value, y);
        y = drawRow(canvas, "Date", DateUtils.formatDisplayDateTime(operation.getCreatedAt()), label, value, y);
        y = drawRow(canvas, "Type", operation.getType() != null ? operation.getType().name() : "-", label, value, y);
        y = drawRow(canvas, "Client", nullToDash(operation.getClientName()), label, value, y);
        y = drawRow(canvas, "Téléphone", nullToDash(operation.getClientPhone()), label, value, y);
        y += 6;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 20;

        y = drawRow(canvas, "Montant", CurrencyFormatter.format(operation.getAmount(), operation.getSourceCurrency()), label, value, y);
        if (operation.getRateApplied() != null) {
            y = drawRow(canvas, "Taux appliqué", operation.getRateApplied().toPlainString(), label, value, y);
        }
        y = drawRow(canvas, "Commission", CurrencyFormatter.format(operation.getCommission(), operation.getSourceCurrency()), label, value, y);
        y = drawRow(canvas, "Devise cible", operation.getTargetCurrency(), label, value, y);
        y += 6;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 20;

        y = drawRow(canvas, "Agent", nullToDash(operation.getAgentName()), label, value, y);
        y = drawRow(canvas, "Statut", operation.getStatus() != null ? operation.getStatus().name() : "-", label, value, y);

        y += 30;
        Paint footer = new Paint();
        footer.setTextSize(9f);
        footer.setColor(0xFF73777F);
        canvas.drawText("Merci de votre confiance — CaisseFlow", MARGIN, y, footer);

        document.finishPage(page);

        File outputDir = new File(context.getExternalFilesDir(null), "reports");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de rapports");
        }
        File outputFile = new File(outputDir, "recu_" + operation.getId() + ".pdf");
        try (FileOutputStream out = new FileOutputStream(outputFile)) {
            document.writeTo(out);
        } finally {
            document.close();
        }
        return outputFile;
    }

    private int drawRow(Canvas canvas, String labelText, String valueText, Paint labelPaint, Paint valuePaint, int y) {
        canvas.drawText(labelText, MARGIN, y, labelPaint);
        canvas.drawText(valueText != null ? valueText : "-", MARGIN, y + 14, valuePaint);
        return y + 32;
    }

    private String nullToDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value;
    }
}
