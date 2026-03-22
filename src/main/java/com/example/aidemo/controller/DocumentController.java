package com.example.aidemo.controller;

import com.example.aidemo.dto.DocumentIngestResult;
import com.example.aidemo.dto.ResponseInfo;
import com.example.aidemo.enums.HttpCodeEnum;
import com.example.aidemo.service.DocumentLoadService;
import com.example.aidemo.util.ResponseInfoUtil;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文档上传：multipart 上传 → 解析 → 向量化入库。
 * <p>
 * Postman：Body 选 form-data，key=file 类型选 File；可选 key=category 文本（如 policy）。
 */
@RestController
@RequestMapping("/doc")
public class DocumentController {

    private final DocumentLoadService documentLoadService;

    public DocumentController(DocumentLoadService documentLoadService) {
        this.documentLoadService = documentLoadService;
    }

    /**
     * 上传文档并写入向量库（与 {@link com.example.aidemo.service.RagService} 使用同一 {@link org.springframework.ai.vectorstore.VectorStore}）
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseInfo<DocumentIngestResult> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", required = false, defaultValue = "default") String category) {
        try {
            DocumentIngestResult data = documentLoadService.ingestUpload(file, category);
            return ResponseInfoUtil.success("上传并向量化成功", data);
        } catch (IllegalArgumentException e) {
            return new ResponseInfo<>(HttpCodeEnum.failed.getValue(), e.getMessage(), null);
        } catch (Exception e) {
            return new ResponseInfo<>(HttpCodeEnum.failed.getValue(), "处理失败: " + e.getMessage(), null);
        }
    }
}
