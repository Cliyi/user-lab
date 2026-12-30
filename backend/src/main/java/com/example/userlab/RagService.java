package com.example.userlab;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/** 教学用字符二元组哈希向量检索：读取 knowledge/course.txt，按 --- 切段并返回最相关的两段。 */
@Service
public class RagService {
  public record Chunk(String id, String text, double score) {}

  private static final int DIM = 512;
  private static final int MAX_CHUNKS = 50;
  private static final int MAX_CHARS = 20000;
  private static final Path KNOWLEDGE = Path.of("knowledge", "course.txt");

  private double[] vector(String text) {
    String s = text.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    int[] cp = s.codePoints().toArray();
    double[] v = new double[DIM];
    for (int i = 0; i + 1 < cp.length; i++) {
      int h = 31 * cp[i] + cp[i + 1];
      v[Math.floorMod(h, DIM)]++;
    }
    return v;
  }

  private double cosine(double[] a, double[] b) {
    double dot = 0, aa = 0, bb = 0;
    for (int i = 0; i < DIM; i++) {
      dot += a[i] * b[i];
      aa += a[i] * a[i];
      bb += b[i] * b[i];
    }
    return aa == 0 || bb == 0 ? 0 : dot / Math.sqrt(aa * bb);
  }

  public List<Chunk> search(String question) throws IOException {
    if (!Files.exists(KNOWLEDGE)) throw new IOException("资料文件不存在");
    String text = Files.readString(KNOWLEDGE, StandardCharsets.UTF_8);
    String[] parts = text.split("(?m)^---\\s*$");
    if (parts.length > MAX_CHUNKS || text.length() > MAX_CHARS) throw new IOException("资料过大");
    double[] q = vector(question);
    List<Chunk> result = new ArrayList<>();
    for (int i = 0; i < parts.length; i++) {
      String p = parts[i].trim();
      if (p.isEmpty()) continue;
      double score = cosine(q, vector(p));
      if (score > 0) result.add(new Chunk("S" + (i + 1), p, score));
    }
    result.sort(Comparator.comparingDouble(Chunk::score).reversed());
    return result.stream().limit(2).toList();
  }
}
