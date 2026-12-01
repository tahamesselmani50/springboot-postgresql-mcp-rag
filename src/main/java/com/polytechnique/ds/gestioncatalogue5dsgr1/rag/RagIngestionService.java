package com.polytechnique.ds.gestioncatalogue5dsgr1.rag;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RagIngestionService {

    private final VectorStore vectorStore;

    public RagIngestionService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @PostConstruct
    public void ingestDocuments() {
        System.out.println("=== Debut de l'ingestion ===");

        List<Document> documents = new ArrayList<>();
        documents.addAll(new TextReader("classpath:docs/retour.txt").read());
        documents.addAll(new TextReader("classpath:docs/livraison.txt").read());
        documents.addAll(new TextReader("classpath:docs/garantie.txt").read());
        documents.addAll(new PagePdfDocumentReader("classpath:docs/cgv.pdf").read());

        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();
        List<Document> chunks = splitter.apply(documents);

        System.out.println("Chunks generes : " + chunks.size());
        vectorStore.add(chunks);
        System.out.println("=== Ingestion terminee ! ===");
    }
}
