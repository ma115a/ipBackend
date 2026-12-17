package net.etfbl.Project.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import net.etfbl.Project.model.Internship;
import net.etfbl.Project.services.InternshipService;

@RestController
@RequestMapping("/api/rss")
public class RssController {

    private final InternshipService internshipService;

    public RssController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    @GetMapping(value = "/internships", produces = MediaType.APPLICATION_XML_VALUE)
    public String getInternshipsRss() {
        List<Internship> internships = internshipService.getAllWithCompanies();

        String baseUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();

        StringBuilder rss = new StringBuilder();
        rss.append("<?xml version=\"1.0\" encoding=\"UTF-8\" ?>");
        rss.append("<rss version=\"2.0\">");
        rss.append("<channel>");
        rss.append("<title>Internship Opportunities</title>");
        rss.append("<link>").append(escapeXml(baseUrl + "/api/rss/internships")).append("</link>");
        rss.append("<description>Latest internship opportunities from various companies</description>");

        for (Internship internship : internships) {
            if (internship.isActive() && internship.getCompany() != null && internship.getCompany().isApproved()) {
                rss.append("<item>");
                rss.append("<title>").append(escapeXml(internship.getTitle())).append("</title>");
                rss.append("<link>").append(escapeXml(baseUrl + "/api/internships/" + internship.getId())).append("</link>");
                rss.append("<description>").append(escapeXml(internship.getDescription())).append("</description>");
                if (internship.getCompany() != null) {
                    rss.append("<author>").append(escapeXml(internship.getCompany().getCompanyName())).append("</author>");
                }
                rss.append("<guid>").append(internship.getId()).append("</guid>");
                rss.append("</item>");
            }
        }

        rss.append("</channel>");
        rss.append("</rss>");

        return rss.toString();
    }

    private String escapeXml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&apos;");
    }
}
