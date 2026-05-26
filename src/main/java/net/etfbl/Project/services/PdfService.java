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
        String baseUri = FileSystems.getDefault()
                .getPath("uploads/cv_images")
                .toUri()
                .toString();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfRendererBuilder builder = new PdfRendererBuilder();

        builder.withHtmlContent(html, baseUri);
        builder.toStream(outputStream);
        builder.run();
        return outputStream.toByteArray();
    }

    private String generateHtmlTemplate(Student student) {
        String imageHtml = "";
        if (student.getImagePath() != null && !student.getImagePath().isEmpty()) {
            imageHtml = "<img src=\"" + student.getImagePath()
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
                "<td class='header-name'>" + student.getFirstName() + " " + student.getLastName() + "</td>" +
                "</tr>" +
                "</table>" +

                // Glavni sadržaj
                "<table>" +
                "<tr>" +
                "<td class=\"left-col\">" +
                "<div class=\"section-title\">Skills</div>" +
                "<p>" + (student.getSkills() != null ? student.getSkills() : "") + "</p>" +
                "<div class=\"section-title\">Interests</div>" +
                "<p>" + (student.getInterests() != null ? student.getInterests() : "") + "</p>" +
                "</td>" +
                "<td class=\"right-col\">" +
                "<div class=\"section-title\">Personal description</div>" +
                "<p>" + (student.getCvText() != null ? student.getCvText() : "") + "</p>" +
                "<div class=\"section-title\">Education</div>" +
                "<p>" + (student.getEducationDetails() != null ? student.getEducationDetails() : "") + "</p>" +
                "<div class=\"section-title\">Work Experience</div>" +
                "<p>" + (student.getWorkExperience() != null ? student.getWorkExperience() : "") + "</p>" +
                "</td>" +
                "</tr>" +
                "</table>" +

                "</body>" +
                "</html>";
    }

}
