package com.ardia.tools;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;
@Component public class PdfDocumentTool {
 public String extract(byte[] bytes) throws Exception {
  if(bytes==null || bytes.length==0) throw new IllegalArgumentException("PDF is empty");
  if(bytes.length>10_000_000) throw new IllegalArgumentException("PDF exceeds 10 MB limit");
  try(var document=Loader.loadPDF(bytes)){return new PDFTextStripper().getText(document);}
 }
}
