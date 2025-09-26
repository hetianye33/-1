package com.example.demo.utils;

import java.util.Random;

/**
 * 简单验证码工具类
 * 不依赖图形库，只生成文本验证码
 * 
 * @author 开发团队
 * @since 2025-09-26
 */
public class SimpleCaptchaUtil {

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int CODE_LENGTH = 4;

    /**
     * 生成简单的文本验证码
     */
    public static SimpleCaptchaResult generateSimpleCaptcha() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        
        // 生成简单的SVG图片
        String svgImage = generateSvgCaptcha(code.toString());
        
        return new SimpleCaptchaResult(code.toString(), svgImage);
    }
    
    /**
     * 生成SVG验证码图片
     */
    private static String generateSvgCaptcha(String code) {
        StringBuilder svg = new StringBuilder();
        svg.append("<svg width=\"120\" height=\"40\" xmlns=\"http://www.w3.org/2000/svg\">");
        svg.append("<rect width=\"120\" height=\"40\" fill=\"#f0f0f0\"/>");
        
        Random random = new Random();
        
        // 添加验证码文字
        for (int i = 0; i < code.length(); i++) {
            char ch = code.charAt(i);
            int x = 20 + i * 25;
            int y = 25;
            int fontSize = 20 + random.nextInt(5);
            String color = String.format("#%02x%02x%02x", 
                random.nextInt(100), 
                random.nextInt(100), 
                random.nextInt(100));
            
            svg.append(String.format(
                "<text x=\"%d\" y=\"%d\" font-family=\"Arial\" font-size=\"%d\" fill=\"%s\">%c</text>",
                x, y, fontSize, color, ch
            ));
        }
        
        // 添加干扰线
        for (int i = 0; i < 3; i++) {
            int x1 = random.nextInt(120);
            int y1 = random.nextInt(40);
            int x2 = random.nextInt(120);
            int y2 = random.nextInt(40);
            String color = String.format("#%02x%02x%02x", 
                random.nextInt(200), 
                random.nextInt(200), 
                random.nextInt(200));
            
            svg.append(String.format(
                "<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"%s\" stroke-width=\"1\"/>",
                x1, y1, x2, y2, color
            ));
        }
        
        svg.append("</svg>");
        
        // 转换为data URL
        String svgData = java.util.Base64.getEncoder().encodeToString(svg.toString().getBytes());
        return "data:image/svg+xml;base64," + svgData;
    }
    
    /**
     * 简单验证码结果类
     */
    public static class SimpleCaptchaResult {
        private String code;
        private String image;
        
        public SimpleCaptchaResult(String code, String image) {
            this.code = code;
            this.image = image;
        }
        
        public String getCode() {
            return code;
        }
        
        public void setCode(String code) {
            this.code = code;
        }
        
        public String getImage() {
            return image;
        }
        
        public void setImage(String image) {
            this.image = image;
        }
    }
}
