package com.techmedic.crashcart.report;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.techmedic.crashcart.cart.Cart;
import com.techmedic.crashcart.cart.ProtocolItem;
import com.techmedic.crashcart.opening.CartOpening;
import com.techmedic.crashcart.opening.CartOpeningLine;
import com.techmedic.crashcart.opening.CartOpeningLineRepository;
import com.techmedic.crashcart.opening.CartOpeningRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null") // IDs de entidades JPA nunca son null tras persistencia — falso positivo Eclipse
public class AuditReportService {

    private final CartOpeningRepository openingRepository;
    private final CartOpeningLineRepository lineRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final Color BLUE   = new Color(33,  90,  148);
    private static final Color GREEN  = new Color(39,  174,  96);
    private static final Color RED    = new Color(192,  57,  43);
    private static final Color ORANGE = new Color(230, 126,  34);
    private static final Color GRAY   = new Color(245, 247, 250);

    @Transactional(readOnly = true)
    public byte[] generateReport(Long openingId) {
        CartOpening opening = openingRepository.findById(openingId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Apertura no encontrada: " + openingId));
        List<CartOpeningLine> lines = lineRepository.findByOpeningId(openingId);
        Cart cart = opening.getCart();

        // Agrupar líneas presentes por ítem de catálogo
        Map<Long, List<CartOpeningLine>> byItem = lines.stream()
                .filter(CartOpeningLine::isPresent)
                .collect(Collectors.groupingBy(l -> l.getItemCatalog().getId()));

        // Calcular cumplimiento global (igual que CartOpeningService.toResponse)
        int totalReq   = 0;
        int totalFound = 0;
        if (cart.getProtocol() != null) {
            for (ProtocolItem pi : cart.getProtocol().getItems()) {
                int req   = pi.getRequiredQuantity();
                int found = byItem.getOrDefault(pi.getItemCatalog().getId(), List.of())
                                  .stream().mapToInt(CartOpeningLine::getQuantityFound).sum();
                totalReq   += req;
                totalFound += Math.min(found, req);
            }
        }
        boolean compliant = totalReq > 0 && totalFound == totalReq;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.LETTER, 36, 36, 54, 36);
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            buildContent(doc, opening, cart, lines, byItem, totalReq, totalFound, compliant);
        } catch (DocumentException e) {
            throw new RuntimeException("Error generando el reporte PDF", e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    private void buildContent(Document doc,
                              CartOpening opening,
                              Cart cart,
                              List<CartOpeningLine> lines,
                              Map<Long, List<CartOpeningLine>> byItem,
                              int totalReq, int totalFound,
                              boolean compliant) throws DocumentException {

        Font fTitle  = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  13, Color.WHITE);
        Font fLabel  = FontFactory.getFont(FontFactory.HELVETICA_BOLD,   8, BLUE);
        Font fNormal = FontFactory.getFont(FontFactory.HELVETICA,         8);
        Font fSmall  = FontFactory.getFont(FontFactory.HELVETICA,         7);
        Font fTH     = FontFactory.getFont(FontFactory.HELVETICA_BOLD,   8, Color.WHITE);

        // ── Título ──────────────────────────────────────────────────────────
        PdfPTable ttbl = new PdfPTable(1);
        ttbl.setWidthPercentage(100);
        PdfPCell tc = new PdfPCell(new Phrase("ACTA DE VERIFICACION DE CARRO DE PARO", fTitle));
        tc.setBackgroundColor(BLUE);
        tc.setHorizontalAlignment(Element.ALIGN_CENTER);
        tc.setPadding(10);
        tc.setBorder(Rectangle.NO_BORDER);
        ttbl.addCell(tc);
        doc.add(ttbl);
        gap(doc, 4);

        // ── Datos generales ─────────────────────────────────────────────────
        String protocol = cart.getProtocol() != null ? cart.getProtocol().getName() : "Sin protocolo";
        String verifier = opening.getVerifiedBy() != null
                ? opening.getVerifiedBy().getFullName() : "—";

        PdfPTable info = new PdfPTable(new float[]{1f, 1f});
        info.setWidthPercentage(100);
        infoRow(info, "Carro:",          cart.getName(),
                      "Fecha:",          fmt(opening.getOpeningDate()), fLabel, fNormal);
        infoRow(info, "Ubicacion:",      cart.getLocation(),
                      "Motivo:",         opening.getOpeningReason().getDisplayName(), fLabel, fNormal);
        infoRow(info, "Protocolo:",      protocol,
                      "Candado apertura:", nvl(opening.getOpeningLockNumber()), fLabel, fNormal);
        infoRow(info, "Verificado por:", verifier,
                      "Candado cierre:", nvl(opening.getClosingLockNumber()), fLabel, fNormal);
        infoRow(info, "Testigo:",        nvl(opening.getWitnessedByName()),
                      "Cargo testigo:", nvl(opening.getWitnessedByPosition()), fLabel, fNormal);
        doc.add(info);
        gap(doc, 6);

        // ── Resultado ───────────────────────────────────────────────────────
        PdfPTable res = new PdfPTable(new float[]{2f, 1f, 1f, 1f});
        res.setWidthPercentage(100);

        Font fRes = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.WHITE);
        PdfPCell rc = new PdfPCell(new Phrase(compliant ? "CUMPLE" : "NO CUMPLE", fRes));
        rc.setBackgroundColor(compliant ? GREEN : RED);
        rc.setHorizontalAlignment(Element.ALIGN_CENTER);
        rc.setVerticalAlignment(Element.ALIGN_MIDDLE);
        rc.setPadding(10);
        res.addCell(rc);
        summaryCell(res, "REQUERIDOS",  totalReq,                    BLUE);
        summaryCell(res, "ENCONTRADOS", totalFound,                   GREEN);
        summaryCell(res, "FALTANTES",   totalReq - totalFound,
                         (totalReq - totalFound) > 0 ? RED : GREEN);
        doc.add(res);
        gap(doc, 6);

        // ── Tabla de ítems ───────────────────────────────────────────────────
        float[] widths = {0.4f, 3f, 1.5f, 0.6f, 0.6f, 1.5f, 1.2f, 0.9f};
        PdfPTable tbl = new PdfPTable(widths);
        tbl.setWidthPercentage(100);

        for (String h : new String[]{"#", "Item", "Categoria", "Req.", "Enc.", "Lote", "Vence", "Estado"}) {
            PdfPCell hc = new PdfPCell(new Phrase(h, fTH));
            hc.setBackgroundColor(BLUE);
            hc.setPadding(5);
            hc.setHorizontalAlignment(Element.ALIGN_CENTER);
            tbl.addCell(hc);
        }

        if (cart.getProtocol() != null) {
            int n = 1;
            for (ProtocolItem pi : cart.getProtocol().getItems()) {
                List<CartOpeningLine> itemLines =
                        byItem.getOrDefault(pi.getItemCatalog().getId(), List.of());
                int found = itemLines.stream().mapToInt(CartOpeningLine::getQuantityFound).sum();
                int req   = pi.getRequiredQuantity();

                // Lotes encontrados para este ítem (uno o varios, separados por coma)
                String lot = itemLines.stream()
                        .map(l -> l.getItemLot() != null ? l.getItemLot().getLotNumber()
                                                         : nvl(l.getLotNumberManual()))
                        .filter(s -> !"—".equals(s))
                        .distinct()
                        .collect(Collectors.joining(", "));

                // Fecha de vencimiento más próxima entre todos los lotes del ítem
                LocalDate expiry = itemLines.stream()
                        .map(l -> l.getItemLot() != null ? l.getItemLot().getExpirationDate()
                                                         : l.getExpirationDateManual())
                        .filter(d -> d != null)
                        .min(LocalDate::compareTo)
                        .orElse(null);

                boolean soon = expiry != null && expiry.isBefore(LocalDate.now().plusDays(90));
                Color rowBg  = (n % 2 == 0) ? GRAY : Color.WHITE;

                itemRow(tbl, n,
                        pi.getItemCatalog().getName(),
                        pi.getItemCatalog().getCategory().getDisplayName(),
                        req, found,
                        lot.isEmpty() ? "—" : lot,
                        expiry != null ? fmt(expiry) : "—",
                        found >= req, soon, rowBg, fNormal, fSmall);
                n++;
            }
        }

        // Ítems encontrados que no están en el protocolo
        lines.stream()
             .filter(l -> cart.getProtocol() == null
                     || cart.getProtocol().getItems().stream()
                            .noneMatch(pi -> pi.getItemCatalog().getId()
                                              .equals(l.getItemCatalog().getId())))
             .forEach(l -> {
                 String lot = l.getItemLot() != null ? l.getItemLot().getLotNumber()
                                                     : nvl(l.getLotNumberManual());
                 LocalDate exp = l.getItemLot() != null ? l.getItemLot().getExpirationDate()
                                                        : l.getExpirationDateManual();
                 itemRow(tbl, 0,
                         l.getItemCatalog().getName() + " (extra)",
                         l.getItemCatalog().getCategory().getDisplayName(),
                         0, l.getQuantityFound(), lot,
                         exp != null ? fmt(exp) : "—",
                         true, false, Color.WHITE, fNormal, fSmall);
             });

        doc.add(tbl);

        // ── Observaciones ────────────────────────────────────────────────────
        if (opening.getNotes() != null && !opening.getNotes().isBlank()) {
            gap(doc, 6);
            PdfPTable notesTbl = new PdfPTable(1);
            notesTbl.setWidthPercentage(100);
            PdfPCell lbl = new PdfPCell(new Phrase("Observaciones:", fLabel));
            lbl.setBorder(Rectangle.BOTTOM);
            lbl.setPadding(3);
            notesTbl.addCell(lbl);
            PdfPCell note = new PdfPCell(new Phrase(opening.getNotes(), fNormal));
            note.setBorder(Rectangle.BOX);
            note.setPadding(6);
            notesTbl.addCell(note);
            doc.add(notesTbl);
        }

        // ── Firmas ───────────────────────────────────────────────────────────
        gap(doc, 24);
        PdfPTable sig = new PdfPTable(new float[]{1f, 0.3f, 1f});
        sig.setWidthPercentage(80);
        sig.setHorizontalAlignment(Element.ALIGN_CENTER);

        signatureCell(sig, "Verificado por", verifier, fLabel, fNormal);
        PdfPCell empty = new PdfPCell();
        empty.setBorder(Rectangle.NO_BORDER);
        sig.addCell(empty);
        signatureCell(sig,
                "Testigo  |  " + nvl(opening.getWitnessedByPosition()),
                nvl(opening.getWitnessedByName()),
                fLabel, fNormal);
        doc.add(sig);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private void infoRow(PdfPTable tbl,
                         String l1, String v1, String l2, String v2,
                         Font bold, Font normal) {
        tbl.addCell(infoCell(l1, v1, bold, normal));
        tbl.addCell(infoCell(l2, v2, bold, normal));
    }

    private PdfPCell infoCell(String label, String value, Font bold, Font normal) {
        Phrase p = new Phrase();
        p.add(new Chunk(label + " ", bold));
        p.add(new Chunk(value, normal));
        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setPadding(4);
        return cell;
    }

    private void summaryCell(PdfPTable tbl, String label, int value, Color color) {
        Font fLbl = FontFactory.getFont(FontFactory.HELVETICA_BOLD,  7, color);
        Font fVal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, color);
        PdfPCell cell = new PdfPCell();
        cell.addElement(new Paragraph(label, fLbl));
        cell.addElement(new Paragraph(String.valueOf(value), fVal));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(6);
        tbl.addCell(cell);
    }

