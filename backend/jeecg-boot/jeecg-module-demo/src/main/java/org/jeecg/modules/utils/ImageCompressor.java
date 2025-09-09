package org.jeecg.modules.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;


/**
 * @Description: 图片压缩工具类
 * @author: On1on
 * @Date: 2024年10月15日 15:15:22
 */
@Component
public class ImageCompressor {

    private static final Logger logger = LoggerFactory.getLogger(ImageCompressor.class);

    // 压缩图片方法
    public static File compressImage(File inputFile, double maxSizeMB, float quality) {
        try {
            // 检查图片文件大小
            if (inputFile.length() <= maxSizeMB * 1024 * 1024) {
                // 如果小于等于指定大小，直接返回原文件
                return inputFile;
            }

            // 读取图片
            BufferedImage originalImage = ImageIO.read(inputFile);

            // 获取原图片的宽高
            int width = originalImage.getWidth();
            int height = originalImage.getHeight();

            // 创建一个压缩后的BufferedImage
            BufferedImage compressedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = compressedImage.createGraphics();
            g2d.drawImage(originalImage, 0, 0, width, height, null);
            g2d.dispose();

            // 获取原文件的路径和扩展名
            String originalPath = inputFile.getParent();
            String fileName = inputFile.getName();
            // 获取文件扩展名
            String fileExtension = fileName.substring(fileName.lastIndexOf('.') + 1);
            // 文件名不带扩展名
            String fileBaseName = fileName.substring(0, fileName.lastIndexOf('.'));

            // 创建输出文件名（在文件名后面加 "_compressed"）
            File outputFile = new File(originalPath, fileBaseName + "." + fileExtension);

            // 使用JPEG格式输出压缩后的图片
            ImageIO.write(compressedImage, "jpeg", outputFile);

            // 检查文件大小是否符合要求
            if (outputFile.length() > maxSizeMB * 1024 * 1024) {
                // 如果压缩后仍然大于指定大小，可以递归调用此方法，降低质量或缩放图片
                // 递归调用，降低图片质量
                return compressImage(outputFile, maxSizeMB, quality * 0.9f);
            }

            return outputFile;

        } catch (IOException e) {
            logger.error("Failed to compress image:", e);
            throw new RuntimeException("Failed to compress image:" + e.getMessage());
        }
    }

}