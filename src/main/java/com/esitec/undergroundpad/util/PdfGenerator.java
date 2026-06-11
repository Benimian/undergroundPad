package com.esitec.undergroundpad.util;

import com.esitec.undergroundpad.model.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import java.io.FileOutputStream;
import java.util.List;

public class PdfGenerator {

    private static final BaseColor BLUE_DARK   = new BaseColor(10, 14, 26);
    private static final BaseColor BLUE_ACCENT = new BaseColor(59, 130, 246);
    private static final BaseColor BLUE_CARD   = new BaseColor(17, 24, 39);
    private static final BaseColor TEXT_LIGHT  = new BaseColor(226, 232, 240);
    private static final BaseColor TEXT_MUTED  = new BaseColor(100, 116, 139);
    private static final BaseColor GREEN       = new BaseColor(16, 185, 129);
    private static final BaseColor YELLOW      = new BaseColor(234, 179, 8);
    private static final BaseColor RED         = new BaseColor(239, 68, 68);

    public static void genererFicheSuivi(Utilisateur enseignant,
            List<Cours> cours, List<Seance> seances, String outputPath)
            throws Exception {

        Document doc = new Document(PageSize.A4, 36, 36, 60, 40);
        PdfWriter writer = PdfWriter.getInstance(
            doc, new FileOutputStream(outputPath));

        writer.setPageEvent(new PdfPageEventHelper() {
            @Override
            public void onEndPage(PdfWriter w, Document d) {
                try {
                    PdfContentByte cb = w.getDirectContent();
                    cb.setColorFill(BLUE_ACCENT);
                    cb.rectangle(36, d.top() + 10, d.right() - 36, 4);
                    cb.fill();
                    Font footerFont = FontFactory.getFont(
                        FontFactory.HELVETICA, 8, TEXT_MUTED);
                    ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                        new Phrase("undergroundPad — Fiche de suivi pédagogique",
                            footerFont),
                        d.getPageSize().getWidth() / 2, 25, 0);
                    ColumnText.showTextAligned(cb, Element.ALIGN_RIGHT,
                        new Phrase("Page " + w.getPageNumber(), footerFont),
                        d.right(), 25, 0);
                } catch (Exception ignored) {}
            }
        });

        doc.open();