    private void itemRow(PdfPTable tbl,
                         int num, String name, String cat,
                         int req, int found, String lot, String expiry,
                         boolean ok, boolean soon, Color bg,
                         Font normal, Font small) {
        ic(tbl, num > 0 ? String.valueOf(num) : "—", Element.ALIGN_CENTER, bg, small);
        ic(tbl, name,   Element.ALIGN_LEFT,   bg, normal);
        ic(tbl, cat,    Element.ALIGN_LEFT,   bg, small);
        ic(tbl, req > 0 ? String.valueOf(req) : "—", Element.ALIGN_CENTER, bg, normal);
        ic(tbl, String.valueOf(found), Element.ALIGN_CENTER, bg, normal);
        ic(tbl, lot,    Element.ALIGN_LEFT,   bg, small);

        // Fecha en naranja y negrita si está por vencer
        Font fExp = soon
                ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, ORANGE)
                : small;
        PdfPCell ec = new PdfPCell(new Phrase(expiry, fExp));
        ec.setBackgroundColor(bg);
        ec.setHorizontalAlignment(Element.ALIGN_CENTER);
        ec.setPadding(4);
        tbl.addCell(ec);

        // Estado OK (verde) o FALTA (rojo)
        Font fSt = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, ok ? GREEN : RED);
        PdfPCell sc = new PdfPCell(new Phrase(ok ? "OK" : "FALTA", fSt));
        sc.setBackgroundColor(bg);
        sc.setHorizontalAlignment(Element.ALIGN_CENTER);
        sc.setPadding(4);
        tbl.addCell(sc);
    }

    private void ic(PdfPTable tbl, String text, int align, Color bg, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(align);
        cell.setPadding(4);
        tbl.addCell(cell);
    }

    private void signatureCell(PdfPTable tbl, String role, String name,
                               Font bold, Font normal) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.TOP);
        cell.setPadding(5);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.addElement(new Paragraph(name, bold));
        cell.addElement(new Paragraph(role, normal));
        tbl.addCell(cell);
    }

    private void gap(Document doc, float pt) throws DocumentException {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(pt);
        doc.add(p);
    }

    private String fmt(LocalDate d) { return d != null ? d.format(DATE_FMT) : "—"; }
    private String nvl(String s)    { return s  != null && !s.isBlank() ? s : "—"; }
}
