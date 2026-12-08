package com.saga2.rag_service.ingestion;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;

@Service
public class DocumentIngestionService {

    public String extractFile(MultipartFile file){

        if (file.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"file uploaded is null");
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || !fileName.toLowerCase().endsWith(".pdf")){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only PDF files are supported");
        }

        //file.getBytes() reads the uploaded PDF as bytes.
        //Loader.loadPDF() opens those bytes as a PDF document.
        //PDDocument represents the loaded PDF.
        try(PDDocument document = Loader.loadPDF(file.getBytes())){
            PDFTextStripper pdfTextStripper = new PDFTextStripper();

            return pdfTextStripper.getText(document);

        }catch (IOException e){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unable to read PDF document",e);
        }
    }
}