        // ── FONTS
        Font titleFont    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, TEXT_LIGHT);
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 12, TEXT_MUTED);
        Font sectionFont  = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, BLUE_ACCENT);
        Font bodyFont     = FontFactory.getFont(FontFactory.HELVETICA, 11, TEXT_LIGHT);
        Font labelFont    = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEXT_MUTED);

        // ── HEADER
        Paragraph appName = new Paragraph("undergroundPad",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BLUE_ACCENT));
        appName.setAlignment(Element.ALIGN_LEFT);
        doc.add(appName);

        Paragraph mainTitle = new Paragraph("Fiche de Suivi Pédagogique", titleFont);
        mainTitle.setAlignment(Element.ALIGN_LEFT);
        mainTitle.setSpacingBefore(4);
        doc.add(mainTitle);

        Paragraph genDate = new Paragraph(
            "Générée le " + java.time.LocalDate.now(), subtitleFont);
        genDate.setSpacingBefore(4);
        doc.add(genDate);

        // Ligne bleue séparatrice
        Chunk blueLineChunk = new Chunk(
            new LineSeparator(2, 100, BLUE_ACCENT, Element.ALIGN_LEFT, -5));
        doc.add(new Paragraph(blueLineChunk));
        doc.add(Chunk.NEWLINE);

        // ── INFOS ENSEIGNANT
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingBefore(16);
        infoTable.setSpacingAfter(16);

        addInfoCell(infoTable, "Enseignant",
            enseignant.getNomComplet(), labelFont, bodyFont);
        addInfoCell(infoTable, "Email",
            enseignant.getEmail(), labelFont, bodyFont);
        addInfoCell(infoTable, "Nombre de cours",
            String.valueOf(cours.size()), labelFont, bodyFont);
        addInfoCell(infoTable, "Total séances",
            String.valueOf(seances.size()), labelFont, bodyFont);

        doc.add(infoTable);

        // ── SÉANCES PAR COURS
        for (Cours c : cours) {
            Paragraph courseTitle = new Paragraph(
                "  " + c.getMatiere() +
                (c.getNomClasse() != null ? " — " + c.getNomClasse() : ""),
                sectionFont);
            courseTitle.setSpacingBefore(20);
            courseTitle.setSpacingAfter(8);
            doc.add(courseTitle);

            List<Seance> seancesCours = seances.stream()
                .filter(s -> s.getCoursId() == c.getId())
                .collect(java.util.stream.Collectors.toList());

            if (seancesCours.isEmpty()) {
                Paragraph noSeance = new Paragraph(
                    "Aucune séance enregistrée pour ce cours.",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 10, TEXT_MUTED));
                noSeance.setSpacingAfter(8);
                doc.add(noSeance);
                continue;
            }

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2f, 1.5f, 1f, 3f, 1.5f});

            String[] headers = {"Date", "Heure", "Durée", "Contenu", "Statut"};
            Font headerFont = FontFactory.getFont(
                FontFactory.HELVETICA_BOLD, 9, TEXT_MUTED);
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new BaseColor(13, 17, 23));
                cell.setPadding(8);
                cell.setBorderColor(new BaseColor(30, 41, 59));
                cell.setBorderWidth(0.5f);
                table.addCell(cell);
            }

            for (Seance s : seancesCours) {
                Font cellFont = FontFactory.getFont(
                    FontFactory.HELVETICA, 9, TEXT_LIGHT);

                addTableCell(table, s.getDateSeance().toString(),
                    cellFont, BLUE_CARD);
                addTableCell(table, s.getHeureDebut().toString(),
                    cellFont, BLUE_CARD);
                addTableCell(table, s.getDuree() + " min",
                    cellFont, BLUE_CARD);

                String contenu = s.getContenu();
                if (contenu != null && contenu.length() > 60)
                    contenu = contenu.substring(0, 60) + "...";
                addTableCell(table,
                    contenu != null ? contenu : "", cellFont, BLUE_CARD);

                BaseColor badgeBg = switch (s.getStatut()) {
                    case VALIDEE -> new BaseColor(5, 46, 22);
                    case REJETEE -> new BaseColor(69, 10, 10);
                    default      -> new BaseColor(66, 32, 6);
                };
                BaseColor badgeColor = switch (s.getStatut()) {
                    case VALIDEE -> GREEN;
                    case REJETEE -> RED;
                    default      -> YELLOW;
                };
                Font bf = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 8, badgeColor);
                PdfPCell statusCell = new PdfPCell(
                    new Phrase(s.getStatut().name(), bf));
                statusCell.setBackgroundColor(badgeBg);
                statusCell.setPadding(8);
                statusCell.setBorderColor(new BaseColor(30, 41, 59));
                statusCell.setBorderWidth(0.5f);
                statusCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(statusCell);
            }

            doc.add(table);
        }

        // ── RÉSUMÉ
        doc.add(Chunk.NEWLINE);
        Chunk grayLineChunk = new Chunk(
            new LineSeparator(1, 100, TEXT_MUTED, Element.ALIGN_LEFT, -5));
        doc.add(new Paragraph(grayLineChunk));

        long validees = seances.stream()
            .filter(s -> s.getStatut() == Seance.Statut.VALIDEE).count();
        long rejetees = seances.stream()
            .filter(s -> s.getStatut() == Seance.Statut.REJETEE).count();
        long attente  = seances.stream()
            .filter(s -> s.getStatut() == Seance.Statut.EN_ATTENTE).count();

        Paragraph resume = new Paragraph();
        resume.add(new Phrase("Résumé  —  ",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, TEXT_LIGHT)));
        resume.add(new Phrase("Validées : " + validees + "   ",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, GREEN)));
        resume.add(new Phrase("En attente : " + attente + "   ",
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, YELLOW)));
        resume.add(new Phrase("Rejetées : " + rejetees,
            FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, RED)));
        resume.setSpacingBefore(12);
        doc.add(resume);

        doc.close();
    }

    private static void addInfoCell(PdfPTable table, String label,
            String value, Font labelFont, Font bodyFont) {
        PdfPCell lCell = new PdfPCell(new Phrase(label, labelFont));
        lCell.setBackgroundColor(new BaseColor(13, 17, 23));
        lCell.setPadding(10);
        lCell.setBorderColor(new BaseColor(30, 41, 59));
        lCell.setBorderWidth(0.5f);
        table.addCell(lCell);

        PdfPCell vCell = new PdfPCell(new Phrase(value, bodyFont));
        vCell.setBackgroundColor(BLUE_CARD);
        vCell.setPadding(10);
        vCell.setBorderColor(new BaseColor(30, 41, 59));
        vCell.setBorderWidth(0.5f);
        table.addCell(vCell);
    }

    private static void addTableCell(PdfPTable table, String text,
            Font font, BaseColor bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(8);
        cell.setBorderColor(new BaseColor(30, 41, 59));
        cell.setBorderWidth(0.5f);
        table.addCell(cell);
    }
}
