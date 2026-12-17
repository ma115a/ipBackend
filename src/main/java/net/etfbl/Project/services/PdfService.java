package net.etfbl.Project.services;

import java.io.ByteArrayOutputStream;
import java.nio.file.FileSystems;

import org.springframework.stereotype.Service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import net.etfbl.Project.model.Student;

@Service
public class PdfService {

    public byte[] generateEuropassPdf(Student student) throws Exception {
        String html = generateHtmlTemplate(student);
        // Trailing slash matters: without it the image would resolve against the parent folder.
        String baseUri = FileSystems.getDefault()
                .getPath(StudentService.UPLOAD_DIR)
                .toAbsolutePath()
                .toUri()
                .toString();
        if (!baseUri.endsWith("/")) {
            baseUri += "/";
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();

        builder.withHtmlContent(html, baseUri);
        builder.toStream(outputStream);
        builder.run();
        return outputStream.toByteArray();
    }

    private String generateHtmlTemplate(Student student) {
        String imageHtml = "";
        String image = student.getImagePath();
        // Only plain file names from the uploads folder; anything else (paths, URLs) is ignored.
        if (image != null && image.matches("[A-Za-z0-9._-]+")
                && java.nio.file.Files.isRegularFile(java.nio.file.Paths.get(StudentService.UPLOAD_DIR, image))) {
            imageHtml = "<img src=\"" + esc(image)
                    + "\" style=\"width: 120px; height: 120px; object-fit: cover; border-radius: 5px; border: 1px solid #ccc;\" />";
        }

        return "<html>" +
                "<head>" +
                "<style>" +
                "body { font-family: 'Helvetica', sans-serif; font-size: 12px; color: #333; }" +
                ".header-table { width: 100%; margin-bottom: 20px; }" +
                ".header-name { font-size: 24px; color: #004a99; vertical-align: middle; padding-left: 20px; }" +
                ".section-title { color: #004a99; border-bottom: 2px solid #004a99; margin-top: 20px; margin-bottom: 10px; font-weight: bold; font-size: 14px; }"
                +
                "table { width: 100%; border-collapse: collapse; }" +
                ".left-col { width: 30%; vertical-align: top; background: #f4f4f4; padding: 15px; }" +
                ".right-col { width: 70%; vertical-align: top; padding: 15px; }" +
                "</style>" +
                "</head>" +
                "<body>" +

                // Header sa slikom
                "<table class='header-table'>" +
                "<tr>" +
                "<td style='width: 130px;'>" + imageHtml + "</td>" +
                "<td class='header-name'>" + esc(student.getFirstName()) + " " + esc(student.getLastName()) + "</td>" +
                "</tr>" +
                "</table>" +

                // Glavni sadržaj
                "<table>" +
                "<tr>" +
                "<td class=\"left-col\">" +
                "<div class=\"section-title\">Skills</div>" +
                "<p>" + text(student.getSkills()) + "</p>" +
                "<div class=\"section-title\">Interests</div>" +
                "<p>" + text(student.getInterests()) + "</p>" +
                "</td>" +
                "<td class=\"right-col\">" +
                "<div class=\"section-title\">Personal description</div>" +
                "<p>" + text(student.getCvText()) + "</p>" +
                "<div class=\"section-title\">Education</div>" +
                "<p>" + text(student.getEducationDetails()) + "</p>" +
                "<div class=\"section-title\">Work Experience</div>" +
                "<p>" + text(student.getWorkExperience()) + "</p>" +
                "</td>" +
                "</tr>" +
                "</table>" +

                "</body>" +
                "</html>";
    }

    /** Escapes text for the XHTML template (OpenHTMLtoPDF fails on a bare '&' or '<'). */
    private static String esc(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Escaped text with line breaks preserved. */
    private static String text(String value) {
        return esc(value).replace("\r\n", "\n").replace("\n", "<br/>");
    }
}
