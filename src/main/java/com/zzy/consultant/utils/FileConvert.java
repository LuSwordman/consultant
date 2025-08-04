package com.zzy.consultant.utils;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


@Component
public class FileConvert {

    public static List<Document> convertToDocuments(List<TextSegment> segments) {
        return segments.stream()
                .map(segment -> Document.from(segment.text(), segment.metadata()))
                .collect(Collectors.toList());
    }

}
