package com.example.aidemo.dto;

/**
 * 文档上传并向量化后的结果摘要
 */
public class DocumentIngestResult {

    /** 业务分类（目录名） */
    private String category;
    /** 磁盘上的相对路径说明：{category}/{uuid}_{filename} */
    private String relativePath;
    /** 原始文件名 */
    private String originalFilename;
    /** Tika 解析出的顶层 Document 条数（多为 1） */
    private int sourceDocumentCount;
    /** 切块后写入向量库的条数 */
    private int chunkCount;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getRelativePath() {
        return relativePath;
    }

    public void setRelativePath(String relativePath) {
        this.relativePath = relativePath;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public void setOriginalFilename(String originalFilename) {
        this.originalFilename = originalFilename;
    }

    public int getSourceDocumentCount() {
        return sourceDocumentCount;
    }

    public void setSourceDocumentCount(int sourceDocumentCount) {
        this.sourceDocumentCount = sourceDocumentCount;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }
}
