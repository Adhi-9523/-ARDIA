package com.ardia.controller;
import com.ardia.tools.PdfDocumentTool;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/documents") public class DocumentController {
 private final PdfDocumentTool pdf; public DocumentController(PdfDocumentTool pdf){this.pdf=pdf;}
 @PostMapping(value="/pdf-text",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public String extract(@RequestPart("file") MultipartFile file) throws Exception {
  if(file.isEmpty() || file.getOriginalFilename()==null || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) throw new IllegalArgumentException("Upload a non-empty PDF file");
  return pdf.extract(file.getBytes());
 }
}
