package com.archive.backend.service;

import com.archive.backend.model.Archive;
import com.archive.backend.model.CodeBarre;
import com.archive.backend.repository.CodeBarreRepository;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.oned.Code128Writer;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CodeBarreService {

    private final CodeBarreRepository repository;

    // 🎨 Palette EL MAZRAA pour le PDF
    private static final DeviceRgb COLOR_PRIMARY = new DeviceRgb(46, 125, 50);   // #2E7D32
    private static final DeviceRgb COLOR_ACCENT = new DeviceRgb(140, 203, 0);    // #8CCB00
    private static final DeviceRgb COLOR_GRAY = new DeviceRgb(108, 117, 125);    // #6c757d
    private static final DeviceRgb COLOR_BORDER = new DeviceRgb(233, 236, 239);  // #e9ecef

    public CodeBarreService(CodeBarreRepository repository) {
        this.repository = repository;
    }

    // ============================================================
    // 🔹 Méthodes existantes (CRUD)
    // ============================================================

    public List<CodeBarre> findAll() {
        return repository.findAll();
    }

    public Optional<CodeBarre> findByValeur(String valeur) {
        return repository.findByValeur(valeur);
    }

    public CodeBarre save(CodeBarre code) {
        return repository.save(code);
    }

    // ============================================================
    // 🆕 Génération PNG du code-barres CODE_128
    // ============================================================
    public byte[] generateBarcodePng(String valeur, int width, int height)
            throws WriterException, IOException {

        Code128Writer writer = new Code128Writer();

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 2);

        BitMatrix matrix = writer.encode(valeur, BarcodeFormat.CODE_128, width, height, hints);

        BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);

        return baos.toByteArray();
    }

    // ============================================================
    // 🆕 Génération PDF de l'étiquette imprimable
    // ============================================================
    public byte[] generateLabelPdf(String valeur) throws IOException, WriterException {

        // 1. Récupérer le code-barres avec l'archive associée
        CodeBarre codeBarre = repository.findByValeur(valeur)
                .orElseThrow(() -> new RuntimeException("Code-barres introuvable : " + valeur));

        Archive archive = codeBarre.getArchive();
        if (archive == null) {
            throw new RuntimeException("Aucune archive associée à ce code-barres");
        }

        // 2. Générer le PNG du code-barres en mémoire
        byte[] barcodeImageBytes = generateBarcodePng(valeur, 400, 80);

        // 3. Créer le PDF (format étiquette : 10cm × 7cm)
        ByteArrayOutputStream pdfStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(pdfStream);
        PdfDocument pdfDoc = new PdfDocument(writer);

        PageSize labelPageSize = new PageSize(283, 198); // 1cm = 28.35 points
        pdfDoc.setDefaultPageSize(labelPageSize);

        Document doc = new Document(pdfDoc);
        doc.setMargins(10, 10, 10, 10);

        // ========================================
        // 🎨 EN-TÊTE EL MAZRAA
        // ========================================
        Table headerTable = new Table(UnitValue.createPercentArray(new float[]{3, 1}));
        headerTable.setWidth(UnitValue.createPercentValue(100));
        headerTable.setBorder(Border.NO_BORDER);

        // Texte EL MAZRAA
        Cell textCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setPaddingTop(2);
        textCell.add(new Paragraph("EL MAZRAA")
                .setFontSize(11)
                .setBold()
                .setFontColor(COLOR_PRIMARY)
                .setMarginBottom(0));
        textCell.add(new Paragraph("Archive Management")
                .setFontSize(7)
                .setFontColor(COLOR_GRAY)
                .setMarginTop(0));
        headerTable.addCell(textCell);

        // Logo "EM"
        Cell logoCell = new Cell()
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.RIGHT);
        logoCell.add(new Paragraph("EM")
                .setFontSize(9)
                .setBold()
                .setFontColor(new DeviceRgb(255, 255, 255))
                .setBackgroundColor(COLOR_ACCENT)
                .setPadding(4)
                .setTextAlignment(TextAlignment.CENTER)
                .setWidth(20)
                .setHorizontalAlignment(HorizontalAlignment.RIGHT));
        headerTable.addCell(logoCell);

        doc.add(headerTable);

        // Ligne de séparation
        doc.add(new Paragraph(" ")
                .setBorderBottom(new SolidBorder(COLOR_BORDER, 0.5f))
                .setMarginTop(2)
                .setMarginBottom(4)
                .setFontSize(1));

        // ========================================
        // 📋 TITRE + MÉTADONNÉES
        // ========================================
        String titre = archive.getTitre() != null ? archive.getTitre() : "—";
        String typeLibelle = archive.getTypeArchive() != null
                ? archive.getTypeArchive().getLibelle()
                : "—";
        String zoneNom = archive.getEmplacement() != null && archive.getEmplacement().getZone() != null
                ? archive.getEmplacement().getZone().getNom()
                : "—";
        String emplacementCode = archive.getEmplacement() != null
                ? archive.getEmplacement().getCode()
                : "—";

        doc.add(new Paragraph(titre)
                .setFontSize(10)
                .setBold()
                .setFontColor(new DeviceRgb(33, 37, 41))
                .setMarginTop(0)
                .setMarginBottom(2));

        doc.add(new Paragraph("Type: " + typeLibelle + " · Zone: " + zoneNom + " · Empl: " + emplacementCode)
                .setFontSize(7)
                .setFontColor(COLOR_GRAY)
                .setMarginTop(0)
                .setMarginBottom(6));

        // ========================================
        // 📊 CODE-BARRES
        // ========================================
        Image barcodeImage = new Image(ImageDataFactory.create(barcodeImageBytes));
        barcodeImage.setWidth(UnitValue.createPercentValue(95));
        barcodeImage.setHorizontalAlignment(HorizontalAlignment.CENTER);
        doc.add(barcodeImage);

        // Valeur en texte sous le code-barres
        doc.add(new Paragraph(valeur)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(new DeviceRgb(33, 37, 41))
                .setMarginTop(0)
                .setMarginBottom(4));

        // ========================================
        // 📅 FOOTER
        // ========================================
        String dateCreation = "—";
        if (archive.getDateCreation() != null) {
            dateCreation = new SimpleDateFormat("dd/MM/yyyy").format(archive.getDateCreation());
        }

        doc.add(new Paragraph("Créé le " + dateCreation + " · Réf: " + archive.getReference())
                .setFontSize(6)
                .setFontColor(COLOR_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setBorderTop(new SolidBorder(COLOR_BORDER, 0.5f))
                .setPaddingTop(3)
                .setMarginTop(2));

        doc.close();

        return pdfStream.toByteArray();
    }
}