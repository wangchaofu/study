package com.example.cloud.dms.repository;

import java.util.List;

public interface ChatHistoryRepository {

    /**
     * 保存会话记录
     * @param type 业务类型,如：chat，service，pdf
     * @param chatId 会话ID
     */
    void save(String type,String chatId);

    /**
     * 获取会话记录
     * @param type 业务类型，如：chat，service，pdf
     * @return 聊天记录ID列表
     */
    List<String> getChatIds(String type);
}
