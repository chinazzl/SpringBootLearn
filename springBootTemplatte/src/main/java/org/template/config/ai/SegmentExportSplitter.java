package org.template.config.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.splitter.DocumentSplitters;
import dev.langchain4j.data.segment.TextSegment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * 通用递归切分 + 切分结果导出，便于观察每次切分出来的 TextSegment。
 */
public class SegmentExportSplitter implements DocumentSplitter {

    /** 切分结果导出文件，每次 split 后先清空再写入 */
    private static final Path EXPORT_FILE = Paths.get("target/split-segments.txt");

    private final DocumentSplitter delegate;

    public SegmentExportSplitter() {
        // 官方推荐的通用切分器：先按段落，放不下再依次按行、句、词、字符切
        this(DocumentSplitters.recursive(300, 30));
    }

    public SegmentExportSplitter(DocumentSplitter delegate) {
        this.delegate = delegate;
    }

    @Override
    public List<TextSegment> split(Document document) {
        List<TextSegment> segments = delegate.split(document);
        exportSegments(document, segments);
        return segments;
    }

    private void exportSegments(Document document, List<TextSegment> segments) {
        String fileName = document.metadata().getString(Document.FILE_NAME);
        StringBuilder sb = new StringBuilder();
        sb.append("=".repeat(80)).append("\n");
        sb.append("文件: ").append(fileName)
                .append("   片段数: ").append(segments.size()).append("\n");
        for (int i = 0; i < segments.size(); i++) {
            TextSegment segment = segments.get(i);
            sb.append("-".repeat(80)).append("\n");
            sb.append("[片段").append(i).append("] 长度: ").append(segment.text().length())
                    .append("   metadata: ").append(segment.metadata().toMap()).append("\n");
            sb.append(segment.text()).append("\n\n");
        }
        try {
            Files.createDirectories(EXPORT_FILE.getParent());
            Files.writeString(EXPORT_FILE, sb.toString(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("导出切分片段失败: " + EXPORT_FILE, e);
        }
    }
}
