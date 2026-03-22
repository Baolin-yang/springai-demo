package com.example.aidemo.service;



import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;

import java.util.List;

@Service
public class DocumentService {
    @Autowired
    private VectorStore vectorStore;

    // 把文档读进来，切块，存到向量数据库
    public void loadDocuments(){
        //读取文档
        TikaDocumentReader reader = new TikaDocumentReader("classpath:docs/退货政策.txt");
        List<Document> documents = reader.get();
        //切分成小块
        List<Document> splitDocs = new TokenTextSplitter().split(documents);
        //存入向量数据库
        vectorStore.add(splitDocs);
    }
}
