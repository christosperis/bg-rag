package com.cp.myself.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.parser.apache.pdfbox.ApachePdfBoxDocumentParser;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.DefaultRetrievalAugmentor;
import dev.langchain4j.rag.RetrievalAugmentor;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;

import java.nio.file.Path;

import static dev.langchain4j.data.document.loader.FileSystemDocumentLoader.loadDocument;
import static dev.langchain4j.data.document.splitter.DocumentSplitters.recursive;

@ApplicationScoped
public class IngestionService {

    // 1. Create an In-Memory Store to hold our vectors
    private final EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();

    // 2. The Embedding Model (turns text into numbers)
    // LangChain4j auto-detects the "all-minilm" dependency we added and uses it!
    private final EmbeddingModel embeddingModel;

    public IngestionService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    // We expose the store so the AI Agent can search it later
    @Produces
    public EmbeddingStore<TextSegment> embeddingStore() {
        return this.embeddingStore;
    }

    @Produces
    public RetrievalAugmentor retrievalAugmentor(EmbeddingStore<TextSegment> store, EmbeddingModel model) {
        return DefaultRetrievalAugmentor.builder()
                .contentRetriever(EmbeddingStoreContentRetriever.builder()
                        .embeddingStore(store)
                        .embeddingModel(model)
                        .maxResults(3)
                        .minScore(0.6)
                        .build())
                .build();
    }

    public void ingest(Path path) {
        // A. Parse the PDF
        Document document = loadDocument(path, new ApachePdfBoxDocumentParser());

        // B. Create an Ingestor Pipeline
        EmbeddingStoreIngestor ingestor = EmbeddingStoreIngestor.builder()
                .documentSplitter(recursive(500, 50)) // 500 tokens per chunk, 50 overlap
                .embeddingModel(embeddingModel)
                .embeddingStore(embeddingStore)
                .build();

        // C. Run!
        ingestor.ingest(document);
        System.out.println("✅ Rulebook ingested!");
    }
}