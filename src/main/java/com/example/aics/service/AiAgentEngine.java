package com.example.aics.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.aics.agent.ChitchatAgent;
import com.example.aics.agent.GuideAgent;
import com.example.aics.agent.LogisticsAgent;
import com.example.aics.agent.RouterAgent;
import com.example.aics.entity.CsMessage;
import com.example.aics.entity.CsSession;
import com.example.aics.enums.IntentTag;
import com.example.aics.enums.SenderType;
import com.example.aics.enums.SessionStatus;
import com.example.aics.mapper.CsMessageMapper;
import com.example.aics.mapper.CsSessionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiAgentEngine {

    private final CsSessionMapper sessionMapper;
    private final CsMessageMapper messageMapper;
    private final RouterAgent routerAgent;
    private final LogisticsAgent logisticsAgent;
    private final GuideAgent guideAgent;
    private final ChitchatAgent chitchatAgent;

    /**
     * 创建新会话。
     */
    @Transactional(rollbackFor = Exception.class)
    public CsSession createSession(Long userId, String userName, Long merchantId) {
        CsSession session = new CsSession();
        session.setUserId(userId);
        session.setUserName(userName);
        session.setMerchantId(merchantId);
        session.setStatus(SessionStatus.AI_AUTO);
        sessionMapper.insert(session);
        log.info("创建新会话: sessionId={}, userId={}, userName={}, merchantId={}", session.getId(), userId, userName, merchantId);
        return session;
    }

    public CsSession getOrCreateSession(Long userId, String userName, Long merchantId) {
        List<CsSession> existing = sessionMapper.selectList(
                new LambdaQueryWrapper<CsSession>()
                        .eq(CsSession::getUserId, userId)
                        .eq(CsSession::getMerchantId, merchantId)
        );
        if (!existing.isEmpty()) {
            return existing.get(0);
        }
        return createSession(userId, userName, merchantId);
    }

    /**
     * 处理用户消息的核心方法。
     * 1. 校验会话是否存在
     * 2. 判断是否人工接管 —— 是则仅存消息，不触发 AI
     * 3. AI 模式下：路由识别意图 -> 分发至子智能体 -> 保存回复
     *
     * @param sessionId 会话 ID
     * @param content   用户发送的消息内容
     * @return AI 或系统回复文本
     */
    @Transactional(rollbackFor = Exception.class)
    public String processUserMessage(Long sessionId, String content) {
        // ---- 1. 查询会话 ----
        CsSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在，sessionId=" + sessionId);
        }

        // ---- 2. 保存用户消息 ----
        CsMessage userMsg = new CsMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setSenderType(SenderType.USER.name());
        userMsg.setContent(content);
        messageMapper.insert(userMsg);

        // ---- 3. 更新会话最后提问时间 ----
        session.setLastQuestionTime(LocalDateTime.now());
        sessionMapper.updateById(session);

        // ---- 4. 人工接管判断 ----
        if (session.getStatus() == SessionStatus.HUMAN_TAKEOVER) {
            log.info("会话 {} 处于人工接管状态，消息已记录，不触发 AI", sessionId);
            return "当前会话已由人工客服接管，请稍候，客服正在为您处理。";
        }

        // ---- 5. AI 流程：意图识别 ----
        IntentTag intentTag;
        try {
            intentTag = routerAgent.resolveIntent(content);
        } catch (Exception e) {
            log.error("意图识别失败，降级为闲聊处理: {}", e.getMessage());
            intentTag = IntentTag.CHITCHAT;
        }
        log.info("会话 {} 意图识别结果: {}", sessionId, intentTag);

        // ---- 6. 路由至子智能体 ----
        String aiReply;
        try {
            aiReply = dispatch(intentTag, content, session.getUserId());
        } catch (Exception e) {
            log.error("子智能体处理失败: {}", e.getMessage(), e);
            aiReply = "非常抱歉，AI 助手暂时遇到了问题，已为您转接人工客服。";
            takeover(sessionId);
        }

        // ---- 7. 保存 AI 回复消息 ----
        CsMessage aiMsg = new CsMessage();
        aiMsg.setSessionId(sessionId);
        aiMsg.setSenderType(SenderType.AI.name());
        aiMsg.setContent(aiReply);
        aiMsg.setIntentTag(intentTag.getCode());
        messageMapper.insert(aiMsg);

        return aiReply;
    }

    /**
     * 根据意图标签分发至对应子智能体。
     */
    private String dispatch(IntentTag intentTag, String userMessage, Long userId) {
        return switch (intentTag) {
            case LOGISTICS -> logisticsAgent.handle(userMessage, userId);
            case GUIDE -> guideAgent.handle(userMessage, userId);
            case CHITCHAT -> chitchatAgent.handle(userMessage, userId);
        };
    }

    /**
     * 商家手动接管会话。
     */
    @Transactional(rollbackFor = Exception.class)
    public void takeover(Long sessionId) {
        CsSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在，sessionId=" + sessionId);
        }
        session.setStatus(SessionStatus.HUMAN_TAKEOVER);
        sessionMapper.updateById(session);
        log.info("会话 {} 已切换为人工接管", sessionId);
    }

    /**
     * 释放会话，从人工接管切回 AI 自动回复。
     */
    @Transactional(rollbackFor = Exception.class)
    public void release(Long sessionId) {
        CsSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在，sessionId=" + sessionId);
        }
        session.setStatus(SessionStatus.AI_AUTO);
        sessionMapper.updateById(session);
        log.info("会话 {} 已释放，切回 AI 自动回复", sessionId);
    }

    /**
     * 商家发送人工回复。
     */
    @Transactional(rollbackFor = Exception.class)
    public void merchantReply(Long sessionId, String content) {
        CsSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("会话不存在，sessionId=" + sessionId);
        }
        if (session.getStatus() != SessionStatus.HUMAN_TAKEOVER) {
            throw new IllegalStateException("当前会话未处于人工接管状态，无法手动回复");
        }

        CsMessage merchantMsg = new CsMessage();
        merchantMsg.setSessionId(sessionId);
        merchantMsg.setSenderType(SenderType.MERCHANT.name());
        merchantMsg.setContent(content);
        messageMapper.insert(merchantMsg);

        log.info("商家已对会话 {} 发送人工回复", sessionId);
    }

    /**
     * 获取会话的聊天历史记录。
     */
    public List<CsMessage> getChatHistory(Long sessionId) {
        return messageMapper.selectList(
                new LambdaQueryWrapper<CsMessage>()
                        .eq(CsMessage::getSessionId, sessionId)
                        .orderByAsc(CsMessage::getCreateTime)
        );
    }

    /**
     * 获取商家关联的所有活跃会话。
     */
    public List<CsSession> getMerchantSessions(Long merchantId) {
        return sessionMapper.selectList(
                new LambdaQueryWrapper<CsSession>()
                        .eq(CsSession::getMerchantId, merchantId)
                        .orderByDesc(CsSession::getLastQuestionTime)
        );
    }
}
