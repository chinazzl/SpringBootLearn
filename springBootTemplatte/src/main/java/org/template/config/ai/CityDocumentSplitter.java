package org.template.config.ai;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.DocumentSplitter;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.splitter.DocumentByParagraphSplitter;
import dev.langchain4j.data.segment.TextSegment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 按“N. 城市名（City）”标题切分文档，每个城市一个片段，并在 metadata 中写入 city。
 * 文档中没有这类标题时，退回按段落切分。
 */
public class CityDocumentSplitter implements DocumentSplitter {

    /** 行首编号 + 中文名 + 括号内英文名，例如 “1. 北京（Beijing）” */
    private static final Pattern CITY_TITLE =
            Pattern.compile("(?m)^\\s*\\d+\\.\\s*([^（(\\n]+?)\\s*[（(]([^）)\\n]+)[）)]\\s*$");

    private static final int DEFAULT_MAX_SEGMENT_SIZE = 800;
    private static final int DEFAULT_MAX_OVERLAP_SIZE = 100;

    /** 切分结果导出文件，每次 split 前先清空再写入 */
    private static final Path EXPORT_FILE = Paths.get("target/split-segments.txt");

    private final DocumentSplitter fallbackSplitter;

    public CityDocumentSplitter() {
        this(new DocumentByParagraphSplitter(DEFAULT_MAX_SEGMENT_SIZE, DEFAULT_MAX_OVERLAP_SIZE));
    }

    public CityDocumentSplitter(DocumentSplitter fallbackSplitter) {
        this.fallbackSplitter = fallbackSplitter;
    }

    @Override
    public List<TextSegment> split(Document document) {
        List<TextSegment> segments = splitByCity(document);
        if (segments.isEmpty()) {
            segments = fallbackSplitter.split(document);
        }
        exportSegments(document, segments);
        return segments;
    }

    /**
     * 把本次切分得到的片段导出到 {@link #EXPORT_FILE}，便于肉眼检查切分效果。
     * 每次调用都会先清空文件再写入，因此只保留最近一次 split 的结果。
     */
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

    private List<TextSegment> splitByCity(Document document) {
        String text = document.text();
        Matcher matcher = CITY_TITLE.matcher(text);
        List<int[]> matches = new ArrayList<>();
        List<String> cities = new ArrayList<>();
        while (matcher.find()) {
            matches.add(new int[]{matcher.start(), matcher.end()});
            cities.add(matcher.group(1).trim());
        }

        List<TextSegment> segments = new ArrayList<>();
        for (int i = 0; i < matches.size(); i++) {
            int start = matches.get(i)[0];
            int end = i + 1 < matches.size() ? matches.get(i + 1)[0] : text.length();
            String block = text.substring(start, end).trim();
            Metadata metadata = document.metadata().copy()
                    .put("city", cities.get(i))
                    .put("index", String.valueOf(i));
            segments.add(TextSegment.from(block, metadata));
        }
        return segments;
    }
}
