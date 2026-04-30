package com.skillon.utils;

import java.util.*;

public class TextSimilarityUtil {

    /**
     * 计算Jaccard相似度
     * @param str1 字符串1
     * @param str2 字符串2
     * @return Jaccard相似度
     */
    public static double calculateJaccardSimilarity(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return 0.0;
        }
        
        Set<String> set1 = new HashSet<>(Arrays.asList(str1.toLowerCase().split("\\s+")));
        Set<String> set2 = new HashSet<>(Arrays.asList(str2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        if (union.isEmpty()) {
            return 0.0;
        }
        
        return (double) intersection.size() / union.size();
    }

    /**
     * 计算关键词匹配分数
     * @param content 文本内容
     * @param keywords 关键词列表
     * @return 匹配分数
     */
    public static double calculateKeywordMatchScore(String content, List<String> keywords) {
        if (content == null || keywords == null || keywords.isEmpty()) {
            return 0.0;
        }
        
        String lowerContent = content.toLowerCase();
        int matchCount = 0;
        
        for (String keyword : keywords) {
            if (lowerContent.contains(keyword.toLowerCase())) {
                matchCount++;
            }
        }
        
        return (double) matchCount / keywords.size();
    }

    /**
     * 从文本中提取关键词
     * @param text 文本内容
     * @return 关键词列表
     */
    public static List<String> extractKeywords(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        
        List<String> words = Arrays.asList(text.split("\\s+"));
        List<String> keywords = new ArrayList<>();
        
        for (String word : words) {
            if (word.length() >= 2) {
                keywords.add(word.toLowerCase());
            }
        }
        
        return keywords;
    }

    /**
     * 计算余弦相似度
     * @param str1 字符串1
     * @param str2 字符串2
     * @return 余弦相似度
     */
    public static double calculateCosineSimilarity(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return 0.0;
        }
        
        List<String> words1 = extractKeywords(str1);
        List<String> words2 = extractKeywords(str2);
        
        Set<String> allWords = new HashSet<>();
        allWords.addAll(words1);
        allWords.addAll(words2);
        
        Map<String, Integer> vec1 = new HashMap<>();
        Map<String, Integer> vec2 = new HashMap<>();
        
        for (String word : words1) {
            vec1.put(word, vec1.getOrDefault(word, 0) + 1);
        }
        
        for (String word : words2) {
            vec2.put(word, vec2.getOrDefault(word, 0) + 1);
        }
        
        double dotProduct = 0.0;
        for (String word : allWords) {
            dotProduct += vec1.getOrDefault(word, 0) * vec2.getOrDefault(word, 0);
        }
        
        double norm1 = 0.0;
        for (int count : vec1.values()) {
            norm1 += count * count;
        }
        
        double norm2 = 0.0;
        for (int count : vec2.values()) {
            norm2 += count * count;
        }
        
        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }
        
        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
