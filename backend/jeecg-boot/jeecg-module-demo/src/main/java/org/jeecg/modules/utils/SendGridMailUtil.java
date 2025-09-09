package org.jeecg.modules.utils;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Attachments;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLConnection;

/**
 * 邮件发送
 *
 * @author SendGridOn1on
 */
@Component
public class SendGridMailUtil {
    private static final Logger logger = LoggerFactory.getLogger(SendGridMailUtil.class);

    @Value("${sendgrid.api.key}")
    private String apiKey;
    @Value("${sendgrid.mail.from}")
    private String from;
    @Value("${sendgrid.mail.subject}")
    private String subject;

    /**
     * 发送邮件：图片既在正文中显示又作为附件存在
     *
     * @param to        收件人
     * @param imageData 图片
     * @param filename  文件名 qrcode.png
     * @throws RuntimeException 发送失败时抛出
     */
    public void send(String to, String imageData, String filename) {

        final String contentId = "qrcode";

        final String htmlContent = "<head>\n" +
                "  <meta charset=\"UTF-8\">\n" +
                "  <title>Access QR Code - HSTC</title>\n" +
                "  <style>\n" +
                "    body {\n" +
                "      font-family: Arial, sans-serif;\n" +
                "      color: #333333;\n" +
                "      background-color: #f9f9f9;\n" +
                "      padding: 20px;\n" +
                "    }\n" +
                "    .container {\n" +
                "      max-width: 600px;\n" +
                "      margin: auto;\n" +
                "      background: #ffffff;\n" +
                "      border-radius: 8px;\n" +
                "      box-shadow: 0 2px 6px rgba(0,0,0,0.05);\n" +
                "      padding: 30px;\n" +
                "    }\n" +
                "    .header {\n" +
                "      text-align: center;\n" +
                "    }\n" +
                "    .qrcode {\n" +
                "      text-align: center;\n" +
                "      margin: 30px 0;\n" +
                "    }\n" +
                "    .footer {\n" +
                "      font-size: 11px;\n" +
                "      color: #888888;\n" +
                "      text-align: center;\n" +
                "      margin-top: 40px;\n" +
                "    }\n" +
                "    .btn {\n" +
                "      display: inline-block;\n" +
                "      margin-top: 20px;\n" +
                "      padding: 12px 24px;\n" +
                "      background-color: #0078D4;\n" +
                "      color: #ffffff;\n" +
                "      text-decoration: none;\n" +
                "      border-radius: 4px;\n" +
                "    }\n" +
                "    .small-text {\n" +
                "      font-size: 14px;\n" +
                "    }\n" +
                "  </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "  <div class=\"container\">\n" +
                "    <div class=\"header\">\n" +
                "      <h2>You're Authorized!</h2>\n" +
                "      <p class=\"small-text\">Your access QR code is ready.</p >\n" +
                "    </div>\n" +
                "\n" +
                "    <div class=\"qrcode\">\n" +
                "      <img src=\"cid:qrcode\" alt=\"QR Code\" width=\"200\" />\n" +
                "      <p class=\"small-text\">Scan this code at the door to unlock.</p >\n" +
                "    </div>\n" +
                "\n" +
                "    <div class=\"footer\">\n" +
                "      <p>Sent by HSTC FaceID</p >\n" +
                "      <p>If you did not request this email, please ignore it.</p >\n" +
                "    </div>\n" +
                "  </div>\n" +
                "</body>";

        try {
            Mail mail = new Mail(new Email(from), subject, new Email(to),
                    new Content("text/html", htmlContent));
            logger.info("Email send start, to: {}", to);
            String mimeType = URLConnection.guessContentTypeFromName(filename);

            String base64Image = imageData;
            if (imageData.startsWith("data:")) {
                base64Image = imageData.split(",")[1];
            }

             //1. 添加内联图片（在正文中显示）
            Attachments inlineAttachment = new Attachments();
            inlineAttachment.setFilename(filename);
            inlineAttachment.setType(mimeType);
            inlineAttachment.setDisposition("inline");
            inlineAttachment.setContentId(contentId);
            inlineAttachment.setContent(base64Image);
            mail.addAttachments(inlineAttachment);

            // 2. 添加普通附件（在附件栏显示）
            Attachments fileAttachment = new Attachments();
            fileAttachment.setFilename(filename);
            fileAttachment.setType(mimeType);
            fileAttachment.setDisposition("attachment");
            fileAttachment.setContent(base64Image);
            mail.addAttachments(fileAttachment);

            // 发送邮件
            SendGrid sendGrid = new SendGrid(apiKey);
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());

            Response response = sendGrid.api(request);
            if (response.getStatusCode() >= 400) {
                logger.error("SendGrid sending failed, status code: {}，response: {}", response.getStatusCode(),
                        response.getBody());
                throw new RuntimeException("SendGrid sending failed");
            }
        } catch (Exception e) {
            logger.error("Email delivery failed: {}", e.getMessage(), e);
            throw new RuntimeException("Email delivery failed: " + e.getMessage());
        }
    }

}