package com.intelligence.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.intelligence.exception.ApplicationException;
import com.intelligence.model.ApiResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.http.HttpStatus;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.util.List;

public class Utility {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private Utility() {
    }

    public static ApiResponse<Object> errorObject(String message, String errorCode) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setApiStatus("FAILURE");
        response.setApiVersion("1.0");
        response.setErrorCode(errorCode);
        response.setMessage(message);
        return response;
    }

    public static ApiResponse<Object> successObject(String message, Object data) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setApiStatus("SUCCESS");
        response.setApiVersion("1.0");
        response.setMessage(message);
        response.setData(data);
        return response;
    }

    public static ApiResponse<Object> successObject(String message) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setApiStatus("SUCCESS");
        response.setApiVersion("1.0");
        response.setMessage(message);
        return response;
    }

    public static String extractDocToText(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            XWPFDocument xwpfDocument = new XWPFDocument(fis);
            StringBuilder text = new StringBuilder();
            List<XWPFParagraph> xwpfParagraphs = xwpfDocument.getParagraphs();
            xwpfParagraphs.forEach(xwpfParagraph -> text.append(xwpfParagraph.getText()).append("\n")); //Looping
            return text.toString();
        } catch (Exception ex) {
            throw new ApplicationException("Failed to convert text from DOC...!", HttpStatus.INTERNAL_SERVER_ERROR.name());
        }
    }

    public static String extractPDFToText(File file) {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document);
        } catch (Exception ex) {
            throw new ApplicationException("Failed to extract text from PDF...!", HttpStatus.INTERNAL_SERVER_ERROR.name());
        }
    }

    public static String extractText(File file) {
        try {
            String fileName = file.getName();
            if (fileName.endsWith(".pdf")) {
                return extractPDFToText(file);
            } else if (fileName.endsWith(".docx")) {
                return extractDocToText(file);
            } else if (fileName.endsWith(".txt")) {
                return Files.readString(file.toPath());
            } /*else {
                throw new ApplicationException("Unsupported file type", HttpStatus.BAD_REQUEST.name());
            }*/
        } catch (Exception ex) {
            throw new ApplicationException("Failed to extract text from PDF...!", HttpStatus.INTERNAL_SERVER_ERROR.name());
        }
        return null;
    }

    public static <T> T convertJsonStringToEntity(String data, Class<T> type) throws JsonProcessingException {
        String cleanedData = data.trim();
        // Find the first '{' character which marks the start of a JSON object
        int jsonStart = cleanedData.indexOf('{');
        if (jsonStart > 0) {
            cleanedData = cleanedData.substring(jsonStart);
        }

        return OBJECT_MAPPER.readValue(cleanedData, type);
    }
}
