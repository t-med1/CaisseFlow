package com.caisseflow.app.pdf;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import com.caisseflow.app.data.local.entity.CashClosureEntity;
import com.caisseflow.app.util.CurrencyFormatter;
import com.caisseflow.app.util.DateUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

public class PdfClosureReportGenerator {

    private static final int PAGE_WIDTH = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN = 40;

    public File generate(Context context, List<CashClosureEntity> closuresOfDay, String dateIso) throws IOException {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint title = new Paint();
        title.setTextSize(20f);
        title.setFakeBoldText(true);

        Paint header = new Paint();
        header.setTextSize(11f);
        header.setFakeBoldText(true);

        Paint cell = new Paint();
        cell.setTextSize(11f);

        Paint muted = new Paint();
        muted.setTextSize(10f);
        muted.setColor(0xFF73777F);

        Paint divider = new Paint();
        divider.setColor(0xFFDFE2EB);
        divider.setStrokeWidth(1f);

        int y = MARGIN;
        canvas.drawText("Rapport de clôture de caisse", MARGIN, y, title);
        y += 22;
        canvas.drawText("Date : " + dateIso + "  —  Généré le " + DateUtils.formatDisplayDateTime(System.currentTimeMillis()), MARGIN, y, muted);
        y += 24;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 24;

        int colCurrency = MARGIN;
        int colTheoretical = MARGIN + 100;
        int colReal = MARGIN + 240;
        int colDiff = MARGIN + 380;

        canvas.drawText("Devise", colCurrency, y, header);
        canvas.drawText("Théorique", colTheoretical, y, header);
        canvas.drawText("Réel", colReal, y, header);
        canvas.drawText("Écart", colDiff, y, header);
        y += 12;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 20;

        boolean anyDiscrepancy = false;
        for (CashClosureEntity closure : closuresOfDay) {
            canvas.drawText(closure.getCurrencyCode(), colCurrency, y, cell);
            canvas.drawText(CurrencyFormatter.format(closure.getTheoreticalAmount(), ""), colTheoretical, y, cell);
            canvas.drawText(CurrencyFormatter.format(closure.getRealAmount(), ""), colReal, y, cell);

            Paint diffPaint = cell;
            boolean discrepancy = closure.getDifference() != null && closure.getDifference().signum() != 0;
            if (discrepancy) {
                anyDiscrepancy = true;
                diffPaint = new Paint(cell);
                diffPaint.setColor(0xFFB3261E);
                diffPaint.setFakeBoldText(true);
            }
            canvas.drawText(CurrencyFormatter.formatSigned(closure.getDifference(), ""), colDiff, y, diffPaint);
            y += 24;
        }

        y += 16;
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, divider);
        y += 24;

        Paint summary = new Paint();
        summary.setTextSize(12f);
        summary.setFakeBoldText(true);
        canvas.drawText(anyDiscrepancy ? "Écart(s) détecté(s) sur cette clôture." : "Aucun écart détecté — clôture conforme.", MARGIN, y, summary);

        document.finishPage(page);

        File outputDir = new File(context.getExternalFilesDir(null), "reports");
        if (!outputDir.exists() && !outputDir.mkdirs()) {
            throw new IOException("Impossible de créer le dossier de rapports");
        }
        File outputFile = new File(outputDir, "cloture_" + dateIso + ".pdf");
        try (FileOutputStream out = new FileOutputStream(outputFile)) {
            document.writeTo(out);
        } finally {
            document.close();
        }
        return outputFile;
    }
}
