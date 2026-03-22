package com.example.aidemo.service;

import com.example.aidemo.dto.DocumentIngestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 上传文档 → 落盘 → Apache Tika 抽取文本 → 切块 → 写入 {@link VectorStore}。
 */
@Service
public class DocumentLoadService {

    private static final Logger log = LoggerFactory.getLogger(DocumentLoadService.class);

    private static final Pattern SAFE_CATEGORY = Pattern.compile("^[a-zA-Z0-9._-]{1,64}$");
    private static final Pattern SAFE_FILENAME = Pattern.compile("[^a-zA-Z0-9._\\-\\u4e00-\\u9fa5]");

    private final VectorStore vectorStore;

    @Value("${app.document.upload-dir:./data/uploads}")
    private String uploadRoot;

    @Value("${app.rag.debug-vector-log:false}")
    private boolean debugVectorLog;

    public DocumentLoadService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    /**
     * @param category 可选业务分类，用于子目录与 metadata，便于后续 RAG 按 category 过滤
     */
    public DocumentIngestResult ingestUpload(MultipartFile file, String category) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String cat = sanitizeCategory(category);
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) {
            original = "upload.bin";
        }
        String safeName = sanitizeFilename(original);

        Path root = Paths.get(uploadRoot).toAbsolutePath().normalize();
        Path dir = root.resolve(cat);
        Files.createDirectories(dir);

        String storedName = UUID.randomUUID() + "_" + safeName;
        Path target = dir.resolve(storedName).normalize();
        if (!target.startsWith(dir)) {
            throw new IllegalArgumentException("非法文件路径");
        }

        file.transferTo(target);

        TikaDocumentReader reader = new TikaDocumentReader(new FileSystemResource(target));
        List<Document> rawDocs = reader.get();
        if (rawDocs == null || rawDocs.isEmpty()) {
            throw new IllegalStateException("未能从文件中解析出文本，请确认格式受 Tika 支持");
        }

        Map<String, Object> baseMeta = new HashMap<>();
        baseMeta.put("category", cat);
        baseMeta.put("stored_name", storedName);
        baseMeta.put("original_filename", safeName);
        baseMeta.put("uploaded_at", Instant.now().toString());

        List<Document> enriched = rawDocs.stream()
                .map(d -> mergeMetadata(d, baseMeta))
                .toList();

        List<Document> chunks = new TokenTextSplitter().split(enriched);
        if (chunks.isEmpty()) {
            throw new IllegalStateException("切块后为空，请检查文件内容是否过短");
        }
        vectorStore.add(chunks);

        if (debugVectorLog) {
            log.info("[VectorStore] ingest upload: {} chunk(s) -> memory store. File={}/{}", chunks.size(), cat, storedName);
            for (int i = 0; i < Math.min(chunks.size(), 5); i++) {
                Document c = chunks.get(i);
                String t = c.getText();
                String preview = t == null ? "" : (t.length() > 150 ? t.substring(0, 150) + "..." : t);
                log.info("[VectorStore]   chunk #{} id={} meta={} preview={}", i + 1, c.getId(), c.getMetadata(), preview);
            }
            if (chunks.size() > 5) {
                log.info("[VectorStore]   ... {} more chunk(s) omitted in log", chunks.size() - 5);
            }
        }

        DocumentIngestResult result = new DocumentIngestResult();
        result.setCategory(cat);
        result.setRelativePath(cat + "/" + storedName);
        result.setOriginalFilename(safeName);
        result.setSourceDocumentCount(rawDocs.size());
        result.setChunkCount(chunks.size());
        return result;
    }

    private static String sanitizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return "default";
        }
        String trimmed = category.trim();
        if (!SAFE_CATEGORY.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("category 仅允许字母数字及 ._-，长度 1~64");
        }
        return trimmed;
    }

    private static String sanitizeFilename(String originalFilename) {
        String name = Paths.get(originalFilename).getFileName().toString();
        if (name.isBlank()) {
            return "upload.bin";
        }
        name = SAFE_FILENAME.matcher(name).replaceAll("_");
        if (name.length() > 200) {
            name = name.substring(0, 200);
        }
        return name;
    }

    private static Document mergeMetadata(Document d, Map<String, Object> extra) {
        Map<String, Object> meta = new HashMap<>(d.getMetadata());
        meta.putAll(extra);
        if (d.isText()) {
            return new Document(d.getText(), meta);
        }
        return d;
    }
}
