package lsgwr.exam.config;

import lsgwr.exam.entity.KnowledgePoint;
import lsgwr.exam.repository.KnowledgePointRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class KaogongDataLoader implements ApplicationRunner {

    @Resource
    private KnowledgePointRepository knowledgePointRepository;

    private static final Map<String, Integer> MODULE_CATEGORY_MAP = new HashMap<>();
    static {
        MODULE_CATEGORY_MAP.put("speech", 11);
        MODULE_CATEGORY_MAP.put("logic", 12);
        MODULE_CATEGORY_MAP.put("graph", 13);
        MODULE_CATEGORY_MAP.put("quant", 14);
        MODULE_CATEGORY_MAP.put("data", 15);
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (knowledgePointRepository.count() > 0) {
            log.info("知识库数据已存在，跳过导入");
            return;
        }

        File dataDir = new File("/tmp/kaogong");
        if (!dataDir.exists() || !dataDir.isDirectory()) {
            log.warn("考公知识库目录不存在: {}", dataDir.getAbsolutePath());
            return;
        }

        log.info("开始导入考公知识库数据...");

        List<KnowledgePoint> allPoints = new ArrayList<>();

        allPoints.addAll(parseHtmlFile(new File(dataDir, "speech.html"), "speech", 11));
        allPoints.addAll(parseHtmlFile(new File(dataDir, "logic.html"), "logic", 12));
        allPoints.addAll(parseHtmlFile(new File(dataDir, "graph.html"), "graph", 13));
        allPoints.addAll(parseHtmlFile(new File(dataDir, "quant.html"), "quant", 14));
        allPoints.addAll(parseHtmlFile(new File(dataDir, "data.html"), "data", 15));

        if (!allPoints.isEmpty()) {
            knowledgePointRepository.saveAll(allPoints);
            log.info("考公知识库导入完成，共导入 {} 条知识点", allPoints.size());
        } else {
            log.warn("未找到任何知识点数据");
        }
    }

    private List<KnowledgePoint> parseHtmlFile(File file, String module, Integer categoryId) {
        List<KnowledgePoint> points = new ArrayList<>();
        if (!file.exists()) {
            log.warn("文件不存在: {}", file.getName());
            return points;
        }

        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String content = new String(bytes, StandardCharsets.UTF_8);
            content = content.replaceAll("\\r\\n", "\n");

            Pattern cardPattern = Pattern.compile("<div class=\"c\">(.*?)</div>", Pattern.DOTALL);
            Matcher cardMatcher = cardPattern.matcher(content);

            int sortOrder = 0;
            while (cardMatcher.find()) {
                String cardContent = cardMatcher.group(1).trim();
                if (cardContent.isEmpty()) continue;

                String title = extractTitle(cardContent);
                String cleanedContent = cleanContent(cardContent);

                if (title != null && !title.isEmpty()) {
                    KnowledgePoint point = new KnowledgePoint();
                    point.setTitle(title);
                    point.setContent(cleanedContent);
                    point.setCategoryId(categoryId);
                    point.setModule(module);
                    point.setSortOrder(++sortOrder);
                    points.add(point);
                }
            }

            log.info("解析文件 {} 完成，获取 {} 条知识点", file.getName(), points.size());

        } catch (IOException e) {
            log.error("解析文件 {} 失败", file.getName(), e);
        }

        return points;
    }

    private String extractTitle(String content) {
        Pattern h2Pattern = Pattern.compile("<h2>(.*?)</h2>", Pattern.DOTALL);
        Matcher h2Matcher = h2Pattern.matcher(content);
        if (h2Matcher.find()) {
            return cleanHtmlTags(h2Matcher.group(1).trim());
        }
        return null;
    }

    private String cleanContent(String content) {
        content = content.replaceAll("<h2>.*?</h2>", "");
        content = content.replaceAll("<h3>", "【").replaceAll("</h3>", "】");
        content = processTables(content);
        content = content.replaceAll("<tr>", "\n| ").replaceAll("</tr>", "");
        content = content.replaceAll("<th>", "| ").replaceAll("</th>", "");
        content = content.replaceAll("<td>", "| ").replaceAll("</td>", "");
        content = content.replaceAll("<div class=\"fm\">", "\n【公式】").replaceAll("</div>", "");
        content = content.replaceAll("<div class=\"wn\">", "\n【提醒】").replaceAll("</div>", "");
        content = content.replaceAll("<div class=\"tp\">", "\n【要点】").replaceAll("</div>", "");
        content = content.replaceAll("<p>", "\n").replaceAll("</p>", "");
        content = content.replaceAll("<ul>", "\n").replaceAll("</ul>", "");
        content = content.replaceAll("<li>", "\n· ").replaceAll("</li>", "");
        content = content.replaceAll("<b>(.*?)</b>", "**$1**");
        content = content.replaceAll("<br\\s*/?>", "\n");
        content = content.replaceAll("</?span[^>]*>", "");
        content = content.replaceAll("</?a[^>]*>", "");
        content = content.replaceAll("\\s+", " ").replaceAll("\n\\s+", "\n");
        content = content.replaceAll("\\|\\s*\\|", "|");
        content = content.replaceAll("^\\|\\s*", "").replaceAll("\\|\\s*$", "");
        return content.trim();
    }

    private String processTables(String content) {
        Pattern tablePattern = Pattern.compile("<table>(.*?)</table>", Pattern.DOTALL);
        Matcher tableMatcher = tablePattern.matcher(content);
        StringBuilder sb = new StringBuilder();
        int lastEnd = 0;
        while (tableMatcher.find()) {
            sb.append(content.substring(lastEnd, tableMatcher.start()));
            String table = tableMatcher.group(1);
            table = table.replaceAll("<tr>", "\n").replaceAll("</tr>", "");
            table = table.replaceAll("<th>", "| ").replaceAll("</th>", "");
            table = table.replaceAll("<td>", "| ").replaceAll("</td>", "");
            table = table.replaceAll("\\s+", " ").replaceAll("\n\\s+", "\n");
            sb.append("\n").append(table.trim()).append("\n");
            lastEnd = tableMatcher.end();
        }
        sb.append(content.substring(lastEnd));
        return sb.toString();
    }

    private String cleanHtmlTags(String text) {
        return text.replaceAll("<[^>]+>", "").trim();
    }
}
