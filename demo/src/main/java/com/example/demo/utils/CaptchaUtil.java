package com.example.demo.utils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Random;

/**
 * 验证码工具类
 * 
 * @author 开发团队
 * @since 2025-09-25
 */
public class CaptchaUtil {

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;

    /**
     * 生成验证码
     */
    public static CaptchaResult generateCaptcha() {
        try {
            // 设置无头模式，解决服务器环境图形问题
            System.setProperty("java.awt.headless", "true");
            
            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            
            // 设置抗锯齿
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            Random random = new Random();
            
            // 填充背景色
            g.setColor(getRandomColor(200, 250));
            g.fillRect(0, 0, WIDTH, HEIGHT);
            
            // 生成验证码字符串
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                String ch = String.valueOf(CHARS.charAt(random.nextInt(CHARS.length())));
                code.append(ch);
                
                // 设置字体
                g.setFont(new Font("Arial", Font.BOLD, 25 + random.nextInt(5)));
                g.setColor(getRandomColor(20, 130));
                
                // 计算字符位置
                int x = 20 + i * 25;
                int y = 25 + random.nextInt(10);
                
                // 旋转字符
                double theta = (random.nextDouble() - 0.5) * 0.5;
                g.rotate(theta, x, y);
                g.drawString(ch, x, y);
                g.rotate(-theta, x, y);
            }
            
            // 添加干扰线
            for (int i = 0; i < 8; i++) {
                g.setColor(getRandomColor(40, 180));
                int x1 = random.nextInt(WIDTH);
                int y1 = random.nextInt(HEIGHT);
                int x2 = random.nextInt(WIDTH);
                int y2 = random.nextInt(HEIGHT);
                g.drawLine(x1, y1, x2, y2);
            }
            
            // 添加噪点
            for (int i = 0; i < 50; i++) {
                g.setColor(getRandomColor(50, 200));
                int x = random.nextInt(WIDTH);
                int y = random.nextInt(HEIGHT);
                g.fillOval(x, y, 2, 2);
            }
            
            g.dispose();
            
            // 转换为Base64
            String base64Image = imageToBase64(image);
            
            return new CaptchaResult(code.toString(), base64Image);
        } catch (Exception e) {
            throw new RuntimeException("验证码生成失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 获取随机颜色
     */
    private static Color getRandomColor(int min, int max) {
        Random random = new Random();
        int r = min + random.nextInt(max - min);
        int g = min + random.nextInt(max - min);
        int b = min + random.nextInt(max - min);
        return new Color(r, g, b);
    }
    
    /**
     * 图片转Base64
     */
    private static String imageToBase64(BufferedImage image) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            byte[] bytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
        } catch (IOException e) {
            throw new RuntimeException("验证码生成失败", e);
        }
    }
    
    /**
     * 验证码结果类
     */
    public static class CaptchaResult {
        private String code;
        private String image;
        
        public CaptchaResult(String code, String image) {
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
