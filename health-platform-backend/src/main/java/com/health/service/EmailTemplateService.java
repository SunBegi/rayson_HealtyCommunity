package com.health.service;

import com.health.utils.SystemConfig;
import org.springframework.stereotype.Service;

/**
 * @Author: 系统开发团队
 * @ClassName: EmailTemplateService
 * @Description: 邮件模板服务，生成专业的HTML邮件模板
 * @Date: 2025-01-XX
 * @Version: 3.0
 */
@Service
public class EmailTemplateService {

    /**
     * 生成邮箱验证码邮件HTML模板（简洁高级版本）
     * @param code 验证码
     * @param email 用户邮箱
     * @return HTML邮件内容
     */
    public String generateVerificationCodeEmail(String code, String email) {
        // 使用SystemConfig统一获取logo
        String logoBase64 = SystemConfig.getLogoBase64();
        
        return """
            <!DOCTYPE html>
            <html lang="zh-CN">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <meta http-equiv="X-UA-Compatible" content="IE=edge">
                <title>Email Verification Code | 邮箱验证码</title>
                <style>
                    * {
                        margin: 0;
                        padding: 0;
                        box-sizing: border-box;
                    }
                    body {
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
                        background: #f5f7fa;
                        padding: 40px 20px;
                        line-height: 1.6;
                        color: #1a1a1a;
                    }
                    .email-wrapper {
                        max-width: 600px;
                        margin: 0 auto;
                    }
                    .email-container {
                        background: #ffffff;
                        border-radius: 16px;
                        overflow: hidden;
                        box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
                    }
                    /* 头部区域 - 简洁设计 */
                    .email-header {
                        background: linear-gradient(135deg, #10b981 0%%, #059669 100%%);
                        padding: 50px 40px;
                        text-align: center;
                        position: relative;
                    }
                    .logo-wrapper {
                        margin-bottom: 24px;
                    }
                    .logo-img {
                        width: 80px;
                        height: 80px;
                        border-radius: 16px;
                        background: #ffffff;
                        padding: 8px;
                        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
                    }
                    .header-title {
                        color: #ffffff;
                        font-size: 28px;
                        font-weight: 700;
                        margin-bottom: 8px;
                        letter-spacing: 1px;
                    }
                    .header-subtitle {
                        color: rgba(255, 255, 255, 0.9);
                        font-size: 16px;
                        font-weight: 400;
                    }
                    /* 主体区域 */
                    .email-body {
                        padding: 50px 40px;
                        background: #ffffff;
                    }
                    /* 问候语 - 中英文分离 */
                    .greeting {
                        margin-bottom: 40px;
                    }
                    .greeting-zh {
                        font-size: 20px;
                        color: #1a1a1a;
                        margin-bottom: 12px;
                        font-weight: 600;
                    }
                    .greeting-en {
                        font-size: 16px;
                        color: #64748b;
                        font-weight: 400;
                        padding-top: 12px;
                        border-top: 1px solid #e2e8f0;
                    }
                    /* 验证码区域 - 突出显示 */
                    .code-section {
                        background: linear-gradient(135deg, #f0fdf4 0%%, #dcfce7 100%%);
                        border: 2px solid #10b981;
                        border-radius: 12px;
                        padding: 40px 30px;
                        text-align: center;
                        margin: 40px 0;
                    }
                    .code-label-zh {
                        font-size: 15px;
                        color: #1a1a1a;
                        margin-bottom: 20px;
                        font-weight: 500;
                    }
                    .code-label-en {
                        font-size: 13px;
                        color: #64748b;
                        margin-bottom: 24px;
                        font-weight: 400;
                    }
                    .verification-code {
                        font-size: 44px;
                        font-weight: 700;
                        color: #10b981;
                        letter-spacing: 10px;
                        font-family: 'Courier New', 'Monaco', monospace;
                        background: #ffffff;
                        padding: 24px 36px;
                        border-radius: 12px;
                        display: inline-block;
                        box-shadow: 0 4px 12px rgba(16, 185, 129, 0.2);
                        border: 2px solid rgba(16, 185, 129, 0.2);
                    }
                    /* 提示信息 - 简洁设计 */
                    .tips-section {
                        margin: 40px 0;
                        padding: 24px;
                        background: #f8fafc;
                        border-radius: 12px;
                        border-left: 4px solid #10b981;
                    }
                    .tip-item {
                        display: flex;
                        align-items: flex-start;
                        margin-bottom: 16px;
                    }
                    .tip-item:last-child {
                        margin-bottom: 0;
                    }
                    .tip-icon {
                        font-size: 20px;
                        margin-right: 12px;
                        flex-shrink: 0;
                    }
                    .tip-content {
                        flex: 1;
                    }
                    .tip-text-zh {
                        font-size: 14px;
                        color: #475569;
                        line-height: 1.6;
                        margin-bottom: 6px;
                    }
                    .tip-text-en {
                        font-size: 12px;
                        color: #94a3b8;
                        line-height: 1.5;
                    }
                    /* 分隔线 */
                    .divider {
                        height: 1px;
                        background: #e2e8f0;
                        margin: 40px 0;
                    }
                    /* 页脚 - 简洁设计 */
                    .footer {
                        background: #f8fafc;
                        padding: 30px 40px;
                        text-align: center;
                        border-top: 1px solid #e2e8f0;
                    }
                    .footer-text-zh {
                        font-size: 13px;
                        color: #64748b;
                        margin-bottom: 6px;
                    }
                    .footer-text-en {
                        font-size: 12px;
                        color: #94a3b8;
                    }
                    .footer-brand {
                        font-size: 14px;
                        color: #10b981;
                        font-weight: 600;
                        margin-top: 16px;
                    }
                    /* 响应式设计 */
                    @media only screen and (max-width: 600px) {
                        body {
                            padding: 20px 10px;
                        }
                        .email-header {
                            padding: 40px 25px;
                        }
                        .email-body {
                            padding: 35px 25px;
                        }
                        .header-title {
                            font-size: 24px;
                        }
                        .verification-code {
                            font-size: 36px;
                            letter-spacing: 8px;
                            padding: 20px 28px;
                        }
                        .code-section {
                            padding: 30px 20px;
                        }
                    }
                </style>
            </head>
            <body>
                <div class="email-wrapper">
                    <div class="email-container">
                        <!-- 头部区域 -->
                        <div class="email-header">
                            <div class="logo-wrapper">
                                <img src="%3$s" alt="Logo" class="logo-img" />
                            </div>
                            <h1 class="header-title">智慧健康社区</h1>
                            <p class="header-subtitle">Smart Health Community</p>
                        </div>
                        
                        <!-- 主体区域 -->
                        <div class="email-body">
                            <!-- 问候语 -->
                            <div class="greeting">
                                <div class="greeting-zh">尊敬的用户，您好！</div>
                                <div class="greeting-en">Dear User, Greetings!</div>
                            </div>
                            
                            <!-- 验证码区域 -->
                            <div class="code-section">
                                <div class="code-label-zh">您的邮箱验证码</div>
                                <div class="code-label-en">Your Email Verification Code</div>
                                <div class="verification-code">%1$s</div>
                            </div>
                            
                            <!-- 提示信息 -->
                            <div class="tips-section">
                                <div class="tip-item">
                                    <span class="tip-icon">⏱️</span>
                                    <div class="tip-content">
                                        <div class="tip-text-zh">验证码有效期为 <strong style="color: #10b981;">2分钟</strong>，请及时使用。</div>
                                        <div class="tip-text-en">This code is valid for <strong>2 minutes</strong>. Please use it promptly.</div>
                                    </div>
                                </div>
                                <div class="tip-item">
                                    <span class="tip-icon">🔒</span>
                                    <div class="tip-content">
                                        <div class="tip-text-zh">请勿将验证码泄露给他人，包括平台工作人员。</div>
                                        <div class="tip-text-en">Never share this code with anyone, including our staff.</div>
                                    </div>
                                </div>
                                <div class="tip-item">
                                    <span class="tip-icon">⚠️</span>
                                    <div class="tip-content">
                                        <div class="tip-text-zh">如非您本人操作，请立即忽略此邮件。</div>
                                        <div class="tip-text-en">If you did not request this code, please ignore this email.</div>
                                    </div>
                                </div>
                            </div>
                            
                            <!-- 分隔线 -->
                            <div class="divider"></div>
                            
                            <!-- 自动发送提示 -->
                            <div style="text-align: center; color: #94a3b8; font-size: 12px;">
                                <div style="margin-bottom: 4px;">此邮件由系统自动发送，请勿回复。</div>
                                <div>This is an automated email. Please do not reply.</div>
                            </div>
                        </div>
                        
                        <!-- 页脚 -->
                        <div class="footer">
                            <div class="footer-text-zh">智慧健康社区团队</div>
                            <div class="footer-text-en">Smart Health Community Team</div>
                            <div class="footer-brand">© 2025 智慧健康社区</div>
                        </div>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(code, email, logoBase64);
    }
}
